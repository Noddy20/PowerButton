package com.core.logger

import android.util.Log

/**
 *   Logger that provides clickable Log locations in Logcat (in [FileName:Line] format)
 */

object Logger {

    /**
     * Receives every error logged with [e], so the Play builds can report it as a non-fatal crash.
     * Set once at app start; null (the default) sends errors nowhere but Logcat.
     */
    @Volatile
    var errorListener: ErrorListener? = null

    /** See [errorListener]. */
    fun interface ErrorListener {
        fun onError(message: String?, t: Throwable?)
    }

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
        Log.e(tag, "$source : $message :", t).also { notifyError(message, t) }
    }

    @JvmStatic
    fun e(t: Throwable? = null): Int = getLogSourceInfo().let { (tag, source) ->
        Log.e(tag, "$source : ", t).also { notifyError(null, t) }
    }

    private val isNotifying = ThreadLocal<Boolean>()

    /**
     * After the error is in Logcat: a listener that throws can't hide it or reach the caller, and
     * an error the listener itself logs isn't sent back to it.
     */
    private fun notifyError(message: String?, t: Throwable?) {
        val listener = errorListener ?: return
        if (isNotifying.get() == true) return
        isNotifying.set(true)
        try {
            listener.onError(message, t)
        } catch (failure: RuntimeException) {
            Log.w("Logger", "The error listener failed", failure)
        } finally {
            isNotifying.set(false)
        }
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
