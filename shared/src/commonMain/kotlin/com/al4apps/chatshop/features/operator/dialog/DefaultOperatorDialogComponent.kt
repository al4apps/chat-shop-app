package com.al4apps.chatshop.features.operator.dialog

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.media.AudioPlayer
import com.al4apps.chatshop.core.media.AudioRecorder
import com.al4apps.chatshop.core.media.ImagePicker
import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_order_required
import chatshop.shared.generated.resources.operator_reason_required
import com.al4apps.chatshop.features.chats.data.ChatsApi
import com.al4apps.chatshop.features.chats.data.dto.OrderCommandRequest
import com.al4apps.chatshop.features.chats.data.toDomainOrNull
import com.al4apps.chatshop.features.chats.dialog.DefaultDialogComponent
import com.al4apps.chatshop.features.chats.dialog.DialogAssembler
import com.al4apps.chatshop.features.chats.dialog.DialogComponent
import com.al4apps.chatshop.features.chats.domain.ChatsInteractor
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.MessagesInteractor
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.chats.domain.model.OrderStatus
import com.al4apps.chatshop.features.chats.domain.model.SenderRole
import com.al4apps.chatshop.features.chats.ui.toUiText
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogConfirmation
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogState
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import com.al4apps.chatshop.features.operator.domain.OperatorError
import com.al4apps.chatshop.services.sync.OperatorSyncService
import com.al4apps.chatshop.services.sync.SyncService
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DefaultOperatorDialogComponent(
    componentContext: ComponentContext,
    override val dialogId: String,
    private val chatsInteractor: ChatsInteractor,
    private val messagesInteractor: MessagesInteractor,
    private val chatsApi: ChatsApi,
    private val operatorApi: OperatorApi,
    private val dialogsRepository: DialogsRepository,
    private val operatorSyncService: OperatorSyncService,
    syncService: SyncService,
    imagePicker: ImagePicker,
    audioRecorder: AudioRecorder,
    audioPlayer: AudioPlayer,
    private val onForbidden: () -> Unit,
    private val onBackClick: () -> Unit,
) : OperatorDialogComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    override val feed: DialogComponent = DefaultDialogComponent(
        componentContext = componentContext,
        dialogId = dialogId,
        chatsInteractor = chatsInteractor,
        messagesInteractor = messagesInteractor,
        syncService = syncService,
        imagePicker = imagePicker,
        audioRecorder = audioRecorder,
        audioPlayer = audioPlayer,
        onBack = {},
        assembler = DialogAssembler(myRole = SenderRole.OPERATOR),
    )

    private val flags = MutableStateFlow(Flags())

    override val state: StateFlow<OperatorDialogState> = combine(
        chatsInteractor.observeDialog(dialogId),
        flags,
    ) { dialog, local ->
        assemble(dialog, local)
    }.stateIn(
        scope = scope,
        started = kotlinx.coroutines.flow.SharingStarted.Eagerly,
        initialValue = assemble(null, flags.value),
    )

    init {
        scope.launch {
            operatorSyncService.syncInitialMessages(dialogId)
            operatorApi.getDialog(dialogId).let { result ->
                if (result is AppResult.Success) {
                    result.value.toDomainOrNull()?.let { dialogsRepository.upsertFromServer(listOf(it)) }
                }
            }
        }
    }

    override fun onBack() = onBackClick()

    override fun onOrderAction(action: OperatorOrderAction) {
        when (action) {
            OperatorOrderAction.CREATE, OperatorOrderAction.EDIT -> openOrderDialog(action)
            else -> sendCommand(action.command)
        }
    }

    override fun onOrderDescriptionChange(value: String) {
        flags.value = flags.value.copy(orderDescription = value)
    }

    override fun onOrderAmountChange(value: String) {
        flags.value = flags.value.copy(orderAmountInput = value)
    }

    override fun onOrderConfirm() {
        val local = flags.value
        if (local.orderDescription.isBlank() || local.orderAmountInput.isBlank()) {
            flags.value = local.copy(error = UiText(Res.string.operator_order_required))
            return
        }
        sendCommand(
            type = "ORDER_CREATED",
            description = local.orderDescription.trim(),
            amount = local.orderAmountInput.trim(),
            onSuccess = { flags.value = flags.value.copy(isOrderDialogVisible = false) },
        )
    }

    override fun onOrderDismiss() {
        flags.value = flags.value.copy(isOrderDialogVisible = false)
    }

    override fun onBlockClick() {
        flags.value = flags.value.copy(isBlockDialogVisible = true, blockReason = "")
    }

    override fun onBlockReasonChange(value: String) {
        flags.value = flags.value.copy(blockReason = value)
    }

    override fun onBlockConfirm() {
        val reason = flags.value.blockReason.trim()
        if (reason.isEmpty()) {
            flags.value = flags.value.copy(error = UiText(Res.string.operator_reason_required))
            return
        }
        scope.launch {
            when (val result = operatorApi.blockClient(dialogId, reason)) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { dialogsRepository.upsertFromServer(listOf(it)) }
                    flags.value = flags.value.copy(isBlockDialogVisible = false, blockReason = "")
                }
                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    override fun onBlockDismiss() {
        flags.value = flags.value.copy(isBlockDialogVisible = false)
    }

    override fun onUnblockClick() {
        scope.launch {
            when (val result = operatorApi.unblockClient(dialogId)) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { dialogsRepository.upsertFromServer(listOf(it)) }
                }
                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    override fun onRelease() {
        flags.value = flags.value.copy(confirmation = OperatorDialogConfirmation.RELEASE)
    }

    override fun onCloseDialog() {
        flags.value = flags.value.copy(confirmation = OperatorDialogConfirmation.CLOSE)
    }

    override fun onConfirmAction() {
        when (flags.value.confirmation) {
            OperatorDialogConfirmation.RELEASE -> {
                flags.value = flags.value.copy(confirmation = null)
                executeRelease()
            }
            OperatorDialogConfirmation.CLOSE -> {
                flags.value = flags.value.copy(confirmation = null)
                sendCommand("DIALOG_CLOSED")
            }
            null -> Unit
        }
    }

    override fun onDismissConfirmation() {
        flags.value = flags.value.copy(confirmation = null)
    }

    private fun executeRelease() {
        scope.launch {
            when (val result = operatorApi.release(dialogId)) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { dialogsRepository.upsertFromServer(listOf(it)) }
                    onBackClick()
                }
                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    override fun onLoadOlder() {
        scope.launch { operatorSyncService.syncOlderMessages(dialogId) }
    }

    override fun onRetry() {
        flags.value = flags.value.copy(error = null)
        refreshDialog()
    }

    private fun openOrderDialog(action: OperatorOrderAction) {
        val dialog = state.value
        flags.value = flags.value.copy(
            isOrderDialogVisible = true,
            isEditOffer = action == OperatorOrderAction.EDIT,
            orderDescription = if (action == OperatorOrderAction.EDIT) {
                state.value.currentDescription.orEmpty()
            } else {
                ""
            },
            orderAmountInput = if (action == OperatorOrderAction.EDIT) {
                state.value.currentAmount.orEmpty()
            } else {
                ""
            },
        )
    }

    private fun sendCommand(
        type: String,
        description: String? = null,
        amount: String? = null,
        onSuccess: () -> Unit = {},
    ) {
        flags.value = flags.value.copy(isWorking = true, error = null)
        scope.launch {
            val result = chatsApi.sendOrderCommand(
                dialogId = dialogId,
                request = OrderCommandRequest(type = type, description = description, amount = amount),
            )
            when (result) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { dialogsRepository.upsertFromServer(listOf(it)) }
                    flags.value = flags.value.copy(isWorking = false)
                    onSuccess()
                }
                is AppResult.Failure -> {
                    flags.value = flags.value.copy(isWorking = false)
                    val error = result.error
                    if (error is AppError.Api && error.code == "invalid_command_state") {
                        refreshDialog()
                    }
                    handleError(error)
                }
            }
        }
    }

    private fun refreshDialog() {
        scope.launch {
            when (val result = operatorApi.getDialog(dialogId)) {
                is AppResult.Success -> result.value.toDomainOrNull()?.let {
                    dialogsRepository.upsertFromServer(listOf(it))
                }
                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    private fun handleError(error: AppError) {
        flags.value = flags.value.copy(error = error.toUiText())
        if (OperatorError.requiresProfileRefresh(error)) {
            onForbidden()
        }
    }

    private fun assemble(dialog: Dialog?, local: Flags): OperatorDialogState = OperatorDialogState(
        clientLabel = dialog?.clientLabel,
        clientBlocked = dialog?.clientBlocked == true,
        clientBlockReason = dialog?.clientBlockReason,
        orderNo = dialog?.orderNo ?: 0,
        orderStatus = dialog?.orderStatus?.toUiText(),
        orderAmount = dialog?.orderAmount?.asDisplayString(),
        currentDescription = dialog?.orderDescription,
        currentAmount = dialog?.orderAmount?.asDisplayString(),
        actions = dialog?.actions().orEmpty(),
        isClosed = dialog?.status == com.al4apps.chatshop.features.chats.domain.model.DialogStatus.CLOSED,
        isWorking = local.isWorking,
        error = local.error,
        isBlockDialogVisible = local.isBlockDialogVisible,
        blockReason = local.blockReason,
        isOrderDialogVisible = local.isOrderDialogVisible,
        orderDescription = local.orderDescription,
        orderAmountInput = local.orderAmountInput,
        isEditOffer = local.isEditOffer,
        confirmation = local.confirmation,
    )

    private fun Dialog.actions(): List<OperatorOrderAction> = when (orderStatus) {
        null, OrderStatus.COMPLETED, OrderStatus.CANCELLED -> listOf(OperatorOrderAction.CREATE)
        OrderStatus.CREATED -> listOf(
            OperatorOrderAction.EDIT,
            OperatorOrderAction.PAID,
            OperatorOrderAction.CANCEL,
        )
        OrderStatus.PAID -> listOf(OperatorOrderAction.PROCESSING, OperatorOrderAction.CANCEL)
        OrderStatus.PROCESSING -> listOf(OperatorOrderAction.COMPLETE, OperatorOrderAction.CANCEL)
        OrderStatus.UNKNOWN -> emptyList()
    }

    private val OperatorOrderAction.command: String
        get() = when (this) {
            OperatorOrderAction.CREATE, OperatorOrderAction.EDIT -> "ORDER_CREATED"
            OperatorOrderAction.PAID -> "ORDER_PAID"
            OperatorOrderAction.PROCESSING -> "ORDER_PROCESSING"
            OperatorOrderAction.COMPLETE -> "ORDER_COMPLETED"
            OperatorOrderAction.CANCEL -> "ORDER_CANCELLED"
        }

    private data class Flags(
        val isWorking: Boolean = false,
        val error: UiText? = null,
        val isBlockDialogVisible: Boolean = false,
        val blockReason: String = "",
        val isOrderDialogVisible: Boolean = false,
        val orderDescription: String = "",
        val orderAmountInput: String = "",
        val isEditOffer: Boolean = false,
        val confirmation: OperatorDialogConfirmation? = null,
    )
}
