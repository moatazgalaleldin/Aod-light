package com.binaryunit.aodled.ui

import android.app.Activity
import android.content.res.ColorStateList
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import com.binaryunit.aodled.R
import com.binaryunit.aodled.colour.Palette
import com.binaryunit.aodled.colour.hexOf
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Every app with its light colour, those picked by hand first; each pick goes to [onChange] at once. */
fun Activity.showAppColours(current: Map<String, Int>, onChange: (Map<String, Int>) -> Unit) {
    var colours = current
    val view = layoutInflater.inflate(R.layout.dialog_app_colours, null)
    val rows = view.findViewById<LinearLayout>(R.id.rows)
    val apps = filterApps(colours.keys).sortedBy { it.pkg !in colours } // stable, so each part stays by name
    val appRows = apps.map { app ->
        val row = layoutInflater.inflate(R.layout.item_app_colour, rows, false)
        row.findViewById<TextView>(R.id.label).text = app.label
        val icon = row.findViewById<ImageView>(R.id.icon)
        val value = row.findViewById<TextView>(R.id.value)
        fun show() {
            val colour = colours[app.pkg]
            value.text = if (colour == null) getString(R.string.app_colour_automatic) else hexOf(colour)
            icon.imageTintList = ColorStateList.valueOf(
                colour ?: MaterialColors.getColor(icon, com.google.android.material.R.attr.colorOutlineVariant)
            )
        }
        fun change(next: Map<String, Int>) {
            colours = next
            onChange(next)
            show()
        }
        show()
        row.setOnClickListener {
            showColourPicker(
                app.label, colours[app.pkg] ?: Palette.WHITE,
                onAutomatic = { change(colours - app.pkg) },
            ) { change(colours + (app.pkg to it)) }
        }
        rows.addView(row)
        row
    }
    view.findViewById<EditText>(R.id.search).doAfterTextChanged { text ->
        val query = text.toString().trim()
        apps.forEachIndexed { i, app ->
            appRows[i].visibility = if (app.label.contains(query, ignoreCase = true)) View.VISIBLE else View.GONE
        }
    }
    MaterialAlertDialogBuilder(this)
        .setTitle(R.string.app_colours)
        .setView(view)
        .setPositiveButton(R.string.filter_done, null)
        .show()
}
