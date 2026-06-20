package com.example.spendsense.ui.analytics

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun MonthlyBarChart(
    categoryTotals: Map<String, Double>
) {
    if (categoryTotals.isEmpty()) return

    val maxValue = categoryTotals.values.maxOrNull() ?: 1.0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {

        categoryTotals.entries.forEachIndexed { index, entry ->

            val heightRatio = entry.value / maxValue
            val barHeight by animateDpAsState(
                targetValue = (heightRatio * 180).dp,
                label = ""
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(barHeight)
                        .background(
                            categoryColor(entry.key, index),
                            RoundedCornerShape(8.dp)
                        )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = entry.key,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}
