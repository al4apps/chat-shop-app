package com.al4apps.chatshop.di

import com.al4apps.chatshop.db.ChatShopDatabase
import com.al4apps.chatshop.core.db.LocalChatDataCleaner
import com.al4apps.chatshop.core.network.ApiConfig
import com.al4apps.chatshop.core.network.HttpClientFactory
import com.al4apps.chatshop.core.session.AccountDataIsolator
import com.al4apps.chatshop.core.session.KSafeTokenStorage
import com.al4apps.chatshop.core.session.SessionManager
import com.al4apps.chatshop.core.session.SessionTokenCoordinator
import com.al4apps.chatshop.core.settings.AppPreferences
import com.al4apps.chatshop.core.settings.KSafeAppPreferences
import com.al4apps.chatshop.features.account.data.AccountApi
import com.al4apps.chatshop.features.account.data.DefaultAccountApi
import com.al4apps.chatshop.features.account.data.DefaultAccountInteractor
import com.al4apps.chatshop.features.account.data.TestAccountApi
import com.al4apps.chatshop.features.account.domain.AccountInteractor
import com.al4apps.chatshop.features.auth.data.AuthApi
import com.al4apps.chatshop.features.auth.data.DefaultAuthApi
import com.al4apps.chatshop.features.auth.data.DefaultAuthInteractor
import com.al4apps.chatshop.features.auth.data.TestAuthApi
import com.al4apps.chatshop.features.auth.domain.AuthInteractor
import com.al4apps.chatshop.features.chats.data.ChatsApi
import com.al4apps.chatshop.features.chats.data.DefaultChatsApi
import com.al4apps.chatshop.features.chats.data.DefaultChatsInteractor
import com.al4apps.chatshop.features.chats.data.DefaultDialogsRepository
import com.al4apps.chatshop.features.chats.data.DefaultFilesRepository
import com.al4apps.chatshop.features.chats.data.DefaultMessagesInteractor
import com.al4apps.chatshop.features.chats.data.DefaultMessagesRepository
import com.al4apps.chatshop.features.chats.data.test.TestChatsApi
import com.al4apps.chatshop.features.chats.data.test.TestChatsStore
import com.al4apps.chatshop.features.chats.domain.ChatsInteractor
import com.al4apps.chatshop.features.chats.domain.DialogsRepository
import com.al4apps.chatshop.features.chats.domain.FilesRepository
import com.al4apps.chatshop.features.chats.domain.MessagesInteractor
import com.al4apps.chatshop.features.chats.domain.MessagesRepository
import com.al4apps.chatshop.features.chats.domain.model.SenderRole
import com.al4apps.chatshop.features.operator.data.AdminApi
import com.al4apps.chatshop.features.operator.data.AppVersionApi
import com.al4apps.chatshop.features.operator.data.DefaultAdminApi
import com.al4apps.chatshop.features.operator.data.DefaultAppVersionApi
import com.al4apps.chatshop.features.operator.data.DefaultOperatorApi
import com.al4apps.chatshop.features.operator.data.OperatorApi
import com.al4apps.chatshop.services.sync.DefaultSyncApi
import com.al4apps.chatshop.services.sync.SyncApi
import com.al4apps.chatshop.services.sync.test.TestSyncApi
import com.al4apps.chatshop.services.testmode.TestDataInitializer
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

/**
 * Прикладной граф приложения, создаваемый под root-компонентом.
 *
 * Все объекты создаются лениво — при первом обращении, поэтому экраны,
 * до которых пользователь не дошёл, не тянут свои зависимости.
 * Платформенные объекты приходят из [PlatformDeps].
 */
