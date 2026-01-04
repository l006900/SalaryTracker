package com.example.salarytracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        SalaryTrackerApp()
    }
}

@Composable
fun SalaryTrackerApp() {
    var salaryPerMonth by remember { mutableStateOf(15000.0) }
    var salaryPerDay by remember { mutableStateOf(salaryPerMonth / 22) } // 默认22个工作日
    var leaveDays by remember { mutableStateOf(0) }
    var isDailyMode by remember { mutableStateOf(false) }
    var currentEarnings by remember { mutableStateOf(0.0) }
    var secondsRunning by remember { mutableStateOf(0L) }
    var showSettings by remember { mutableStateOf(false) }

    // 计算每秒薪资
    val secondsInMonth = 22 * 8 * 3600 // 22天，每天8小时
    val secondsInDay = 8 * 3600 // 每天8小时
    val salaryPerSecond = if (isDailyMode) {
        salaryPerDay / secondsInDay
    } else {
        salaryPerMonth / secondsInMonth
    }

    // 计算到下个节假日天数
    val daysToHoliday = remember { calculateDaysToNextHoliday() }

    // 计时器
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000) // 每秒更新
            secondsRunning++

            // 更新当前收入
            val increment = salaryPerSecond
            currentEarnings += increment

            // 如果是月模式，每月重置
            if (!isDailyMode && secondsRunning >= secondsInMonth) {
                secondsRunning = 0
                currentEarnings = 0.0
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // 标题栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "💰 薪资计时器",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(onClick = { showSettings = !showSettings }) {
                Icon(Icons.Default.Settings, contentDescription = "设置")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            // 收入卡片
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "本月已赚",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "¥${String.format("%.2f", currentEarnings)}",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "每秒: ¥${String.format("%.6f", salaryPerSecond)}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 模式切换卡片
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "计算模式",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !isDailyMode,
                                onClick = { isDailyMode = false },
                                label = { Text("按月计算") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = isDailyMode,
                                onClick = { isDailyMode = true },
                                label = { Text("按天计算") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 节假日卡片
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Celebration,
                                contentDescription = "节假日",
                                tint = Color(0xFF2E7D32)
                            )
                            Text(
                                text = "距离下个节假日",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF2E7D32)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$daysToHoliday 天",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "坚持就是胜利！",
                            fontSize = 14.sp,
                            color = Color(0xFF4CAF50),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 设置面板
            if (showSettings) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "薪资设置",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // 月薪输入
                            OutlinedTextField(
                                value = salaryPerMonth.toInt().toString(),
                                onValueChange = {
                                    val value = it.toDoubleOrNull() ?: 0.0
                                    salaryPerMonth = value
                                    salaryPerDay = value / 22
                                },
                                label = { Text("月薪（元）") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default.copy(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                ),
                                trailingIcon = {
                                    Text("元/月", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 请假天数
                            OutlinedTextField(
                                value = leaveDays.toString(),
                                onValueChange = {
                                    leaveDays = it.toIntOrNull() ?: 0
                                },
                                label = { Text("本月请假天数") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default.copy(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                ),
                                trailingIcon = {
                                    Text("天", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // 显示扣除的薪资
                            val deductedSalary = leaveDays * salaryPerDay
                            Text(
                                text = "请假扣除: ¥${String.format("%.2f", deductedSalary)}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }

            // 统计卡片
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "统计信息",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // 统计行
                        StatRow(
                            icon = Icons.Default.AttachMoney,
                            title = "今日预估",
                            value = "¥${String.format("%.2f", currentEarnings + salaryPerDay * (1 - leaveDays/22.0))}"
                        )

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        StatRow(
                            icon = Icons.Default.Work,
                            title = "工作时长",
                            value = formatTime(secondsRunning)
                        )

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        StatRow(
                            icon = Icons.Default.Timeline,
                            title = "实时薪资",
                            value = "¥${String.format("%.6f", salaryPerSecond)}/秒"
                        )
                    }
                }
            }
        }

        // 底部按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    currentEarnings = 0.0
                    secondsRunning = 0
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("重置本月")
            }

            Button(
                onClick = { showSettings = !showSettings },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    if (showSettings) Icons.Default.Close else Icons.Default.Edit,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (showSettings) "关闭设置" else "设置薪资")
            }
        }
    }
}

@Composable
fun StatRow(icon: ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Text(title, color = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            value,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

fun formatTime(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return String.format("%02d:%02d:%02d", hours, minutes, secs)
}

fun calculateDaysToNextHoliday(): Int {
    val today = LocalDate.now()
    val holidays = listOf(
        LocalDate.of(today.year, 1, 1),   // 元旦
        LocalDate.of(today.year, 2, 10),  // 春节（示例）
        LocalDate.of(today.year, 4, 5),   // 清明节
        LocalDate.of(today.year, 5, 1),   // 劳动节
        LocalDate.of(today.year, 6, 10),  // 端午节
        LocalDate.of(today.year, 9, 17),  // 中秋节
        LocalDate.of(today.year, 10, 1)   // 国庆节
    )

    return holidays
        .filter { it.isAfter(today) }
        .minByOrNull { it }
        ?.let { ChronoUnit.DAYS.between(today, it).toInt() }
        ?: 0
}