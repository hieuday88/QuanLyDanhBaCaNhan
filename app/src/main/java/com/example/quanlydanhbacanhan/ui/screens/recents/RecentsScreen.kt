package com.example.quanlydanhbacanhan.ui.screens.recents

import android.Manifest
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.data.local.entity.RecentInteraction
import com.example.quanlydanhbacanhan.ui.components.ContactAvatar
import com.example.quanlydanhbacanhan.ui.components.ContactSearchField
import com.example.quanlydanhbacanhan.ui.components.EmptyContactState
import com.example.quanlydanhbacanhan.ui.components.SmsComposerDialog
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme
import com.example.quanlydanhbacanhan.utils.IntentUtils
import kotlinx.coroutines.launch

@Composable
fun RecentsScreen(
    onNavigateToAddContact: (String) -> Unit,
    onNavigateToContactDetail: (Int) -> Unit,
    viewModel: RecentContactsViewModel = hiltViewModel()
) {
    val recentContacts by viewModel.recentContacts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    RecentsScreenContent(
        recentContacts = recentContacts,
        searchQuery = searchQuery,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onNavigateToAddContact = onNavigateToAddContact,
        onNavigateToContactDetail = onNavigateToContactDetail,
        onRecordInteraction = viewModel::recordInteraction,
        onRemoveFromRecents = viewModel::removeFromRecents
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecentsScreenContent(
    recentContacts: List<RecentInteraction>,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onNavigateToAddContact: (String) -> Unit,
    onNavigateToContactDetail: (Int) -> Unit,
    onRecordInteraction: (RecentInteraction, String) -> Unit,
    onRemoveFromRecents: (RecentInteraction) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var pendingCallNumber by remember { mutableStateOf<String?>(null) }
    var pendingSmsInteraction by remember { mutableStateOf<RecentInteraction?>(null) }
    var smsInteraction by remember { mutableStateOf<RecentInteraction?>(null) }
    var smsMessage by remember { mutableStateOf("") }
    var expandedMenuKey by remember { mutableStateOf<String?>(null) }

    val callFailedMsg = stringResource(R.string.action_call_failed)
    val callPermissionMsg = stringResource(R.string.action_permission_required_call)
    val smsDefaultMsg = stringResource(R.string.sms_default_message)
    val smsPermissionRequiredMsg = stringResource(R.string.action_permission_required_sms)
    val smsSentMsg = stringResource(R.string.action_sms_sent)
    val smsFailedMsg = stringResource(R.string.action_sms_failed)

    val callPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            val number = pendingCallNumber
            pendingCallNumber = null
            if (number.isNullOrBlank()) return@rememberLauncherForActivityResult

            if (!granted) {
                scope.launch { snackbarHostState.showSnackbar(callPermissionMsg) }
            } else if (!IntentUtils.dialPhoneNumber(context = context, phoneNumber = number)) {
                scope.launch { snackbarHostState.showSnackbar(callFailedMsg) }
            }
        }

    val smsPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            val interaction = pendingSmsInteraction
            pendingSmsInteraction = null
            if (granted && interaction != null) {
                smsInteraction = interaction
                smsMessage = smsDefaultMsg
            } else if (interaction != null) {
                scope.launch { snackbarHostState.showSnackbar(smsPermissionRequiredMsg) }
            }
        }

    fun requestOrDial(phoneNumber: String) {
        val number = phoneNumber.trim()
        if (number.isBlank()) return

        if (!IntentUtils.hasCallPermission(context)) {
            pendingCallNumber = number
            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        } else if (!IntentUtils.dialPhoneNumber(context, number)) {
            scope.launch { snackbarHostState.showSnackbar(callFailedMsg) }
        }
    }

    fun openSmsComposer(interaction: RecentInteraction) {
        if (!IntentUtils.hasSmsPermission(context)) {
            pendingSmsInteraction = interaction
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        } else {
            smsInteraction = interaction
            smsMessage = smsDefaultMsg
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 920.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.recents_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    ContactSearchField(
                        query = searchQuery,
                        placeholder = stringResource(R.string.recents_search_placeholder),
                        onQueryChange = onSearchQueryChanged
                    )
                }

                if (recentContacts.isEmpty()) {
                    item {
                        EmptyContactState(
                            title = stringResource(R.string.recents_empty_title),
                            message = stringResource(R.string.recents_empty_message),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    items(
                        recentContacts,
                        key = { recentContact ->
                            recentContact.contactId?.toString()
                                ?: "phone:${recentContact.phoneNumber}"
                        }
                    ) { recentContact ->
                        val key =
                            recentContact.contactId?.toString()
                                ?: "phone:${recentContact.phoneNumber}"

                        RecentContactCard(
                            recentContact = recentContact,
                            onClick =
                                recentContact.contactId?.let { contactId ->
                                    { onNavigateToContactDetail(contactId) }
                                },
                            onLongPress = { expandedMenuKey = key },
                            menuExpanded = expandedMenuKey == key,
                            onDismissMenu = { expandedMenuKey = null },
                            onAddContact = {
                                expandedMenuKey = null
                                onNavigateToAddContact(recentContact.phoneNumber)
                            },
                            onCall = {
                                expandedMenuKey = null
                                onRecordInteraction(recentContact, "CALL")
                                requestOrDial(recentContact.phoneNumber)
                            },
                            onSms = {
                                expandedMenuKey = null
                                openSmsComposer(recentContact)
                            },
                            onRemove = {
                                expandedMenuKey = null
                                onRemoveFromRecents(recentContact)
                            }
                        )
                    }
                }
            }
        }
    }

    smsInteraction?.let { interaction ->
        SmsComposerDialog(
            contactName =
                interaction.name
                    .takeIf { it.isNotBlank() && !it.equals(interaction.phoneNumber, ignoreCase = true) }
                    ?: interaction.phoneNumber,
            phoneNumber = interaction.phoneNumber,
            message = smsMessage,
            onMessageChange = { smsMessage = it },
            onDismiss = { smsInteraction = null },
            onSend = {
                val sent = IntentUtils.sendSMSDirect(context, interaction.phoneNumber, smsMessage)
                scope.launch {
                    snackbarHostState.showSnackbar(if (sent) smsSentMsg else smsFailedMsg)
                }
                if (sent) {
                    onRecordInteraction(interaction, "SMS")
                    smsInteraction = null
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecentContactCard(
    recentContact: RecentInteraction,
    onClick: (() -> Unit)?,
    onLongPress: () -> Unit,
    menuExpanded: Boolean,
    onDismissMenu: () -> Unit,
    onAddContact: () -> Unit,
    onCall: () -> Unit,
    onSms: () -> Unit,
    onRemove: () -> Unit
) {
    val relativeTime =
        DateUtils.getRelativeTimeSpanString(
            recentContact.lastInteractedAt,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString()

    val hasRealName =
        recentContact.contactId != null &&
            recentContact.name.isNotBlank() &&
            !recentContact.name.equals(recentContact.phoneNumber, ignoreCase = true)

    val displayTitle = if (hasRealName) recentContact.name else recentContact.phoneNumber
    val cardShape = RoundedCornerShape(20.dp)

    Box {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = cardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Box(
                modifier =
                    Modifier
                        .clip(cardShape)
                        .combinedClickable(
                            onClick = { onClick?.invoke() },
                            onLongClick = onLongPress
                        )
            ) {
                RecentContactCardContent(
                    title = displayTitle,
                    avatarName = displayTitle,
                    avatarUri = recentContact.avatarUri,
                    relativeTime = relativeTime
                )
            }
        }

        DropdownMenu(expanded = menuExpanded, onDismissRequest = onDismissMenu) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.recents_action_add_contact)) },
                onClick = onAddContact,
                enabled = recentContact.contactId == null
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.contact_action_call)) },
                onClick = onCall
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.contact_action_sms)) },
                onClick = onSms
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.recents_action_remove)) },
                onClick = onRemove
            )
        }
    }
}

@Composable
private fun RecentContactCardContent(
    title: String,
    avatarName: String,
    avatarUri: String?,
    relativeTime: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ContactAvatar(name = avatarName, avatarUri = avatarUri, size = 44.dp)

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Text(text = relativeTime, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun RecentsScreenPreview() {
    QuanLyDanhBaCaNhanTheme(darkTheme = false, dynamicColor = false) {
        RecentsScreenContent(
            recentContacts =
                listOf(
                    RecentInteraction(
                        contactId = 1,
                        name = "Nguyen Minh Anh",
                        phone = "0912345678",
                        email = "minhanh@example.com",
                        isFavorite = true,
                        lastInteractedAt = System.currentTimeMillis() - 5 * 60 * 1000L
                    ),
                    RecentInteraction(
                        contactId = null,
                        name = "0900000000",
                        phone = "0900000000",
                        email = "",
                        isFavorite = false,
                        lastInteractedAt = System.currentTimeMillis() - 2 * 60 * 1000L
                    )
                ),
            searchQuery = "",
            onSearchQueryChanged = {},
            onNavigateToAddContact = {},
            onNavigateToContactDetail = {},
            onRecordInteraction = { _, _ -> },
            onRemoveFromRecents = {}
        )
    }
}
