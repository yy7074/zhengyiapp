package com.example.zhengyiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import com.example.zhengyiapp.ui.theme.ZhengyiappTheme

// 生辰八字相关数据类
data class BaziInfo(
    val year: String,
    val month: String,
    val day: String,
    val hour: String,
    val yearType: String,
    val monthType: String,
    val dayType: String,
    val hourType: String,
    val yearElement: String,
    val monthElement: String,
    val dayElement: String,
    val hourElement: String
)

// 天干
val TIAN_GAN = listOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")

// 地支
val DI_ZHI = listOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")

// 八卦
val BA_GUA = listOf("乾", "兑", "离", "震", "巽", "坎", "艮", "坤")

// 十神
val SHI_SHEN = listOf("比", "劫", "食", "伤", "才", "财", "杀", "官", "枭", "印")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZhengyiappTheme {
                BaziMainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaziMainScreen() {
    var selectedYear by remember { mutableStateOf(2006) }
    var selectedMonth by remember { mutableStateOf(12) }
    var selectedDay by remember { mutableStateOf(13) }
    var selectedHour by remember { mutableStateOf(0) }
    var compassRotation by remember { mutableStateOf(0f) }
    
    // 自动旋转动画
    val infiniteTransition = rememberInfiniteTransition(label = "compass_rotation")
    val autoRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_rotation"
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        // 顶部标题栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "郑易排盘",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { /* 设置功能 */ }) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "设置",
                    tint = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 用户信息
        Column {
            Text(
                text = "姓名:用户212648  乾造",
                color = Color.White,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "阴历:2006年冬月十三 子时",
                color = Color.White,
                fontSize = 16.sp
            )
            Text(
                text = "阳历:2007/01/01 00:00",
                color = Color.White,
                fontSize = 16.sp
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 时间选择器
        TimeSelector(
            year = selectedYear,
            month = selectedMonth,
            day = selectedDay,
            hour = selectedHour,
            onYearChange = { selectedYear = it },
            onMonthChange = { selectedMonth = it },
            onDayChange = { selectedDay = it },
            onHourChange = { selectedHour = it }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 八字信息区域
        BaziInfoSection()
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 罗盘
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            CompassView(
                rotation = autoRotation + compassRotation,
                onRotationChange = { compassRotation = it }
            )
            DirectionLabels()
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 底部功能按钮
        BottomFunctionButtons()
    }
}

@Composable
fun TimeSelector(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onDayChange: (Int) -> Unit,
    onHourChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Card(
            modifier = Modifier
                .background(Color.Transparent, RoundedCornerShape(8.dp))
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                // 向上箭头行
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Text("▲", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onYearChange(year + 1) 
                    })
                    Text("▲", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onMonthChange(if (month >= 12) 1 else month + 1) 
                    })
                    Text("▲", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onDayChange(if (day >= 30) 1 else day + 1) 
                    })
                    Text("▲", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onHourChange(if (hour >= 23) 0 else hour + 1) 
                    })
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 时间显示行
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text("年", color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp), fontSize = 16.sp)
                    Text("月", color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp), fontSize = 16.sp)
                    Text("日", color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp), fontSize = 16.sp)
                    Text("时", color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp), fontSize = 16.sp)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 向下箭头行
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Text("▼", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onYearChange(if (year <= 1900) 2100 else year - 1) 
                    })
                    Text("▼", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onMonthChange(if (month <= 1) 12 else month - 1) 
                    })
                    Text("▼", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onDayChange(if (day <= 1) 30 else day - 1) 
                    })
                    Text("▼", color = Color.White, fontSize = 16.sp, modifier = Modifier.clickable { 
                        onHourChange(if (hour <= 0) 23 else hour - 1) 
                    })
                }
            }
        }
    }
}

