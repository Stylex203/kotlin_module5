package com.example.kotlin_module5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.kotlin_module5.task2.Task2Screen
import com.example.kotlin_module5.task1.Task1Screen
import com.example.kotlin_module5.ui.theme.Kotlin_module5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Kotlin_module5Theme() {
                Task1Screen()
            }
        }
    }
}