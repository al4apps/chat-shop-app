package com.al4apps.chatshop.features.operator.dialog

import com.al4apps.chatshop.core.arch.CoroutineFeature
import com.al4apps.chatshop.core.network.AppError
import com.al4apps.chatshop.core.network.AppResult
import com.al4apps.chatshop.core.ui.UiText
import com.al4apps.chatshop.core.ui.toUiText
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_order_new
import chatshop.shared.generated.resources.operator_order_required
import chatshop.shared.generated.resources.operator_reason_required
import com.al4apps.chatshop.features.chats.data.dto.OrderCommandRequest
import com.al4apps.chatshop.features.chats.data.toDomainOrNull
import com.al4apps.chatshop.features.chats.dialog.DefaultDialogComponent
import com.al4apps.chatshop.features.chats.dialog.DialogAssembler
import com.al4apps.chatshop.features.chats.dialog.DialogComponent
import com.al4apps.chatshop.features.chats.domain.model.Dialog
import com.al4apps.chatshop.features.chats.domain.model.DialogStatus
import com.al4apps.chatshop.features.chats.domain.model.OrderStatus
import com.al4apps.chatshop.features.chats.domain.model.SenderRole
import com.al4apps.chatshop.features.chats.ui.toBadgeTone
import com.al4apps.chatshop.features.chats.ui.toUiText
import com.al4apps.chatshop.features.operator.dialog.model.OperatorConfirmKind
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogOverlay
import com.al4apps.chatshop.features.operator.dialog.model.OperatorDialogState
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderAction
import com.al4apps.chatshop.features.operator.dialog.model.OperatorOrderUi
import com.al4apps.chatshop.features.operator.dialog.model.orderCommandType
import com.al4apps.chatshop.features.operator.domain.OperatorError
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Clock

