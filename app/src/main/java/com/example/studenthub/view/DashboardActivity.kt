package com.example.studenthub.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.painterResource
import com.example.studenthub.R
import com.example.studenthub.repository.StudentRepoImpl
import com.example.studenthub.repository.UserRepoImpl
import com.example.studenthub.view.screens.HomeScreen
import com.example.studenthub.view.screens.MyBooksScreen
import com.example.studenthub.view.screens.ProfileScreen
import com.example.studenthub.viewModel.StudentViewModel
import com.example.studenthub.viewModel.UserViewModel

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DashboardBody() }
    }
}

@Composable
fun DashboardBody() {
    var currentTab by remember { mutableStateOf("Home") }
    val studentViewModel = remember { StudentViewModel(StudentRepoImpl()) }
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == "Home",
                    onClick = { currentTab = "Home" },
                    icon = { Icon(painterResource(R.drawable.baseline_home_24), "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentTab == "MyBooks",
                    onClick = { currentTab = "MyBooks" },
                    icon = { Icon(painterResource(R.drawable.baseline_book_24), "My Books") },
                    label = { Text("My Books") }
                )
                NavigationBarItem(
                    selected = currentTab == "Profile",
                    onClick = { currentTab = "Profile" },
                    icon = { Icon(painterResource(R.drawable.baseline_person_24), "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        when (currentTab) {
            "Home"    -> HomeScreen(padding = padding, viewModel = studentViewModel)
            "MyBooks" -> MyBooksScreen(padding = padding)
            "Profile" -> ProfileScreen(padding = padding, userViewModel = userViewModel)
        }
    }
}