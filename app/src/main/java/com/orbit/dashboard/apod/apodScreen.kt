package com.orbit.dashboard.apod

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.orbit.R
import com.orbit.dashboard.AppTopBar
import com.orbit.dashboard.apod.viewModel.picbyDayVM
import com.orbit.other.BlurEffect
import com.orbit.other.CommonText
import com.orbit.other.StarsBackground
import com.orbit.other.helper
import com.orbit.other.topAppBar
import kotlinx.coroutines.launch

@Composable
fun Apod(navController: NavHostController) {

    val viewModel : picbyDayVM = hiltViewModel()
    val pictures by viewModel.pictures.collectAsState(initial = emptyList())
    var selectedIndex = remember { mutableStateOf(0) }
    val selectedPicture = pictures.getOrNull(selectedIndex.value)
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.black))

        ) {
            StarsBackground()

            if (pictures.isEmpty()) {
                CircularProgressIndicator(
                    color = colorResource(R.color.app_blue),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else Column(
                modifier = Modifier
                    .verticalScroll(scrollState,)

            ) {
                val shape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .fillMaxWidth()
                        .clip(shape)
                        .border(
                            2.dp,
                            color = colorResource(R.color.app_blue),
                            shape = shape
                        )
                        .clickable(enabled = !selectedPicture?.imageUrl.isNullOrBlank()) {
                            selectedPicture?.let {
                                navController.navigate(
                                    "apodDetails/${Uri.encode(it.imageUrl)}/${Uri.encode(it.title?.takeIf { t -> t.isNotBlank() } ?: "APOD")}"
                                )
                            }
                        }

                ) {

                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(selectedPicture?.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = selectedPicture?.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxWidth()
                            .height(250.dp),
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = colorResource(R.color.app_blue))
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.logo),
                                    contentDescription = "Orbit",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(100.dp)
                                )
                            }
                        }
                    )

                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .clip(shape)
                            .background(colorResource(R.color.black))
                            .border(
                                2.dp,
                                color = colorResource(R.color.app_blue),
                                shape = shape
                            )
                    ) {
                        Text(
                            text = helper.format2(selectedPicture?.date ?: helper.currentDate()),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .align(Alignment.TopStart)

                        )
                    }
                    Text(
                        text = selectedPicture?.title.orEmpty(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
//                        .background(Color.Black.copy(alpha = 0.5f))
                            .padding(10.dp)
                    )
                }


                CommonText(
                    "About This Image",
                    color = colorResource(R.color.text_blue),
                    fontSize = 16.sp,
                    modifier = Modifier.padding(10.dp)
                )

                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .fillMaxWidth()
                        .clip(shape)
                        .background(colorResource(R.color.black))
                        .border(
                            2.dp,
                            color = colorResource(R.color.app_blue),
                            shape = shape
                        )
                ) {

                    Text(
                        text = selectedPicture?.explanation.orEmpty(),
                        fontSize = 14.sp,
                        color = colorResource(R.color.text2_blue),
                        modifier = Modifier.padding(10.dp)

                    )
                }

                val copyright = selectedPicture?.copyright
                if (!copyright.isNullOrBlank()) {
                    CommonText(
                        "Copyright",
                        color = colorResource(R.color.text_blue),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(start = 10.dp, top = 10.dp)
                    )

                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth()
                            .clip(shape)
                            .background(colorResource(R.color.black))
                            .border(
                                2.dp,
                                color = colorResource(R.color.app_blue),
                                shape = shape
                            )
                    ) {
                        Text(
                            text = copyright,
                            fontSize = 14.sp,
                            color = colorResource(R.color.text2_blue),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (selectedIndex.value >= 0) {
                    Text(
                        "Recent Images",
                        color = colorResource(R.color.text_blue),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                LazyRow(
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp)
                ) {

                    items(pictures.size) { it ->
                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(end = 10.dp)
                                .clickable() {
                                    selectedIndex.value = it
                                    coroutineScope.launch {
                                        scrollState.animateScrollTo(0)
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(90.dp)
                                    .width(120.dp)
                                    .clip(shape)
                                    .border(
                                        1.dp,
                                        color = if (selectedIndex.value == it) {
                                            colorResource(R.color.text_blue)
                                        } else colorResource(R.color.app_blue),
                                        shape = shape
                                    )
                            )
                            {
                                SubcomposeAsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(pictures[it].imageUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "NASA APOD",
                                    contentScale = ContentScale.Crop,
                                    error = {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.logo),
                                                contentDescription = "Orbit",
                                                tint = Color.Unspecified,
                                                modifier = Modifier.size(50.dp)
                                            )
                                        }
                                    }
                                )
                            }

                            Text(
                                helper.formatDate(pictures[it].date),
                                fontSize = 14.sp,
                                color = colorResource(R.color.text2_blue),
                                modifier = Modifier.align(Alignment.CenterHorizontally),


                                )
                        }
                    }
                }
            }

            BlurEffect()
        }
}