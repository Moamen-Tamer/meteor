package com.met.meteor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.met.meteor.data.Mock
import com.met.meteor.ui.AppNav
import com.met.meteor.ui.theme.METeorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Mock.init(this)
        setContent {
            val appearance by Mock.appearance.collectAsState()

            val dark = when (appearance) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            METeorTheme(darkTheme = dark) {
                AppNav()
            }
        }
    }
}
