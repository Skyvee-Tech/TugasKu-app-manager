package com.tugasku.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.PRIORITY_HIGH
import com.tugasku.app.data.PRIORITY_LOW
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.ui.theme.LocalTugasKuColors
import com.tugasku.app.util.TimeUtils
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import java.time.ZoneId
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

// Pola batik tipis untuk area hijau. Digambar vector, bukan bitmap besar.
@Composable
fun BatikPattern(
    modifier: Modifier = Modifier,
    color: Color = LocalTugasKuColors.current.gold,
    alpha: Float = 0.10f,
) {
    Canvas(modifier) {
        val step = 48.dp.toPx()
        val radius = 10.dp.toPx()
        val stroke = 1.dp.toPx()
        val paint = color.copy(alpha = alpha)
        var y = 0f
        while (y <= size.height + step) {
            var x = 0f
            while (x <= size.width + step) {
                drawCircle(paint, radius, Offset(x, y), style = Stroke(stroke))
                val diamond = Path().apply {
                    val r = 16.dp.toPx()
                    moveTo(x, y - r)
                    lineTo(x + r, y)
                    lineTo(x, y + r)
                    lineTo(x - r, y)
                    close()
                }
                drawPath(diamond, paint, style = Stroke(stroke * 0.8f))
                x += step
            }
            y += step
        }
    }
}

@Composable
fun TugasKuHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    showBrand: Boolean = true,
    centerTitle: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val extras = LocalTugasKuColors.current
    val compact = onBack != null && !showBrand
    Surface(
        color = extras.heroGreenEnd,
        contentColor = Color.White,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box {
            BatikPattern(Modifier.matchParentSize(), color = extras.gold, alpha = 0.10f)
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 26.dp),
            ) {
                if (compact) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = extras.heroGreen,
                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.3f)),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (centerTitle) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                            }
                        } else {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                }
                            }
                        }
                        actions()
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (onBack != null) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = extras.heroGreen,
                                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.3f)),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Kembali",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Text(
                                text = "TugasKu",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                            )
                        } else if (showBrand) {
                            Surface(
                                shape = CircleShape,
                                color = extras.heroGreen,
                                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.4f)),
                                modifier = Modifier.size(32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        TugasKuIcons.School,
                                        contentDescription = null,
                                        tint = extras.gold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = "TugasKu",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                letterSpacing = 0.5.sp,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        actions()
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                    content()
                }
            }
        }
    }
}

