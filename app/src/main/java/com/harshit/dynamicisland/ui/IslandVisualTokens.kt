package com.harshit.dynamicisland.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared visual language for the translucent, iOS-inspired island surfaces. */
object IslandVisualTokens {
    // Roboto is the platform sans family; Android resolves sans to its native UI face.
    val sans = FontFamily.SansSerif
    val regular = FontWeight.Normal
    val medium = FontWeight.Medium
    val semibold = FontWeight.SemiBold
    val bold = FontWeight.Bold
    val surface = Color(0xF20B0B0F)
    val surfaceElevated = Color(0xF51A1A20)
    val surfaceSubtle = Color(0x241F2028)
    val hairline = Color(0x26FFFFFF)
    val primaryText = Color(0xFFF5F5F7)
    val secondaryText = Color(0xFFA1A1A8)
    val tertiaryText = Color(0xFF74747B)
    val whatsapp = Color(0xFF36D98A)
    val instagram = Color(0xFFFF6FAE)
    val neutralHighlight = Color(0xFFB9BAC2)
    val infoHighlight = Color(0xFF70C8F5)
    val warningHighlight = Color(0xFFFFB84D)
    val replySurface = Color(0xFF17171C)
    val islandRadius = 22.dp
    val cardRadius = 16.dp
    val compactTitleSize = 12.sp
    val compactBodySize = 11.5.sp
    val expandedTitleSize = 16.sp
    val expandedBodySize = 14.sp
}
