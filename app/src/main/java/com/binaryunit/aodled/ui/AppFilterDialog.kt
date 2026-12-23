package com.binaryunit.aodled.ui

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import com.binaryunit.aodled.R
import com.binaryunit.aodled.config.FilterMode
import com.google.android.material.dialog.MaterialAlertDialogBuilder

internal class App(val pkg: String, val label: String)

/**
 * [mode]'s list with [checked] ticked. Done hands the ticked packages to [onDone], and Delete list an empty set; Cancel changes nothing.
 */
fun Activity.showAppFilter(mode: FilterMode, checked: Set<String>, onDone: (Set<String>) -> Unit) {
    val view = layoutInflater.inflate(R.layout.dialog_app_filter, null)
    view.findViewById<TextView>(R.id.hint).setText(
        if (mode == FilterMode.ALLOW) R.string.filter_allow_hint else R.string.filter_ignore_hint
    )
    val rows = view.findViewById<LinearLayout>(R.id.rows)
    val boxes = filterApps(checked).map { app ->
        (layoutInflater.inflate(R.layout.item_filter_app, rows, false) as CheckBox).apply {
            text = app.label
            tag = app.pkg
            isChecked = app.pkg in checked
        }
    }

    boxes.forEach(rows::addView)
    view.findViewById<View>(R.id.all).apply {
        findViewById<TextView>(R.id.title).setText(R.string.filter_all_apps)
        findViewById<View>(R.id.select_all).setOnClickListener { boxes.forEach { it.isChecked = true } }
        findViewById<View>(R.id.select_none).setOnClickListener { boxes.forEach { it.isChecked = false } }
    }

    MaterialAlertDialogBuilder(this)
        .setTitle(if (mode == FilterMode.ALLOW) R.string.filter_allow else R.string.filter_ignore)
        .setView(view)
        .setPositiveButton(R.string.filter_done) { _, _ ->
            onDone(boxes.filter { it.isChecked }.map { it.tag as String }.toSet())
        }
        .setNegativeButton(android.R.string.cancel, null)
        .apply { if (checked.isNotEmpty()) setNeutralButton(R.string.filter_delete) { _, _ -> onDone(emptySet()) } }
        .show()
}

private fun Activity.launcherApps(): List<ResolveInfo> {
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return if (Build.VERSION.SDK_INT >= 33) {
        packageManager.queryIntentActivities(launcher, PackageManager.ResolveInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION") packageManager.queryIntentActivities(launcher, 0)
    }
}

/** Launcher apps plus any already [listed], sorted by name. Nothing is recorded about which apps notify. */
internal fun Activity.filterApps(listed: Set<String>): List<App> {
    val labels = launcherApps().associate {
        it.activityInfo.packageName to it.activityInfo.applicationInfo.loadLabel(packageManager).toString()
    }
    fun label(pkg: String) = labels[pkg] ?: try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        pkg
    }
    return (labels.keys + listed - packageName).map { App(it, label(it)) }.sortedBy { it.label.lowercase() }
}
