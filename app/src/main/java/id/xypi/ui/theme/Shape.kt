package id.xypi.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape

// Bentuk per peran: pill untuk wadah aksi, markTile untuk penanda, flat untuk dialog dan permukaan.
object XypiShapes {
    val pill = CircleShape
    val markTile = RoundedCornerShape(percent = 23)
    val flat = RectangleShape
}
