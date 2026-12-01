package com.orbit.other

import androidx.compose.foundation.Canvas
import com.orbit.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import androidx.compose.ui.window.Dialog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun topAppBar(title: String, subtitle: String, backnavigation: Boolean = false,onClick: (() -> Unit)? = null){

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(R.color.black)),
        navigationIcon = { if(backnavigation) {

            IconButton(
                onClick = {
                    onClick?.invoke()
                },
                content = {
                    Icon(
                        Icons.Default.ArrowBack,
                        tint = Color.White,
                        contentDescription = "back",
                    )
                }
            )
        }},
        title = {
            Column() {
                Text(title,
                    fontSize = 18.sp,
                    color = Color.White,
                    fontFamily =  FontFamily(Font(R.font.inter_medium),),
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(
                            includeFontPadding = false))
                    )
                if(subtitle.isNotEmpty()) {
                    Text(
                        subtitle,
                        fontSize = 11.sp,
                        color = colorResource(R.color.text2_blue),
                        fontFamily = FontFamily(Font(R.font.inter_regular),),
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )
                    )
                }
            }
        }
        )
}

@Composable
fun ErrorCompose(message: String,onClick : ()->Unit){

    Box(
        modifier = Modifier.fillMaxWidth()
            .padding(top = 60.dp, start = 10.dp, end = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,

            ) {
            Text(
                text = message,
                textAlign = TextAlign.Center,
                color = colorResource(R.color.text_blue),
                fontSize = 16.sp,
            )

            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .background(color = colorResource(R.color.bg_black))
                    .clip(RoundedCornerShape(5.dp))
                    .clickable(onClick = onClick)
                    .border(
                        2.dp,
                        color = colorResource(R.color.app_blue),
                        shape = RoundedCornerShape(5.dp)

                    )
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    text = "settings",
                    fontSize = 16.sp,
                    color = colorResource(R.color.text_color)
                )
            }
        }

    }


}

@Composable
fun BlurEffect(){
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colorResource(R.color.black),
                        Color.Transparent
                    )
                )
            )
    )
}


@Composable
fun Rain() {
    val DROP_COUNT = 100 // 40 (drizzle) ↔ 500 (downpour)
    val ANGLE_DEG = 100f // 90 = straight down, 135 = strong left slant; 95 to 120 looks like wind blown rain
    val SPEED_MIN_DP_PER_SEC = 180f // slowest drop (parallax depth)
    val SPEED_MAX_DP_PER_SEC = 360f // fastest drop (foreground)
    val STREAK_LENGTH_MIN_DP = 14f
    val STREAK_LENGTH_MAX_DP = 28f // longer = more motion blur
    val STROKE_WIDTH_DP = 1.1f // thin (0.6) ↔ thick (3.0)
    val RAIN_HEAD_COLOR = Color(0xFFB3E5FC) // bright streak head
    val RAIN_TAIL_ALPHA = 0.0f // 0 = clean fade to transparent tail
    val SPLASH_ENABLED = true // tiny splash mark on the bottom edge
    val SPLASH_RADIUS_DP = 2.5f
    val BG_TOP = Color(0xFF0B1420)
    val BG_BOTTOM = Color(0xFF152033)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
//                .height(380.dp)
                .fillMaxHeight()
//                .padding(horizontal = 12.dp),
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val streakMinPx = with(density) { STREAK_LENGTH_MIN_DP.dp.toPx() }
            val streakMaxPx = with(density) { STREAK_LENGTH_MAX_DP.dp.toPx() }
            val strokeWidthPx = with(density) { STROKE_WIDTH_DP.dp.toPx() }
            val splashRadiusPx = with(density) { SPLASH_RADIUS_DP.dp.toPx() }
            val speedMinPx = with(density) { SPEED_MIN_DP_PER_SEC.dp.toPx() }
            val speedMaxPx = with(density) { SPEED_MAX_DP_PER_SEC.dp.toPx() }

            val angleRad = (ANGLE_DEG * PI / 180.0).toFloat()
            val dirX = cos(angleRad)
            val dirY = sin(angleRad)

            val safeDirY = if (dirY > 0.05f) dirY else 0.05f
            val horizontalDrift = kotlin.math.abs(dirX) * heightPx / safeDirY
            val spawnXMin = -horizontalDrift
            val spawnXMax = widthPx + horizontalDrift
            val spawnXSpan = spawnXMax - spawnXMin

            val drops = remember(widthPx, heightPx, DROP_COUNT, streakMinPx, streakMaxPx, speedMinPx, speedMaxPx, dirX, dirY) {
                val rng = Random(0xCAFEBABEL)
                List(DROP_COUNT) {
                    Drop21(
                        x = spawnXMin + rng.nextFloat() * spawnXSpan,
                        y = rng.nextFloat() * heightPx,
                        speed = speedMinPx + rng.nextFloat() * (speedMaxPx - speedMinPx),
                        length = streakMinPx + rng.nextFloat() * (streakMaxPx - streakMinPx),
                    )
                }
            }

            var tick by remember { mutableLongStateOf(0L) }

            LaunchedEffect(DROP_COUNT, widthPx, heightPx, speedMinPx, speedMaxPx, dirX, dirY) {
                var lastNanos = 0L
                val rng = Random(0xBEEFCAFEL)
                while (true) {
                    withFrameNanos { now ->
                        val dt = if (lastNanos == 0L) 0f else ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                        lastNanos = now
                        for (d in drops) {
                            d.x += dirX * d.speed * dt
                            d.y += dirY * d.speed * dt
                            if (d.y - d.length > heightPx || d.x + d.length < spawnXMin || d.x - d.length > spawnXMax) {
                                d.x = spawnXMin + rng.nextFloat() * spawnXSpan
                                d.y = -d.length - rng.nextFloat() * heightPx * 0.3f
                            }
                        }
                        tick++
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
//                    .height(380.dp),
            ) {
                val touch = tick
//                drawRect(
//                    brush = Brush.verticalGradient(listOf(BG_TOP, BG_BOTTOM)),
//                    size = size,
//                )

                for (d in drops) {
                    val headX = d.x
                    val headY = d.y
                    val tailX = headX - dirX * d.length
                    val tailY = headY - dirY * d.length

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(RAIN_HEAD_COLOR.copy(alpha = RAIN_TAIL_ALPHA), RAIN_HEAD_COLOR),
                            start = Offset(tailX, tailY),
                            end = Offset(headX, headY),
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(headX, headY),
                        strokeWidth = strokeWidthPx,
                        cap = StrokeCap.Round,
                    )

                    if (SPLASH_ENABLED && headY in (size.height - 2f)..(size.height + 2f)) {
                        drawCircle(
                            color = RAIN_HEAD_COLOR.copy(alpha = 0.7f),
                            radius = splashRadiusPx,
                            center = Offset(headX, size.height - 1f),
                        )
                    }
                }
            }
        }

//        Text(
//            "Continuous diagonal rain. Tweak ANGLE_DEG (90 = straight down), DROP_COUNT, or speed range.",
//            style = MaterialTheme.typography.labelSmall,
//            modifier = Modifier.padding(horizontal = 16.dp),
//        )
    }
}

