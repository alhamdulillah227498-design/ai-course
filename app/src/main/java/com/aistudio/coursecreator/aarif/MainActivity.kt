package com.aistudio.coursecreator.aarif

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.aistudio.coursecreator.aarif.ui.CourseViewModel
import com.aistudio.coursecreator.aarif.ui.MainAppContainer
import com.aistudio.coursecreator.aarif.ui.theme.GlossyCoursesTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CourseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Default: Enable screenshot and screen recording prevention for security
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContent {
            val currentUser by viewModel.currentUser.collectAsState()

            // Dynamic rule: Admin has screen recording & screenshot permission, all regular users are blocked
            LaunchedEffect(currentUser) {
                if (currentUser?.isAdmin == true) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE
                    )
                }
            }

            GlossyCoursesTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}
