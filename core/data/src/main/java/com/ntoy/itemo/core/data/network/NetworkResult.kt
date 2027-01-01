package com.ntoy.itemo.core.data.network

import java.io.IOException

/**
 * API call의 결과.
 *
 * data 모듈 안에서만 사용한다.
 */
internal sealed interface NetworkResult<out T> {

    data class Success<T>(val data: T) : NetworkResult<T>

    sealed interface Failure : NetworkResult<Nothing> {
        /**
         * 서버가 2xx가 아닌 status code로 응답.
         *
         * @property status HTTP 상태 코드.
         * @property errorCode error body가 약속한 format이 아니면 null.
         * @property message error body가 약속한 format이 아니면 null.
         */
        data class Http(val status: Int, val errorCode: String?, val message: String?) : Failure

        /**
         * 서버에 연결하지 못했거나 response를 받는 중에 끊겼다.
         */
        data class Connection(val cause: IOException) : Failure

        /**
         * 그 외의 실패. (ex. response 파싱 실패)
         */
        data class Unknown(val cause: Throwable) : Failure
    }
}
