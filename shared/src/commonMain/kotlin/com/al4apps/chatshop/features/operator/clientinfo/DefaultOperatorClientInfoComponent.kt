package com.al4apps.chatshop.features.operator.clientinfo

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.operator.admin.formatAdminDate
import com.al4apps.chatshop.features.operator.clientinfo.model.ClientInfoUiState
import com.al4apps.chatshop.features.operator.data.AdminApi
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultOperatorClientInfoComponent(
    componentContext: ComponentContext,
    private val dialogId: String,
    private val dialogsRepository: DialogsRepository,
    private val adminApi: AdminApi,
    private val canAdmin: Boolean,
    private val onBackClick: () -> Unit,
) : OperatorClientInfoComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)
    private val extra = MutableStateFlow(Extra())
    private var loadedClientId: String? = null

    override val uiState: StateFlow<ClientInfoUiState> = combine(
        dialogsRepository.observeDialog(dialogId),
        extra,
    ) { dialog, local ->
        val clientId = dialog?.clientId
        if (canAdmin && clientId != null && clientId != loadedClientId) {
            loadedClientId = clientId
            loadUser(clientId)
        }
        assemble(dialog, local)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = assemble(null, extra.value),
    )

    override fun onBack() = onBackClick()

    override fun onRetry() {
        val clientId = loadedClientId ?: return
        extra.value = extra.value.copy(error = null)
        loadUser(clientId)
    }

    private fun loadUser(clientId: String) {
        scope.launch {
            extra.value = extra.value.copy(isLoading = true, error = null)
            when (val result = adminApi.getUser(clientId)) {
                is AppResult.Success -> extra.value = Extra(
                    phone = result.value.phone,
                    displayName = result.value.displayName,
                    role = result.value.role,
                    isBlocked = result.value.isBlocked,
                    blockReason = result.value.blockReason,
                    dialogsCount = result.value.dialogsCount,
                    registeredAt = result.value.createdAt.formatAdminDate(),
                    isLoading = false,
                )

                is AppResult.Failure -> extra.value = extra.value.copy(
                    isLoading = false,
                    error = result.error.toUiText(),
                )
            }
        }
    }

    private fun assemble(dialog: Dialog?, local: Extra): ClientInfoUiState = ClientInfoUiState(
        name = dialog?.clientName?.takeIf { it.isNotBlank() } ?: local.displayName?.takeIf { it.isNotBlank() },
        phone = dialog?.clientPhone?.takeIf { it.isNotBlank() } ?: local.phone,
        role = local.role,
        isBlocked = dialog?.clientBlocked ?: local.isBlocked,
        blockReason = dialog?.clientBlockReason ?: local.blockReason,
        dialogsCount = local.dialogsCount,
        registeredAt = local.registeredAt,
        isLoading = local.isLoading,
        error = local.error,
    )

    private data class Extra(
        val phone: String = "",
        val displayName: String? = null,
        val role: String? = null,
        val isBlocked: Boolean = false,
        val blockReason: String? = null,
        val dialogsCount: Long? = null,
        val registeredAt: String? = null,
        val isLoading: Boolean = false,
        val error: UiText? = null,
    )
}
