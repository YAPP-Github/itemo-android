package com.ntoy.itemo.core.data.network

import kotlinx.serialization.Serializable

/**
 * server의 response 공통 format.
 *
 * @property data 성공했을 때의 data. 실패했거나 돌려줄 값이 없는 API면 null.
 * @property error 실패 사유. 성공하면 null.
 */
@Serializable
internal data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ErrorDetail? = null
)

/**
 * 실패 응답에서 [error]만 읽는다.
 */
@Serializable
internal data class ErrorResponse(val error: ErrorDetail? = null)

/**
 * @property code Fail Code.
 * @property message description.
 */
@Serializable
internal data class ErrorDetail(val code: String? = null, val message: String? = null)