@Composable
fun TugasKuHeaderAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val extras = LocalTugasKuColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = extras.heroGreen,
        modifier = Modifier.size(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = extras.gold,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
fun HeroTaskCard(
    task: TaskEntity,
    courseName: String?,
    now: Long,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalTugasKuColors.current
    val shape = RoundedCornerShape(24.dp)
    Surface(
        shape = shape,
        color = extras.heroGreenEnd,
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, shape),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(extras.heroGreenEnd, extras.heroGreen),
                    ),
                )
                .clickable(onClick = onClick)
                .padding(20.dp),
        ) {
            BatikPattern(Modifier.matchParentSize(), color = extras.gold, alpha = 0.08f)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = courseName ?: "Tanpa mata kuliah",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    GoldPill(text = TimeUtils.relativeLabel(task.deadline, now))
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        TugasKuIcons.Schedule,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = deadlineLabel(task.deadline, now, isDone = task.isDone),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        onClick = onComplete,
                        shape = CircleShape,
                        color = extras.gold,
                        contentColor = extras.onGold,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text("Tandai selesai", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoldPill(text: String) {
    val extras = LocalTugasKuColors.current
    Surface(shape = CircleShape, color = extras.gold, contentColor = extras.onGold) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                TugasKuIcons.Schedule,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
            )
            Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
fun TaskCard(
    task: TaskEntity,
    course: CourseEntity?,
    now: Long,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
    showSwipeHint: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val done = task.isDone
    val overdue = task.deadline < now && !done
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (done) colors.surfaceContainerLow else colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, MaterialTheme.shapes.large),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (done) colors.onSurfaceVariant else colors.onSurface,
                    textDecoration = if (done) {
                        androidx.compose.ui.text.style.TextDecoration.LineThrough
                    } else {
                        null
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                PriorityDot(task.priority, modifier = Modifier.padding(top = 5.dp))
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (course != null) {
                    CourseChip(course.name, Color(course.color))
                } else {
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainer,
                        contentColor = colors.onSurfaceVariant,
                    ) {
                        Text(
                            "Tanpa mata kuliah",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    TugasKuIcons.Schedule,
                    contentDescription = null,
                    tint = when {
                        overdue -> colors.error
                        task.deadline >= now && TimeUtils.toLocalDate(task.deadline) ==
                            TimeUtils.toLocalDate(now) -> colors.primary
                        else -> colors.onSurfaceVariant
                    },
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = deadlineLabel(task.deadline, now, done),
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        overdue -> colors.error
                        task.deadline >= now && TimeUtils.toLocalDate(task.deadline) ==
                            TimeUtils.toLocalDate(now) -> colors.primary
                        else -> colors.onSurfaceVariant
                    },
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showSwipeHint) {
                    Icon(
                        Icons.Filled.ArrowForward,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "Geser ke kanan untuk selesai",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                TextButton(
                    onClick = onToggleDone,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.primary),
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (done) "Batalkan" else "Selesai",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
fun CourseChip(name: String, color: Color, modifier: Modifier = Modifier) {
    val textColor = readableTextColorOnTint(color)
    Surface(
        shape = CircleShape,
        color = color.copy(alpha = 0.14f),
        contentColor = textColor,
        modifier = modifier,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

// Pilih warna teks yang tetap >= 4.5:1 di atas tint warna.
@Composable
fun readableTextColorOnTint(color: Color, alpha: Float = 0.14f): Color {
    // Chip selalu berada di atas surfaceContainerLowest, jadi tint dihitung dari warna itu.
    val background = lerp(MaterialTheme.colorScheme.surfaceContainerLowest, color, alpha)
    val colorContrast = contrastRatio(color, background)
    return if (colorContrast >= 4.5f) color else MaterialTheme.colorScheme.onSurface
}

private fun contrastRatio(first: Color, second: Color): Float {
    val lighter = maxOf(first.luminance(), second.luminance())
    val darker = minOf(first.luminance(), second.luminance())
    return (lighter + 0.05f) / (darker + 0.05f)
}

@Composable
fun PriorityDot(priority: Int, modifier: Modifier = Modifier) {
    val extras = LocalTugasKuColors.current
    val color = when (priority) {
        PRIORITY_LOW -> extras.success
        PRIORITY_HIGH -> MaterialTheme.colorScheme.error
        else -> extras.warning
    }
    val label = when (priority) {
        PRIORITY_LOW -> "Rendah"
        PRIORITY_HIGH -> "Tinggi"
        else -> "Sedang"
    }
    Box(
        modifier = modifier
            .size(10.dp)
            .background(color, CircleShape)
            .semantics { contentDescription = "Prioritas $label" },
    )
}

@Composable
fun SectionHeader(
    title: String,
    trailing: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = titleColor,
        )
        Spacer(Modifier.weight(1f))
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SettingCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
    trailing: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer,
                contentColor = colors.primary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            trailing()
        }
        if (showDivider) {
            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

@Composable
fun TugasKuSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val extras = LocalTugasKuColors.current
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = if (dark) colors.onPrimary else Color.White,
            checkedTrackColor = if (dark) colors.primary else extras.statusMasuk,
            checkedBorderColor = if (dark) colors.primary else extras.statusMasuk,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = colors.surfaceContainer,
            uncheckedBorderColor = colors.outline.copy(alpha = 0.35f),
        ),
    )
}

@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val extras = LocalTugasKuColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = extras.gold,
            contentColor = extras.onGold,
            disabledContainerColor = extras.gold.copy(alpha = 0.4f),
            disabledContentColor = extras.onGold.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.surfaceContainerLowest,
            contentColor = colors.onSurfaceVariant,
        ),
        border = BorderStroke(1.dp, colors.outlineVariant),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun TugasKuField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    isError: Boolean = false,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder?.let {
                { Text(it, style = MaterialTheme.typography.bodyMedium) }
            },
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            isError = isError,
            supportingText = supportingText?.let {
                { Text(it, style = MaterialTheme.typography.bodySmall) }
            },
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            shape = MaterialTheme.shapes.medium,
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerLowest,
                unfocusedContainerColor = colors.surfaceContainerLowest,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outlineVariant,
                errorBorderColor = colors.error,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
            ),
        )
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    body: String,
    onAdd: () -> Unit,
    onHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, MaterialTheme.shapes.large),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(shape = CircleShape, color = colors.primary, modifier = Modifier.size(64.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        TugasKuIcons.TaskAlt,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            GoldButton(text = "Tambah Tugas Baru", onClick = onAdd, icon = Icons.Filled.Add)
            TextButton(onClick = onHistory) {
                Text(
                    "Lihat Riwayat Tugas Selesai",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
        }
    }
}

data class TugasKuNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun bottomBarContentPadding(extra: Dp = 16.dp): Dp {
    val navigationBars = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return 64.dp + 12.dp + 16.dp + extra + navigationBars
}

private fun scaledDuration(baseMillis: Int, scale: Float): Int =
    (baseMillis * scale.coerceIn(0f, 1f)).toInt().coerceAtLeast(0)

@Composable
fun TugasKuBottomBar(
    items: List<TugasKuNavItem>,
    currentRoute: String,
    navStyle: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    animationScale: Float = 1f,
    hazeState: HazeState? = null,
) {
    TugasKuBottomBarContent(
        items = items,
        currentRoute = currentRoute,
        navStyle = navStyle,
        onNavigate = onNavigate,
        modifier = modifier,
        animationScale = animationScale,
        hazeState = hazeState,
    )
}

@Composable
private fun TugasKuBottomBarContent(
    items: List<TugasKuNavItem>,
    currentRoute: String,
    navStyle: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    animationScale: Float = 1f,
    hazeState: HazeState? = null,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val glass = navStyle == "GLASS"
    val dark = colors.surface.luminance() < 0.5f
    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val indicatorDuration = scaledDuration(280, animationScale)
    val colorDuration = scaledDuration(180, animationScale)
    val pillBrush = if (glass) {
        Brush.linearGradient(
            if (dark) {
                listOf(
                    extras.navPill.copy(alpha = 0.90f),
                    extras.navActive.copy(alpha = 0.86f),
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.94f),
                    Color(0xFFF2F7F4).copy(alpha = 0.88f),
                )
            },
        )
    } else {
        SolidColor(extras.navPill)
    }
    val pillBorder = if (glass) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                Color.White.copy(alpha = 0.18f),
                colors.primary.copy(alpha = 0.06f),
            ),
        )
    } else {
        SolidColor(colors.primary.copy(alpha = 0.08f))
    }
    val capsuleBrush = if (glass) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (dark) 0.18f else 0.82f),
                extras.navActive.copy(alpha = if (dark) 0.92f else 0.55f),
            ),
        )
    } else {
        SolidColor(extras.navActive)
    }
    val glassStyle = remember(dark) {
        HazeStyle(
            backgroundColor = if (dark) {
                Color.Black.copy(alpha = 0.60f)
            } else {
                Color.White.copy(alpha = 0.48f)
            },
            tints = listOf(
                HazeTint(
                    if (dark) {
                        Color.White.copy(alpha = 0.06f)
                    } else {
                        Color.White.copy(alpha = 0.20f)
                    },
                ),
            ),
            blurRadius = 20.dp,
            noiseFactor = 0f,
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .shadow(if (glass) 8.dp else 4.dp, CircleShape)
                .clip(CircleShape)
                .then(
                    if (glass && hazeState != null) {
                        Modifier.hazeEffect(
                            state = hazeState,
                            style = glassStyle,
                        )
                    } else {
                        Modifier.background(brush = pillBrush)
                    },
                )
                .border(1.dp, pillBorder, CircleShape)
                .padding(6.dp),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val tabWidth = maxWidth / items.size
                val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }
                val maxOffsetPx = tabWidthPx * (items.size - 1)
                val scope = rememberCoroutineScope()
                val indicatorOffset = remember { Animatable(selectedIndex * tabWidthPx) }
                val indicatorSpec = if (animationScale >= 1f) {
                    spring<Float>(dampingRatio = 0.78f, stiffness = 380f)
                } else {
                    tween<Float>(
                        durationMillis = indicatorDuration,
                        easing = FastOutSlowInEasing,
                    )
                }
                LaunchedEffect(selectedIndex, tabWidthPx) {
                    indicatorOffset.animateTo(selectedIndex * tabWidthPx, indicatorSpec)
                }
                val dragState = rememberDraggableState { delta ->
                    scope.launch {
                        indicatorOffset.snapTo(
                            (indicatorOffset.value + delta).coerceIn(0f, maxOffsetPx),
                        )
                    }
                }

                // Kapsul aktif mengikuti jari, lalu snap ke tab terdekat saat dilepas.
                Box(
                    modifier = Modifier
                        .offset { IntOffset(indicatorOffset.value.roundToInt(), 0) }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                        .background(capsuleBrush, CircleShape)
                        .then(
                            if (glass) {
                                Modifier.border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.35f),
                                    CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .draggable(
                            state = dragState,
                            orientation = Orientation.Horizontal,
                            onDragStopped = { velocity ->
                                val projected = indicatorOffset.value + velocity * 0.08f
                                val targetIndex = (projected / tabWidthPx + 0.5f)
                                    .toInt()
                                    .coerceIn(0, items.lastIndex)
                                scope.launch {
                                    indicatorOffset.animateTo(
                                        targetIndex * tabWidthPx,
                                        indicatorSpec,
                                    )
                                }
                                if (targetIndex != selectedIndex) {
                                    onNavigate(items[targetIndex].route)
                                }
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEach { item ->
                        val active = item.route == currentRoute
                        val tint by animateColorAsState(
                            targetValue = if (active) {
                                colors.primary
                            } else {
                                colors.primary.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(durationMillis = colorDuration),
                            label = "navTint",
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (active) 1.08f else 1f,
                            animationSpec = tween(durationMillis = colorDuration),
                            label = "navIconScale",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable { onNavigate(item.route) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    item.icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .scale(iconScale),
                                )
                                Text(
                                    item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = tint,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MoreRow(
    title: String,
    trailingText: String,
    onClick: () -> Unit,
    showDivider: Boolean = true,
    icon: ImageVector? = null,
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (icon != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primaryContainer,
                    contentColor = colors.primary,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                trailingText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        if (showDivider) {
            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

fun deadlineLabel(deadline: Long, now: Long, isDone: Boolean = false, zone: ZoneId = ZoneId.systemDefault()): String {
    val today = TimeUtils.toLocalDate(now, zone)
    val date = TimeUtils.toLocalDate(deadline, zone)
    val time = TimeUtils.formatTime(deadline)
    return when {
        date == today -> "Hari ini, $time"
        date == today.minusDays(1) -> "Kemarin, $time"
        date == today.plusDays(1) -> "Besok, $time"
        isDone -> TimeUtils.formatShort(deadline)
        else -> TimeUtils.formatShort(deadline)
    }
}
