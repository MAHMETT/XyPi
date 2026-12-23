package id.xypi.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp

// Bentuk per peran: kartu/field 10, dialog 14, tombol 12, pill hanya untuk wadah aksi melayang.
object XypiShapes {
    val pill = CircleShape
    val flat = RectangleShape
    val card = RoundedCornerShape(10.dp)
    val cardTop = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
    val cardBottom = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
    val dialog = RoundedCornerShape(14.dp)
    val field = RoundedCornerShape(10.dp)
    val button = RoundedCornerShape(12.dp)
}
