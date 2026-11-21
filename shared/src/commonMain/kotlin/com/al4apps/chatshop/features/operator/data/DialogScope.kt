package com.al4apps.chatshop.features.operator.data

/** Рабочий список оператора. `MINE` — «свои» диалоги участия, не рабочий список. */
enum class DialogScope(val wire: String) {
    QUEUE("queue"),
    ASSIGNED("assigned"),
}
