package com.orbit.dashboard.game.ui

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
import androidx.navigation.NavController
import com.orbit.dashboard.game.viewModel.FlappyBirdViewModel
import com.orbit.dashboard.game.Model.FlappyGameUi
import com.orbit.dashboard.game.Model.Obstacle
import com.orbit.dashboard.game.Model.ObstaclePosition
import com.orbit.dashboard.game.Model.Scoreboard
import com.orbit.other.Rain
import com.orbit.other.StarsBackground
import com.orbit.other.myColors
import kotlin.collections.forEach

private const val NOSE_ASPECT = 52f / 63f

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
        px(0, 5, 1, 2, myColors.shipFlameCore)
        px(1, 4, 2, 4, myColors.shipFlameOuter)
        // hull
        px(3, 4, 8, 4, myColors.shipHull)
        px(3, 7, 8, 1, myColors.shipHullShade)
        px(11, 5, 2, 2, myColors.shipHull)
        // nose
        px(13, 5, 2, 2, myColors.shipRed)
        // cockpit
        px(7, 3, 3, 1, myColors.shipCockpit)
        px(7, 4, 3, 2, myColors.shipCockpit)
        // wings
        px(3, 1, 3, 3, myColors.shipRed)
        px(3, 8, 3, 3, myColors.shipRed)
    }
}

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

        line(myColors.rocketEdgeDark, 0.00f, 0.10f)
        line(myColors.rocketLight, 0.10f, 0.38f)
        line(myColors.rocketHighlight, 0.38f, 0.52f)
        line(myColors.rocketMid, 0.52f, 0.80f)
        line(myColors.rocketShadow, 0.80f, 1.00f)

        // Red band + porthole repeat down the body.
        val period = w * (130f / 63f)
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = myColors.rocketBand,
                topLeft = Offset(0f, y + w * (62f / 63f)),
                size = Size(w, w * (12f / 63f))
            )
            val center = Offset(w / 2f, y + w * (30f / 63f))
            drawCircle(myColors.rocketWindowRim, radius = w * (10f / 63f), center = center)
            drawCircle(myColors.rocketWindow, radius = w * (7f / 63f), center = center)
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
            line(myColors.noseDark, 0.00f, 0.12f)
            line(myColors.noseRed, 0.12f, 0.40f)
            line(myColors.noseHighlight, 0.40f, 0.52f)
            line(myColors.noseMid, 0.52f, 0.80f)
            line(myColors.noseDark, 0.80f, 1.00f)
        }
    }
}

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
                color = myColors.hudLabel,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "${scoreboard.current}",
                color = Color.White,
                fontSize = 34.sp,
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "BEST",
                color = myColors.hudLabel,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
            )
            Text(
                "${scoreboard.best}",
                color = Color.White,
                fontSize = 12.sp,
            )
        }
    }
}