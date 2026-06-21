package com.timenw.coffeetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timenw.coffeetracker.data.model.*
import com.timenw.coffeetracker.ui.components.CaffeineProgressRing
import com.timenw.coffeetracker.ui.components.EmptyStateView
import com.timenw.coffeetracker.ui.components.SummaryCard
import com.timenw.coffeetracker.ui.theme.CaffeineDanger
import com.timenw.coffeetracker.ui.theme.CaffeineWarning
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoffeeHomeTab(
    summary: DailyCoffeeSummary,
    targetMg: Int,
    records: List<CoffeeRecord>,
    selectedType: CoffeeType,
    onSelectedTypeChanged: (CoffeeType) -> Unit,
    onAddDrink: (CoffeeType, Int) -> Unit,
    onRemoveRecord: (Long) -> Unit
) {
    var showCustomDialog by remember { mutableStateOf(false) }
    var customAmount by remember { mutableStateOf("") }
    var showTypeSelector by remember { mutableStateOf(false) }

    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("☕", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("咖了么", fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 咖啡因进度环
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CaffeineProgressRing(
                        progress = summary.totalCaffeineMg.toFloat() / targetMg.toFloat(),
                        caffeineMg = summary.totalCaffeineMg,
                        targetMg = targetMg,
                        size = 160,
                        strokeWidth = 12
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "今日已饮用 ${summary.drinkCount} 次",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (summary.totalCaffeineMg > targetMg) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "⚠️ 已超过咖啡因上限",
                            style = MaterialTheme.typography.labelMedium,
                            color = CaffeineDanger
                        )
                    }
                }
            }

            // 统计卡片
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(title = "总容量", value = "${summary.totalMl}ml", modifier = Modifier.weight(1f), emoji = "🥤")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "咖啡因", value = "${summary.totalCaffeineMg}mg", modifier = Modifier.weight(1f), emoji = "⚡")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "杯数", value = "${summary.drinkCount}", modifier = Modifier.weight(1f), emoji = "☕")
                }
            }

            // 咖啡类型选择器
            item {
                Text("选择咖啡", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            item {
                CoffeeTypeSelector(
                    selectedType = selectedType,
                    onTypeSelected = { onSelectedTypeChanged(it) }
                )
            }

            // 快速添加按钮
            item {
                Text("快速添加", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            item {
                QuickAddGrid(
                    coffeeType = selectedType,
                    onAddDrink = { amount -> onAddDrink(selectedType, amount) }
                )
            }

            // 自定义添加
            item {
                OutlinedButton(
                    onClick = { showCustomDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("自定义杯量")
                }
            }

            // 今日记录
            item {
                Text("今日记录", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            if (records.isEmpty()) {
                item {
                    EmptyStateView(emoji = "☕", title = "还没有咖啡记录", subtitle = "选择一款咖啡，开始记录吧")
                }
            } else {
                items(records.reversed(), key = { it.id }) { record ->
                    val coffeeType = try { CoffeeType.valueOf(record.coffeeType) } catch (e: Exception) { CoffeeType.OTHER }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = coffeeType.emoji, fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${coffeeType.displayName} ${record.amountMl}ml",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${record.caffeineMg}mg 咖啡因 · ${formatter.format(Date(record.timestamp))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            // 评分
                            Row {
                                repeat(5) { i ->
                                    Text(
                                        text = if (i < record.rating) "★" else "☆",
                                        color = if (i < record.rating) CaffeineWarning else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                            IconButton(onClick = { onRemoveRecord(record.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // 自定义对话框
    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("自定义杯量") },
            text = {
                Column {
                    Text("咖啡: ${selectedType.displayName} (参考 ${selectedType.caffeineDefault}mg)")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { customAmount = it.filter { c -> c.isDigit() } },
                        label = { Text("容量 (ml)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val ml = customAmount.toIntOrNull()
                        if (ml != null && ml > 0) {
                            onAddDrink(selectedType, ml)
                            customAmount = ""
                            showCustomDialog = false
                        }
                    }
                ) { Text("添加") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false; customAmount = "" }) { Text("取消") }
            }
        )
    }
}

@Composable
fun CoffeeTypeSelector(
    selectedType: CoffeeType,
    onTypeSelected: (CoffeeType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("${selectedType.emoji} ${selectedType.displayName}  (参考 ${selectedType.caffeineDefault}mg)")
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            val groups = listOf(
                listOf(CoffeeType.ESPRESSO, CoffeeType.AMERICANO, CoffeeType.LATTE, CoffeeType.CAPPUCCINO, CoffeeType.FLAT_WHITE),
                listOf(CoffeeType.MOCHA, CoffeeType.MACCHIATO, CoffeeType.PICCOLO, CoffeeType.LONG_BLACK),
                listOf(CoffeeType.POUR_OVER, CoffeeType.FRENCH_PRESS, CoffeeType.AEROPRESS, CoffeeType.SIPHON, CoffeeType.MOKA),
                listOf(CoffeeType.COLD_BREW, CoffeeType.DRIP, CoffeeType.ICED_AMERICANO, CoffeeType.ICED_LATTE, CoffeeType.ICED_MOCHA),
                listOf(CoffeeType.AFFOGATO, CoffeeType.SPARKLING, CoffeeType.TURKISH, CoffeeType.VIETNAMESE, CoffeeType.IRISH),
                listOf(CoffeeType.VIENNESE, CoffeeType.YUNNAN, CoffeeType.OTHER)
            )
            groups.forEach { group ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    group.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { onTypeSelected(type); expanded = false },
                            label = { Text("${type.emoji} ${type.displayName}", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun QuickAddGrid(
    coffeeType: CoffeeType,
    onAddDrink: (Int) -> Unit
) {
    val amounts = when (coffeeType.category) {
        CoffeeCategory.ESPRESSO -> listOf(30, 60, 120, 240)
        CoffeeCategory.MANUAL -> listOf(150, 200, 250, 300)
        CoffeeCategory.ICED -> listOf(200, 300, 350, 500)
        CoffeeCategory.SPECIALTY -> listOf(60, 120, 200, 250)
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val rows = amounts.chunked(4)
        rows.forEach { rowAmounts ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowAmounts.forEach { amount ->
                    FilledTonalButton(
                        onClick = { onAddDrink(amount) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(text = "${amount}ml", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                repeat(4 - rowAmounts.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}
