package com.example.quanlydanhbacanhan.ui.screens.contact_list

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quanlydanhbacanhan.data.local.entity.Contact
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ContactListScreen(
        sharedTransitionScope: SharedTransitionScope,
        animatedVisibilityScope: AnimatedVisibilityScope,
        onNavigateToAddContact: () -> Unit,
        onNavigateToContactDetail: (Int) -> Unit,
        viewModel: ContactListViewModel = hiltViewModel()
) {
        MainScreen(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                onNavigateToAddContact = onNavigateToAddContact,
                onNavigateToContactDetail = onNavigateToContactDetail,
                viewModel = viewModel
        )
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun ContactListScreenPreview() {
        QuanLyDanhBaCaNhanTheme(darkTheme = false, dynamicColor = false) {
        MainScreenUi(
                contacts =
                        listOf(
                                Contact(
                                        id = 1,
                                        name = "Nguyen Minh Anh",
                                        phone = "+84 912 345 678",
                                        email = "minhanh@example.com",
                                        isFavorite = true
                                ),
                                Contact(
                                        id = 2,
                                        name = "Tran Quoc Huy",
                                        phone = "+84 987 654 321",
                                        email = "quochuy@example.com"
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