class DefaultOperatorDialogComponent(
    componentContext: ComponentContext,
    override val dialogId: String,
    private val deps: OperatorDialogDeps,
    private val onForbidden: () -> Unit,
    private val onBackClick: () -> Unit,
    private val onClientInfoClick: () -> Unit,
) : OperatorDialogComponent, ComponentContext by componentContext {

    private val scope = CoroutineFeature.attachedTo(lifecycle)

    override val feed: DialogComponent = DefaultDialogComponent(
        componentContext = componentContext,
        dialogId = dialogId,
        chatsInteractor = deps.chatsInteractor,
        messagesInteractor = deps.messagesInteractor,
        syncService = deps.syncService,
        imagePicker = deps.imagePicker,
        audioRecorder = deps.audioRecorder,
        audioPlayer = deps.audioPlayer,
        onBack = {},
        assembler = DialogAssembler(myRole = SenderRole.OPERATOR),
    )

    private val fullscreenBackCallback = BackCallback(isEnabled = false) {
        feed.onFullscreenDismiss()
    }

    private val local = MutableStateFlow(Local())

    override val state: StateFlow<OperatorDialogState> = combine(
        deps.chatsInteractor.observeDialog(dialogId),
        local,
    ) { dialog, current ->
        assemble(dialog, current)
    }.stateIn(
        scope = scope,
        started = kotlinx.coroutines.flow.SharingStarted.Eagerly,
        initialValue = assemble(null, local.value),
    )

    init {
        backHandler.register(fullscreenBackCallback)
        scope.launch {
            feed.uiState.collect { fullscreenBackCallback.isEnabled = it.fullscreenImagePath != null }
        }
        scope.launch {
            deps.operatorSyncService.syncInitialMessages(dialogId)
            val result = deps.operatorApi.getDialog(dialogId)
            if (result is AppResult.Success) {
                result.value.toDomainOrNull()?.let { deps.dialogsRepository.upsertFromServer(listOf(it)) }
            }
        }
    }

    override fun onReopenClick() {
        if (local.value.isWorking) return
        local.value = local.value.copy(isWorking = true, error = null)
        scope.launch {
            when (val result = deps.operatorApi.reopenDialog(dialogId)) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { dialog ->
                        deps.dialogsRepository.upsertFromServer(listOf(dialog))
                    }
                    local.value = local.value.copy(isWorking = false)
                }

                is AppResult.Failure -> {
                    if (result.error is AppError.Api && result.error.code == "dialog_not_closed") {
                        val snapshot = deps.operatorApi.getDialog(dialogId)
                        if (snapshot is AppResult.Success) {
                            snapshot.value.toDomainOrNull()?.let { dialog ->
                                deps.dialogsRepository.upsertFromServer(listOf(dialog))
                            }
                        }
                        local.value = local.value.copy(isWorking = false)
                    } else {
                        local.value = local.value.copy(
                            isWorking = false,
                            error = result.error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    override fun onBack() = onBackClick()

    override fun onClientClick() = onClientInfoClick()

    override fun onActionsClick() {
        local.value = local.value.copy(overlay = OperatorDialogOverlay.Menu)
    }

    override fun onOverlayDismiss() {
        local.value = local.value.copy(overlay = null)
    }

    override fun onOrderAction(action: OperatorOrderAction) {
        when (action) {
            OperatorOrderAction.CREATE, OperatorOrderAction.EDIT -> openOrderEditor(action)
            OperatorOrderAction.PAID ->
                local.value = local.value.copy(overlay = OperatorDialogOverlay.Confirm(OperatorConfirmKind.ORDER_PAID))
            OperatorOrderAction.PROCESSING ->
                local.value = local.value.copy(overlay = OperatorDialogOverlay.Confirm(OperatorConfirmKind.ORDER_PROCESSING))
            OperatorOrderAction.COMPLETE ->
                local.value = local.value.copy(overlay = OperatorDialogOverlay.Confirm(OperatorConfirmKind.ORDER_COMPLETE))
            OperatorOrderAction.CANCEL ->
                local.value = local.value.copy(overlay = OperatorDialogOverlay.Confirm(OperatorConfirmKind.ORDER_CANCEL))
        }
    }

    override fun onOrderVisibilityClick() {
        local.value = local.value.copy(isOrderVisible = !local.value.isOrderVisible)
    }

    override fun onOrderDescriptionChange(value: String) {
        local.value = local.value.copy(orderDescription = value)
    }

    override fun onOrderAmountChange(value: String) {
        local.value = local.value.copy(orderAmountInput = value)
    }

    override fun onOrderConfirm() {
        val current = local.value
        if (current.orderDescription.isBlank() || current.orderAmountInput.isBlank()) {
            local.value = current.copy(error = UiText(Res.string.operator_order_required))
            return
        }
        sendCommand(
            type = "ORDER_CREATED",
            description = current.orderDescription.trim(),
            amount = current.orderAmountInput.trim(),
            onSuccess = { local.value = local.value.copy(overlay = null) },
        )
    }

    override fun onBlockClick() {
        local.value = local.value.copy(overlay = OperatorDialogOverlay.BlockReason, blockReason = "")
    }

    override fun onBlockReasonChange(value: String) {
        local.value = local.value.copy(blockReason = value)
    }

    override fun onBlockConfirm() {
        val reason = local.value.blockReason.trim()
        if (reason.isEmpty()) {
            local.value = local.value.copy(error = UiText(Res.string.operator_reason_required))
            return
        }
        scope.launch {
            when (val result = deps.operatorApi.blockClient(dialogId, reason)) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { deps.dialogsRepository.upsertFromServer(listOf(it)) }
                    local.value = local.value.copy(overlay = null, blockReason = "")
                }

                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    override fun onUnblockClick() {
        local.value = local.value.copy(overlay = null)
        scope.launch {
            when (val result = deps.operatorApi.unblockClient(dialogId)) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { deps.dialogsRepository.upsertFromServer(listOf(it)) }
                }

                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    override fun onRelease() {
        local.value = local.value.copy(overlay = OperatorDialogOverlay.Confirm(OperatorConfirmKind.RELEASE))
    }

    override fun onCloseDialog() {
        local.value = local.value.copy(overlay = OperatorDialogOverlay.Confirm(OperatorConfirmKind.CLOSE))
    }

    override fun onConfirmAction() {
        val overlay = local.value.overlay
        if (overlay !is OperatorDialogOverlay.Confirm) return
        local.value = local.value.copy(overlay = null)
        when (val kind = overlay.kind) {
            OperatorConfirmKind.RELEASE -> executeRelease()
            OperatorConfirmKind.CLOSE -> sendCommand("DIALOG_CLOSED")
            OperatorConfirmKind.BLOCK -> Unit
            else -> kind.orderCommandType?.let { sendCommand(it) }
        }
    }

    override fun onLoadOlder() {
        scope.launch {
            val loaded = deps.operatorSyncService.syncOlderMessages(dialogId)
            if (!loaded) {
                local.value = local.value.copy(hasOlder = false)
            }
        }
    }

    override fun onRetry() {
        local.value = local.value.copy(error = null)
        refreshDialog()
    }

    private fun executeRelease() {
        scope.launch {
            when (val result = deps.operatorApi.release(dialogId)) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { deps.dialogsRepository.upsertFromServer(listOf(it)) }
                    onBackClick()
                }

                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    private fun openOrderEditor(action: OperatorOrderAction) {
        val current = state.value
        local.value = local.value.copy(
            overlay = OperatorDialogOverlay.OrderEditor,
            isEditOffer = action == OperatorOrderAction.EDIT,
            orderDescription = if (action == OperatorOrderAction.EDIT) {
                current.orderDescription
            } else {
                ""
            },
            orderAmountInput = if (action == OperatorOrderAction.EDIT) {
                current.orderAmountInput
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
        local.value = local.value.copy(isWorking = true, error = null)
        scope.launch {
            val result = deps.chatsApi.sendOrderCommand(
                dialogId = dialogId,
                request = OrderCommandRequest(type = type, description = description, amount = amount),
            )
            when (result) {
                is AppResult.Success -> {
                    result.value.toDomainOrNull()?.let { deps.dialogsRepository.upsertFromServer(listOf(it)) }
                    local.value = local.value.copy(isWorking = false)
                    onSuccess()
                }

                is AppResult.Failure -> {
                    local.value = local.value.copy(isWorking = false)
                    if (result.error is AppError.Api && result.error.code == "invalid_command_state") {
                        refreshDialog()
                    }
                    handleError(result.error)
                }
            }
        }
    }

    private fun refreshDialog() {
        scope.launch {
            when (val result = deps.operatorApi.getDialog(dialogId)) {
                is AppResult.Success -> result.value.toDomainOrNull()?.let {
                    deps.dialogsRepository.upsertFromServer(listOf(it))
                }

                is AppResult.Failure -> handleError(result.error)
            }
        }
    }

    private fun handleError(error: AppError) {
        local.value = local.value.copy(error = error.toUiText())
        if (OperatorError.requiresProfileRefresh(error)) {
            onForbidden()
        }
    }

    private fun assemble(dialog: Dialog?, localState: Local): OperatorDialogState {
        val actions = dialog?.actions().orEmpty()
        val primary = dialog?.primaryAction()
        val order = dialog?.let {
            if (it.orderNo > 0 || actions.isNotEmpty()) {
                val status = it.orderStatus
                OperatorOrderUi(
                    no = it.orderNo,
                    status = status?.toUiText() ?: UiText(Res.string.operator_order_new),
                    statusTone = status?.toBadgeTone() ?: com.al4apps.chatshop.core.design.model.StatusBadgeTone.NEUTRAL,
                    amount = it.orderAmount?.asDisplayString(),
                    primary = primary,
                    menuActions = actions.filterNot { action -> action == primary },
                )
            } else {
                null
            }
        }

        return OperatorDialogState(
            clientId = dialog?.clientId,
            clientName = dialog?.clientName?.takeIf { it.isNotBlank() },
            clientPhone = dialog?.clientPhone.orEmpty(),
            clientBlocked = dialog?.clientBlocked == true,
            clientBlockReason = dialog?.clientBlockReason,
            order = order,
            hasOrder = dialog != null && dialog.orderNo > 0,
            isOrderVisible = localState.isOrderVisible,
            waitingMinutes = dialog?.waitingMinutes(),
            isClosed = dialog?.status == DialogStatus.CLOSED,
            hasOlder = localState.hasOlder,
            isWorking = localState.isWorking,
            error = localState.error,
            overlay = localState.overlay,
            blockReason = localState.blockReason,
            orderDescription = localState.orderDescription,
            orderAmountInput = localState.orderAmountInput,
            isEditOffer = localState.isEditOffer,
        )
    }

    private fun Dialog.waitingMinutes(): Int? {
        val last = lastMessageAt ?: return null
        if ((lastMessageSeq ?: 0L) <= lastReadSeq) return null
        val minutes = (Clock.System.now() - last).inWholeMinutes
        return minutes.takeIf { it >= 0 }?.toInt()
    }

    private fun Dialog.primaryAction(): OperatorOrderAction? = when (orderStatus) {
        null, OrderStatus.COMPLETED, OrderStatus.CANCELLED -> OperatorOrderAction.CREATE
        OrderStatus.CREATED -> OperatorOrderAction.PAID
        OrderStatus.PAID -> OperatorOrderAction.PROCESSING
        OrderStatus.PROCESSING -> OperatorOrderAction.COMPLETE
        OrderStatus.UNKNOWN -> null
    }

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

    private data class Local(
        val isWorking: Boolean = false,
        val error: UiText? = null,
        val overlay: OperatorDialogOverlay? = null,
        val blockReason: String = "",
        val orderDescription: String = "",
        val orderAmountInput: String = "",
        val isEditOffer: Boolean = false,
        val hasOlder: Boolean = true,
        val isOrderVisible: Boolean = true,
    )
}
