package com.al4apps.chatshop.features.operator.domain

import com.al4apps.chatshop.core.network.AppError
import kotlin.test.Test
import kotlin.test.assertEquals

class OperatorErrorTest {

    @Test
    fun ownDialogHasDedicatedKind() {
        val error = AppError.Api(
            status = 409,
            title = "Conflict",
            detail = "Нельзя взять свой диалог",
            code = "cannot_assign_own_dialog",
        )

        assertEquals(OperatorErrorKind.OwnDialog, OperatorError.classify(error))
    }

    @Test
    fun alreadyAssignedStillClassified() {
        val error = AppError.Api(
            status = 409,
            title = "Conflict",
            detail = null,
            code = "dialog_already_assigned",
        )

        assertEquals(OperatorErrorKind.AlreadyAssigned, OperatorError.classify(error))
    }
}
