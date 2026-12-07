package com.al4apps.chatshop.features.operator.data

import kotlinx.coroutines.CoroutineScope

/** Три серверных списка оператора: очередь, активные, история. */
class OperatorDialogsStores(
    api: OperatorApi,
    scope: CoroutineScope,
) {
    val queue = OperatorDialogsStore(api, scope, defaultQuery = { DialogListQuery.queue() })
    val mine = OperatorDialogsStore(api, scope, defaultQuery = { DialogListQuery.active() })
    val history = OperatorDialogsStore(api, scope, defaultQuery = { DialogListQuery.history() })
}
