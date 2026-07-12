package com.school.museum.utils

/**
 * Wraps one-time events exposed through LiveData, such as navigation or toast messages.
 */
open class Event<out T>(private val content: T) {

    var hasBeenHandled = false
        private set

    /** Returns the content once and prevents repeated handling. */
    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    /** Returns the content even if it has already been handled. */
    fun peekContent(): T = content
}
