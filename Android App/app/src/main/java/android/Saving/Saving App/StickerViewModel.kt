package edu.northeastern.a6_group6

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// Data class to hold the sticker history information in a structured way
data class StickerHistory(
    val historyId: String = "",
    val sender: String = "",
    val stickerId: String = "",
    val timestamp: Long = 0L
)

class StickerViewModel(
    // SavedStateHandle is used to retrieve the username passed during navigation
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Holds the username of the friend to send a sticker to
    private val _friendUsername = MutableStateFlow("")
    val friendUsername = _friendUsername.asStateFlow()

    // Holds the ID of the currently selected sticker (e.g., "ic_sticker_1")
    private val _selectedStickerId = MutableStateFlow<String?>(null)
    val selectedStickerId = _selectedStickerId.asStateFlow()

    // Holds the list of stickers received by the current user
    private val _receivedHistory = MutableStateFlow<List<StickerHistory>>(emptyList())
    val receivedHistory = _receivedHistory.asStateFlow()

    // Holds the counts of stickers sent by the current user
    private val _sentCounts = MutableStateFlow<Map<String, Long>>(emptyMap())
    val sentCounts = _sentCounts.asStateFlow()

    // Notify when a new sticker is received (for triggering toast)
    private val _newStickerReceived = MutableStateFlow<StickerHistory?>(null)
    val newStickerReceived = _newStickerReceived.asStateFlow()

    // Retrieve the currently logged-in user's name from navigation arguments
    private val currentUsername: String = savedStateHandle.get<String>("username")!!
    private val db = Firebase.database
    private val usersRef = db.getReference("users")
    private val currentUserHistoryRef = usersRef.child(currentUsername).child("history")
    private val currentUserSentCountRef = usersRef.child(currentUsername).child("sentCount")

    // Listener to get real-time updates for sticker history
    private var historyListener: ValueEventListener? = null
    // Track if this is the first load to avoid showing toast for existing history
    private var isFirstHistoryLoad = true

    init {
        listenToHistory()
        listenToSentCounts()
    }

    fun onFriendUsernameChange(newUsername: String) {
        _friendUsername.value = newUsername
    }

    fun onStickerSelection(stickerId: String) {
        _selectedStickerId.value = stickerId
    }

    fun clearNewStickerEvent() {
        _newStickerReceived.value = null
    }

    fun onSendClick(onResult: (String) -> Unit) {
        val friend = _friendUsername.value.trim()
        val sticker = _selectedStickerId.value

        if (friend.isEmpty() || sticker == null) {
            onResult("Please enter a friend's username and select a sticker.")
            return
        }

        if (friend == currentUsername) {
            onResult("You cannot send a sticker to yourself.")
            return
        }

        // Launch the background task
        viewModelScope.launch {
            try {
                val friendSnapshot = usersRef.child(friend).get().await()

                if (!friendSnapshot.exists()) {
                    // If user not found, call onResult from here and stop
                    onResult("User '$friend' not found.")
                } else {

                    // Create a new history entry for the receiver
                    val historyRef = usersRef.child(friend).child("history").push()
                    val newHistory = mapOf(
                        "sender" to currentUsername,
                        "stickerId" to sticker,
                        "timestamp" to ServerValue.TIMESTAMP
                    )
                    historyRef.setValue(newHistory)

                    // Increment the sender's sentCount for this sticker
                    val senderStickerCountRef = currentUserSentCountRef.child(sticker)
                    senderStickerCountRef.setValue(ServerValue.increment(1))

                    // Reset inputs and give success feedback
                    _friendUsername.value = ""
                    _selectedStickerId.value = null
                    onResult("Sticker sent to $friend!")
                }
            } catch (e: Exception) {
                // Handle any exceptions during the database call
                onResult("An error occurred: ${e.message}")
            }
        }
    }


    private fun listenToHistory() {
        historyListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val historyList = snapshot.children.mapNotNull {
                    it.getValue(StickerHistory::class.java)?.copy(historyId = it.key!!)
                }.sortedByDescending { it.timestamp }
                
                // Detect if a new sticker was received (not on initial load)
                if (!isFirstHistoryLoad && historyList.isNotEmpty()) {
                    val latestSticker = historyList.first()
                    val previousLatest = _receivedHistory.value.firstOrNull()
                    
                    // Firebase calls onDataChange if an app is returned to the main view.
                    // This should not trigger a notification. Since we use a listener in the
                    // StickerScreen page to detect if a new sticker was updated (received), we
                    // only update the value below if there is a legitimate change
                    if (previousLatest == null || latestSticker.historyId != previousLatest.historyId) {
                        _newStickerReceived.value = latestSticker
                    }
                }
                
                _receivedHistory.value = historyList

                if (isFirstHistoryLoad) {
                    isFirstHistoryLoad = false
                }
            }
            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        }
        currentUserHistoryRef.addValueEventListener(historyListener!!)
    }

    private fun listenToSentCounts() {
        currentUserSentCountRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val counts = snapshot.children.associate {
                    it.key!! to (it.value as Long)
                }
                _sentCounts.value = counts
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })
    }

    // Clean up the listener when the ViewModel is destroyed to prevent memory leaks
    override fun onCleared() {
        super.onCleared()
        historyListener?.let { currentUserHistoryRef.removeEventListener(it) }
    }
}
