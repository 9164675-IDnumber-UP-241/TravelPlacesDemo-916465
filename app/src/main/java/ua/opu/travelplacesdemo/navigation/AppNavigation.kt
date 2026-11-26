package ua.opu.travelplacesdemo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ua.opu.travelplacesdemo.ui.screens.AddEditTaskScreen
import ua.opu.travelplacesdemo.ui.screens.TaskDetailsScreen
import ua.opu.travelplacesdemo.ui.screens.TasksListScreen
import ua.opu.travelplacesdemo.ui.viewmodel.TasksViewModel

object AppRoutes {
    const val TASKS_LIST = "tasks_list"
    const val TASK_ADD = "task_add"
    const val TASK_EDIT = "task_edit/{taskId}"
    const val TASK_DETAILS = "details/{taskId}"

    fun taskEdit(taskId: Int): String {
        return "task_edit/$taskId"
    }

    fun taskDetails(taskId: Int): String {
        return "details/$taskId"
    }
}

@Composable
fun AppNavigation(
    viewModel: TasksViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.TASKS_LIST
    ) {
        composable(route = AppRoutes.TASKS_LIST) {
            val uiState by viewModel.tasksListUiState.collectAsState()

            TasksListScreen(
                uiState = uiState,
                onAddClick = {
                    viewModel.prepareNewTask()
                    navController.navigate(AppRoutes.TASK_ADD)
                },
                onTaskClick = { taskId ->
                    navController.navigate(AppRoutes.taskDetails(taskId))
                }
            )
        }

        composable(route = AppRoutes.TASK_ADD) {
            val uiState by viewModel.addEditTaskUiState.collectAsState()

            AddEditTaskScreen(
                uiState = uiState,
                onTitleChange = viewModel::updateTitle,
                onDescriptionChange = viewModel::updateDescription,
                onPriorityChange = viewModel::updatePriority,
                onSaveClick = {
                    viewModel.saveTask()
                    navController.popBackStack(route = AppRoutes.TASKS_LIST, inclusive = false)
                },
                onCancelClick = {
                    navController.popBackStack(route = AppRoutes.TASKS_LIST, inclusive = false)
                }
            )
        }

        composable(
            route = AppRoutes.TASK_EDIT,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId")

            LaunchedEffect(taskId) {
                if (taskId != null) {
                    viewModel.prepareEditTask(taskId)
                }
            }

            val uiState by viewModel.addEditTaskUiState.collectAsState()

            AddEditTaskScreen(
                uiState = uiState,
                onTitleChange = viewModel::updateTitle,
                onDescriptionChange = viewModel::updateDescription,
                onPriorityChange = viewModel::updatePriority,
                onSaveClick = {
                    viewModel.saveTask()
                    navController.popBackStack(route = AppRoutes.TASKS_LIST, inclusive = false)
                },
                onCancelClick = {
                    navController.popBackStack(route = AppRoutes.TASKS_LIST, inclusive = false)
                }
            )
        }

        composable(
            route = AppRoutes.TASK_DETAILS,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId")

            LaunchedEffect(taskId) {
                if (taskId != null) {
                    viewModel.prepareDetails(taskId)
                }
            }

            val uiState by viewModel.taskDetailsUiState.collectAsState()

            TaskDetailsScreen(
                uiState = uiState,
                onBackClick = {
                    navController.popBackStack()
                },
                onEditClick = { id ->
                    navController.navigate(AppRoutes.taskEdit(id))
                },
                onDeleteClick = { id ->
                    viewModel.deleteTask(id)
                    navController.popBackStack(route = AppRoutes.TASKS_LIST, inclusive = false)
                },
                onToggleDoneClick = { id ->
                    viewModel.toggleDone(id)
                }
            )
        }
    }
}