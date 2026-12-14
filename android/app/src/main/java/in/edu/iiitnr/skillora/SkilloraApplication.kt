package `in`.edu.iiitnr.skillora

import android.app.Application
import `in`.edu.iiitnr.skillora.data.NetworkClient
import `in`.edu.iiitnr.skillora.data.SocketManager
import `in`.edu.iiitnr.skillora.data.TokenStore

class SkilloraApplication : Application() {
    lateinit var tokenStore: TokenStore
        private set
    lateinit var networkClient: NetworkClient
        private set
    lateinit var socketManager: SocketManager
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = TokenStore(this)
        networkClient = NetworkClient(tokenStore)
        socketManager = SocketManager(tokenStore)
    }
}
