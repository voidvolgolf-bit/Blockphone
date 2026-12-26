package com.mindlock.app

import android.content.Context

object SessionStore {
    private const val PREF = "mindlock"
    private const val END = "end_time"
    private const val APPS = "blocked_apps"
    private const val UNLOCKED = "unlocked"

    fun endAt(c: Context) = c.getSharedPreferences(PREF, 0).getLong(END, 0L)
    fun active(c: Context) = endAt(c) > System.currentTimeMillis() &&
        !c.getSharedPreferences(PREF, 0).getBoolean(UNLOCKED, false)
    fun apps(c: Context) = c.getSharedPreferences(PREF, 0).getStringSet(APPS, emptySet()) ?: emptySet()

    fun start(c: Context, durationSeconds: Long, packages: Set<String>) {
        require(durationSeconds > 0L)
        c.getSharedPreferences(PREF, 0).edit()
            .putLong(END, System.currentTimeMillis() + durationSeconds * 1000L)
            .putStringSet(APPS, packages.toSet()).putBoolean(UNLOCKED, false).apply()
    }
    fun unlock(c: Context) { c.getSharedPreferences(PREF, 0).edit().putBoolean(UNLOCKED, true).apply() }
    fun clear(c: Context) { c.getSharedPreferences(PREF, 0).edit().putLong(END, 0L).putBoolean(UNLOCKED, false).apply() }
}
