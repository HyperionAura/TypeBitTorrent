package com.typebit.data

import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.xml.parsers.ParserConfigurationException
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.SAXException
import org.xml.sax.ext.DefaultHandler2

private const val MAX_FEED_BYTES = 8 * 1024 * 1024

actual fun fetchRssFeed(url: String, timeoutMs: Long): RssFeed? = try {
    val connection = URL(url).openConnection() as? HttpURLConnection
    if (connection == null) null else try {
        val timeout = timeoutMs.coerceIn(1, Int.MAX_VALUE.toLong()).toInt()
        connection.connectTimeout = timeout
        connection.readTimeout = timeout
        connection.setRequestProperty("User-Agent", "TypeBit/0.1 (+https://github.com/blueokanna/TypeBitTorrent)")
        if (connection.responseCode != HttpURLConnection.HTTP_OK || connection.contentLengthLong > MAX_FEED_BYTES) {
            null
        } else {
            connection.inputStream.use { parseRssFeed(it, url) }
        }
    } finally {
        connection.disconnect()
    }
} catch (_: IOException) {
    null
} catch (_: SAXException) {
    null
} catch (_: ParserConfigurationException) {
    null
}

internal fun parseRssFeed(input: InputStream, url: String): RssFeed? {
    val handler = FeedHandler()
    val factory = SAXParserFactory.newInstance().apply { isNamespaceAware = true }
    factory.newSAXParser().xmlReader.apply {
        setFeature("http://xml.org/sax/features/external-general-entities", false)
        setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        setProperty("http://xml.org/sax/properties/lexical-handler", handler)
        contentHandler = handler
        parse(InputSource(FeedInputStream(input)))
    }
    return handler.feed(url)
}

private enum class FeedFormat(val containerDepth: Int, val itemElement: String) {
    RSS(2, "item"),
    ATOM(1, "entry"),
}

private class FeedHandler : DefaultHandler2() {
    private var format: FeedFormat? = null
    private var depth = 0
    private var insideContainer = false
    private var title = ""
    private val articles = mutableListOf<RssItem>()
    private var article: Article? = null
    private var field: String? = null
    private var fieldDepth = 0
    private val text = StringBuilder()

    override fun startDTD(name: String?, publicId: String?, systemId: String?) {
        throw SAXException("Document type declarations are disabled for feeds")
    }

    override fun startElement(uri: String, localName: String, qName: String, attributes: Attributes) {
        depth++
        val element = localName.lowercase()
        if (depth == 1) {
            format = when (element) {
                "rss" -> FeedFormat.RSS
                "feed" -> FeedFormat.ATOM
                else -> null
            }
            insideContainer = format == FeedFormat.ATOM
            return
        }
        val currentFormat = format ?: return
        if (currentFormat == FeedFormat.RSS && depth == currentFormat.containerDepth) {
            insideContainer = element == "channel"
        }
        if (!insideContainer) return

        if (depth == currentFormat.containerDepth + 1) {
            when (element) {
                currentFormat.itemElement -> article = Article()
                "title" -> beginField(element)
            }
        } else if (depth == currentFormat.containerDepth + 2) {
            val entry = article ?: return
            when (element) {
                "title", "description", "summary", "content", "pubdate", "updated", "id" -> beginField(element)
                "link" -> {
                    if (currentFormat == FeedFormat.ATOM) {
                        val href = attributes.getValue("href").orEmpty().trim()
                        val relation = attributes.getValue("rel").orEmpty()
                        if (entry.href.isEmpty()) entry.href = href
                        if (href.isNotEmpty() && (relation.isEmpty() || relation == "alternate")) entry.alternateHref = href
                    }
                    beginField(element)
                }
            }
        }
    }

    override fun characters(ch: CharArray, start: Int, length: Int) {
        if (field != null) text.append(ch, start, length)
    }

    override fun endElement(uri: String, localName: String, qName: String) {
        val currentFormat = format
        if (field != null && depth == fieldDepth) {
            val value = text.toString().trim()
            val entry = article
            if (entry == null) title = value else entry.setField(field.orEmpty(), value)
            field = null
        }
        if (currentFormat != null && depth == currentFormat.containerDepth + 1) {
            article?.let { articles += it.toItem() }
            article = null
        }
        if (depth == currentFormat?.containerDepth) insideContainer = false
        depth--
    }

    fun feed(url: String): RssFeed? = format?.let { RssFeed(url, title, articles) }

    private fun beginField(name: String) {
        field = name
        fieldDepth = depth
        text.setLength(0)
    }
}

private class Article {
    private var title = ""
    private var link = ""
    private var description = ""
    private var content = ""
    private var published = ""
    private var id = ""
    var href = ""
    var alternateHref = ""

    fun setField(name: String, value: String) {
        if (value.isEmpty()) return
        when (name) {
            "title" -> title = value
            "link" -> link = value
            "description", "summary" -> description = value
            "content" -> content = value
            "pubdate", "updated" -> published = value
            "id" -> id = value
        }
    }

    fun toItem() = RssItem(
        title = title,
        link = link.ifBlank { alternateHref }.ifBlank { href }.ifBlank { id },
        description = description.ifBlank { content },
        pubDate = published,
    )
}

private class FeedInputStream(private val source: InputStream) : InputStream() {
    private var remaining = MAX_FEED_BYTES

    override fun read(): Int {
        val byte = source.read()
        if (byte != -1) consume(1)
        return byte
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        val count = source.read(buffer, offset, minOf(length, remaining + 1))
        if (count > 0) consume(count)
        return count
    }

    override fun close() = source.close()

    private fun consume(count: Int) {
        if (count > remaining) throw IOException("RSS or Atom response exceeds $MAX_FEED_BYTES bytes")
        remaining -= count
    }
}
