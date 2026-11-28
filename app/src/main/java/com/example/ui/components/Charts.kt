package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategorySlice
import com.example.data.model.CurrencyOption
import com.example.data.model.FinanceFormatters
import com.example.data.model.MonthlyPoint
import com.example.data.model.WeeklyPoint
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSmartSpendColors
import com.example.ui.theme.categoryColorFor
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

@Composable
fun MonthlySpendingBarChart(
    data: List<MonthlyPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(data) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
        label = "monthlyBarAnim"
    )
    var selectedIdx by remember(data) {
        mutableIntStateOf((data.size - 1).coerceAtLeast(0))
    }

    val maxExpense = max(data.maxOfOrNull { it.expense } ?: 0.0, 1.0)
    val selectedPoint = data.getOrNull(selectedIdx)

    Column(modifier = modifier.fillMaxWidth()) {
        if (selectedPoint != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedPoint.shortLabel} ${selectedPoint.year} Spend",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = FinanceFormatters.formatCurrency(selectedPoint.expense, currency),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        val gridColor = MaterialTheme.colorScheme.outlineVariant
        val barTopColor = ElectricPurple
        val barBottomColor = ElectricBlue

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        if (data.isNotEmpty()) {
                            val slotW = size.width / data.size.toFloat()
                            selectedIdx = (offset.x / slotW).toInt().coerceIn(0, data.lastIndex)
                        }
                    }
                }
        ) {
            val chartHeight = size.height - 12.dp.toPx()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            for (i in 0..3) {
                val y = chartHeight * (i / 3f) + 6.dp.toPx()
                drawLine(
                    color = gridColor.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }
            if (data.isEmpty()) return@Canvas

            val slotWidth = size.width / data.size
            val barWidth = (slotWidth * 0.46f).coerceAtMost(32.dp.toPx())

            data.forEachIndexed { idx, point ->
                val ratio = ((point.expense / maxExpense).toFloat() * animProgress).coerceIn(0f, 1f)
                val barHeight = (chartHeight * ratio).coerceAtLeast(if (point.expense > 0) 6.dp.toPx() else 2.dp.toPx())
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = chartHeight - barHeight + 6.dp.toPx()
                val isSelected = idx == selectedIdx

                val brush = if (isSelected) {
                    Brush.verticalGradient(listOf(barTopColor, barBottomColor))
                } else {
                    Brush.verticalGradient(
                        listOf(
                            barTopColor.copy(alpha = 0.42f),
                            barBottomColor.copy(alpha = 0.25f)
                        )
                    )
                }

                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            data.forEachIndexed { idx, point ->
                val isSelected = idx == selectedIdx
                Text(
                    text = point.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { selectedIdx = idx }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun IncomeVsExpenseBarChart(
    data: List<MonthlyPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(data) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "incomeExpenseAnim"
    )
    var selectedIdx by remember(data) {
        mutableIntStateOf((data.size - 1).coerceAtLeast(0))
    }
    val maxVal = max(data.maxOfOrNull { max(it.income, it.expense) } ?: 0.0, 1.0)
    val selected = data.getOrNull(selectedIdx)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot(color = ext.income, label = "Income")
                LegendDot(color = ext.expense, label = "Expense")
            }
            if (selected != null) {
                Text(
                    text = "${selected.shortLabel}: ${FinanceFormatters.formatCompactCurrency(selected.income, currency)} / ${FinanceFormatters.formatCompactCurrency(selected.expense, currency)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        val gridColor = MaterialTheme.colorScheme.outlineVariant

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        if (data.isNotEmpty()) {
                            val slotW = size.width / data.size.toFloat()
                            selectedIdx = (offset.x / slotW).toInt().coerceIn(0, data.lastIndex)
                        }
                    }
                }
        ) {
            val chartHeight = size.height - 10.dp.toPx()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            for (i in 0..3) {
                val y = chartHeight * (i / 3f) + 5.dp.toPx()
                drawLine(
                    color = gridColor.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }
            if (data.isEmpty()) return@Canvas

            val slotWidth = size.width / data.size
            val pairGap = 4.dp.toPx()
            val barWidth = ((slotWidth * 0.58f - pairGap) / 2f).coerceAtMost(18.dp.toPx())

            data.forEachIndexed { idx, point ->
                val isSelected = idx == selectedIdx
                val alpha = if (isSelected) 1f else 0.55f
                val groupWidth = barWidth * 2 + pairGap
                val startX = idx * slotWidth + (slotWidth - groupWidth) / 2f

                val incH = ((point.income / maxVal).toFloat() * chartHeight * animProgress)
                    .coerceAtLeast(if (point.income > 0) 4.dp.toPx() else 0f)
                val expH = ((point.expense / maxVal).toFloat() * chartHeight * animProgress)
                    .coerceAtLeast(if (point.expense > 0) 4.dp.toPx() else 0f)

                if (incH > 0f) {
                    drawRoundRect(
                        color = ext.income.copy(alpha = alpha),
                        topLeft = Offset(startX, chartHeight - incH + 5.dp.toPx()),
                        size = Size(barWidth, incH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
                if (expH > 0f) {
                    drawRoundRect(
                        color = ext.expense.copy(alpha = alpha),
                        topLeft = Offset(startX + barWidth + pairGap, chartHeight - expH + 5.dp.toPx()),
                        size = Size(barWidth, expH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            data.forEachIndexed { idx, point ->
                val isSelected = idx == selectedIdx
                Text(
                    text = point.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { selectedIdx = idx }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun CategoryDonutChart(
    slices: List<CategorySlice>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(slices) { mutableIntStateOf(0) }
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(slices) { played = true }
    val sweepAnim by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessVeryLow),
        label = "donutAnim"
    )

    if (slices.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Add expenses to see category distribution",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val safeIndex = selectedIdx.coerceIn(0, slices.lastIndex)
    val activeSlice = slices[safeIndex]
    val totalAmount = slices.sumOf { it.amount }
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(196.dp)
                    .pointerInput(slices) {
                        detectTapGestures { tap ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = tap.x - cx
                            val dy = tap.y - cy
                            val dist = hypot(dx, dy)
                            if (dist > size.width * 0.18f) {
                                var angle = (atan2(dy, dx) * 180.0 / PI).toFloat() + 90f
                                if (angle < 0f) angle += 360f
                                var accum = 0f
                                slices.forEachIndexed { idx, s ->
                                    val sweep = (s.percentage / 100f) * 360f
                                    if (angle in accum..(accum + sweep)) {
                                        selectedIdx = idx
                                    }
                                    accum += sweep
                                }
                            }
                        }
                    }
            ) {
                val strokeWidth = 26.dp.toPx()
                val selectedStroke = 32.dp.toPx()
                val pad = selectedStroke / 2f + 4.dp.toPx()
                val diameter = min(size.width, size.height) - pad * 2f
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)

                drawArc(
                    color = trackColor.copy(alpha = 0.4f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                var startAngle = -90f
                slices.forEachIndexed { idx, slice ->
                    val rawSweep = (slice.percentage / 100f) * 360f * sweepAnim
                    val gap = if (slices.size > 1) 2.5f else 0f
                    val sweep = (rawSweep - gap).coerceAtLeast(1f)
                    val isSel = idx == safeIndex
                    drawArc(
                        color = categoryColorFor(slice.category).copy(alpha = if (isSel) 1f else 0.72f),
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = if (isSel) selectedStroke else strokeWidth,
                            cap = StrokeCap.Butt
                        )
                    )
                    startAngle += rawSweep
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = activeSlice.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = categoryColorFor(activeSlice.category),
                    maxLines = 1
                )
                Text(
                    text = FinanceFormatters.formatCompactCurrency(activeSlice.amount, currency),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${activeSlice.percentage.toInt()}% of ${FinanceFormatters.formatCompactCurrency(totalAmount, currency)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            slices.forEachIndexed { idx, slice ->
                val isSelected = idx == safeIndex
                val dotColor = categoryColorFor(slice.category)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) dotColor.copy(alpha = 0.14f) else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedIdx = idx }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = slice.category,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${slice.percentage.toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = FinanceFormatters.formatCurrency(slice.amount, currency),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyExpenseChart(
    points: List<WeeklyPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val maxVal = max(points.maxOfOrNull { it.amount } ?: 0.0, 1.0)
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(points) { played = true }
    val anim by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "weeklyAnim"
    )
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            val h = size.height - 12.dp.toPx()
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            for (i in 0..2) {
                val y = h * (i / 2f) + 6.dp.toPx()
                drawLine(gridColor.copy(alpha = 0.45f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx(), pathEffect = dash)
            }
            if (points.isEmpty()) return@Canvas

            val slotW = size.width / points.size
            val barW = (slotW * 0.42f).coerceAtMost(36.dp.toPx())
            val linePoints = mutableListOf<Offset>()

            points.forEachIndexed { idx, wp ->
                val ratio = ((wp.amount / maxVal).toFloat() * anim).coerceIn(0f, 1f)
                val barH = (h * ratio).coerceAtLeast(if (wp.amount > 0) 6.dp.toPx() else 2.dp.toPx())
                val left = idx * slotW + (slotW - barW) / 2f
                val top = h - barH + 6.dp.toPx()

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(ElectricBlue, ElectricPurple.copy(alpha = 0.65f))
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
                linePoints.add(Offset(left + barW / 2f, top))
            }

            if (linePoints.size >= 2) {
                val path = Path().apply {
                    moveTo(linePoints.first().x, linePoints.first().y)
                    for (i in 1 until linePoints.size) {
                        lineTo(linePoints[i].x, linePoints[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color(0xFF34D399),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                linePoints.forEach { pt ->
                    drawCircle(color = Color(0xFF34D399), radius = 4.dp.toPx(), center = pt)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { wp ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = wp.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FinanceFormatters.formatCompactCurrency(wp.amount, currency),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun SavingsTrendAreaChart(
    data: List<MonthlyPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val ext = LocalSmartSpendColors.current
    var selectedIdx by remember(data) { mutableIntStateOf((data.size - 1).coerceAtLeast(0)) }
    var played by remember { mutableStateOf(false) }
    LaunchedEffect(data) { played = true }
    val anim by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessVeryLow),
        label = "savingsTrendAnim"
    )

    val selected = data.getOrNull(selectedIdx)
    val values = data.map { it.savings }
    val minVal = min(values.minOrNull() ?: 0.0, 0.0)
    val maxVal = max(values.maxOrNull() ?: 1.0, 1.0)
    val range = max(maxVal - minVal, 1.0)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        if (selected != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selected.shortLabel} ${selected.year} Net Savings",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = FinanceFormatters.formatCurrency(selected.savings, currency, showSign = true),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (selected.savings >= 0) ext.income else ext.expense
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        if (data.isNotEmpty()) {
                            val step = size.width / max(data.size - 1, 1).toFloat()
                            selectedIdx = ((offset.x + step / 2f) / step).toInt().coerceIn(0, data.lastIndex)
                        }
                    }
                }
        ) {
            val topPad = 14.dp.toPx()
            val bottomPad = 14.dp.toPx()
            val usableH = size.height - topPad - bottomPad
            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

            for (i in 0..3) {
                val y = topPad + usableH * (i / 3f)
                drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx(), pathEffect = dash)
            }
            if (data.size < 2) return@Canvas

            val stepX = (size.width - 24.dp.toPx()) / (data.size - 1)
            val startX = 12.dp.toPx()
            val coords = data.mapIndexed { idx, pt ->
                val norm = ((pt.savings - minVal) / range).toFloat() * anim
                val x = startX + idx * stepX
                val y = topPad + usableH * (1f - norm)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, topPad + usableH)
                lineTo(coords.first().x, topPad + usableH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(ext.income.copy(alpha = 0.34f), Color.Transparent),
                    startY = topPad,
                    endY = topPad + usableH
                )
            )

            drawPath(
                path = linePath,
                color = ext.income,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEachIndexed { idx, pt ->
                val isSel = idx == selectedIdx
                if (isSel) {
                    drawCircle(color = ext.income.copy(alpha = 0.28f), radius = 10.dp.toPx(), center = pt)
                }
                drawCircle(
                    color = if (data[idx].savings >= 0) ext.income else ext.expense,
                    radius = if (isSel) 5.5.dp.toPx() else 3.5.dp.toPx(),
                    center = pt
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEachIndexed { idx, point ->
                val isSel = idx == selectedIdx
                Text(
                    text = point.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (isSel) ext.income else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { selectedIdx = idx }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
