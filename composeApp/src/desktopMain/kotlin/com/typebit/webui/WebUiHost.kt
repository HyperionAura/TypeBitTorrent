package com.typebit.webui

import com.typebit.store.AppStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Only endpoint changes rebind the listener. The server reads credentials from the store.
internal class WebUiHost(private val store: AppStore) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var running: WebUiServer? = null
    private var disposed = false

    private data class Endpoint(val host: String, val port: Int)

    fun start() {
        scope.launch {
            store.state.map { state ->
                val settings = state.settings.webUi
                if (!settings.enabled) {
                    null
                } else {
                    Endpoint(
                        host = if (settings.remoteAccess) BIND_ALL else BIND_LOOPBACK,
                        port = settings.port.coerceIn(1, 65_535),
                    )
                }
            }.distinctUntilChanged().collect(::rebind)
        }
    }

    @Synchronized
    private fun rebind(endpoint: Endpoint?) {
        if (disposed) return
        stop()
        if (endpoint == null) return
        var server: WebUiServer? = null
        try {
            server = WebUiServer(
                store = store,
                settings = { store.state.value.settings.webUi },
                bindAddress = endpoint.host,
                port = endpoint.port,
                log = { println(it) },
            )
            server.start()
            running = server
        } catch (error: Exception) {
            server?.stop()
            System.err.println(
                "WebUI 无法监听 ${endpoint.host}:${endpoint.port}（${error.message ?: error.javaClass.simpleName}）。" +
                    "若端口已占用，请在「设置 → WebUI」中更换端口。"
            )
        }
    }

    private fun stop() {
        running?.stop()
        running = null
    }

    @Synchronized
    fun dispose() {
        disposed = true
        scope.cancel()
        stop()
    }

    private companion object {
        const val BIND_LOOPBACK = "127.0.0.1"
        const val BIND_ALL = "0.0.0.0"
    }
}
