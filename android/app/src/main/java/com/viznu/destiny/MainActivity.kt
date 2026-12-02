package com.viznu.destiny

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import coil.Coil
import coil.ImageLoader
import com.viznu.destiny.navigation.DestinyNavHost
import com.viznu.destiny.permissions.DestinyNotificationMonitor
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.services.worker.WidgetRefreshWorker
import com.viznu.destiny.ui.theme.DestinyTheme
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Ensure Coil sends a compliant User-Agent so Wikimedia/Wikipedia images never 403
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .okHttpClient {
                    OkHttpClient.Builder()
                        .addInterceptor { chain ->
                            val request = chain.request().newBuilder()
                                .header("User-Agent", "DestinyTravelApp/1.0 (Android)")
                                .build()
                            chain.proceed(request)
                        }
                        .build()
                }
                .crossfade(true)
                .build()
        )

        // Schedule periodic widget data refresh (every 30 min) and live background notification monitor
        WidgetRefreshWorker.enqueue(this)
        PermissionManager.getInstance(applicationContext).syncNotificationChannels()
        DestinyNotificationMonitor.start(applicationContext)

        setContent {
            DestinyTheme {
                DestinyNavHost(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
