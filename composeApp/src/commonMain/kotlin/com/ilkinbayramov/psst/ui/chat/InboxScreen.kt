package com.ilkinbayramov.psst.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilkinbayramov.psst.data.dto.Message
import com.ilkinbayramov.psst.data.repository.ChatRepository
import com.ilkinbayramov.psst.presentation.chat.InboxViewModel
import com.ilkinbayramov.psst.ui.theme.*
import com.ilkinbayramov.psst.localization.LocalAppStrings
import com.ilkinbayramov.psst.utils.TokenManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
        conversationId: String,
        otherUserId: String,
        conversationName: String?,
        onBackClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val actualConversationName = conversationName ?: strings.anonymousChat
    val viewModel = remember {
        InboxViewModel(
                conversationId,
                ChatRepository(),
                com.ilkinbayramov.psst.notification.createNotificationManager()
        )
    }
    val state by viewModel.uiState.collectAsState()
    var messageField by remember { mutableStateOf(TextFieldValue("")) }
    val messageText = messageField.text
    var showEmojiPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var isSendingReport by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var isUserBlocked by remember { mutableStateOf(false) }
    var currentUserId by remember { mutableStateOf<String?>(null) }
    val userRepository = remember { com.ilkinbayramov.psst.data.repository.UserRepository() }

    // Load userId on screen load
    LaunchedEffect(Unit) { currentUserId = TokenManager.getUserId() }

    // Hər 3 saniyədə yeni mesajları yüklə (real-time update)
    LaunchedEffect(conversationId) {
        while (true) {
            delay(3000)
            viewModel.loadMessages(showLoading = false)
        }
    }

    // Check if user is blocked on screen load
    LaunchedEffect(conversationId) {
        userRepository.getBlockedUsers().onSuccess { blockedUsers ->
            isUserBlocked = blockedUsers.any { it.conversationId == conversationId }
        }
    }

    // Block confirmation dialog
    if (showBlockDialog) {
        AlertDialog(
                onDismissRequest = { showBlockDialog = false },
                title = { Text(strings.blockUser, color = Color.White) },
                text = {
                    Text(
                            strings.blockUserConfirm,
                            color = Color.White
                    )
                },
                confirmButton = {
                    TextButton(
                            onClick = {
                                scope.launch {
                                    userRepository
                                            .blockUser(otherUserId, conversationId)
                                            .onSuccess {
                                                isUserBlocked = true
                                                showBlockDialog = false
                                            }
                                            .onFailure { error ->
                                                println("ERROR: Block failed: ${error.message}")
                                                error.printStackTrace()
                                                showBlockDialog = false
                                            }
                                }
                            }
                    ) { Text(strings.block, color = Color.Red, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { showBlockDialog = false }) {
                        Text(strings.cancel, color = Color.White)
                    }
                },
                containerColor = NinjaSurface
        )
    }

    if (showReportDialog) {
        ReportUserDialog(
                isSending = isSendingReport,
                onSubmit = { reason, details ->
                    scope.launch {
                        isSendingReport = true
                        val result =
                                userRepository.reportUser(
                                        otherUserId,
                                        reason,
                                        details,
                                        conversationId
                                )
                        isSendingReport = false
                        // Close either way: the snackbar sits behind the dialog
                        showReportDialog = false
                        snackbarHostState.showSnackbar(
                                if (result.isSuccess) strings.reportSent else strings.reportFailed
                        )
                    }
                },
                onDismiss = { if (!isSendingReport) showReportDialog = false }
        )
    }

    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            scope.launch { listState.animateScrollToItem(state.messages.size - 1) }
        }
    }

    if (showBottomSheet) {
        ChatOptionsBottomSheet(
                onDismiss = { showBottomSheet = false },
                onReport = {
                    showBottomSheet = false
                    showReportDialog = true
                },
                onBlock = {
                    showBottomSheet = false
                    showBlockDialog = true
                }
        )
    }

    Scaffold(
            containerColor = NinjaBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                        title = {
                            Text(
                                    text = actualConversationName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = strings.back,
                                        tint = Color.White
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { showBottomSheet = true }) {
                                Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Options",
                                        tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = NinjaSurface)
                )
            },
            bottomBar = {
                Surface(color = NinjaSurface, shadowElevation = 8.dp) {
                    if (isUserBlocked) {
                        // Show unblock button when user is blocked
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .navigationBarsPadding()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                    onClick = {
                                        scope.launch {
                                            userRepository
                                                    .unblock(conversationId)
                                                    .onSuccess {
                                                        println("DEBUG: Unblock successful")
                                                        isUserBlocked = false
                                                    }
                                                    .onFailure { error ->
                                                        println(
                                                                "ERROR: Unblock failed: ${error.message}"
                                                        )
                                                    }
                                        }
                                    },
                                    colors =
                                            ButtonDefaults.buttonColors(
                                                    containerColor = NinjaPrimary
                                            ),
                                    shape = RoundedCornerShape(24.dp)
                            ) { Text(strings.unblock, color = Color.White) }
                        }
                    } else {
                        // Normal message input
                        Column(modifier = Modifier.navigationBarsPadding()) {
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                    value = messageField,
                                    onValueChange = { messageField = it },
                                    placeholder = {
                                        Text(strings.typeMessage, color = NinjaTextSecondary)
                                    },
                                    modifier =
                                            Modifier.weight(1f).onFocusChanged {
                                                // Klaviatura açılanda emoji panelini bağla
                                                if (it.isFocused) showEmojiPicker = false
                                            },
                                    shape = RoundedCornerShape(24.dp),
                                    colors =
                                            OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = NinjaBackground,
                                                    unfocusedContainerColor = NinjaBackground,
                                                    cursorColor = NinjaPrimary,
                                                    focusedBorderColor = NinjaPrimary,
                                                    unfocusedBorderColor = Color.Transparent,
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                            )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Emoji button
                            IconButton(
                                    onClick = {
                                        if (showEmojiPicker) {
                                            showEmojiPicker = false
                                        } else {
                                            keyboardController?.hide()
                                            focusManager.clearFocus()
                                            showEmojiPicker = true
                                        }
                                    }
                            ) {
                                Icon(
                                        imageVector =
                                                if (showEmojiPicker) Icons.Default.Keyboard
                                                else Icons.Default.EmojiEmotions,
                                        contentDescription = "Emoji",
                                        tint =
                                                if (showEmojiPicker) NinjaPrimary
                                                else NinjaTextSecondary
                                )
                            }

                            // Send button
                            IconButton(
                                    onClick = {
                                        if (messageText.isNotBlank()) {
                                            viewModel.sendMessage(messageText)
                                            messageField = TextFieldValue("")
                                        }
                                    },
                                    enabled = messageText.isNotBlank() && !state.isSending
                            ) {
                                Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send",
                                        tint =
                                                if (messageText.isNotBlank()) NinjaPrimary
                                                else NinjaTextSecondary
                                )
                            }
                        }

                        if (showEmojiPicker) {
                            EmojiPicker(
                                    onEmojiSelected = { emoji ->
                                        // Emojini kursorun olduğu yerə əlavə et
                                        val text = messageField.text
                                        val start = messageField.selection.min.coerceIn(0, text.length)
                                        val end = messageField.selection.max.coerceIn(0, text.length)
                                        val newText = text.replaceRange(start, end, emoji)
                                        messageField =
                                                TextFieldValue(
                                                        text = newText,
                                                        selection = TextRange(start + emoji.length)
                                                )
                                    }
                            )
                        }
                        }
                    }
                }
            }
    ) { padding ->
        if (state.isLoading) {
            Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = NinjaPrimary) }
        } else {
            LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.messages) { message ->
                    MessageBubble(
                            message = message,
                            isOwnMessage = message.senderId == currentUserId
                    )
                }
            }
        }
    }
}

