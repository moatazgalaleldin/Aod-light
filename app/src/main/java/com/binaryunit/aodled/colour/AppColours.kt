package com.binaryunit.aodled.colour

// Colours picked per app, saved as one "package=#RRGGBB" text each.

fun encodeAppColours(colours: Map<String, Int>): Set<String> = colours.map { (pkg, c) -> "$pkg=${hexOf(c)}" }.toSet()

/** Entries that can't be read are skipped, so a damaged one never costs the others. */
fun decodeAppColours(saved: Set<String>): Map<String, Int> = saved.mapNotNull { entry ->
    val pkg = entry.substringBefore('=', "")
    val colour = parseHex(entry.substringAfter('=', ""))
    if (pkg.isEmpty() || colour == null) null else pkg to colour
}.toMap()
