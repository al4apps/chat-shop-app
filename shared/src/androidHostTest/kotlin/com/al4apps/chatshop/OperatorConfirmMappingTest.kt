package com.al4apps.chatshop

import com.al4apps.chatshop.features.operator.dialog.model.OperatorConfirmKind
import com.al4apps.chatshop.features.operator.dialog.model.orderCommandType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OperatorConfirmMappingTest {

    @Test
    fun orderKindsMapToCommands() {
        assertEquals("ORDER_PAID", OperatorConfirmKind.ORDER_PAID.orderCommandType)
        assertEquals("ORDER_PROCESSING", OperatorConfirmKind.ORDER_PROCESSING.orderCommandType)
        assertEquals("ORDER_COMPLETED", OperatorConfirmKind.ORDER_COMPLETE.orderCommandType)
        assertEquals("ORDER_CANCELLED", OperatorConfirmKind.ORDER_CANCEL.orderCommandType)
    }

    @Test
    fun dialogKindsHaveNoCommand() {
        assertNull(OperatorConfirmKind.RELEASE.orderCommandType)
        assertNull(OperatorConfirmKind.CLOSE.orderCommandType)
        assertNull(OperatorConfirmKind.BLOCK.orderCommandType)
    }
}
