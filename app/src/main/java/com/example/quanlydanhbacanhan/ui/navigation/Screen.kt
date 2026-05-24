package com.example.quanlydanhbacanhan.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Dialer : Screen("dialer")
    object Recents : Screen("recents")
    object Contacts : Screen("contacts")
    object Settings : Screen("settings")

    object ContactDetail : Screen("contact_detail/{contactId}") {
        fun createRoute(contactId: Int): String = "contact_detail/$contactId"
    }

    object AddEditContact : Screen("add_edit_contact?contactId={contactId}&phoneNumber={phoneNumber}") {
        fun createRoute(contactId: Int = -1, phoneNumber: String = ""): String {
            val encodedPhoneNumber = Uri.encode(phoneNumber)
            return "add_edit_contact?contactId=$contactId&phoneNumber=$encodedPhoneNumber"
        }
    }
}
