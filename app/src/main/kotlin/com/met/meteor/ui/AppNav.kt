package com.met.meteor.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Today
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.met.meteor.data.Mock
import com.met.meteor.ui.auth.LoginScreen
import com.met.meteor.ui.common.MetNavItem
import com.met.meteor.ui.pushed.AchievementsScreen
import com.met.meteor.ui.pushed.BadgesScreen
import com.met.meteor.ui.pushed.CoursesScreen
import com.met.meteor.ui.pushed.LeaderboardScreen
import com.met.meteor.ui.pushed.MarksScreen
import com.met.meteor.ui.pushed.NotificationsScreen
import com.met.meteor.ui.student.EditProfileScreen
import com.met.meteor.ui.student.LectureDetailScreen
import com.met.meteor.ui.student.StudentTabsScreen
import com.met.meteor.ui.students.PublicProfileScreen
import com.met.meteor.ui.students.StudentSearchScreen
import com.met.meteor.ui.tasks.TaskDetailScreen

object Routes {
    const val AUTH = "auth"
    const val STUDENT_TABS = "student-tabs"
    const val NOTIFICATIONS = "notifications"
    const val MARKS = "marks"
    const val COURSES = "courses"
    const val BADGES = "badges"
    const val ACHIEVEMENTS = "achievements"
    const val LEADERBOARD = "leaderboard"
    const val STUDENT_SEARCH = "student-search"
    const val EDIT_PROFILE = "edit-profile"
    const val TASK_DETAIL = "task/{taskId}"
    const val LECTURE_DETAIL = "lecture/{sessionId}"
    const val PUBLIC_PROFILE = "student/{studentId}"

    fun taskDetail(taskId: String) = "task/$taskId"
    fun lectureDetail(sessionId: String) = "lecture/$sessionId"
    fun publicProfile(studentId: String) = "student/$studentId"
}

val studentNavItems = listOf(
    MetNavItem(Icons.Outlined.Today, Icons.Filled.Today, "Today"),
    MetNavItem(Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth, "Timetable"),
    MetNavItem(Icons.AutoMirrored.Outlined.TrendingUp, Icons.AutoMirrored.Filled.TrendingUp, "Progress"),
    MetNavItem(Icons.AutoMirrored.Outlined.Assignment, Icons.AutoMirrored.Filled.Assignment, "Tasks"),
    MetNavItem(Icons.Outlined.Person, Icons.Filled.Person, "Profile")
)

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val signedIn by Mock.signedIn.collectAsState()
    val start = if (signedIn) Routes.STUDENT_TABS else Routes.AUTH

    LaunchedEffect(signedIn) {
        if (!signedIn) nav.restart(Routes.AUTH)
    }

    NavHost(
        navController = nav,
        startDestination = start,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable(Routes.AUTH) {
            LoginScreen(onSignedIn = { nav.restart(Routes.STUDENT_TABS) })
        }

        composable(Routes.STUDENT_TABS) { StudentTabsScreen(nav) }
        composable(Routes.NOTIFICATIONS) { NotificationsScreen(nav) }
        composable(Routes.MARKS) { MarksScreen(nav) }
        composable(Routes.COURSES) { CoursesScreen(nav) }
        composable(Routes.BADGES) { BadgesScreen(nav) }
        composable(Routes.ACHIEVEMENTS) { AchievementsScreen(nav) }
        composable(Routes.LEADERBOARD) { LeaderboardScreen(nav) }
        composable(Routes.STUDENT_SEARCH) { StudentSearchScreen(nav) }
        composable(Routes.EDIT_PROFILE) { EditProfileScreen(nav) }

        argScreen(Routes.TASK_DETAIL, "taskId") { TaskDetailScreen(nav, it[0]) }
        argScreen(Routes.LECTURE_DETAIL, "sessionId") { LectureDetailScreen(nav, it[0]) }
        argScreen(Routes.PUBLIC_PROFILE, "studentId") { PublicProfileScreen(nav, it[0]) }
    }
}

private fun NavHostController.restart(route: String) = navigate(route) {
    popUpTo(0) { inclusive = true }
}

private fun NavGraphBuilder.argScreen(
    route: String,
    vararg keys: String,
    content: @Composable (List<String>) -> Unit
) {
    composable(
        route,
        arguments = keys.map { key ->
            navArgument(key) {
                type = NavType.StringType
                defaultValue = ""
            }
        }
    ) { entry ->
        content(keys.map { entry.arguments?.getString(it).orEmpty() })
    }
}
