package edu.northeastern.a6_group6

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val stickerList = listOf(
    "ic_sticker_1" to R.drawable.ic_sticker_1,
    "ic_sticker_2" to R.drawable.ic_sticker_2,
    "ic_sticker_3" to R.drawable.ic_sticker_3,
)

@Composable
fun StickerScreen(
    username: String,
    stickerViewModel: StickerViewModel = viewModel()
) {
    val friendUsername by stickerViewModel.friendUsername.collectAsState()
    val selectedStickerId by stickerViewModel.selectedStickerId.collectAsState()
    val sentCounts by stickerViewModel.sentCounts.collectAsState()
    val receivedHistory by stickerViewModel.receivedHistory.collectAsState()
    val newStickerReceived by stickerViewModel.newStickerReceived.collectAsState()

    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Very hard to find this issue so here was the relevant solution:
    // https://stackoverflow.com/questions/68389802/how-to-clear-textfield-focus-when-closing-the-keyboard-and-prevent-two-back-pres?utm_source=chatgpt.com
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Request notification permission (https://developer.android.com/training/permissions/requesting)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Enable notifications to receive sticker alerts", Toast.LENGTH_LONG).show()
        }
    }

    // Using Unit to execute on initialization (https://stackoverflow.com/questions/78803084/launchedeffecttrue-vs-launchedeffectunit)
    // Note: we choose to display on every load since it makes testing easier
    LaunchedEffect(Unit) {
        // Create notification channel once (https://developer.android.com/develop/ui/views/notifications/channels)
        val channel = NotificationChannel(
            "sticker_channel",
            "Sticker Notifications",
            NotificationManager.IMPORTANCE_HIGH
        )
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

        // Check and request permission if needed
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            // IDE shows version error but the class uses latest, so we assume that
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Show notification when a sticker is received by listening to changes on the latest sticker
    // received
    LaunchedEffect(newStickerReceived) {
        newStickerReceived?.let { sticker ->
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            // By default, use a toast if permission is not granted
            if (!hasPermission) {
                Toast.makeText(context, "${sticker.sender} sent you a sticker!", Toast.LENGTH_LONG).show()
            } else {
                // Build and show notification with icon
                val notification = NotificationCompat.Builder(context, "sticker_channel")
                    .setContentTitle("New Sticker Received!")
                    .setContentText("${sticker.sender} sent you a sticker!")
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                    .setAutoCancel(true)
                    .build()

                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(sticker.timestamp.hashCode(), notification)
            }
            stickerViewModel.clearNewStickerEvent() // sticker processed and we can ignore
        }
    }

    // Main layout modifier that handles system bars and padding
    val mainModifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(16.dp)

    // Adaptive layout: Row for landscape, Column for portrait
    if (isLandscape) {
        Row(modifier = mainModifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Left Column (for sending stickers) - takes up half the width
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()), // Make it scrollable if content overflows
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Welcome, $username!", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(16.dp))
                SendStickerSection(
                    friendUsername = friendUsername,
                    onFriendUsernameChange = { stickerViewModel.onFriendUsernameChange(it) },
                    selectedStickerId = selectedStickerId,
                    onStickerSelected = { stickerViewModel.onStickerSelection(it) },
                    onSendClick = {
                        focusManager.clearFocus(force = true)
                        keyboardController?.hide()
                        stickerViewModel.onSendClick { resultMessage ->
                            Toast.makeText(context, resultMessage, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            // Right Column (for history and counts) - takes up the other half
            HistoryAndCountsSection(
                sentCounts = sentCounts,
                receivedHistory = receivedHistory,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        // Portrait layout (original design)
        Column(
            modifier = mainModifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Welcome, $username!", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            SendStickerSection(
                friendUsername = friendUsername,
                onFriendUsernameChange = { stickerViewModel.onFriendUsernameChange(it) },
                selectedStickerId = selectedStickerId,
                onStickerSelected = { stickerViewModel.onStickerSelection(it) },
                onSendClick = {
                    focusManager.clearFocus(force = true)
                    keyboardController?.hide()
                    stickerViewModel.onSendClick { resultMessage ->
                        Toast.makeText(context, resultMessage, Toast.LENGTH_SHORT).show()
                    }
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            HistoryAndCountsSection(sentCounts, receivedHistory)
        }
    }
}


@Composable
fun SendStickerSection(
    friendUsername: String,
    onFriendUsernameChange: (String) -> Unit,
    selectedStickerId: String?,
    onStickerSelected: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            value = friendUsername,
            onValueChange = onFriendUsernameChange,
            label = { Text("Friend's Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            stickerList.forEach { (id, resourceId) ->
                val isSelected = selectedStickerId == id
                Image(
                    painter = painterResource(id = resourceId),
                    contentDescription = "Sticker $id",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clickable { onStickerSelected(id) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onSendClick, modifier = Modifier.fillMaxWidth()) {
            Text("Send Sticker")
        }
    }
}

@Composable
fun HistoryAndCountsSection(
    sentCounts: Map<String, Long>,
    receivedHistory: List<StickerHistory>,
    modifier: Modifier = Modifier // Accept a modifier to be used in different layouts
) {
    // This Column now uses the passed-in modifier
    Column(modifier = modifier.fillMaxSize()) {
        Text("Stickers You've Sent", style = MaterialTheme.typography.titleLarge)
        if (sentCounts.isEmpty()) {
            Text("You haven't sent any stickers yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            Column {
                sentCounts.forEach { (stickerId, count) ->
                    val stickerName = stickerId.replace('_', ' ').replaceFirst("ic ", "")
                    Text("• $stickerName: $count times")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text("Stickers You've Received", style = MaterialTheme.typography.titleLarge)
        if (receivedHistory.isEmpty()){
            Text("Your history is empty.", style = MaterialTheme.typography.bodyMedium)
        } else {
            // LazyColumn is already the right choice for a scrollable list
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(receivedHistory) { historyItem ->
                    HistoryItem(historyItem)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}


@Composable
fun HistoryItem(history: StickerHistory) {
    val stickerResource = stickerList.find { it.first == history.stickerId }?.second

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (stickerResource != null) {
            Image(
                painter = painterResource(id = stickerResource),
                contentDescription = "Received sticker",
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = "From: ${history.sender}",
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatTimestamp(history.timestamp),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp == 0L) return "Sending..."
    val sdf = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    val date = Date(timestamp)
    return sdf.format(date)
}
