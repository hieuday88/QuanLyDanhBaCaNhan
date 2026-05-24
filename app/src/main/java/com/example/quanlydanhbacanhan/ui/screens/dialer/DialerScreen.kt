package com.example.quanlydanhbacanhan.ui.screens.dialer

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme
import com.example.quanlydanhbacanhan.utils.IntentUtils
import kotlinx.coroutines.launch

@Composable
fun DialerScreen(
    onAddContact: (String) -> Unit,
    viewModel: DialerViewModel = hiltViewModel(),
    bottomPadding: androidx.compose.ui.unit.Dp = 0.dp
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val emptyNumberMsg = stringResource(R.string.dialer_empty_number)
    val callFailedMsg = stringResource(R.string.action_call_failed)
    val callPermissionRequiredMsg = stringResource(R.string.action_permission_required_call)

    var pendingCallNumber by remember { mutableStateOf<String?>(null) }
    val callPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val number = pendingCallNumber
            pendingCallNumber = null
            if (granted && number != null) {
                if (!IntentUtils.dialPhoneNumber(context, number)) {
                    scope.launch { snackbarHostState.showSnackbar(callFailedMsg) }
                }
            } else if (number != null) {
                scope.launch { snackbarHostState.showSnackbar(callPermissionRequiredMsg) }
            }
        }

    DialerContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onKeyTap = viewModel::appendCharacter,
        onBackspace = viewModel::removeLastCharacter,
        onClearAll = viewModel::clearNumber,
        onCallClick = {
            val number = uiState.enteredNumber.trim()
            if (number.isBlank()) {
                scope.launch {
                    snackbarHostState.showSnackbar(emptyNumberMsg)
                }
            } else {
                viewModel.recordDialerCall(number)

                if (!IntentUtils.hasCallPermission(context)) {
                    pendingCallNumber = number
                    callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                } else if (!IntentUtils.dialPhoneNumber(context, number)) {
                    scope.launch { snackbarHostState.showSnackbar(callFailedMsg) }
                }
            }
        },
        onAddContactClick = {
            val number = uiState.enteredNumber.trim()
            if (number.isBlank()) {
                scope.launch {
                    snackbarHostState.showSnackbar(emptyNumberMsg)
                }
            } else {
                onAddContact(number)
            }
        },
        bottomPadding = bottomPadding
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialerContent(
    uiState: DialerUiState,
    snackbarHostState: SnackbarHostState,
    onKeyTap: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onCallClick: () -> Unit,
    onAddContactClick: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp = 0.dp
) {
    val number = uiState.enteredNumber

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .widthIn(max = 920.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .padding(bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = number,
                        style = MaterialTheme.typography.displaySmall,
                        color =
                            if (number.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (number.isNotBlank()) {
                            TextButton(
                                onClick = onAddContactClick,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.dialer_add_contact),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DialPadKey("1", "", onKeyTap)
                    DialPadKey("2", "A B C", onKeyTap)
                    DialPadKey("3", "D E F", onKeyTap)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DialPadKey("4", "G H I", onKeyTap)
                    DialPadKey("5", "J K L", onKeyTap)
                    DialPadKey("6", "M N O", onKeyTap)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DialPadKey("7", "P Q R S", onKeyTap)
                    DialPadKey("8", "T U V", onKeyTap)
                    DialPadKey("9", "W X Y Z", onKeyTap)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DialPadKey("*", "", onKeyTap)
                    DialPadKey("0", "+", onKeyTap)
                    DialPadKey("#", "", onKeyTap)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val keySize = 76.dp
            val keySpacing = 12.dp
            val dialPadWidth = (keySize * 3) + (keySpacing * 2)

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.width(dialPadWidth),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(keySize))

                    Box(
                        modifier =
                            Modifier
                                .size(keySize)
                                .clip(CircleShape)
                                .clickable { onCallClick() }
                                .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = stringResource(R.string.dialer_call),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Box(
                        modifier = Modifier.size(keySize),
                        contentAlignment = Alignment.Center
                    ) {
                        if (number.isNotEmpty()) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .combinedClickable(
                                            onClick = onBackspace,
                                            onLongClick = onClearAll
                                        ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = stringResource(R.string.dialer_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialPadKey(
    number: String,
    letters: String,
    onClick: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier =
            Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(colors.surfaceVariant)
                .clickable { onClick(number) },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun DialerScreenPreview() {
    QuanLyDanhBaCaNhanTheme(darkTheme = true, dynamicColor = false) {
        DialerContent(
            uiState = DialerUiState(enteredNumber = ""),
            snackbarHostState = SnackbarHostState(),
            onKeyTap = {},
            onBackspace = {},
            onClearAll = {},
            onCallClick = {},
            onAddContactClick = {}
        )
    }
}