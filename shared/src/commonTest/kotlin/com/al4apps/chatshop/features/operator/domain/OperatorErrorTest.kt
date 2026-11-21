package com.al4apps.chatshop.features.operator.domain

import com.al4apps.chatshop.core.network.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OperatorErrorTest {

    @Test
    fun classifiesQueueAndAssignActions() {
        assertEquals(
            OperatorErrorKind.PermissionDenied(Permission.QUEUE_VIEW),
            OperatorError.classify(AppError.Api(403, "Forbidden", null, code = "permission_denied", action = "dialog.queue")),
        )
        assertEquals(
            OperatorErrorKind.PermissionDenied(Permission.DIALOG_TAKE),
            OperatorError.classify(AppError.Api(403, "Forbidden", null, code = "permission_denied", action = "dialog.assign")),
        )
        assertEquals(
            OperatorErrorKind.PermissionDenied(Permission.DIALOG_CONVERSE),
            OperatorError.classify(AppError.Api(403, "Forbidden", null, code = "permission_denied", action = "dialog.converse")),
        )
        assertEquals(
            OperatorErrorKind.PermissionDenied(Permission.DIALOG_ORDERS),
            OperatorError.classify(AppError.Api(403, "Forbidden", null, code = "permission_denied", action = "dialog.command")),
        )
        assertEquals(
            OperatorErrorKind.PermissionDenied(Permission.CLIENT_VIEW),
            OperatorError.classify(AppError.Api(403, "Forbidden", null, code = "permission_denied", action = "dialog.block_client")),
        )
    }

    @Test
    fun classifiesConflictCodes() {
        assertEquals(
            OperatorErrorKind.AlreadyAssigned,
            OperatorError.classify(AppError.Api(409, "Conflict", null, code = "dialog_already_assigned")),
        )
        assertEquals(
            OperatorErrorKind.LimitReached,
            OperatorError.classify(AppError.Api(409, "Conflict", null, code = "limit_reached")),
        )
        assertEquals(
            OperatorErrorKind.DialogClosed,
            OperatorError.classify(AppError.Api(409, "Conflict", null, code = "dialog_closed")),
        )
        assertEquals(
            OperatorErrorKind.InvalidCommandState,
            OperatorError.classify(AppError.Api(409, "Conflict", null, code = "invalid_command_state")),
        )
    }

    @Test
    fun classifiesValidationAndNotFound() {
        assertEquals(
            OperatorErrorKind.QueryTooShort,
            OperatorError.classify(AppError.Api(400, "Bad Request", null, code = "query_too_short")),
        )
        assertEquals(
            OperatorErrorKind.ReasonRequired,
            OperatorError.classify(AppError.Api(400, "Bad Request", null, code = "reason_required")),
        )
        assertEquals(
            OperatorErrorKind.NotFound,
            OperatorError.classify(AppError.Api(404, "Not Found", null, code = "not_found")),
        )
        assertEquals(
            OperatorErrorKind.RateLimited,
            OperatorError.classify(AppError.Api(429, "Too Many", null, code = "rate_limited")),
        )
        assertEquals(OperatorErrorKind.Network, OperatorError.classify(AppError.Network))
    }

    @Test
    fun refreshesProfileAfterForbidden() {
        assertTrue(
            OperatorError.requiresProfileRefresh(
                AppError.Api(403, "Forbidden", null, code = "permission_denied"),
            ),
        )
        assertFalse(
            OperatorError.requiresProfileRefresh(
                AppError.Api(409, "Conflict", null, code = "dialog_closed"),
            ),
        )
    }
}
