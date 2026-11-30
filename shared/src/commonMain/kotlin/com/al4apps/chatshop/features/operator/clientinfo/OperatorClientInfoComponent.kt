package com.al4apps.chatshop.features.operator.clientinfo

import com.al4apps.chatshop.features.operator.clientinfo.model.ClientInfoUiState
import kotlinx.coroutines.flow.StateFlow

/** Карточка клиента из операторского диалога: телефон, имя и блокировка. */
interface OperatorClientInfoComponent {

    val uiState: StateFlow<ClientInfoUiState>

    fun onBack()

    fun onRetry()
}
