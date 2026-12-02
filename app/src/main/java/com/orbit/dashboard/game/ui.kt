//package com.bruno.aybar.composechallenges.flappy
//
//import androidx.compose.foundation.*
//import androidx.compose.foundation.interaction.MutableInteractionSource
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.runtime.livedata.observeAsState
//import androidx.compose.ui.*
//import androidx.compose.ui.geometry.Offset
//import androidx.compose.ui.geometry.Size
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.unit.dp
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.graphicsLayer
//import androidx.compose.ui.res.colorResource
//import androidx.compose.ui.res.painterResource
//import androidx.navigation.NavController
//import com.orbit.R
//import com.orbit.other.Rain
//import com.orbit.other.StarsBackground
//
//
//private val obstacleGreenNormal = Color(0xFF75BE2F)
//private val obstacleGreenDark = Color(0xFF518718)
//private val obstacleGreenLight = Color(0xFF9AE456)
//private val obstacleGreenExtraLight = Color(0xFFD8FF80)
//
//private val obstacleBorder = Color(0xFF52513A)
//private val obstacleBorderWidth = 3.dp
//
//@Composable
//fun FlappyBirdScreen(navController: NavController) {
//    val gameViewModel = remember { FlappyBirdViewModel() }
//
//    Box(modifier = Modifier.fillMaxSize()) {
//
//        StarsBackground()
//        Rain()
//
//        Surface(
//            modifier = Modifier.fillMaxSize(),
//            color = Color.Transparent
//        ) {
//            Column(Modifier.fillMaxSize()) {
//
//                GameArea(
//                    gameViewModel,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .weight(4f)
//                )
//
//                Scoreboard(
//                    gameViewModel,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .weight(1f)
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun GameArea(viewModel: FlappyBirdViewModel, modifier: Modifier) {
//
//    val state = viewModel.state.observeAsState(FlappyGameUi.NotStarted)
//
//    BoxWithConstraints(modifier) {
//        LaunchedEffect(viewModel) {
//            viewModel.onGameBoundsSet(maxWidth.value, maxHeight.value)
//        }
//
//        Box(Modifier
//            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = viewModel::onTap)
//            .fillMaxSize()
//        ) {
//            val currentState = state.value
//            val birdAlignment = currentState.getBirdAlignment()
//            Bird(currentState, Modifier.align(birdAlignment))
//
//            currentState.getObstacles().forEach { obstacle ->
//                DrawObstacle(Modifier
//                    .size(obstacle.widthDp.dp, obstacle.heightDp.dp)
//                    .graphicsLayer {
//                        rotationX = when (obstacle.orientation) {
//                            ObstaclePosition.Up -> 180f
//                            ObstaclePosition.Down -> 0f
//                        }
//                    }
//                    .absoluteOffset(
//                        x = obstacle.leftMargin.dp,
//                        y = obstacle.topMargin.dp
//                    )
//                )
//            }
//
//            if(currentState !is FlappyGameUi.Playing) {
//                Text("T A P  T O  P L A Y", Modifier.align(
//                    BiasAlignment(verticalBias = -0.3f, horizontalBias = 0f)
//                ), color = Color.White)
//            }
//        }
//    }
//}
//
//private fun FlappyGameUi.getBirdAlignment() = when(this) {
//    is FlappyGameUi.NotStarted -> Alignment.Center
//    is FlappyGameUi.Finished -> Alignment.BottomCenter
//    is FlappyGameUi.Playing -> BiasAlignment(verticalBias = bird.verticalBias, horizontalBias = 0f)
//}
//
//private fun FlappyGameUi.getObstacles(): List<Obstacle> = when(this) {
//    is FlappyGameUi.Playing -> obstacles
//    else -> emptyList()
//}
//
//@Composable
//private fun Bird(state: FlappyGameUi, modifier: Modifier) {
//    val birdRotation = when(state) {
//        is FlappyGameUi.NotStarted,
//        is FlappyGameUi.Finished -> 0f
//        is FlappyGameUi.Playing -> state.bird.rotation
//    }
//    Image(
//        painter = painterResource(id = R.drawable.bird),
//        contentDescription = "Bird icon",
//        modifier = modifier
//            .size(48.dp)
//            .graphicsLayer { rotationZ = birdRotation }
//    )
//}
//
//@Composable
//fun DrawObstacle(modifier: Modifier) {
//    Box(modifier) {
//        ObstacleBody(ObstacleBorderMode.Sides, modifier = Modifier
//            .padding(horizontal = 10.dp)
//            .fillMaxSize()
//        )
//        ObstacleBody(ObstacleBorderMode.AllBorders, modifier = Modifier
//            .fillMaxWidth()
//            .height(40.dp)
//        )
//    }
//}
//
//private enum class ObstacleBorderMode { AllBorders, Sides }
//
//@Composable
//private fun ObstacleBody(borderMode: ObstacleBorderMode, modifier: Modifier) {
//    BoxWithConstraints(modifier) {
//        val canvasModifier = Modifier
//            .fillMaxSize()
//            .composed {
//                when (borderMode) {
//                    ObstacleBorderMode.AllBorders -> border(
//                        width = obstacleBorderWidth,
//                        color = obstacleBorder,
//                        shape = RoundedCornerShape(4.dp)
//                    )
//                    else -> this
//                }
//            }
//
//
//
//        Canvas(canvasModifier) {
//            fun line(color: Color, width: Float, offset: Float) {
//                drawRect(color, size = Size(width, size.height), topLeft = Offset(offset, 0f))
//            }
//
//            drawRect(color = obstacleGreenNormal)
//
//            line(obstacleGreenLight, width = 140f, offset = 0f)
//            line(obstacleGreenNormal, width = 20f, offset = 100f)
//            line(obstacleGreenExtraLight, width = 20f, offset = 20f)
//
//            line(obstacleGreenDark, width = 35f, offset = size.width - 35f)
//            line(obstacleGreenDark, width = 20f, offset = size.width - 70f)
//
//            if (borderMode == ObstacleBorderMode.Sides) {
//                val borderWidth = obstacleBorderWidth.toPx()
//                line(obstacleBorder, borderWidth, offset = -borderWidth)
//                line(obstacleBorder, borderWidth, offset = size.width)
//            }
//        }
//    }
//}
//
//@Composable
//fun Scoreboard(gameViewModel: FlappyBirdViewModel, modifier: Modifier) {
//    Row(
//        modifier = modifier
//            .background(colorResource(R.color.text_color2))
////            .background(color = colorResource(R.color.black))
//            .padding(vertical = 24.dp),
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.SpaceEvenly
//    ) {
//        val scoreboard = gameViewModel.scoreBoard.observeAsState().value ?: Scoreboard(0,0)
//
//        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//            Text("SCORE", color = Color.White)
//            Text("${scoreboard.current}", color = Color.White )
//        }
//        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//            Text("BEST",color = Color.White )
//            Text("${scoreboard.best}", color = Color.White  )
//        }
//    }
//}


package com.bruno.aybar.composechallenges.flappy

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.navigation.NavController
import com.orbit.other.Rain
import com.orbit.other.StarsBackground

// ---------------------------------------------------------------------------
// Palette (space theme, from design G)
// ---------------------------------------------------------------------------

// Rocket body
private val rocketEdgeDark = Color(0xFF8A92B0)
private val rocketLight = Color(0xFFE4E8F4)
private val rocketHighlight = Color(0xFFFFFFFF)
private val rocketMid = Color(0xFFC4CBE0)
private val rocketShadow = Color(0xFF7D86A6)
private val rocketBand = Color(0xFFE01B1B)
private val rocketWindow = Color(0xFF5AD1FF)
private val rocketWindowRim = Color(0xFF2B3050)

// Rocket nose cone
private val noseDark = Color(0xFF8F1212)
private val noseRed = Color(0xFFE01B1B)
private val noseHighlight = Color(0xFFFF6B5A)
private val noseMid = Color(0xFFD11A1A)

// Spaceship
private val shipHull = Color(0xFFD9DEE8)
private val shipHullShade = Color(0xFF9AA3B8)
private val shipRed = Color(0xFFE01B1B)
private val shipCockpit = Color(0xFF5AD1FF)
private val shipFlameOuter = Color(0xFFFF8A1C)
private val shipFlameCore = Color(0xFFFFE82A)

// HUD
private val hudLabel = Color(0xFFC9D1F0)

// Swap for a pixel font (e.g. "Press Start 2P" in res/font) if you like.
private val hudFont = FontFamily.Monospace

// Nose cone is 63 : 52 (width : height) in the design.
private const val NOSE_ASPECT = 52f / 63f


// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@Composable
fun FlappyBirdScreen(navController: NavController) {
    val gameViewModel = remember { FlappyBirdViewModel() }

    Box(modifier = Modifier.fillMaxSize()) {

        StarsBackground()
        Rain()

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            Column(Modifier.fillMaxSize()) {

                GameArea(
                    gameViewModel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        // Score now lives in the top-right corner.
        ScoreHud(
            gameViewModel,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 18.dp)
        )
    }
}

@Composable
fun GameArea(viewModel: FlappyBirdViewModel, modifier: Modifier) {

    val state = viewModel.state.observeAsState(FlappyGameUi.NotStarted)

    BoxWithConstraints(modifier) {
        LaunchedEffect(viewModel) {
            viewModel.onGameBoundsSet(maxWidth.value, maxHeight.value)
        }

        Box(Modifier
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = viewModel::onTap)
            .fillMaxSize()
        ) {
            val currentState = state.value
            val shipAlignment = currentState.getBirdAlignment()
            Spaceship(currentState, Modifier.align(shipAlignment))

            currentState.getObstacles().forEach { obstacle ->
                DrawObstacle(Modifier
                    .size(obstacle.widthDp.dp, obstacle.heightDp.dp)
                    .graphicsLayer {
                        rotationX = when (obstacle.orientation) {
                            ObstaclePosition.Up -> 180f
                            ObstaclePosition.Down -> 0f
                        }
                    }
                    .absoluteOffset(
                        x = obstacle.leftMargin.dp,
                        y = obstacle.topMargin.dp
                    )
                )
            }

            if (currentState !is FlappyGameUi.Playing) {
                Text("T A P  T O  P L A Y", Modifier.align(
                    BiasAlignment(verticalBias = -0.3f, horizontalBias = 0f)
                ), color = Color.White)
            }
        }
    }
}

private fun FlappyGameUi.getBirdAlignment() = when (this) {
    is FlappyGameUi.NotStarted -> Alignment.Center
    is FlappyGameUi.Finished -> Alignment.BottomCenter
    is FlappyGameUi.Playing -> BiasAlignment(verticalBias = bird.verticalBias, horizontalBias = 0f)
}

private fun FlappyGameUi.getObstacles(): List<Obstacle> = when (this) {
    is FlappyGameUi.Playing -> obstacles
    else -> emptyList()
}

// ---------------------------------------------------------------------------
// Spaceship (replaces the bird)
// ---------------------------------------------------------------------------

@Composable
private fun Spaceship(state: FlappyGameUi, modifier: Modifier) {
    val rotation = when (state) {
        is FlappyGameUi.NotStarted,
        is FlappyGameUi.Finished -> 0f
        is FlappyGameUi.Playing -> state.bird.rotation
    }

    // Pixel art on a 16 x 12 grid, nose pointing right.
    Canvas(
        modifier
            .size(width = 48.dp, height = 36.dp)
            .graphicsLayer { rotationZ = rotation }
    ) {
        val u = size.width / 16f

        fun px(x: Int, y: Int, w: Int, h: Int, color: Color) {
            drawRect(
                color = color,
                topLeft = Offset(x * u, y * u),
                size = Size(w * u, h * u)
            )
        }

        // engine flame
        px(0, 5, 1, 2, shipFlameCore)
        px(1, 4, 2, 4, shipFlameOuter)
        // hull
        px(3, 4, 8, 4, shipHull)
        px(3, 7, 8, 1, shipHullShade)
        px(11, 5, 2, 2, shipHull)
        // nose
        px(13, 5, 2, 2, shipRed)
        // cockpit
        px(7, 3, 3, 1, shipCockpit)
        px(7, 4, 3, 2, shipCockpit)
        // wings
        px(3, 1, 3, 3, shipRed)
        px(3, 8, 3, 3, shipRed)
    }
}

// ---------------------------------------------------------------------------
// Rocket obstacles (replace the pipes)
// ---------------------------------------------------------------------------

@Composable
fun DrawObstacle(modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val noseHeight = maxWidth * NOSE_ASPECT

        // Body sits under the nose cone.
        RocketBody(
            Modifier
                .fillMaxSize()
                .padding(top = noseHeight)
        )
        // Nose is the end that faces the gap (the parent flips it for top obstacles).
        RocketNose(
            Modifier
                .fillMaxWidth()
                .height(noseHeight)
        )
    }
}

