package com.example.voicelockeddrive

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.*
import com.example.voicelockeddrive.ui.voice.VoiceScreen
import com.example.voicelockeddrive.ui.files.FilesScreen
import com.example.voicelockeddrive.ui.upload.UploadScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContent {
            val navController = rememberNavController()

            NavHost(navController, startDestination = "voice") {
                composable("voice") {
                    VoiceScreen(
                        onUnlocked = {
                            navController.navigate("files")
                        }
                    )
                }

                composable("files") {
                    FilesScreen(
                        onGoToUpload = {
                            navController.navigate("upload")
                        },
                        onLock = {
                            navController.navigate("voice") {
                                popUpTo("voice") { inclusive = true }
                            }
                        }
                    )
                }

                composable("upload") {
                    UploadScreen {
                        navController.popBackStack()
                    }
                }
            }
        }
    }
}