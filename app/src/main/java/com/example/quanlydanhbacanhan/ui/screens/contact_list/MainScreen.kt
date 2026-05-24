package com.example.quanlydanhbacanhan.ui.screens.contact_list

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.ui.components.AlphabetIndexBar
import com.example.quanlydanhbacanhan.ui.components.ContactDataRow
import com.example.quanlydanhbacanhan.ui.components.ContactHeaderRow
import com.example.quanlydanhbacanhan.ui.components.ContactListShimmer
import com.example.quanlydanhbacanhan.ui.components.ContactList
import com.example.quanlydanhbacanhan.ui.components.ContactListRow
import com.example.quanlydanhbacanhan.ui.components.ContactSearchField
import com.example.quanlydanhbacanhan.ui.components.EmptyContactState
import com.example.quanlydanhbacanhan.ui.components.SmsComposerDialog
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme
import com.example.quanlydanhbacanhan.utils.IntentUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNavigateToAddContact: () -> Unit,
    onNavigateToContactDetail: (Int) -> Unit,
    viewModel: ContactListViewModel = hiltViewModel()
) {
    val contacts by viewModel.contacts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    MainScreenUi(
        contacts = contacts,
        searchQuery = searchQuery,
        isLoading = isLoading,
        onNavigateToAddContact = onNavigateToAddContact,
        onNavigateToContactDetail = onNavigateToContactDetail,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onToggleFavorite = viewModel::onToggleFavorite,
        onDeleteContact = viewModel::onDeleteContact,
        onRecordInteraction = viewModel::recordInteraction,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun MainScreenUi(
    contacts: List<Contact>,
    searchQuery: String,
    isLoading: Boolean,
    onNavigateToAddContact: () -> Unit,
    onNavigateToContactDetail: (Int) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onToggleFavorite: (Int, Boolean) -> Unit,
    onDeleteContact: (Contact) -> Unit,
    onRecordInteraction: (Int, String) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val callFailedMsg = stringResource(R.string.action_call_failed)
    val smsDefaultMsg = stringResource(R.string.sms_default_message)
    val smsPermissionRequiredMsg = stringResource(R.string.action_permission_required_sms)
    val emailFailedMsg = stringResource(R.string.action_email_failed)
    val contactDeletedMsg = stringResource(R.string.main_contact_deleted)
    val smsSentMsg = stringResource(R.string.action_sms_sent)
    val smsFailedMsg = stringResource(R.string.action_sms_failed)

    var actionMenuContact by remember { mutableStateOf<Contact?>(null) }
    var pendingCall by remember { mutableStateOf<Contact?>(null) }
    var pendingSms by remember { mutableStateOf<Contact?>(null) }
    var smsContact by remember { mutableStateOf<Contact?>(null) }
    var smsMessage by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    val sortedContacts = remember(contacts) {
        contacts.sortedWith(
            compareByDescending<Contact> { it.isFavorite }
                .thenBy { it.name.trim().lowercase() }
                .thenBy { it.id }
        )
    }

    val sectioned = remember(sortedContacts) { buildSectionedContacts(sortedContacts) }

    val showAlphabetIndexBar = searchQuery.isBlank() && sortedContacts.isNotEmpty()

    val callPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val contact = pendingCall
            pendingCall = null
            if (granted && contact != null) {
                if (!IntentUtils.dialPhoneNumber(context, contact.phoneNumber)) {
                    scope.launch {
                        snackbarHostState.showSnackbar(callFailedMsg)
                    }
                }
            }
        }

    val smsPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val contact = pendingSms
            pendingSms = null
            if (granted && contact != null) {
                smsContact = contact
                smsMessage = smsDefaultMsg
            } else if (contact != null) {
                scope.launch {
                    snackbarHostState.showSnackbar(smsPermissionRequiredMsg)
                }
            }
        }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding) // Giữ nguyên để tránh bị đè dưới status bar
                    .widthIn(max = 920.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.main_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            ContactSearchField(
                query = searchQuery,
                placeholder = stringResource(R.string.main_search_placeholder),
                onQueryChange = onSearchQueryChanged
            )

             if (isLoading) {
                 ContactListShimmer(modifier = Modifier.weight(1f))
             } else if (contacts.isEmpty()) {
                 EmptyContactState(
                     title =
                         stringResource(
                             if (searchQuery.isBlank()) {
                                 R.string.main_empty_no_contacts_title
                             } else {
                                 R.string.main_empty_no_results_title
                             }
                         ),
                     message =
                         stringResource(
                             if (searchQuery.isBlank()) {
                                 R.string.main_empty_no_contacts_message
                             } else {
                                 R.string.main_empty_no_results_message
                             }
                         ),
                     modifier = Modifier.fillMaxWidth()
                 )
             } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    ContactList(
                        rows = sectioned.rows,
                        state = listState,
                        modifier = Modifier.padding(end = if (showAlphabetIndexBar) 36.dp else 0.dp),
                        onContactClick = { onNavigateToContactDetail(it.id) },
                        onContactLongPress = { actionMenuContact = it },
                        onToggleFavorite = { contact, isFavorite ->
                            onToggleFavorite(contact.id, isFavorite)
                        },
                        actionMenuContact = actionMenuContact,
                        onDismissActionMenu = { actionMenuContact = null },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCallAction = { contact ->
                            actionMenuContact = null
                            onRecordInteraction(contact.id, "CALL")
                            when {
                                !IntentUtils.hasCallPermission(context) -> {
                                    pendingCall = contact
                                    callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                                }
                                !IntentUtils.dialPhoneNumber(context, contact.phoneNumber) -> {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(callFailedMsg)
                                    }
                                }
                            }
                        },
                        onSmsAction = { contact ->
                            actionMenuContact = null
                            when {
                                !IntentUtils.hasSmsPermission(context) -> {
                                    pendingSms = contact
                                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                                }
                                else -> {
                                    smsContact = contact
                                    smsMessage = smsDefaultMsg
                                }
                            }
                        },
                        onEmailAction = { contact ->
                            actionMenuContact = null
                            if (contact.email.isBlank()) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(context.getString(R.string.validation_email_invalid))
                                }
                            } else {
                                val sent = IntentUtils.sendEmail(context, contact.email)
                                if (sent) {
                                    onRecordInteraction(contact.id, "EMAIL")
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(emailFailedMsg)
                                    }
                                }
                            }
                        },
                        onDeleteAction = { contact ->
                            actionMenuContact = null
                            onDeleteContact(contact)
                            scope.launch {
                                snackbarHostState.showSnackbar(contactDeletedMsg)
                            }
                        },
                        contentPadding = PaddingValues(bottom = 96.dp)
                    )

                    if (showAlphabetIndexBar) {
                        AlphabetIndexBar(
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.CenterEnd)
                                .padding(end = 1.dp),
                            indexItems = sectioned.indexItems,
                            onLetterSelected = { letter ->
                                val targetIndex = sectioned.indexToRowIndex[letter] ?: 0
                                scope.launch {
                                    listState.scrollToItem(targetIndex)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    smsContact?.let { contact ->
        SmsComposerDialog(
            contactName = contact.name,
            phoneNumber = contact.phoneNumber,
            message = smsMessage,
            onMessageChange = { smsMessage = it },
            onDismiss = { smsContact = null },
            onSend = {
                val sent = IntentUtils.sendSMSDirect(context, contact.phoneNumber, smsMessage)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (sent) smsSentMsg else smsFailedMsg
                    )
                }
                if (sent) {
                    onRecordInteraction(contact.id, "SMS")
                    smsContact = null
                }
            }
        )
    }
}

