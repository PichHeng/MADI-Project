package com.example.college_life.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * C-Life corner rules
 *
 * extraSmall → badges, tiny chips   (8dp)
 * small      → small components     (12dp)  inputs, chips, segmented control
 * medium     → normal cards         (16dp)
 * large      → large cards          (20dp)
 * extraLarge → hero elements        (28dp)
 */
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)
