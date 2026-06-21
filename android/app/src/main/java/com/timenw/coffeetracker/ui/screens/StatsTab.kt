package com.timenw.coffeetracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.timenw.coffeetracker.data.model.CoffeeType
import com.timenw.coffeetracker.data.model.DailyCoffeeSummary
import com.timenw.coffeetracker.data.repository.CoffeeRepository
import com.timenw.coffeetracker.ui.components.SummaryCard
import com.timenw.coffeetracker.ui.theme.CaffeineDanger
import com.timenw.coffeetracker.ui.theme.CaffeineSafe
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsTab(
    weeklyData: List<DailyCoffeeSummary>,
    monthlyData: List<DailyCoffeeSummary>,
    drinkFrequency: Map<String, Int>,
    categoryTotals: List<CoffeeRepository.CategoryTotal>
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("数据统计", fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // 本周总览
            item {
                val totalCaffeine = weeklyData.sumOf { it.totalCaffeineMg }
                val totalMl = weeklyData.sumOf { it.totalMl }
                val totalDrinks = weeklyData.sumOf { it.drinkCount }
                val avgDaily = if (weeklyData.isNotEmpty()) totalCaffeine / 7 else 0
                val overLimitDays = weeklyData.count { it.isOverLimit }

                Text("本周总览", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(title = "总咖啡因", value = "${totalCaffeine}mg", modifier = Modifier.weight(1f), emoji = "⚡")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "总容量", value = "${totalMl}ml", modifier = Modifier.weight(1f), emoji = "🥤")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(title = "日均咖啡因", value = "${avgDaily}mg", modifier = Modifier.weight(1f), emoji = "📊")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "超标天数", value = "${overLimitDays}天", modifier = Modifier.weight(1f), emoji = "⚠️")
                }
            }

            // 本周柱状图
            item {
                Text("本周饮用趋势", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (weeklyData.all { it.totalCaffeineMg == 0 }) {
                            Text(
                                text = "暂无数据，开始记录咖啡吧 ☕",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        } else {
                            CaffeineBarChart(weeklyData)
                        }
                    }
                }
            }

            // 各类咖啡总饮用统计
            item {
                Text("各类咖啡总饮用统计", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "统计时间：从第一次饮用记录到最后一次",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (categoryTotals.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "还没有咖啡记录，开始记录吧 ☕",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(categoryTotals.size) { index ->
                    val ct = categoryTotals[index]
                    val coffeeType = try { CoffeeType.valueOf(ct.coffeeType) } catch (e: Exception) { CoffeeType.OTHER }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = coffeeType.emoji, style = MaterialTheme.typography.headlineSmall)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = coffeeType.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("总容量", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${ct.totalMl}ml", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("咖啡因", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${ct.totalCaffeineMg}mg", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("饮用次数", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${ct.drinkCount}次", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("首次饮用", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = formatDateShort(ct.firstDate), style = MaterialTheme.typography.bodyMedium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("最近饮用", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = formatDateShort(ct.lastDate), style = MaterialTheme.typography.bodyMedium)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("时间跨度", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = if (ct.daysSpan == 0) "首次" else "${ct.daysSpan}天",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 咖啡偏好（近30天）
            item {
                Text("咖啡偏好（近30天）", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (drinkFrequency.isEmpty()) {
                            Text(
                                text = "还没有咖啡记录",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        } else {
                            drinkFrequency.entries.sortedByDescending { it.value }.take(5).forEach { (typeName, count) ->
                                val coffeeType = try { CoffeeType.valueOf(typeName) } catch (e: Exception) { null }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "${coffeeType?.emoji ?: "☕"} ${coffeeType?.displayName ?: typeName}", style = MaterialTheme.typography.bodyMedium)
                                    Text(text = "${count}次", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // 健康提示
            item {
                Text("健康提示", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("☕ 咖啡因安全建议：", fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• 成人每日咖啡因建议不超过 400mg", style = MaterialTheme.typography.bodySmall)
                        Text("• 孕妇每日咖啡因建议不超过 200mg", style = MaterialTheme.typography.bodySmall)
                        Text("• 青少年每日咖啡因建议不超过 100mg", style = MaterialTheme.typography.bodySmall)
                        Text("• 建议下午2点后减少咖啡因摄入，避免影响睡眠", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("💡 1杯美式≈63mg · 1杯拿铁≈63mg · 1杯冷萃≈150mg", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun formatDateShort(dateStr: String): String {
    return try {
        val parts = dateStr.split("-")
        if (parts.size == 3) "${parts[1]}/${parts[2]}" else dateStr
    } catch (e: Exception) { dateStr }
}

@Composable
fun CaffeineBarChart(data: List<DailyCoffeeSummary>) {
    val maxCaffeine = data.maxOfOrNull { it.totalCaffeineMg } ?: 100
    val dayFormatter = SimpleDateFormat("E", Locale.getDefault())

    Row(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { summary ->
            val barHeight = (summary.totalCaffeineMg.toFloat() / maxCaffeine.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
            val isOver = summary.isOverLimit

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "${summary.totalCaffeineMg}mg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(modifier = Modifier.fillMaxWidth(0.6f).height(100.dp)) {
                    val barWidth = size.width
                    val barH = size.height * barHeight
                    drawRect(
                        color = if (isOver) CaffeineDanger else CaffeineSafe,
                        topLeft = Offset(0f, size.height - barH),
                        size = androidx.compose.ui.geometry.Size(barWidth, barH)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = try { dayFormatter.format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(summary.date) ?: Date()) } catch (e: Exception) { summary.date.takeLast(2) },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