private data class SectionedContacts(
    val rows: List<ContactListRow>,
    val indexItems: List<Char>,
    val indexToRowIndex: Map<Char, Int>
)

private fun buildSectionedContacts(contacts: List<Contact>): SectionedContacts {
    val favorites = contacts.filter { it.isFavorite }
    val nonFavorites = contacts.filterNot { it.isFavorite }

    val letterGroups = LinkedHashMap<Char, MutableList<Contact>>()
    val otherGroup = mutableListOf<Contact>()

    nonFavorites.forEach { contact ->
        val key = sectionKey(contact.name)
        if (key == '#') {
            otherGroup.add(contact)
        } else {
            letterGroups.getOrPut(key) { mutableListOf() }.add(contact)
        }
    }

    val rows = mutableListOf<ContactListRow>()
    val indexItems = mutableListOf('★')
    val indexToRowIndex = LinkedHashMap<Char, Int>()

    if (favorites.isNotEmpty()) {
        indexToRowIndex['★'] = rows.size
        rows.add(ContactHeaderRow("★"))
        favorites.forEach { rows.add(ContactDataRow(it)) }
    } else {
        indexToRowIndex['★'] = 0
    }

    val letterKeys = letterGroups.keys.toList().sorted()
    if (letterKeys.isNotEmpty()) {
        indexItems.addAll(letterKeys)
        letterKeys.forEach { key ->
            indexToRowIndex[key] = rows.size
            rows.add(ContactHeaderRow(key.toString()))
            letterGroups[key]?.forEach { rows.add(ContactDataRow(it)) }
        }
    }

    if (otherGroup.isNotEmpty()) {
        indexItems.add('#')
        indexToRowIndex['#'] = rows.size
        rows.add(ContactHeaderRow("#"))
        otherGroup.forEach { rows.add(ContactDataRow(it)) }
    }

    return SectionedContacts(
        rows = rows,
        indexItems = indexItems,
        indexToRowIndex = indexToRowIndex
    )
}

private fun sectionKey(name: String): Char {
    val first = name.trim().firstOrNull()?.uppercaseChar() ?: return '#'
    return if (first in 'A'..'Z') first else '#'
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun MainScreenPreview() {
    QuanLyDanhBaCaNhanTheme(darkTheme = false, dynamicColor = false) {
        MainScreenUi(
            contacts =
                listOf(
                    Contact(
                        id = 1,
                        name = "Nguyen Minh Anh",
                        phone = "0912345678", // Fixed: phoneNumber
                        email = "minhanh@example.com",
                        isFavorite = true
                    ),
                    Contact(
                        id = 2,
                        name = "Tran Quoc Huy",
                        phone= "0987654321", // Fixed: phoneNumber
                        email = "quochuy@example.com",
                    )
                ),
            searchQuery = "",
            isLoading = false,
            onNavigateToAddContact = {},
            onNavigateToContactDetail = {},
            onSearchQueryChanged = {},
            onToggleFavorite = { _, _ -> },
            onDeleteContact = {},
            onRecordInteraction = { _, _ -> }
        )
    }
}