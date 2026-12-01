package com.lemon.mcdevmanagermp.data.common

import com.lemon.mcdevmanagermp.data.db.AppDatabase
import com.lemon.mcdevmanagermp.data.vo.netease.user.UserInfoVO
import com.lemon.mcdevmanagermp.platform.createAppDatabaseBuilder
import com.lemon.mcdevmanagermp.utils.CookiesStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal data class AccountSession(val generation: Long, val nickname: String)

internal data class AccountState(
    val generation: Long = 0,
    val userInfo: UserInfoVO? = null
) {
    val account: AccountSession?
        get() = userInfo?.nickname?.takeIf { it.isNotBlank() }?.let { AccountSession(generation, it) }
}

object AppContext {
    var cookiesStore = CookiesStore
    val database: AppDatabase by lazy { createAppDatabaseBuilder().build() }
    private val _accountState = MutableStateFlow(AccountState())
    internal val accountState = _accountState.asStateFlow()
    internal val currentAccount: AccountSession? get() = accountState.value.account
    val userInfo: UserInfoVO? get() = accountState.value.userInfo

    internal fun updateUserInfo(generation: Long, userInfo: UserInfoVO?) {
        _accountState.update { state ->
            if (state.generation == generation) state.copy(userInfo = userInfo) else state
        }
    }

    internal fun resetAccountSession() {
        _accountState.update { AccountState(generation = it.generation + 1) }
    }
}
