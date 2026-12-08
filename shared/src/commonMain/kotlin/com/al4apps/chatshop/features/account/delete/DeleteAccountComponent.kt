package com.al4apps.chatshop.features.account.delete

import com.al4apps.chatshop.features.account.delete.model.DeleteAccountUiState
import kotlinx.coroutines.flow.StateFlow

/** Экран удаления аккаунта: код подтверждения и необратимое действие. */
interface DeleteAccountComponent {

    val uiState: StateFlow<DeleteAccountUiState>

    fun onCodeChange(input: String)

    fun onDeleteClick()

    fun onResendClick()

    fun onBackClick()
}
