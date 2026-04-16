package edu.northeastern.a6_group6
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import edu.northeastern.a6_group6.ui.theme.A6Group6Theme

class AboutActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A6Group6Theme {
                Scaffold(topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text(text = stringResource(R.string.about_title)) },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors()
                    )
                }
                ) { innerPadding -> AboutScreenContent(modifier = androidx.compose.ui.Modifier.padding(innerPadding))}
            }
        }
    }

}

@Composable
fun AboutScreenContent(modifier: Modifier = Modifier) {
    val groupName = stringResource(id = R.string.group_name)
    val members = listOf(
        stringResource(R.string.member_matej),
        stringResource(R.string.member_william),
        stringResource(R.string.member_abulamu)
    )

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = stringResource(R.string.about_group_label),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = groupName,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.about_members_label),
            style = MaterialTheme.typography.headlineSmall
        )
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(members) { name -> Text(text="$name", style = MaterialTheme.typography.bodyLarge)}
        }
    }
}