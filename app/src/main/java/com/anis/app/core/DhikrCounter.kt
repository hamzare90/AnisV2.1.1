package com.anis.app.core

/** The tap counter on a dhikr: it stops at the target and never goes past it. */
object DhikrCounter {

    fun next(current: Int, target: Int): Int =
        if (target <= 0) current else (current + 1).coerceAtMost(target)

    fun isComplete(current: Int, target: Int): Boolean = target > 0 && current >= target

    fun progress(current: Int, target: Int): Float =
        if (target <= 0) 0f else (current.toFloat() / target).coerceIn(0f, 1f)
}
