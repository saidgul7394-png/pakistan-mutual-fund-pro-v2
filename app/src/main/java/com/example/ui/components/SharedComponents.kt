package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- PREMIUM GLASSMORPHIC CARD ---
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
    elevation: Dp = 4.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(borderColor, borderColor.copy(alpha = 0.05f))
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        content = content
    )
}

// --- DYNAMIC FINANCIAL AREA CHART ---
@Composable
fun PremiumFinancialChart(
    dataPoints: List<Double>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF008C4A),
    gradientColor: Color = Color(0xFF4CD964)
) {
    if (dataPoints.isEmpty()) return

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxVal = dataPoints.maxOrNull() ?: 1.0
        val minVal = dataPoints.minOrNull() ?: 0.0
        val range = if (maxVal - minVal == 0.0) 1.0 else maxVal - minVal

        val points = dataPoints.mapIndexed { index, value ->
            val x = index * (width / (dataPoints.size - 1))
            val y = height - ((value - minVal) / range * height).toFloat()
            Offset(x, y)
        }

        // Draw area path
        val areaPath = Path().apply {
            moveTo(0f, height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(width, height)
            close()
        }

        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
                colors = listOf(gradientColor.copy(alpha = 0.35f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        // Draw line path
        val linePath = Path().apply {
            points.forEachIndexed { index, offset ->
                if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
            }
        }

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw endpoints
        points.lastOrNull()?.let {
            drawCircle(color = lineColor, radius = 5.dp.toPx(), center = it)
            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = it)
        }
    }
}

// --- PREMIUM ALLOCATION DONUT CHART ---
@Composable
fun PremiumDonutChart(
    allocations: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        Color(0xFF008C4A), // Emerald
        Color(0xFF4CD964), // Mint
        Color(0xFFF5A623), // Gold
        Color(0xFF3498DB), // Blue
        Color(0xFF9B59B6), // Purple
        Color(0xFFE74C3C)  // Red
    )
) {
    val total = allocations.sumOf { it.second }
    if (total == 0.0) return

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sizeMin = minOf(size.width, size.height)
            val strokeWidth = sizeMin * 0.18f
            val radius = (sizeMin - strokeWidth) / 2f
            val centerOffset = Offset(size.width / 2, size.height / 2)

            var startAngle = -90f
            allocations.forEachIndexed { index, pair ->
                val sweepAngle = ((pair.second / total) * 360f).toFloat()
                val color = colors[index % colors.size]

                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    topLeft = centerOffset - Offset(radius, radius),
                    size = Size(radius * 2, radius * 2)
                )
                startAngle += sweepAngle
            }
        }

        // Inner stats label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Allocation",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            )
            Text(
                text = "100%",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

// --- RISK METER INDICATOR ---
@Composable
fun RiskMeter(
    riskLevel: String,
    modifier: Modifier = Modifier
) {
    val (color, progress) = when (riskLevel.lowercase()) {
        "low" -> Color(0xFF4CD964) to 0.25f
        "medium" -> Color(0xFFF5A623) to 0.60f
        else -> Color(0xFFE74C3C) to 0.90f
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Risk Level: $riskLevel",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = if (progress < 0.5f) "Safe Profile" else if (progress < 0.8f) "Moderate Profile" else "Aggressive Profile",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = color)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

// --- RISK BADGE IN DIRECTORY ---
@Composable
fun RiskBadge(riskLevel: String) {
    val (backColor, textColor) = when (riskLevel.lowercase()) {
        "low" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "medium" -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
        else -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = riskLevel,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

// --- COMPOSABLE BUTTON RIPPLE WRAPPER ---
@Composable
fun InteractiveRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

// --- PREMIUM FINTECH BAR CHART ---
@Composable
fun PremiumBarChart(
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
    isCurrency: Boolean = false
) {
    if (data.isEmpty()) return

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val barCount = data.size
                
                val values = data.map { it.second }
                val maxVal = values.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1.0)
                
                // zero baseline
                val zeroY = height / 2f
                val maxBarHeight = height / 2.3f
                
                val spacing = 16.dp.toPx()
                val barWidth = (width - (spacing * (barCount - 1))) / barCount

                data.forEachIndexed { index, pair ->
                    val value = pair.second
                    val barHeight = (kotlin.math.abs(value) / maxVal * maxBarHeight).toFloat()
                    
                    val x = index * (barWidth + spacing)
                    val y = if (value >= 0) {
                        zeroY - barHeight
                    } else {
                        zeroY
                    }
                    
                    val barColor = if (value >= 0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                    
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight.coerceAtLeast(1f)),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }

                // baseline
                drawLine(
                    color = Color.Gray.copy(alpha = 0.35f),
                    start = Offset(0f, zeroY),
                    end = Offset(width, zeroY),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        // Year & Value Labels distributed evenly below
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { pair ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pair.first,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = if (isCurrency) "PKR ${pair.second}" else "${pair.second}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (pair.second >= 0.0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                    )
                }
            }
        }
    }
}

// --- PREMIUM FINTECH PNL AREA CHART ---
@Composable
fun PremiumPnLChart(
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF008C4A),
    gradientColor: Color = Color(0xFF4CD964)
) {
    if (data.isEmpty()) return

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val dataPoints = data.map { it.second }
                val maxVal = dataPoints.maxOrNull() ?: 1.0
                val minVal = dataPoints.minOrNull() ?: 0.0
                val range = if (maxVal - minVal == 0.0) 1.0 else maxVal - minVal

                val points = dataPoints.mapIndexed { index, value ->
                    val x = index * (width / (dataPoints.size - 1))
                    val y = height - ((value - minVal) / range * height).toFloat()
                    Offset(x, y)
                }

                // Draw area path
                val areaPath = Path().apply {
                    moveTo(0f, height)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(width, height)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(gradientColor.copy(alpha = 0.3f), Color.Transparent),
                        startY = 0f,
                        endY = height
                    )
                )

                // Draw line path
                val linePath = Path().apply {
                    points.forEachIndexed { index, offset ->
                        if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                    }
                }

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw endpoints and dots
                points.forEachIndexed { index, offset ->
                    val pValue = dataPoints[index]
                    val dotColor = if (pValue >= 0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                    drawCircle(color = dotColor, radius = 4.dp.toPx(), center = offset)
                    drawCircle(color = Color.White, radius = 1.5.dp.toPx(), center = offset)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { pair ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pair.first,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = if (pair.second >= 0.0) "+${pair.second}B" else "${pair.second}B",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (pair.second >= 0.0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                    )
                }
            }
        }
    }
}
