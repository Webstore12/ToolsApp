package com.toolsapp.ui

import androidx.annotation.DrawableRes

data class ToolItem(
    val name: String,
    val subtitle: String,
    val targetClass: Class<*>,
    @DrawableRes val iconRes: Int,
    val badgeStyle: BadgeStyle
)

enum class BadgeStyle {
    PURPLE, TEAL, AMBER, ROSE
}
