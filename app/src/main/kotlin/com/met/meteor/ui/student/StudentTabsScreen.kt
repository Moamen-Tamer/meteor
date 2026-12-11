package com.met.meteor.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.met.meteor.ui.common.MetBottomBar
import com.met.meteor.ui.studentNavItems
import com.met.meteor.ui.tasks.TasksScreen
import com.met.meteor.ui.theme.Met

@Composable
fun StudentTabsScreen(nav: NavHostController) {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = tab != 0) { tab = 0 }

    Column(
        Modifier
            .fillMaxSize()
            .background(Met.colors.background)
    ) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> TodayScreen(nav, onSwitchTab = { tab = it })
                1 -> TimetableScreen(nav)
                2 -> ProgressScreen(nav)
                3 -> TasksScreen(nav)
                else -> ProfileScreen(nav)
            }
        }

        MetBottomBar(
            current = tab,
            items = studentNavItems,
            onSelect = { tab = it }
        )
    }
}
