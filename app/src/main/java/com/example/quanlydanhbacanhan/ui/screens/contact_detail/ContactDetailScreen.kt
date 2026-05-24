package com.example.quanlydanhbacanhan.ui.screens.contact_detail

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.ui.components.ContactAvatar
import com.example.quanlydanhbacanhan.ui.components.ContactDetailShimmer
import com.example.quanlydanhbacanhan.ui.components.SmsComposerDialog
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme
import com.example.quanlydanhbacanhan.utils.IntentUtils
import com.example.quanlydanhbacanhan.utils.QrCodeUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ContactDetailScreen(
        onBack: () -> Unit,
        onEdit: (Int) -> Unit,
        viewModel: ContactDetailViewModel = hiltViewModel(),
        sharedTransitionScope: SharedTransitionScope? = null,
        animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
        val uiState by viewModel.uiState.collectAsState()
        val context = LocalContext.current
        val clipboardManager = LocalClipboardManager.current
        val scope = rememberCoroutineScope()
        val callFailedMsg = stringResource(R.string.action_call_failed)
        val snackbarHostState = remember { SnackbarHostState() }
        var pendingCall by remember { mutableStateOf<Contact?>(null) }
        var pendingSms by remember { mutableStateOf<Contact?>(null) }
        var smsContact by remember { mutableStateOf<Contact?>(null) }
        var smsMessage by remember { mutableStateOf("") }
        var showQrDialog by remember { mutableStateOf(false) }

        val smsPermissionLauncher =
                rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                        granted ->
                        val contact = pendingSms
                        pendingSms = null
                        if (granted && contact != null) {
                                smsContact = contact
                                smsMessage = context.getString(R.string.sms_default_message)
                        } else if (contact != null) {
                                scope.launch {
                                        snackbarHostState.showSnackbar(
                                                context.getString(
                                                        R.string.action_permission_required_sms
                                                )
                                        )
                                }
                        }
                }
        val callPermissionLauncher =
                rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                        granted ->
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

        ContactDetailContent(
                uiState = uiState,
                snackbarHostState = snackbarHostState,
                onBack = onBack,
                onEdit = onEdit,
                onToggleFavorite = viewModel::toggleFavorite,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                onCallClick = { contact ->
                        viewModel.recordInteraction("CALL")
                        when {
                                !IntentUtils.hasCallPermission(context) -> {
                                        pendingCall = contact
                                        callPermissionLauncher.launch(
                                                Manifest.permission.CALL_PHONE
                                        )
                                }
                                !IntentUtils.dialPhoneNumber(context, contact.phoneNumber) -> {
                                        scope.launch {
                                                snackbarHostState.showSnackbar(callFailedMsg)
                                        }
                                }
                        }
                },
                onSmsClick = { contact ->
                        when {
                                !IntentUtils.hasSmsPermission(context) -> {
                                        pendingSms = contact
                                        smsPermissionLauncher.launch(
                                                android.Manifest.permission.SEND_SMS
                                        )
                                }
                                else -> {
                                        smsContact = contact
                                        smsMessage = context.getString(R.string.sms_default_message)
                                }
                        }
                },
                onEmailClick = { email ->
                        if (email.isBlank()) {
                                scope.launch {
                                        snackbarHostState.showSnackbar(
                                                context.getString(R.string.validation_email_invalid)
                                        )
                                }
                        } else {
                                if (IntentUtils.sendEmail(context, email)) {
                                        viewModel.recordInteraction("EMAIL")
                                } else {
                                        scope.launch {
                                                snackbarHostState.showSnackbar(
                                                        context.getString(R.string.action_email_failed)
                                                )
                                        }
                                }
                        }
                },
                onShareClick = { contact ->
                        val shareText = viewModel.buildShareText(contact)
                        if (!IntentUtils.shareText(
                                        context,
                                        context.getString(R.string.detail_share_contact),
                                        shareText
                                )
                        ) {
                                scope.launch {
                                        snackbarHostState.showSnackbar(
                                                context.getString(R.string.detail_share_failed)
                                        )
                                }
                        }
                },
                onCopyPhoneClick = { phoneNumber ->
                        clipboardManager.setText(AnnotatedString(phoneNumber))
                        scope.launch {
                                snackbarHostState.showSnackbar(
                                        context.getString(R.string.detail_phone_copied)
                                )
                        }
                },
                onQrClick = { showQrDialog = true }
        )

        smsContact?.let { contact ->
                SmsComposerDialog(
                        contactName = contact.name,
                        phoneNumber = contact.phoneNumber,
                        message = smsMessage,
                        onMessageChange = { smsMessage = it },
                        onDismiss = { smsContact = null },
                        onSend = {
                                val sent =
                                        IntentUtils.sendSMSDirect(
                                                context,
                                                contact.phoneNumber,
                                                smsMessage
                                        )
                                scope.launch {
                                        snackbarHostState.showSnackbar(
                                                context.getString(
                                                        if (sent) R.string.action_sms_sent
                                                        else R.string.action_sms_failed
                                                )
                                        )
                                }
                                if (sent) {
                                        viewModel.recordInteraction("SMS")
                                        smsContact = null
                                }
                        }
                )
        }

        if (showQrDialog) {
                val contact = uiState.contact
                if (contact != null) {
                        QrCodeDialog(
                                contact = contact,
                                payload = viewModel.buildQrPayload(contact),
                                onDismiss = { showQrDialog = false }
                        )
                }
        }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun ContactDetailContent(
        uiState: ContactDetailUiState,
        snackbarHostState: SnackbarHostState,
        onBack: () -> Unit,
        onEdit: (Int) -> Unit,
        onToggleFavorite: () -> Unit,
        onCallClick: (Contact) -> Unit,
        onSmsClick: (Contact) -> Unit,
        onEmailClick: (String) -> Unit,
        onShareClick: (Contact) -> Unit,
        onCopyPhoneClick: (String) -> Unit,
        onQrClick: (Contact) -> Unit,
        sharedTransitionScope: SharedTransitionScope? = null,
        animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
        Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                        TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                ),
                                title = {
                                        Text(
                                                text = stringResource(R.string.detail_title),
                                                fontWeight = FontWeight.SemiBold
                                        )
                                },
                                navigationIcon = {
                                        IconButton(onClick = onBack) {
                                                Icon(
                                                        imageVector =
                                                                Icons.AutoMirrored.Rounded
                                                                        .ArrowBack,
                                                        contentDescription =
                                                                stringResource(R.string.cd_back)
                                                )
                                        }
                                }
                        )
                },
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
                if (uiState.isLoading) {
                        ContactDetailShimmer(modifier = Modifier.padding(innerPadding))
                        return@Scaffold
                }

                val contact = uiState.contact
                if (contact == null) {
                        Column(
                                modifier =
                                        Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                Text(
                                        text = stringResource(R.string.detail_contact_missing),
                                        style = MaterialTheme.typography.titleLarge,
                                        textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(onClick = onBack) {
                                        Text(stringResource(R.string.detail_back_to_list))
                                }
                        }
                        return@Scaffold
                }

                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .padding(bottom = innerPadding.calculateBottomPadding())
                                        .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        Spacer(modifier = Modifier.height(innerPadding.calculateTopPadding()))
                        Column(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .widthIn(max = 720.dp)
                                                .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                                Card(
                                        shape = RoundedCornerShape(28.dp),
                                        colors =
                                                CardDefaults.cardColors(
                                                        containerColor =
                                                                MaterialTheme.colorScheme
                                                                        .primaryContainer
                                                )
                                ) {
                                        Column(
                                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                                val avatarModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                                                        with(sharedTransitionScope) {
                                                                Modifier.sharedElement(
                                                                        rememberSharedContentState(key = "avatar_${contact.id}"),
                                                                        animatedVisibilityScope = animatedVisibilityScope
                                                                )
                                                        }
                                                } else {
                                                        Modifier
                                                }

                                                ContactAvatar(
                                                        name = contact.name,
                                                        avatarUri = contact.avatarUri,
                                                        size = 112.dp,
                                                        modifier = avatarModifier
                                                )
                                                if (contact.isFavorite) {
                                                        Surface(
                                                                shape = RoundedCornerShape(999.dp),
                                                                color =
                                                                        MaterialTheme.colorScheme
                                                                                .secondaryContainer,
                                                                contentColor =
                                                                        MaterialTheme.colorScheme
                                                                                .onSecondaryContainer
                                                        ) {
                                                                Row(
                                                                        modifier =
                                                                                Modifier.padding(
                                                                                        horizontal =
                                                                                                12.dp,
                                                                                        vertical =
                                                                                                8.dp
                                                                                ),
                                                                        horizontalArrangement =
                                                                                Arrangement
                                                                                        .spacedBy(
                                                                                                8.dp
                                                                                        ),
                                                                        verticalAlignment =
                                                                                Alignment
                                                                                        .CenterVertically
                                                                ) {
                                                                        Icon(
                                                                                imageVector =
                                                                                        Icons.Rounded
                                                                                                .Star,
                                                                                contentDescription =
                                                                                        null,
                                                                                modifier =
                                                                                        Modifier.size(
                                                                                                16.dp
                                                                                        )
                                                                        )
                                                                        Text(
                                                                                text =
                                                                                        stringResource(
                                                                                                R.string
                                                                                                        .common_favorite
                                                                                        )
                                                                        )
                                                                }
                                                        }
                                                }
                                                Text(
                                                        text = contact.name,
                                                        style =
                                                                MaterialTheme.typography
                                                                        .headlineSmall,
                                                        color =
                                                                MaterialTheme.colorScheme
                                                                        .onPrimaryContainer
                                                )
                                                Text(
                                                        text = contact.phoneNumber,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color =
                                                                MaterialTheme.colorScheme
                                                                        .onPrimaryContainer.copy(
                                                                        alpha = 0.88f
                                                                )
                                                )
                                                if (contact.email.isNotBlank()) {
                                                        Text(
                                                                text = contact.email,
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .bodyMedium,
                                                                color =
                                                                        MaterialTheme.colorScheme
                                                                                .onPrimaryContainer
                                                                                .copy(alpha = 0.8f)
                                                        )
                                                }
                                        }
                                }

                                ActionGridSection(
                                        title = stringResource(R.string.detail_primary_info),
                                        actions =
                                                listOf(
                                                        DetailActionModel(
                                                                icon = Icons.Rounded.Call,
                                                                label =
                                                                        stringResource(
                                                                                R.string
                                                                                        .contact_action_call
                                                                        ),
                                                                onClick = { onCallClick(contact) }
                                                        ),
                                                        DetailActionModel(
                                                                icon =
                                                                        Icons.AutoMirrored.Rounded
                                                                                .Message,
                                                                label =
                                                                        stringResource(
                                                                                R.string
                                                                                        .contact_action_sms
                                                                        ),
                                                                onClick = { onSmsClick(contact) }
                                                        ),
                                                        DetailActionModel(
                                                                icon = Icons.Rounded.Email,
                                                                label =
                                                                        stringResource(
                                                                                R.string
                                                                                        .contact_action_email
                                                                        ),
                                                                onClick = {
                                                                        onEmailClick(contact.email)
                                                                }
                                                        )
                                                )
                                )

                                ActionGridSection(
                                        title = stringResource(R.string.detail_share_actions_title),
                                        actions =
                                                listOf(
                                                        DetailActionModel(
                                                                icon = Icons.Rounded.IosShare,
                                                                label =
                                                                        stringResource(
                                                                                R.string
                                                                                        .detail_share_contact
                                                                        ),
                                                                onClick = { onShareClick(contact) }
                                                        ),
                                                        DetailActionModel(
                                                                icon = Icons.Rounded.QrCode2,
                                                                label =
                                                                        stringResource(
                                                                                R.string
                                                                                        .detail_share_qr
                                                                        ),
                                                                onClick = { onQrClick(contact) }
                                                        ),
                                                        DetailActionModel(
                                                                icon = Icons.Rounded.ContentCopy,
                                                                label =
                                                                        stringResource(
                                                                                R.string
                                                                                        .detail_copy_phone
                                                                        ),
                                                                onClick = {
                                                                        onCopyPhoneClick(
                                                                                contact.phoneNumber
                                                                        )
                                                                }
                                                        )
                                                )
                                )

                                Card(
                                        shape = RoundedCornerShape(24.dp),
                                        colors =
                                                CardDefaults.cardColors(
                                                        containerColor =
                                                                MaterialTheme.colorScheme.surface
                                                ),
                                        elevation =
                                                CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                        Column(
                                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                                DetailField(
                                                        label =
                                                                stringResource(
                                                                        R.string.detail_phone_label
                                                                ),
                                                        value = contact.phoneNumber
                                                )
                                                DetailField(
                                                        label =
                                                                stringResource(
                                                                        R.string.detail_email_label
                                                                ),
                                                        value =
                                                                contact.email.ifBlank {
                                                                        stringResource(
                                                                                R.string
                                                                                        .common_not_available
                                                                        )
                                                                }
                                                )
                                        }
                                }

                                Button(
                                        onClick = { onEdit(contact.id) },
                                        modifier = Modifier.fillMaxWidth().height(54.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor =
                                                                MaterialTheme.colorScheme.primary,
                                                        contentColor =
                                                                MaterialTheme.colorScheme.onPrimary
                                                )
                                ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null)
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Text(stringResource(R.string.detail_edit))
                                }

                                OutlinedButton(
                                        onClick = onToggleFavorite,
                                        modifier = Modifier.fillMaxWidth().height(54.dp),
                                        shape = RoundedCornerShape(18.dp)
                                ) {
                                        Text(
                                                stringResource(
                                                        if (contact.isFavorite) {
                                                                R.string.detail_remove_favorite
                                                        } else {
                                                                R.string.detail_add_favorite
                                                        }
                                                )
                                        )
                                }
                        }
                }
        }
}

