package com.al4apps.chatshop.features.operator.root

import com.al4apps.chatshop.features.auth.AuthComponent
import com.al4apps.chatshop.features.operator.admin.OperatorAdminComponent
import com.al4apps.chatshop.features.operator.data.dto.AppVersionDto
import com.al4apps.chatshop.features.operator.clientinfo.OperatorClientInfoComponent
import com.al4apps.chatshop.features.operator.dialog.OperatorDialogComponent
import com.al4apps.chatshop.features.operator.home.OperatorHomeComponent
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

/** Корень операторского приложения: авторизация, отказ, home и админка. */
interface OperatorRootComponent {

    val stack: Value<ChildStack<*, Child>>

    sealed interface Child {

        data object Loading : Child

        class Auth(val component: AuthComponent) : Child

        class Denied(val onLogout: () -> Unit) : Child

        class Home(val component: OperatorHomeComponent) : Child

        class Admin(val component: OperatorAdminComponent) : Child

        class Dialog(val component: OperatorDialogComponent) : Child

        class ClientInfo(val component: OperatorClientInfoComponent) : Child

        class Update(val info: AppVersionDto, val onContinue: () -> Unit) : Child
    }
}