@OptIn(kotlin.time.ExperimentalTime::class)
@Composable
private fun MessageBubble(message: Message, isOwnMessage: Boolean) {
    // Format timestamp using kotlinx-datetime
    val instant = Instant.fromEpochMilliseconds(message.timestamp)
    val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val timeText =
            "${localDateTime.hour.toString().padStart(2, '0')}:${localDateTime.minute.toString().padStart(2, '0')}"

    Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isOwnMessage) Arrangement.End else Arrangement.Start
    ) {
        Surface(
                shape =
                        RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isOwnMessage) 16.dp else 4.dp,
                                bottomEnd = if (isOwnMessage) 4.dp else 16.dp
                        ),
                color = if (isOwnMessage) NinjaPrimary else NinjaSurface,
                modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Bottom) {
                Text(
                        text = message.content,
                        color = Color.White,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f, fill = false)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                        text = timeText,
                        color =
                                if (isOwnMessage) Color.White.copy(alpha = 0.7f)
                                else NinjaTextSecondary,
                        fontSize = 11.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatOptionsBottomSheet(
        onDismiss: () -> Unit,
        onReport: () -> Unit,
        onBlock: () -> Unit
) {
    val strings = LocalAppStrings.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = NinjaSurface) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            // Report option
            TextButton(onClick = onReport, modifier = Modifier.fillMaxWidth()) {
                Text(strings.reportUser, color = Color.White, fontSize = 16.sp)
            }

            // Block option
            TextButton(onClick = onBlock, modifier = Modifier.fillMaxWidth()) {
                Text(strings.block, color = Color.Red, fontSize = 16.sp)
            }
        }
    }
}
