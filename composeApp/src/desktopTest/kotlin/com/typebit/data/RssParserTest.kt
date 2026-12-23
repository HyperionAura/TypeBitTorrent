package com.typebit.data

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import org.junit.Test
import org.xml.sax.SAXException

class RssParserTest {
    @Test
    fun readsRssChannelAndItem() {
        val xml = """
            <rss version="2.0"><channel>
              <title>Release announcements</title>
              <item>
                <title>Version 1</title>
                <link>https://example.com/releases/1</link>
                <description><![CDATA[Notes & changes]]></description>
                <pubDate>Wed, 23 Dec 2026 11:00:00 GMT</pubDate>
              </item>
            </channel></rss>
        """.trimIndent()

        val feed = assertNotNull(parseRssFeed(xml.byteInputStream(), "https://example.com/rss"))
        assertEquals("Release announcements", feed.title)
        assertEquals(
            RssItem("Version 1", "https://example.com/releases/1", "Notes & changes", "Wed, 23 Dec 2026 11:00:00 GMT"),
            feed.items.single(),
        )
    }

    @Test
    fun readsNamespacedAtomAndPrefersTheArticleLink() {
        val xml = """
            <atom:feed xmlns:atom="http://www.w3.org/2005/Atom">
              <atom:title>Updates</atom:title>
              <atom:entry>
                <atom:title>News &amp; notes</atom:title>
                <atom:link rel="self" href="https://example.com/atom/1"/>
                <atom:link rel="alternate" href="https://example.com/news/1"/>
                <atom:summary>New release</atom:summary>
                <atom:updated>2026-12-23T11:00:00Z</atom:updated>
              </atom:entry>
            </atom:feed>
        """.trimIndent()

        val item = assertNotNull(parseRssFeed(xml.byteInputStream(), "https://example.com/atom")).items.single()
        assertEquals(RssItem("News & notes", "https://example.com/news/1", "New release", "2026-12-23T11:00:00Z"), item)
    }

    @Test
    fun rejectsDocumentTypeDeclarations() {
        val xml = "<!DOCTYPE rss><rss><channel><title>Feed</title></channel></rss>"
        assertFailsWith<SAXException> {
            parseRssFeed(xml.byteInputStream(), "https://example.com/rss")
        }
    }
}
