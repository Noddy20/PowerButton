package com.core.logger

import android.util.Log

/**
 *   Logger that provides clickable Log locations in Logcat (in [FileName:Line] format)
 */

object Logger {

    @JvmStatic
    fun d(message: String): Int = getLogSourceInfo().let { (tag, source) ->
        Log.d(tag, "$source : $message")
    }

    @JvmStatic
    fun v(message: String): Int = getLogSourceInfo().let { (tag, source) ->
        Log.v(tag, "$source : $message")
    }

    @JvmStatic
    fun e(message: String, t: Throwable? = null): Int = getLogSourceInfo().let { (tag, source) ->
        Log.e(tag, "$source : $message :", t)
    }

    @JvmStatic
    fun e(t: Throwable? = null): Int = getLogSourceInfo().let { (tag, source) ->
        Log.e(tag, "$source : ", t)
    }

    @JvmStatic
    fun w(message: String, t: Throwable? = null): Int = getLogSourceInfo().let { (tag, source) ->
        Log.w(tag, "$source : $message :", t)
    }

    @JvmStatic
    fun i(message: String, t: Throwable? = null): Int = getLogSourceInfo().let { (tag, source) ->
        Log.i(tag, "$source : $message :", t)
    }

    @JvmStatic
    fun wtf(message: String, t: Throwable? = null): Int = getLogSourceInfo().let { (tag, source) ->
        Log.wtf(tag, "$source : $message :", t)
    }

    private fun getLogSourceInfo(): Pair<String, String> {
        val stackTrace = Throwable().stackTrace
            .first { it.className != Logger::class.java.name }

        // No tag length limit since API 26, below minSdk.
        val tag = stackTrace.fileName.split(".")[0]

        return Pair(tag, "(${stackTrace.fileName}:${stackTrace.lineNumber})")
    }
}
