package com.omnider.error

open class OmniderException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class ApiException(
    message: String,
    val statusCode: Int,
    val body: Any? = null,
) : OmniderException(message)
