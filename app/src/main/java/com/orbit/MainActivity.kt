package com.orbit

import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.orbit.other.AppNavigation
import com.orbit.other.NetworkChange
import com.orbit.ui.theme.JetpackComposeArchiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val networkChange = NetworkChange()


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setSystemColor()

        setContent {
            JetpackComposeArchiTheme {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(color = colorResource(R.color.black))) {

                    AppNavigation()

                    if (!networkChange.isNetworkConnected.value) {
//                        NoInternet()
                    }
                }
            }
        }
    }

    /**
     * targetSdk 35+ forces edge-to-edge, so window.statusBarColor / navigationBarColor are ignored
     * on Android 15+. In landscape (3-button nav on the side) the system also draws a translucent
     * light "contrast" scrim over the nav bar, which is why it wasn't black.
     * SystemBarStyle.dark() keeps the bars black, uses light icons and turns that scrim off.
     */
    private fun setSystemColor() {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(networkChange,IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    override fun onStop() {
        unregisterReceiver(networkChange)
        super.onStop()
    }
}