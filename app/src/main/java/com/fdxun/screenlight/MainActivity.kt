package com.fdxun.screenlight

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 保持屏幕常亮
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // 全屏显示
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        
        setContent {
            ScreenLightApp(
                setSystemBrightness = { brightness -> setSystemBrightness(brightness) }
            )
        }
    }
    
    private fun setSystemBrightness(brightness: Float) {
        val layoutParams = window.attributes
        layoutParams.screenBrightness = brightness
        window.attributes = layoutParams
    }
}

// 预设颜色列表 - 10种基本色
val presetColors = listOf(
    Color.White,           // 白
    Color(0xFFFF0000),     // 赤(红)
    Color(0xFFFF9800),     // 橙
    Color(0xFFFFEB3B),     // 黄
    Color(0xFF4CAF50),     // 绿
    Color(0xFF00BCD4),     // 青
    Color(0xFF2196F3),     // 蓝
    Color(0xFF9C27B0),     // 紫
    Color(0xFF000000),     // 黑
    Color(0xFFE0E0E0),     // 灰
)

@Composable
fun ScreenLightApp(
    setSystemBrightness: (Float) -> Unit
) {
    var currentColor by remember { mutableStateOf(Color.White) }
    var showColorPicker by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(1f) }
    var showControls by remember { mutableStateOf(true) }
    
    // 监听亮度变化，设置系统亮度
    LaunchedEffect(brightness) {
        setSystemBrightness(brightness)
    }
    
    // 主界面 - 全屏显示颜色（固定亮度1.0，系统亮度由系统控制）
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(currentColor)
            .clickable { showControls = !showControls }
    ) {
        // 控制面板
        if (showControls) {
            ControlPanel(
                currentColor = currentColor,
                brightness = brightness,
                onColorChange = { currentColor = it },
                onBrightnessChange = { brightness = it },
                onOpenColorPicker = { showColorPicker = true },
                onClose = { showControls = false },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
        
        // 切换控制面板按钮
        if (!showControls) {
            FloatingActionButton(
                onClick = { showControls = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                containerColor = Color.Black.copy(alpha = 0.5f),
                contentColor = Color.White
            ) {
                Text("⚙")
            }
        }
    }
    
    // 颜色选择器对话框
    if (showColorPicker) {
        ColorPickerDialog(
            currentColor = currentColor,
            onColorSelected = { 
                currentColor = it
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }
}

@Composable
fun ControlPanel(
    currentColor: Color,
    brightness: Float,
    onColorChange: (Color) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenColorPicker: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 关闭按钮和标题
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "屏幕补光",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "✕",
                    color = Color.White,
                    modifier = Modifier
                        .clickable { onClose() }
                        .padding(8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 预设颜色网格
            LazyVerticalGrid(
                columns = GridCells.Fixed(8),
                modifier = Modifier.height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(presetColors) { color ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (color == currentColor) 3.dp else 1.dp,
                                color = if (color == currentColor) Color.Blue else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { onColorChange(color) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 自定义颜色按钮
            Button(
                onClick = onOpenColorPicker,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Gray
                )
            ) {
                Text("自定义颜色")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 亮度滑块
            Text(
                "亮度: ${(brightness * 100).toInt()}%",
                color = Color.White
            )
            Slider(
                value = brightness,
                onValueChange = onBrightnessChange,
                valueRange = 0.1f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.Gray
                )
            )
        }
    }
}

@Composable
fun ColorPickerDialog(
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    onDismiss: () -> Unit
) {
    var hue by remember { mutableFloatStateOf(0f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var lightness by remember { mutableFloatStateOf(0.5f) }
    
    // 从当前颜色初始化
    LaunchedEffect(currentColor) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(currentColor.toArgb(), hsv)
        hue = hsv[0]
        saturation = hsv[1]
        lightness = hsv[2]
    }
    
    val selectedColor = remember(hue, saturation, lightness) {
        Color.hsv(hue, saturation, lightness)
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.DarkGray
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    "选择颜色",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 颜色预览
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(selectedColor)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 色相滑块
                Text("色相", color = Color.White)
                Slider(
                    value = hue,
                    onValueChange = { hue = it },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = selectedColor,
                        activeTrackColor = selectedColor
                    )
                )
                
                // 饱和度滑块
                Text("饱和度", color = Color.White)
                Slider(
                    value = saturation,
                    onValueChange = { saturation = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White
                    )
                )
                
                // 亮度滑块
                Text("亮度", color = Color.White)
                Slider(
                    value = lightness,
                    onValueChange = { lightness = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White
                    )
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        )
                    ) {
                        Text("取消")
                    }
                    Button(
                        onClick = { onColorSelected(selectedColor) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("确定")
                    }
                }
            }
        }
    }
}
