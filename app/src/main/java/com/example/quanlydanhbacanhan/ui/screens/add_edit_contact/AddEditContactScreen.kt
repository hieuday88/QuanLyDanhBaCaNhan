package com.example.quanlydanhbacanhan.ui.screens.add_edit_contact

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.ui.components.ContactAvatar
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme
import com.example.quanlydanhbacanhan.utils.AvatarStorageManager
import com.example.quanlydanhbacanhan.utils.ValidationUtils
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AddEditContactScreen(
        onSaveComplete: () -> Unit,
        viewModel: AddEditContactViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AddEditContactEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message, duration = SnackbarDuration.Short)
                }
                is AddEditContactEvent.ShowSnackbarAndClose -> {
                    snackbarHostState.showSnackbar(event.message, duration = SnackbarDuration.Short)
                    onSaveComplete()
                }
            }
        }
    }

    AddEditContactContent(
            uiState = uiState,
            snackbarHostState = snackbarHostState,
            onSave = viewModel::saveContact,
            onNameChanged = viewModel::onNameChanged,
            onPhoneNumberChanged = viewModel::onPhoneNumberChanged,
            onEmailChanged = viewModel::onEmailChanged,
            onAvatarChanged = viewModel::onAvatarUriChanged,
            onFavoriteChanged = viewModel::onFavoriteChanged,
            onBack = onSaveComplete
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditContactContent(
        uiState: AddEditContactUiState,
        snackbarHostState: SnackbarHostState,
        onSave: () -> Unit,
        onNameChanged: (String) -> Unit,
        onPhoneNumberChanged: (String) -> Unit,
        onEmailChanged: (String) -> Unit,
        onAvatarChanged: (String) -> Unit,
        onFavoriteChanged: (Boolean) -> Unit,
        onBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showAvatarSheet by rememberSaveable { mutableStateOf(false) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    val openDocumentLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                uri?.let { onAvatarChanged(AvatarStorageManager.persistGalleryUri(context, it)) }
            }

    val takePictureLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
                if (success) {
                    pendingCameraUri?.let(onAvatarChanged)
                }
                pendingCameraUri = null
            }

    val nameError = uiState.name.isBlank()
    val phoneError = uiState.phoneNumber.isBlank()
    val emailError = uiState.email.isNotBlank() && !ValidationUtils.isEmailValid(uiState.email)

    Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                        title = {
                            Text(
                                    text =
                                            stringResource(
                                                    if (uiState.isEditMode) {
                                                        R.string.edit_contact_title
                                                    } else {
                                                        R.string.add_contact_title
                                                    }
                                            ),
                                    fontWeight = FontWeight.SemiBold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        }
                )
            }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(innerPadding)
                                .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                        shape = RoundedCornerShape(28.dp),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                                modifier = Modifier.clickable { showAvatarSheet = true },
                                contentAlignment = Alignment.BottomEnd
                        ) {
                            ContactAvatar(
                                    name = uiState.name.ifBlank { "?" },
                                    avatarUri = uiState.avatarUri.ifBlank { null },
                                    size = 112.dp
                            )
                            Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription =
                                                    stringResource(R.string.cd_change_avatar),
                                            modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Text(
                                text = stringResource(R.string.add_contact_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color =
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                                alpha = 0.85f
                                        )
                        )
                    }
                }

                Card(
                        shape = RoundedCornerShape(24.dp),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ContactInputField(
                                value = uiState.name,
                                onValueChange = onNameChanged,
                                label = stringResource(R.string.field_name_label),
                                placeholder = stringResource(R.string.field_name_placeholder),
                                supportingText =
                                        if (nameError)
                                                stringResource(R.string.validation_name_required)
                                        else null,
                                isError = nameError,
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null)
                                }
                        )

                        ContactInputField(
                                value = uiState.phoneNumber,
                                onValueChange = onPhoneNumberChanged,
                                label = stringResource(R.string.field_phone_label),
                                placeholder = stringResource(R.string.field_phone_placeholder),
                                supportingText =
                                        if (phoneError)
                                                stringResource(R.string.validation_phone_required)
                                        else null,
                                isError = phoneError,
                                keyboardType = KeyboardType.Phone,
                                leadingIcon = {
                                    Icon(Icons.Rounded.Call, contentDescription = null)
                                }
                        )

                        ContactInputField(
                                value = uiState.email,
                                onValueChange = onEmailChanged,
                                label = stringResource(R.string.field_email_label),
                                placeholder = stringResource(R.string.field_email_placeholder),
                                supportingText =
                                        if (emailError) {
                                            stringResource(R.string.validation_email_invalid)
                                        } else {
                                            stringResource(R.string.field_optional)
                                        },
                                isError = emailError,
                                keyboardType = KeyboardType.Email,
                                leadingIcon = {
                                    Icon(Icons.Rounded.AlternateEmail, contentDescription = null)
                                }
                        )
                    }
                }

                Card(
                        shape = RoundedCornerShape(24.dp),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AssistChip(
                                onClick = { onFavoriteChanged(!uiState.isFavorite) },
                                label = { Text(stringResource(R.string.favorite_toggle_label)) },
                                leadingIcon = {
                                    Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null
                                    )
                                }
                        )
                    }
                }

                Button(
                        onClick = {
                            focusManager.clearFocus()
                            onSave()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(18.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                                text =
                                        stringResource(
                                                if (uiState.isEditMode) {
                                                    R.string.save_contact_changes
                                                } else {
                                                    R.string.save_contact
                                                }
                                        )
                        )
                    }
                }
            }
        }
    }

    if (showAvatarSheet) {
        ModalBottomSheet(onDismissRequest = { showAvatarSheet = false }) {
            Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                        text = stringResource(R.string.avatar_sheet_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                )
                AvatarOptionItem(
                        icon = Icons.Rounded.PhotoCamera,
                        title = stringResource(R.string.common_take_photo),
                        onClick = {
                            showAvatarSheet = false
                            val uri = AvatarStorageManager.createCameraOutputUri(context)
                            pendingCameraUri = uri.toString()
                            takePictureLauncher.launch(uri)
                        }
                )
                AvatarOptionItem(
                        icon = Icons.Rounded.Image,
                        title = stringResource(R.string.common_choose_gallery),
                        onClick = {
                            showAvatarSheet = false
                            openDocumentLauncher.launch(arrayOf("image/*"))
                        }
                )
                if (uiState.avatarUri.isNotBlank()) {
                    AvatarOptionItem(
                            icon = Icons.Rounded.DeleteOutline,
                            title = stringResource(R.string.common_remove_photo),
                            onClick = {
                                showAvatarSheet = false
                                onAvatarChanged("")
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarOptionItem(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        title: String,
        onClick: () -> Unit
) {
    ListItem(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
            headlineContent = { Text(title) },
            leadingContent = { Icon(icon, contentDescription = null) }
    )
}

@Composable
private fun ContactInputField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        placeholder: String,
        supportingText: String?,
        isError: Boolean,
        keyboardType: KeyboardType = KeyboardType.Text,
        leadingIcon: @Composable (() -> Unit)
) {
    OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            supportingText = supportingText?.let { { Text(it) } },
            leadingIcon = leadingIcon,
            shape = RoundedCornerShape(18.dp),
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun AddEditContactPreview() {
    QuanLyDanhBaCaNhanTheme(darkTheme = false, dynamicColor = false) {
        AddEditContactContent(
                uiState =
                        AddEditContactUiState(
                                isLoading = false,
                                name = "Nguyen Minh Anh",
                                phoneNumber = "0912345678",
                                email = "minhanh@example.com",
                                isFavorite = true
                        ),
                snackbarHostState = SnackbarHostState(),
                onSave = {},
                onNameChanged = {},
                onPhoneNumberChanged = {},
                onEmailChanged = {},
                onAvatarChanged = {},
                onFavoriteChanged = {},
                onBack = {}
        )
    }
}