package edu.northeastern.a6_group6

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import edu.northeastern.a6_group6.ui.theme.A6Group6Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Set UI
        setContent {
            A6Group6Theme {
                // surface provide a background color
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // main screen show group name and a button for A6
                    HomeScreen(groupName = getString(R.string.group_name), onOpenA6Feature = {
                        startActivity(Intent(this, PokemonActivity::class.java))
                    })
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    groupName: String,
    onOpenA6Feature: () -> Unit
) {
    val context = LocalContext.current

    // center content
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            // display group name
            text = groupName,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        )

        // add some space between title and button
        Spacer(modifier = Modifier.height(24.dp))

        // button to open activity
        Button(onClick = onOpenA6Feature) {
            Text(text = context.getString(R.string.open_A6_feature))
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { context.startActivity(Intent(context, FirebaseActivity::class.java)) } ) {
            Text(text = stringResource(id = R.string.btn_firebase))
        }

        // about button
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = {context.startActivity(Intent(context, AboutActivity::class.java)) }
        ) {
            Text(text = stringResource(id = R.string.about))
        }
    }
}