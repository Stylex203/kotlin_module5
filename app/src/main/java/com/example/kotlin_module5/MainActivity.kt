package com.example.kotlin_module5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kotlin_module5.ui.theme.Kotlin_module5Theme
import kotlinx.coroutines.sync.Mutex
import java.nio.file.WatchEvent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Kotlin_module5Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HelloUser(
                        name = "Владимир",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Composable
fun HelloUser(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Привет, я $name",
        modifier = modifier
    )

    //Spacer(modifier = Modifier.height(20.dp))

    Column(
        modifier = modifier
    ) {
        Text(
            text = "Hi my Developer $name",
            modifier = modifier
        )

        Text(
            text = "Good luck, have fun",
            modifier = modifier
        )

        Text(
            text = "Good luck, have fun",
            //modifier = modifier
        )
    }
}