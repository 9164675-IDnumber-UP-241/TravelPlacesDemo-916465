package ua.opu.travelplacesdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.opu.travelplacesdemo.data.local.DatabaseProvider
import ua.opu.travelplacesdemo.data.repository.TaskRepository
import ua.opu.travelplacesdemo.navigation.AppNavigation
import ua.opu.travelplacesdemo.ui.theme.TravelPlacesDemoTheme
import ua.opu.travelplacesdemo.ui.viewmodel.TasksViewModel
import ua.opu.travelplacesdemo.ui.viewmodel.TasksViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = DatabaseProvider.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())

        setContent {
            TravelPlacesDemoTheme {
                val tasksViewModel: TasksViewModel = viewModel(
                    factory = TasksViewModelFactory(repository)
                )

                AppNavigation(
                    viewModel = tasksViewModel
                )
            }
        }
    }
}
