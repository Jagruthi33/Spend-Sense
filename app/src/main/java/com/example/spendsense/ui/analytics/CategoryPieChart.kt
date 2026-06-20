package com.example.spendsense.ui.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun CategoryPieChart(
    categoryTotals: Map<String, Double>
) {
    if (categoryTotals.isEmpty()) return

    val total = categoryTotals.values.sum()

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Canvas(
            modifier = Modifier.size(220.dp)
        ) {
            var startAngle = -90f

            categoryTotals.entries.forEachIndexed { index, entry ->
                val sweep = (entry.value / total * 360f).toFloat()

                drawArc(
                    color = categoryColor(entry.key, index),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true
                )

                startAngle += sweep
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ✅ LEGEND (like Figma)
        categoryTotals.entries.forEachIndexed { index, entry ->
            val percent = ((entry.value / total) * 100).toInt()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            categoryColor(entry.key, index),
                            RoundedCornerShape(4.dp)
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${entry.key} ($percent%)", fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}



@Composable
fun PieLegendItem(
    color: Color,
    label: String,
    percentage: Int
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "$label ($percentage%)",
            fontSize = 14.sp
        )
    }
}
private val CategoryColors = listOf(
    Color(0xFF9575CD), // Purple
    Color(0xFF64B5F6), // Blue
    Color(0xFF4DB6AC), // Teal
    Color(0xFFFFB74D), // Orange
    Color(0xFFE57373), // Red
    Color(0xFF81C784), // Green
    Color(0xFFBA68C8), // Violet
    Color(0xFF90A4AE)  // Grey
)

fun categoryColor(category: String, index: Int): Color {
    return CategoryColors[index % CategoryColors.size]
}