@Composable
private fun RocketBody(modifier: Modifier) {
    Canvas(modifier.clipToBounds()) {
        val w = size.width

        fun line(color: Color, from: Float, to: Float) {
            drawRect(
                color = color,
                topLeft = Offset(w * from, 0f),
                size = Size(w * (to - from), size.height)
            )
        }

        line(rocketEdgeDark, 0.00f, 0.10f)
        line(rocketLight, 0.10f, 0.38f)
        line(rocketHighlight, 0.38f, 0.52f)
        line(rocketMid, 0.52f, 0.80f)
        line(rocketShadow, 0.80f, 1.00f)

        // Red band + porthole repeat down the body.
        val period = w * (130f / 63f)
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = rocketBand,
                topLeft = Offset(0f, y + w * (62f / 63f)),
                size = Size(w, w * (12f / 63f))
            )
            val center = Offset(w / 2f, y + w * (30f / 63f))
            drawCircle(rocketWindowRim, radius = w * (10f / 63f), center = center)
            drawCircle(rocketWindow, radius = w * (7f / 63f), center = center)
            y += period
        }
    }
}

@Composable
private fun RocketNose(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width

        val triangle = Path().apply {
            moveTo(w / 2f, 0f)
            lineTo(w, size.height)
            lineTo(0f, size.height)
            close()
        }

        fun line(color: Color, from: Float, to: Float) {
            drawRect(
                color = color,
                topLeft = Offset(w * from, 0f),
                size = Size(w * (to - from), size.height)
            )
        }

        clipPath(triangle) {
            line(noseDark, 0.00f, 0.12f)
            line(noseRed, 0.12f, 0.40f)
            line(noseHighlight, 0.40f, 0.52f)
            line(noseMid, 0.52f, 0.80f)
            line(noseDark, 0.80f, 1.00f)
        }
    }
}

// ---------------------------------------------------------------------------
// Score HUD (replaces the bottom Scoreboard row)
// ---------------------------------------------------------------------------

@Composable
fun ScoreHud(gameViewModel: FlappyBirdViewModel, modifier: Modifier) {
    val scoreboard = gameViewModel.scoreBoard.observeAsState().value ?: Scoreboard(0, 0)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "SCORE",
                color = hudLabel,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontFamily = hudFont
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "${scoreboard.current}",
                color = Color.White,
                fontSize = 34.sp,
                fontFamily = hudFont
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "BEST",
                color = hudLabel,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontFamily = hudFont
            )
            Text(
                "${scoreboard.best}",
                color = Color.White,
                fontSize = 12.sp,
                fontFamily = hudFont
            )
        }
    }
}