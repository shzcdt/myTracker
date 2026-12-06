package com.daygrid.app.domain

/** Colors are ARGB ints; each list is [EMPTY, L1, L2, L3, L4]. */
data class Palette(val id: String, val light: List<Int>, val dark: List<Int>) {
    fun colors(darkTheme: Boolean): List<Int> = if (darkTheme) dark else light
    fun color(level: CellLevel, darkTheme: Boolean): Int = colors(darkTheme)[level.ordinal]

    /** Pastel background for the habit icon box; same in both themes. */
    fun iconTint(): Int = light[CellLevel.L1.ordinal]
}

private fun c(rgb: Long): Int = rgb.toInt()

object Palettes {

    val GREEN = Palette(
        id = "green",
        light = listOf(0xFFebedf0, 0xFF9be9a8, 0xFF40c463, 0xFF30a14e, 0xFF216e39).map(::c),
        dark = listOf(0xFF161b22, 0xFF033a16, 0xFF196c2e, 0xFF2ea043, 0xFF39d353).map(::c),
    )

    val BLUE = Palette(
        id = "blue",
        light = listOf(0xFFebedf0, 0xFF9ecdf8, 0xFF4ba3f5, 0xFF2b7cd3, 0xFF1a5aa0).map(::c),
        dark = listOf(0xFF161b22, 0xFF0b2d52, 0xFF14508f, 0xFF2180d8, 0xFF58b6ff).map(::c),
    )

    val ORANGE = Palette(
        id = "orange",
        light = listOf(0xFFebedf0, 0xFFfdc78c, 0xFFfb9b3c, 0xFFe2761b, 0xFFa85605).map(::c),
        dark = listOf(0xFF161b22, 0xFF4d2804, 0xFF8f4a08, 0xFFd97708, 0xFFffab4d).map(::c),
    )

    val PURPLE = Palette(
        id = "purple",
        light = listOf(0xFFebedf0, 0xFFcbb4f6, 0xFFa583ee, 0xFF7d54d6, 0xFF5a34a6).map(::c),
        dark = listOf(0xFF161b22, 0xFF2a1654, 0xFF4b2a91, 0xFF7442e0, 0xFFa97dff).map(::c),
    )

    val PINK = Palette(
        id = "pink",
        light = listOf(0xFFebedf0, 0xFFf8b4ce, 0xFFf27daa, 0xFFd84f8a, 0xFFa72c62).map(::c),
        dark = listOf(0xFF161b22, 0xFF521531, 0xFF8f2156, 0xFFd43d7d, 0xFFff7fb3).map(::c),
    )

    val ALL = listOf(GREEN, BLUE, ORANGE, PURPLE, PINK)

    val DEFAULT = GREEN

    fun byId(id: String): Palette = ALL.firstOrNull { it.id == id } ?: DEFAULT
}
