package com.prismcalc.app.domain.model

enum class AppThemeStyle(
    val displayName: String,
    val description: String,
    val previewAccentHex: Long,
    val previewSurfaceDarkHex: Long,
    val previewSurfaceLightHex: Long
) {
    OBSIDIAN(
        displayName = "Obsidian",
        description = "Periwinkle glow on deep slate",
        previewAccentHex = 0xFF6B7CFF,
        previewSurfaceDarkHex = 0xFF0E1117,
        previewSurfaceLightHex = 0xFFF4F6FB
    ),
    DAYLIGHT(
        displayName = "Editorial",
        description = "Warm paper & crisp cobalt ink",
        previewAccentHex = 0xFF1D4ED8,
        previewSurfaceDarkHex = 0xFF12151C,
        previewSurfaceLightHex = 0xFFF6F3EE
    ),
    SOLAR_AMBER(
        displayName = "Solar",
        description = "Graphite warmth & burnished gold",
        previewAccentHex = 0xFFF59E0B,
        previewSurfaceDarkHex = 0xFF13110E,
        previewSurfaceLightHex = 0xFFFAF6F0
    ),
    EMERALD_MINT(
        displayName = "Emerald",
        description = "Botanical slate & luminous jade",
        previewAccentHex = 0xFF10B981,
        previewSurfaceDarkHex = 0xFF0C1311,
        previewSurfaceLightHex = 0xFFF1F7F4
    ),
    DYNAMIC_YOU(
        displayName = "Dynamic",
        description = "Matches your Android wallpaper",
        previewAccentHex = 0xFF8B5CF6,
        previewSurfaceDarkHex = 0xFF141218,
        previewSurfaceLightHex = 0xFFFEF7FF
    )
}
