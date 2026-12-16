package kz.student.myday

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kz.student.myday.ui.HabitsScreen
import kz.student.myday.ui.HabitsViewModel
import kz.student.myday.ui.HomeScreen
import kz.student.myday.ui.HomeViewModel
import kz.student.myday.ui.NotesScreen
import kz.student.myday.ui.NotesViewModel
import kz.student.myday.ui.TasksScreen
import kz.student.myday.ui.TasksViewModel

/** Вкладки нижнего меню: адрес экрана, подпись и значок. */
private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Главная", Icons.Default.Home),
    TASKS("tasks", "Дела", Icons.Default.Checklist),
    HABITS("habits", "Привычки", Icons.Default.Repeat),
    NOTES("notes", "Фото", Icons.Default.PhotoCamera)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MyDayApp()
            }
        }
    }
}

@Composable
private fun MyDayApp() {
    val nav = rememberNavController()

    // ViewModel создаются здесь, чтобы «Главная» видела те же данные, что и экраны «Дела» и «Привычки»
    val homeVm: HomeViewModel = viewModel()
    val tasksVm: TasksViewModel = viewModel()
    val habitsVm: HabitsViewModel = viewModel()
    val notesVm: NotesViewModel = viewModel()

    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                // не копим экраны в стеке при переключении вкладок
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            NavHost(navController = nav, startDestination = Tab.HOME.route) {
                composable(Tab.HOME.route) { HomeScreen(homeVm, tasksVm, habitsVm) }
                composable(Tab.TASKS.route) { TasksScreen(tasksVm) }
                composable(Tab.HABITS.route) { HabitsScreen(habitsVm) }
                composable(Tab.NOTES.route) { NotesScreen(notesVm) }
            }
        }
    }
}