@Composable
fun BaziInfoSection() {
    Column {
        // 元男标题
        Text(
            text = "元男",
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 八字信息
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BaziColumn("丙", "戌", "财", Color.Red, true)
            BaziColumn("庚", "子", "印", Color.Yellow, false)
            BaziColumn("乙", "未", "财", Color.Green, true)
            BaziColumn("丙", "戌", "印", Color.Red, false)
            BaziColumn("身", "强", "", Color.Red, true)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 分数显示
        Text(
            text = "木狗 80分",
            color = Color.Red,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 五行统计
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("1🌹", color = Color.White, fontSize = 14.sp)
            Text("1🏆", color = Color.White, fontSize = 14.sp)
            Text("1🥛", color = Color.White, fontSize = 14.sp)
            Text("1🌍", color = Color.White, fontSize = 14.sp)
            Text("1🔥", color = Color.White, fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 十神
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ShenColumn("丑", "才", Color.Green, true)
            ShenColumn("寅", "劫", Color.Green, false)
            ShenColumn("卯", "比", Color.Green, true)
            ShenColumn("辰", "财", Color.Yellow, true)
            ShenColumn("巳", "食", Color.Red, true)
            ShenColumn("午", "伤", Color.Red, true)
            ShenColumn("申", "官", Color.Yellow, true)
            ShenColumn("酉", "杀", Color.Yellow, true)
            ShenColumn("亥", "枭", Color.Green, true)
        }
    }
}

@Composable
fun BaziColumn(top: String, bottom: String, type: String, color: Color, hasCheck: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(top, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(bottom, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(type, color = color, fontSize = 12.sp)
        if (hasCheck) {
            Text("✓", color = Color.Green, fontSize = 12.sp)
        } else {
            Text("✗", color = Color.Red, fontSize = 12.sp)
        }
    }
}

@Composable
fun ShenColumn(character: String, type: String, color: Color, hasCheck: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(character, color = Color.White, fontSize = 14.sp)
        Text(type, color = color, fontSize = 12.sp)
        if (hasCheck) {
            Text("✓", color = Color.Green, fontSize = 10.sp)
        } else {
            Text("✗", color = Color.Red, fontSize = 10.sp)
        }
    }
}

@Composable
fun CompassView(
    rotation: Float = 0f,
    onRotationChange: (Float) -> Unit = {}
) {
    val textMeasurer = rememberTextMeasurer()
    var dragRotation by remember { mutableStateOf(0f) }
    
    Canvas(
        modifier = Modifier
            .size(320.dp)
            .background(Color(0xFFF5F5DC), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val angle = atan2(offset.y - center.y, offset.x - center.x) * 180f / PI.toFloat()
                        dragRotation = angle
                    },
                    onDrag = { change, _ ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val newAngle = atan2(change.position.y - center.y, change.position.x - center.x) * 180f / PI.toFloat()
                        val deltaAngle = newAngle - dragRotation
                        onRotationChange(deltaAngle)
                        dragRotation = newAngle
                    }
                )
            }
    ) {
        val center = size.center
        val radius = size.minDimension / 2
        
        // 绘制外圈装饰圆环
        for (i in 0 until 3) {
            drawCircle(
                color = Color.Black,
                radius = radius - i * 2.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        
        rotate(rotation, center) {
            // 绘制最外层红色圆环
            drawCircle(
                color = Color.Red,
                radius = radius * 0.92f,
                center = center,
                style = Stroke(width = 4.dp.toPx())
            )
            
            // 绘制外层文字区域背景
            drawCircle(
                color = Color.White,
                radius = radius * 0.88f,
                center = center
            )
            drawCircle(
                color = Color.Black,
                radius = radius * 0.88f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            
            // 绘制中层红色圆环
            drawCircle(
                color = Color.Red,
                radius = radius * 0.75f,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            
            // 绘制中层白色背景
            drawCircle(
                color = Color.White,
                radius = radius * 0.72f,
                center = center
            )
            
            // 绘制内层黑色圆环
            drawCircle(
                color = Color.Black,
                radius = radius * 0.6f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            
            // 绘制八卦区域背景
            drawCircle(
                color = Color(0xFFF0F0F0),
                radius = radius * 0.58f,
                center = center
            )
            
            // 绘制内层红色圆环
            drawCircle(
                color = Color.Red,
                radius = radius * 0.45f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            
            // 绘制八卦内圈背景
            drawCircle(
                color = Color.White,
                radius = radius * 0.43f,
                center = center
            )
            
            // 绘制最内层黑色圆环
            drawCircle(
                color = Color.Black,
                radius = radius * 0.32f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            
            // 绘制天干地支文字 (外圈)
            val tianGanDiZhi = listOf(
                "甲子", "乙丑", "丙寅", "丁卯", "戊辰", "己巳", "庚午", "辛未", 
                "壬申", "癸酉", "甲戌", "乙亥", "丙子", "丁丑", "戊寅", "己卯",
                "庚辰", "辛巳", "壬午", "癸未", "甲申", "乙酉", "丙戌", "丁亥"
            )
            
            for (i in 0 until 24) {
                val angle = i * 15f - 90f
                val textRadius = radius * 0.82f
                val textX = center.x + textRadius * cos(angle * PI / 180).toFloat()
                val textY = center.y + textRadius * sin(angle * PI / 180).toFloat()
                
                val textResult = textMeasurer.measure(
                    text = tianGanDiZhi[i].take(1),
                    style = TextStyle(
                        fontSize = 10.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                drawText(
                    textLayoutResult = textResult,
                    topLeft = Offset(
                        textX - textResult.size.width / 2,
                        textY - textResult.size.height / 2
                    )
                )
            }
            
            // 绘制地支文字 (中圈)
            val diZhiTexts = listOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")
            for (i in 0 until 12) {
                val angle = i * 30f - 90f
                val textRadius = radius * 0.67f
                val textX = center.x + textRadius * cos(angle * PI / 180).toFloat()
                val textY = center.y + textRadius * sin(angle * PI / 180).toFloat()
                
                val textResult = textMeasurer.measure(
                    text = diZhiTexts[i],
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                drawText(
                    textLayoutResult = textResult,
                    topLeft = Offset(
                        textX - textResult.size.width / 2,
                        textY - textResult.size.height / 2
                    )
                )
            }
            
            // 绘制八卦符号 (内圈)
            val baGuaTexts = listOf("乾", "兑", "离", "震", "巽", "坎", "艮", "坤")
            for (i in 0 until 8) {
                val angle = i * 45f - 90f
                val textRadius = radius * 0.52f
                val textX = center.x + textRadius * cos(angle * PI / 180).toFloat()
                val textY = center.y + textRadius * sin(angle * PI / 180).toFloat()
                
                val textResult = textMeasurer.measure(
                    text = baGuaTexts[i],
                    style = TextStyle(
                        fontSize = 16.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                drawText(
                    textLayoutResult = textResult,
                    topLeft = Offset(
                        textX - textResult.size.width / 2,
                        textY - textResult.size.height / 2
                    )
                )
            }
            
            // 绘制刻度线
            for (i in 0 until 360) {
                val angle = i.toFloat()
                val lineRadius = when {
                    i % 30 == 0 -> radius * 0.9f to radius * 0.85f // 主刻度
                    i % 15 == 0 -> radius * 0.9f to radius * 0.87f // 次刻度
                    i % 5 == 0 -> radius * 0.9f to radius * 0.88f  // 小刻度
                    else -> continue
                }
                
                val startX = center.x + lineRadius.first * cos(angle * PI / 180).toFloat()
                val startY = center.y + lineRadius.first * sin(angle * PI / 180).toFloat()
                val endX = center.x + lineRadius.second * cos(angle * PI / 180).toFloat()
                val endY = center.y + lineRadius.second * sin(angle * PI / 180).toFloat()
                
                drawLine(
                    color = Color.Black,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = if (i % 30 == 0) 2.dp.toPx() else 1.dp.toPx()
                )
            }
        }
        
        // 绘制中心太极图 (不旋转)
        drawTaijiSymbol(center, radius * 0.28f)
        
        // 绘制中心指针 (不旋转)
        drawCompassNeedle(center, radius * 0.25f)
    }
}

private fun DrawScope.drawTaijiSymbol(center: Offset, radius: Float) {
    // 白色背景
    drawCircle(
        color = Color.White,
        radius = radius,
        center = center
    )
    
    // 黑色半圆
    drawArc(
        color = Color.Black,
        startAngle = 90f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
    )
    
    // 上半部分的小黑圆
    drawCircle(
        color = Color.Black,
        radius = radius * 0.5f,
        center = Offset(center.x, center.y - radius * 0.5f)
    )
    
    // 下半部分的小白圆
    drawCircle(
        color = Color.White,
        radius = radius * 0.5f,
        center = Offset(center.x, center.y + radius * 0.5f)
    )
    
    // 阴阳眼
    drawCircle(
        color = Color.White,
        radius = radius * 0.15f,
        center = Offset(center.x, center.y - radius * 0.5f)
    )
    
    drawCircle(
        color = Color.Black,
        radius = radius * 0.15f,
        center = Offset(center.x, center.y + radius * 0.5f)
    )
    
    // 外圈
    drawCircle(
        color = Color.Black,
        radius = radius,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )
}

private fun DrawScope.drawCompassNeedle(center: Offset, length: Float) {
    // 指南针指针
    val needleWidth = 3.dp.toPx()
    
    // 红色指针 (指北)
    drawLine(
        color = Color.Red,
        start = center,
        end = Offset(center.x, center.y - length),
        strokeWidth = needleWidth,
        cap = StrokeCap.Round
    )
    
    // 白色指针 (指南)
    drawLine(
        color = Color.White,
        start = center,
        end = Offset(center.x, center.y + length),
        strokeWidth = needleWidth,
        cap = StrokeCap.Round
    )
    
    // 中心圆点
    drawCircle(
        color = Color.Black,
        radius = 4.dp.toPx(),
        center = center
    )
    
    drawCircle(
        color = Color.White,
        radius = 2.dp.toPx(),
        center = center
    )
}

@Composable
fun DirectionLabels() {
    Box(modifier = Modifier.size(300.dp)) {
        // 北方
        Text(
            "北方",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        // 南方
        Text(
            "南方",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        // 东方
        Text(
            "东方",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterEnd)
        )
        // 西方
        Text(
            "西方",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterStart)
        )
        // 东北
        Text(
            "东北",
            color = Color.Black,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.TopEnd)
        )
        // 西北
        Text(
            "西北",
            color = Color.Black,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.TopStart)
        )
        // 东南
        Text(
            "东南",
            color = Color.Black,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
        // 西南
        Text(
            "西南",
            color = Color.Black,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

@Composable
fun BottomFunctionButtons() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        FunctionButton("八字")
        FunctionButton("姓名")
        FunctionButton("合婚")
        FunctionButton("罗盘", Color.Red)
        FunctionButton("记录")
    }
}

@Composable
fun FunctionButton(text: String, textColor: Color = Color.White) {
    Text(
        text = text,
        color = textColor,
        fontSize = 16.sp,
        modifier = Modifier.clickable { /* 处理点击 */ }
    )
}

@Preview(showBackground = true)
@Composable
fun BaziMainScreenPreview() {
    ZhengyiappTheme {
        BaziMainScreen()
    }
}