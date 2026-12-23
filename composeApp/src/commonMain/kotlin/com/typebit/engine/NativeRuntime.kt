package com.typebit.engine

import com.typebit.app.ENGINE_VERSION

expect fun loadNativeLibrary(): Boolean

/**
 * Must stay in sync with `JNI_ABI` in `native/src/lib.rs`: a mismatch must surface as a
 * version error, never as a crash inside a JNI call with a stale signature layout.
 */
const val EXPECTED_BRIDGE_ABI = 7

private val checkedNativeLibrary by lazy {
    check(loadNativeLibrary()) { "typebit_native native library failed to load" }
    val abi = runCatching { nativeBridgeAbi() }.getOrDefault(-1)
    check(abi == EXPECTED_BRIDGE_ABI) {
        "原生库 ABI 不匹配（库=$abi，程序需要=$EXPECTED_BRIDGE_ABI），请重新安装完整包或重新构建原生库"
    }
    val version = nativeEngineVersion()
    check(version == ENGINE_VERSION) {
        "原生 TypeBit 版本不匹配（库=$version，程序需要=$ENGINE_VERSION）"
    }
}

/** Must be called before any native call. */
internal fun ensureNativeLoaded() {
    checkedNativeLibrary
}
