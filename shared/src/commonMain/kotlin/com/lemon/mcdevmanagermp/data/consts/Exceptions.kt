package com.lemon.mcdevmanagermp.data.consts

class NetworkException(message: String, cause: Exception?) : Exception(message, cause)
class LoginException(message: String? = null) : Exception(message)
class NeteaseLoginException(
    val ret: Int,
    val dt: String = "",
    message: String
) : Exception(message)
class CookiesExpiredException : Exception("Cookies 已过期")
class CookiesNotValidException : Exception("Cookies 不合法")

/** 服务端返回月度首次提审额度耗尽错误（status=fail 且顶层携带整数 used/limit）。 */
class SubmissionQuotaExceededException(
    val used: Int,
    val limit: Int,
    message: String
) : Exception(message)