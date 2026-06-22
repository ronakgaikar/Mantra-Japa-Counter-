package com.example.japa.ui.main

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.japa.data.JapaRepository
import com.example.japa.theme.JapaTheme

// Premium Color Palette
val DarkBgStart = Color(0xFF140F26)
val DarkBgEnd = Color(0xFF07040E)
val SaffronGold = Color(0xFFE5A93B)
val SaffronLight = Color(0xFFF7D070)
val TrackColor = Color(0xFF2C2245)
val CardBg = Color(0x1F2C2245)
val TextSecondary = Color(0xFFB1A4CC)

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current.applicationContext
    val viewModel: MainScreenViewModel = viewModel {
        MainScreenViewModel(JapaRepository(context))
    }
    val japaCount by viewModel.japaCount.collectAsStateWithLifecycle()
    val malaCount by viewModel.malaCount.collectAsStateWithLifecycle()
    
    var showResetJapaDialog by remember { mutableStateOf(false) }
    var showResetMalaDialog by remember { mutableStateOf(false) }

    MainScreenContent(
        japaCount = japaCount,
        malaCount = malaCount,
        onIncrement = {
            viewModel.incrementJapa {
                triggerVibration(context, isCompletion = true)
            }
            triggerVibration(context, isCompletion = false)
        },
        onDecrement = {
            viewModel.decrementJapa()
            triggerVibration(context, isCompletion = false)
        },
        onResetJapaClick = {
            showResetJapaDialog = true
        },
        onResetMalaClick = {
            showResetMalaDialog = true
        },
        modifier = modifier
    )

    if (showResetJapaDialog) {
        AlertDialog(
            onDismissRequest = { showResetJapaDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetJapa()
                        showResetJapaDialog = false
                    }
                ) {
                    Text("Reset Japa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetJapaDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            title = { Text("Reset Japa Counter", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to reset your Japa progress back to 0?", color = TextSecondary) },
            containerColor = Color(0xFF1E1736),
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showResetMalaDialog) {
        AlertDialog(
            onDismissRequest = { showResetMalaDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetMala()
                        showResetMalaDialog = false
                    }
                ) {
                    Text("Reset Mala", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetMalaDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            title = { Text("Reset Mala Counter", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to reset your completed Malas back to 0?", color = TextSecondary) },
            containerColor = Color(0xFF1E1736),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
internal fun MainScreenContent(
    japaCount: Int,
    malaCount: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetJapaClick: () -> Unit,
    onResetMalaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBgStart, DarkBgEnd)))
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(
                    text = "Mantra Chanting",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SaffronGold,
                    letterSpacing = 1.5.sp
                )
            }

            // Big Tappable Chanting Area (Circular Progress)
            val animatedProgress by animateFloatAsState(
                targetValue = if (japaCount == 0) 0f else japaCount / 108f,
                label = "Japa Progress"
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null, // No default ripple to keep custom feel
                        onClick = onIncrement
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    // Track Circle
                    drawCircle(
                        color = TrackColor,
                        style = Stroke(width = 12.dp.toPx())
                    )

                    // Progress Arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(SaffronGold, SaffronLight, SaffronGold)
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Inner Counter Text
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = japaCount.toString(),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "of 108",
                        fontSize = 16.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Mala Counter and Controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                // Mala Card (Glassmorphic look)
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .padding(bottom = 24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mala Completed",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Total Count",
                                fontSize = 10.sp,
                                color = TextSecondary.copy(alpha = 0.6f)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = malaCount.toString(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaffronGold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            IconButton(
                                onClick = onResetMalaClick,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0x1AFFFFFF), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset Mala",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Control Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(0.8f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Decrement Button
                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier
                            .size(56.dp)
                            .background(CardBg, CircleShape)
                    ) {
                        Text(
                            text = "-",
                            fontSize = 24.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Reset Japa Button
                    IconButton(
                        onClick = onResetJapaClick,
                        modifier = Modifier
                            .size(56.dp)
                            .background(CardBg, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Japa",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

private fun triggerVibration(context: Context, isCompletion: Boolean) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        if (isCompletion) {
            val timings = longArrayOf(0, 120, 80, 200)
            val amplitudes = intArrayOf(0, VibrationEffect.DEFAULT_AMPLITUDE, 0, VibrationEffect.DEFAULT_AMPLITUDE)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            vibrator.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    } else {
        if (isCompletion) {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 120, 80, 200), -1)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(40)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    JapaTheme {
        MainScreenContent(
            japaCount = 54,
            malaCount = 3,
            onIncrement = {},
            onDecrement = {},
            onResetJapaClick = {},
            onResetMalaClick = {}
        )
    }
}