private data class DetailActionModel(
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val label: String,
        val onClick: () -> Unit
)

@Composable
private fun ActionGridSection(title: String, actions: List<DetailActionModel>) {
        Card(
                shape = RoundedCornerShape(24.dp),
                colors =
                        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
                Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                        Text(text = title, style = MaterialTheme.typography.titleMedium)
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                                actions.forEach { action ->
                                        DetailActionCard(
                                                modifier = Modifier.weight(1f),
                                                icon = action.icon,
                                                label = action.label,
                                                onClick = action.onClick
                                        )
                                }
                        }
                }
        }
}

@Composable
private fun QrCodeDialog(contact: Contact, payload: String, onDismiss: () -> Unit) {
        val qrBitmap = remember(payload) { QrCodeUtils.generateQrBitmap(payload) }

        AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.detail_share_qr)) },
                text = {
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                                Surface(
                                        shape = RoundedCornerShape(24.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                        Image(
                                                bitmap = qrBitmap.asImageBitmap(),
                                                contentDescription =
                                                        stringResource(R.string.detail_share_qr),
                                                modifier = Modifier.size(240.dp).padding(16.dp)
                                        )
                                }
                                Text(
                                        text = contact.name,
                                        style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                        text = contact.phoneNumber,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                )
                        }
                },
                confirmButton = {
                        TextButton(onClick = onDismiss) {
                                Text(stringResource(R.string.settings_close))
                        }
                }
        )
}

@Composable
private fun DetailField(label: String, value: String) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
}

@Composable
private fun DetailActionCard(
        modifier: Modifier = Modifier,
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        label: String,
        onClick: () -> Unit
) {
        Surface(
                modifier = modifier,
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 1.dp
        ) {
                Column(
                        modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                        Surface(
                                modifier = Modifier.size(44.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                                Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                        )
                                }
                        }
                        Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center
                        )
                }
        }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun ContactDetailPreview() {
        QuanLyDanhBaCaNhanTheme(darkTheme = false, dynamicColor = false) {
                ContactDetailContent(
                        uiState =
                                ContactDetailUiState(
                                        contactId = 1,
                                        isLoading = false,
                                        contact =
                                                Contact(
                                                        id = 1,
                                                        name = "Nguyen Minh Anh",
                                                        phone = "0912345678",
                                                        email = "minhanh@example.com",
                                                        isFavorite = true
                                                )
                                ),
                        snackbarHostState = SnackbarHostState(),
                        onBack = {},
                        onEdit = {},
                        onToggleFavorite = {},
                        onCallClick = {},
                        onSmsClick = {},
                        onEmailClick = {},
                        onShareClick = {},
                        onCopyPhoneClick = {},
                        onQrClick = {}
                )
        }
}
