package com.binaryunit.aodled.ui

import android.app.Activity
import android.content.res.ColorStateList
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ScrollView
import androidx.core.widget.doAfterTextChanged
import com.binaryunit.aodled.R
import com.binaryunit.aodled.colour.Palette
import com.binaryunit.aodled.colour.hexOf
import com.binaryunit.aodled.colour.hueSaturationBrightness
import com.binaryunit.aodled.colour.parseHex
import com.binaryunit.aodled.colour.pickedColour
import com.binaryunit.aodled.colour.visibleOnBlack
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.slider.Slider

/**
 * Sliders and a hex field, starting from [initial]; OK hands the colour to [onPick], Cancel changes nothing.
 * With [onAutomatic], the ready-made colours show too and an Automatic button gives up the picked colour.
 */
fun Activity.showColourPicker(
    title: CharSequence,
    initial: Int,
    onDismiss: () -> Unit = {},
    onAutomatic: (() -> Unit)? = null,
    onPick: (Int) -> Unit,
) {
    val view = layoutInflater.inflate(R.layout.dialog_colour, null)
    val preview = view.findViewById<ImageView>(R.id.preview)
    val warning = view.findViewById<View>(R.id.contrast_warning)
    val hue = view.findViewById<Slider>(R.id.hue)
    val saturation = view.findViewById<Slider>(R.id.saturation)
    val brightness = view.findViewById<Slider>(R.id.brightness)
    val hex = view.findViewById<EditText>(R.id.hex)
    // The colour that OK saves: from the sliders, or exactly as typed in the hex field
    var colour = initial
    // Sliders and hex field follow each other; syncing stops each from echoing back into the other
    var syncing = false
    fun show() {
        preview.imageTintList = ColorStateList.valueOf(colour)
        warning.visibility = if (visibleOnBlack(colour)) View.INVISIBLE else View.VISIBLE
    }
    fun setSliders() {
        val (h, s, v) = hueSaturationBrightness(colour)
        syncing = true
        hue.value = h
        saturation.value = s
        brightness.value = v
        syncing = false
    }
    fun setHex() {
        syncing = true
        hex.setText(hexOf(colour))
        syncing = false
    }
    setSliders()
    setHex()
    show()
    val fromSliders = Slider.OnChangeListener { _, _, _ ->
        if (syncing) return@OnChangeListener
        colour = pickedColour(hue.value, saturation.value, brightness.value)
        setHex()
        show()
    }
    listOf(hue, saturation, brightness).forEach { it.addOnChangeListener(fromSliders) }
    hex.doAfterTextChanged { text ->
        if (syncing) return@doAfterTextChanged
        colour = parseHex(text.toString()) ?: return@doAfterTextChanged
        setSliders()
        show()
    }
    if (onAutomatic != null) {
        val names = resources.getStringArray(R.array.palette_names)
        val presets = view.findViewById<ChipGroup>(R.id.presets)
        Palette.ALL.forEachIndexed { i, preset ->
            presets.addView(Chip(this, null, com.google.android.material.R.attr.chipStyle).apply {
                text = names[i]
                chipIcon = getDrawable(R.drawable.ic_ring)
                chipIconTint = ColorStateList.valueOf(preset)
                isChipIconVisible = true
                setOnClickListener {
                    colour = preset
                    setSliders()
                    setHex()
                    show()
                }
            })
        }
        view.findViewById<View>(R.id.presets_scroll).visibility = View.VISIBLE
    }
    MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setView(ScrollView(this).apply { addView(view) }) // reachable with the keyboard up or large text
        .setPositiveButton(android.R.string.ok) { _, _ -> onPick(colour) }
        .setNegativeButton(android.R.string.cancel, null)
        .apply { if (onAutomatic != null) setNeutralButton(R.string.app_colour_automatic) { _, _ -> onAutomatic() } }
        .setOnDismissListener { onDismiss() }
        .show()
}
