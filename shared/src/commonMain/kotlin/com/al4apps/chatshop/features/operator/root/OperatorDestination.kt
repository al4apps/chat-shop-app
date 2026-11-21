package com.al4apps.chatshop.features.operator.root

import com.al4apps.chatshop.core.session.SessionUser
import com.al4apps.chatshop.features.operator.domain.Permission
import com.al4apps.chatshop.features.operator.domain.RolePermissions

/** Куда операторское приложение должно отправить пользователя по профилю. */
enum class OperatorDestination {
    LOADING,
    DENIED,
    HOME,
}

/** Чистая функция роутинга: используется компонентом и покрывается тестом. */
fun destinationFor(user: SessionUser?): OperatorDestination {
    if (user == null) return OperatorDestination.LOADING

    val permissions = RolePermissions.of(user.role)
    return if (Permission.QUEUE_VIEW in permissions) {
        OperatorDestination.HOME
    } else {
        OperatorDestination.DENIED
    }
}
