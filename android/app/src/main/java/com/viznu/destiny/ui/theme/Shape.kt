package com.viznu.destiny.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object DestinyRadii {
    val Small = 12.dp       // Chips, small buttons
    val Card = 16.dp        // Cards
    val Sheet = 20.dp       // Bottom sheets & nav bar
    val Panel = 28.dp       // Phone-like sheets & FINZO panel
}

val DestinyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(DestinyRadii.Small),
    medium = RoundedCornerShape(DestinyRadii.Card),
    large = RoundedCornerShape(DestinyRadii.Sheet),
    extraLarge = RoundedCornerShape(DestinyRadii.Panel)
)
