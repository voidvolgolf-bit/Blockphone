package com.mindlock.app

import android.content.Context

object SessionStore {
    private const val PREF = "mindlock"
    private const val START = "start_time"
    private const val END = "end_time"
    private const val APPS = "blocked_apps"
    private const val UNLOCKED = "unlocked"

    fun startAt(c: Context) = c.getSharedPreferences(PREF, 0).getLong(START, 0L)
    fun endAt(c: Context) = c.getSharedPreferences(PREF, 0).getLong(END, 0L)
    fun pending(c: Context) = startAt(c) > System.currentTimeMillis() &&
        !c.getSharedPreferences(PREF, 0).getBoolean(UNLOCKED, false)
    fun active(c: Context) = startAt(c) <= System.currentTimeMillis() &&
        endAt(c) > System.currentTimeMillis() &&
        !c.getSharedPreferences(PREF, 0).getBoolean(UNLOCKED, false)
    fun sessionExists(c: Context) = endAt(c) > System.currentTimeMillis() &&
        !c.getSharedPreferences(PREF, 0).getBoolean(UNLOCKED, false)
    fun apps(c: Context) = c.getSharedPreferences(PREF, 0).getStringSet(APPS, emptySet()) ?: emptySet()

    fun start(c: Context, durationSeconds: Long, delaySeconds: Long, packages: Set<String>) {
        require(durationSeconds > 0L && delaySeconds >= 0L)
        val startAt = System.currentTimeMillis() + delaySeconds * 1000L
        c.getSharedPreferences(PREF, 0).edit()
            .putLong(START, startAt)
            .putLong(END, startAt + durationSeconds * 1000L)
            .putStringSet(APPS, packages.toSet())
            .putBoolean(UNLOCKED, false).apply()
    }
    fun unlock(c: Context) { c.getSharedPreferences(PREF, 0).edit().putBoolean(UNLOCKED, true).apply() }
    fun clear(c: Context) { c.getSharedPreferences(PREF, 0).edit().putLong(START, 0L).putLong(END, 0L).putBoolean(UNLOCKED, false).apply() }
}
