package com.fitspace.ar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fitspace.ar.navigation.FitSpaceNavGraph
import com.fitspace.ar.navigation.NavRoutes
import com.fitspace.ar.ui.theme.FitSpaceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitSpaceTheme {
                val navController = rememberNavController()

                // arsceneview 2.3.3's ARScene renders the camera feed on a SurfaceView
                // that sits BEHIND the entire Compose window — there's no TextureView/
                // surfaceType option at this version (that only exists on the newer
                // ARSceneView API). Any opaque pixel painted anywhere in this Compose
                // tree over that screen area hides the camera feed. So this root
                // Surface must go transparent specifically while the AR screen is
                // showing, and stay normal (opaque, themed) on every other screen.
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val isArScreen = currentBackStackEntry?.destination?.route == NavRoutes.AR_SCAN
                val backgroundColor = if (isArScreen) Color.Transparent else MaterialTheme.colorScheme.surface

                Surface(modifier = Modifier.fillMaxSize(), color = backgroundColor) {
                    FitSpaceNavGraph(navController = navController)
                }
            }
        }
    }
}