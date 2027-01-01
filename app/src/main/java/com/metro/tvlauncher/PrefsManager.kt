package com.metro.tvlauncher

import android.content.Context
import android.content.SharedPreferences

object PrefsManager {
    private const val PREF_NAME = "metro_tv_prefs"
    private const val KEY_PINNED = "pinned_packages"
    private const val KEY_WIDE = "wide_packages"
    private const val KEY_ACCENT = "accent_color"

    val ACCENT_PALETTE = listOf(
        "Teal" to "#FF00ABA9",
        "Cobalt" to "#FF0050EF",
        "Crimson" to "#FFA20025",
        "Lime" to "#FF60A917",
        "Amber" to "#FFF0A30A",
        "Violet" to "#FF6A00FF",
        "Magenta" to "#FFD80073",
        "Steel" to "#FF647687"
    )

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getPinnedPackages(context: Context): MutableList<String> {
        val raw = prefs(context).getString(KEY_PINNED, null) ?: return mutableListOf()
        return raw.split(",").filter { it.isNotBlank() }.toMutableList()
    }

    fun setPinnedPackages(context: Context, list: List<String>) {
        prefs(context).edit().putString(KEY_PINNED, list.joinToString(",")).apply()
    }

    fun isPinned(context: Context, pkg: String): Boolean =
        getPinnedPackages(context).contains(pkg)

    fun togglePin(context: Context, pkg: String): Boolean {
        val list = getPinnedPackages(context)
        val pinned = if (list.contains(pkg)) {
            list.remove(pkg)
            false
        } else {
            list.add(pkg)
            true
        }
        setPinnedPackages(context, list)
        return pinned
    }

    fun getWidePackages(context: Context): MutableSet<String> =
        prefs(context).getStringSet(KEY_WIDE, emptySet())?.toMutableSet() ?: mutableSetOf()

    fun isWide(context: Context, pkg: String): Boolean =
        getWidePackages(context).contains(pkg)

    fun toggleWide(context: Context, pkg: String): Boolean {
        val set = getWidePackages(context)
        val wide = if (set.contains(pkg)) {
            set.remove(pkg)
            false
        } else {
            set.add(pkg)
            true
        }
        prefs(context).edit().putStringSet(KEY_WIDE, set).apply()
        return wide
    }

    fun getAccentColor(context: Context): String =
        prefs(context).getString(KEY_ACCENT, "#FF00ABA9") ?: "#FF00ABA9"

    fun setAccentColor(context: Context, hex: String) {
        prefs(context).edit().putString(KEY_ACCENT, hex).apply()
    }
}
