package com.orbit.dashboard

import android.Manifest
import com.orbit.R
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowWidthSizeClass
import com.bruno.aybar.composechallenges.flappy.FlappyBirdScreen
import com.orbit.aiNotifications.AiNotificationWorker
import com.orbit.dashboard.apod.Apod
import com.orbit.dashboard.events.Events
import com.orbit.dashboard.neos.Neos
import com.orbit.dashboard.profile.Profile
import com.orbit.dashboard.weather.Weather
import com.orbit.other.CommonText
import com.orbit.other.Cons
import com.orbit.other.helper
import com.orbit.other.rememberPermissionManager
import com.orbit.other.topAppBar

data class bottomBarItems(
    val title: String,
    val selectedIcon : Int,
    val hasNews : Boolean,
    val badgeCount : Int? = null,
    val route : String
)
val items = listOf(

    bottomBarItems(
        title = "Apod",
        selectedIcon = R.drawable.home,
        hasNews = false,
        route = "apod"
    ),
    bottomBarItems(
        title = "Neos",
        selectedIcon = R.drawable.asteriod,
        hasNews = false,
        route = "neos"
    ),
    bottomBarItems(
        title = "Events",
        selectedIcon = R.drawable.events,
        hasNews = false,
        route = "events",
    ),
//    bottomBarItems(
//        title = "Weather",
//        selectedIcon = R.drawable.weather,
//        hasNews = false,
//        route = "weather"
//    ),
    bottomBarItems(
        title = "Profile",
        selectedIcon = R.drawable.profile,
        hasNews = false,
        route = "profile"
    ),
)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, )
@Composable
fun Home(navController: NavHostController) {

    val context = LocalContext.current
    val navController1 = rememberNavController()
    val navBackStackEntry by navController1.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val useRail = windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.COMPACT


    val manager = rememberPermissionManager(
        permissions = listOf(Manifest.permission.POST_NOTIFICATIONS)
    ) { result ->
        if (result.granted) {
            AiNotificationWorker.start(context)
            Log.d("Permission","Permission is granted")
        }
        else if(result.permanentlyDenied){
            Log.d("Permission","Permission is permanently denied")
        }
    }

    LaunchedEffect(Unit) {
        manager.request()
    }

    if (useRail) {
        Scaffold(
            containerColor = colorResource(R.color.black),
            topBar = {
                AppTopBar(currentRoute)
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AppNavigationRail(
                    currentRoute = currentRoute,
                    navController = navController1,
                    modifier = Modifier.fillMaxHeight()
                )
                NavHost(
                    navController = navController1,
                    startDestination = "apod",
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Cons.APOD) { Apod(navController) }
                    composable(Cons.NEOS) { Neos(navController) }
                    composable(Cons.EVENTS) { Events(navController) }
//                    composable(Cons.WEATHER) { Weather(navController) }
                    composable(Cons.PROFILE) { Profile(navController) }
                }
            }
        }
    } else {
        // Portrait : original NavigationBar at the bottom
        Scaffold(
            containerColor = colorResource(R.color.black),
            topBar = {
                AppTopBar(currentRoute)
            },
            bottomBar = {
                AppNavigationBar(
                    currentRoute = currentRoute,
                    navController = navController1
                )
            },
        ) { innerPadding ->
            NavHost(
                navController = navController1,
                startDestination = Cons.APOD,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Cons.APOD) { Apod(navController) }
                composable(Cons.NEOS) { Neos(navController) }
                composable(Cons.EVENTS) { Events(navController) }
//                composable(Cons.WEATHER) { Weather(navController) }
                composable(Cons.PROFILE) { Profile(navController) }
            }
        }
    }
}

@Composable
fun AppNavigationBar(
    currentRoute: String?,
    navController: NavHostController
) {
    NavigationBar(
        containerColor = colorResource(R.color.black),
    ) {
        items.forEach { item ->
            NavigationBarItem(
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colorResource(R.color.white),
                    selectedTextColor = colorResource(R.color.white)
                ),
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                label = {
                    CommonText(name = item.title, color = Color.White)
                },
                alwaysShowLabel = true,
                icon = {
                    BadgedBox(
                        badge = {
                            if (item.badgeCount != null) {
                                Badge { CommonText(name = item.badgeCount.toString()) }
                            } else if (item.hasNews) {
                                Badge()
                            }
                        }
                    ) {
                        Icon(
                            modifier = Modifier.height(25.dp),
                            tint = colorResource(R.color.app_black),
                            painter = painterResource(item.selectedIcon),
                            contentDescription = ""
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun AppNavigationRail(
    currentRoute: String?,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier,
        containerColor = colorResource(R.color.black),
    ) {
        items.forEach { item ->
            NavigationRailItem(
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = colorResource(R.color.white),
                    selectedTextColor = colorResource(R.color.white)
                ),
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                label = {
                    CommonText(item.title, color = Color.White)
                },
                alwaysShowLabel = true,
                icon = {
                    BadgedBox(
                        badge = {
                            if (item.badgeCount != null) {
                                Badge { CommonText(name = item.badgeCount.toString()) }
                            } else if (item.hasNews) {
                                Badge()
                            }
                        }
                    ) {
                        Icon(
                            modifier = Modifier.height(25.dp),
                            tint = colorResource(R.color.app_black),
                            painter = painterResource(item.selectedIcon),
                            contentDescription = ""
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun AppTopBar(route: String?){

    val date = helper.currentDate()
    when(route) {

        "apod" -> {
            topAppBar(
                title = "Picture of the Day",
                subtitle = date + " - NASA APOD"
            )
        }

        "neos" -> {
            topAppBar(
                title = "Near-Earth Objects",
                subtitle = "$date - asteroid tracker"
            )
        }

        "events" -> {
            topAppBar(
                title = "Earth Events",
                subtitle = "NASA EONET - Live Natural Events"
            )
        }

//        "weather" -> {
//            topAppBar(
//                title = "Space Weather",
//                subtitle = "$date - CCMC DONKI feed"
//            )
//        }

        "profile" -> {
            topAppBar(
                title = "Profile",
                subtitle = "Manage your account"
            )
        }
    }
}