private data class Drop21(
    var x: Float,
    var y: Float,
    val speed: Float,
    val length: Float,
)
@Composable
 fun StarsBackground(starCount: Int = 100) {
    val stars = remember {
        List(starCount) {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 0.5f + 0.3f)
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        stars.forEach { (xPct, yPct, alpha) ->
            drawCircle(
                color = Color(0xFFCFD8FF).copy(alpha = alpha),
                radius = 1.6f,
                center = Offset(size.width * xPct, size.height * yPct)
            )
        }
    }
}

@Composable
fun CommonText(
    name: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Start,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight = FontWeight.Normal,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    fontFamily: FontFamily? = null,) {
    Text(
        text = name,
        modifier = modifier,
        color = color,
        textAlign = textAlign,
        fontSize = fontSize,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        lineHeight = lineHeight,
        maxLines = maxLines,
        overflow = overflow
    )
}

@Composable
fun cyanVioletGradient(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            colorResource( R.color.cyan),
            colorResource(R.color.violet)
        )
    )
}

@Composable
fun GradientColor(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            colorResource( R.color.cyan),
            colorResource(R.color.violet)
        )
    )
}

@Composable
fun GradientButton( text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) cyanVioletGradient() else SolidColor(colorResource(R.color.line))),
        contentAlignment = Alignment.Center
    ) {
        TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxSize()) {
            CommonText(
                name = text,
                color = if (enabled) colorResource(R.color.white) else colorResource(R.color.text_color2),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        placeholder = { CommonText(label, color = colorResource(R.color.text_color2), fontSize = 13.sp) },
        leadingIcon = { Icon(leadingIcon, null, tint = colorResource(R.color.cyan)) },
        trailingIcon = {
            if (isPassword) {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        if (visible) Icons.Filled.Person else Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = colorResource(R.color.text_color2)
                    )
                }
            }
        },
        visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colorResource(R.color.fieldbg),
            unfocusedContainerColor = colorResource(R.color.fieldbg),
            disabledContainerColor = colorResource(R.color.fieldbg),
            focusedBorderColor = colorResource(R.color.cyan),
            unfocusedBorderColor = colorResource(R.color.line),
            focusedTextColor = colorResource(R.color.ink),
            unfocusedTextColor = colorResource(R.color.ink),
            cursorColor = colorResource(R.color.cyan)
        )
    )
}

@Composable
fun fieldText(text: String, modifer: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically,
        modifier = modifer
        ) {
        Box(
            Modifier
                .width(12.dp)
                .height(1.dp)
                .background(colorResource(R.color.cyan))
        )
        Spacer(Modifier.width(8.dp))
        CommonText(name = text.uppercase(), color = colorResource(R.color.dim), fontSize = 10.sp, letterSpacing = 2.5.sp)
    }
}

@Composable
fun CustomDialog(
    showDialog: Boolean,
    title: String,
    message: String,
    yesText: String,
    noText: String,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
) {
    if (showDialog) {

        Dialog(
            onDismissRequest = onDismiss
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    colorResource(R.color.white)
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = message,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                            if(noText.isNotEmpty()) {
                                Box(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    GradientButton(
                                        text = noText,
                                        onClick = onDismiss,
                                        enabled = true,
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier.weight(1f)
                            ) {
                                GradientButton(
                                    text = yesText,
                                    onClick = onDelete,
                                    enabled = true,
                                )
                            }
                        }
                }
            }
        }
    }
}