class AppGraph(
    private val platform: PlatformDeps,
) {

    val appConfig: AppConfig = platform.appConfig

    private val mutableAppForeground = MutableStateFlow(false)

    /** Приложение на переднем плане; обновляется root-компонентом. */
    val appForeground: StateFlow<Boolean> = mutableAppForeground.asStateFlow()

    fun setAppForeground(foreground: Boolean) {
        mutableAppForeground.value = foreground
    }

    val apiConfig: ApiConfig by lazy { ApiConfig(baseUrl = appConfig.apiBaseUrl) }

    val json: Json by lazy {
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
    }

    /** Сбрасывает кэш Bearer-токена в HTTP-клиенте; заполняется после создания клиента. */
    private var clearHttpAuthCache: (() -> Unit)? = null

    val tokens: SessionTokenCoordinator by lazy {
        SessionTokenCoordinator(
            storage = KSafeTokenStorage(ksafe = platform.vault),
            onTokensChanged = { clearHttpAuthCache?.invoke() },
        )
    }

    val sessionManager: SessionManager by lazy {
        SessionManager(hasTokens = { tokens.readInitial() != null })
    }

    val appPreferences: AppPreferences by lazy { KSafeAppPreferences(prefs = platform.prefs) }

    val database: ChatShopDatabase by lazy {
        ChatShopDatabase(driver = platform.databaseFactory.createDriver())
    }

    val httpClient: HttpClient by lazy {
        HttpClientFactory(
            engine = platform.httpEngine,
            config = apiConfig,
            json = json,
            tokens = tokens,
            sessionManager = sessionManager,
        ).create().also { client ->
            clearHttpAuthCache = { client.authProvider<BearerAuthProvider>()?.clearToken() }
        }
    }

    /** Клиент без Authorization — для presigned-файлов. */
    val plainHttpClient: HttpClient by lazy {
        HttpClient(platform.httpEngine) {
            expectSuccess = false
        }
    }

    val testStore: TestChatsStore? by lazy {
        if (appConfig.testMode) TestChatsStore() else null
    }

    val authApi: AuthApi by lazy {
        val store = testStore
        if (store != null) TestAuthApi() else DefaultAuthApi(client = httpClient)
    }

    val chatsApi: ChatsApi by lazy {
        val store = testStore
        if (store != null) TestChatsApi(store = store) else DefaultChatsApi(client = httpClient)
    }

    val syncApi: SyncApi by lazy {
        val store = testStore
        if (store != null) TestSyncApi(store = store) else DefaultSyncApi(client = httpClient)
    }

    val operatorApi: OperatorApi by lazy { DefaultOperatorApi(client = httpClient) }

    val adminApi: AdminApi by lazy { DefaultAdminApi(client = httpClient) }

    val appVersionApi: AppVersionApi by lazy { DefaultAppVersionApi(client = httpClient) }

    val dialogsRepository: DialogsRepository by lazy { DefaultDialogsRepository(db = database) }

    val messagesRepository: MessagesRepository by lazy { DefaultMessagesRepository(db = database) }

    val filesRepository: FilesRepository by lazy { DefaultFilesRepository(db = database) }

    val userDataCleaner by lazy { LocalChatDataCleaner(db = database) }

    val accountDataIsolator: AccountDataIsolator by lazy {
        AccountDataIsolator(
            preferences = appPreferences,
            cleaner = userDataCleaner,
        )
    }

    val accountApi: AccountApi by lazy {
        if (appConfig.testMode) TestAccountApi() else DefaultAccountApi(client = httpClient)
    }

    val accountInteractor: AccountInteractor by lazy {
        DefaultAccountInteractor(
            api = accountApi,
            dataCleaner = userDataCleaner,
            tokens = tokens,
            sessionManager = sessionManager,
        )
    }

    val authInteractor: AuthInteractor by lazy {
        DefaultAuthInteractor(
            authApi = authApi,
            tokens = tokens,
            sessionManager = sessionManager,
            accountDataIsolator = accountDataIsolator,
        )
    }

    val chatsInteractor: ChatsInteractor by lazy {
        DefaultChatsInteractor(
            chatsApi = chatsApi,
            dialogsRepository = dialogsRepository,
        )
    }

    val messagesInteractor: MessagesInteractor by lazy {
        DefaultMessagesInteractor(
            messagesRepository = messagesRepository,
            fileStore = platform.fileStore,
            localSenderRole = if (appConfig.appRole == AppRole.OPERATOR) {
                SenderRole.OPERATOR
            } else {
                SenderRole.CLIENT
            },
        )
    }

    init {
        val store = testStore
        if (store != null) {
            TestDataInitializer(
                db = database,
                store = store,
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            )
        }
    }
}
