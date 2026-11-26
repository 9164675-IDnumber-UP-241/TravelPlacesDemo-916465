package ua.opu.travelplacesdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.opu.travelplacesdemo.navigation.AppNavigation
import ua.opu.travelplacesdemo.ui.theme.TravelPlacesDemoTheme
import ua.opu.travelplacesdemo.ui.viewmodel.TasksViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TravelPlacesDemoTheme {
                val tasksViewModel: TasksViewModel = viewModel()

                AppNavigation(
                    viewModel = tasksViewModel
                )
            }
        }
    }
}
