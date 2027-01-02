package com.ntoy.itemo.core.data.network

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

/**
 * API를 호출하고, response를 [NetworkResult]로 바꾼다.
 */
internal object ApiCallUtil {

    /**
     * Http code가 200번대로 왔음에도 success 값이 false인 경우의 에러 메세지.
     */
    private const val NOT_SUCCESS_MESSAGE = "http code가 2xx인데, success = false임."

    /**
     * success인 경우에, response에 data가 없는 경우의 에러 메세지.
     */
    private const val DATA_MISSING_MESSAGE = "response에 data가 없습니다."

    /**
     * response에 data가 있는 API를 호출한다.
     */
    suspend fun <T : Any> execute(call: suspend () -> ApiResponse<T>): NetworkResult<T> =
        runCatching {
            val response = call()
            // 성공 응답으로 잘 왔는지 체크.
            checkSuccess(response)
            // 응답에 data가 포함되어 있는지 체크.
            val data = checkNotNull(response.data) { DATA_MISSING_MESSAGE }
            NetworkResult.Success(data)
        }.getOrElse { toFailure(it) }

    /**
     * response에 data가 없는 API를 호출한다.
     */
    suspend fun executeNoData(call: suspend () -> ApiResponse<Unit>): NetworkResult<Unit> =
        runCatching {
            val response = call()
            checkSuccess(response)
            // 응답이 왔다면, data가 필요 없는 호출이므로 성공으로 처리한다.
            NetworkResult.Success(Unit)
        }.getOrElse { toFailure(it) }

    /**
     * 서버는 Fail을 4xx, 5xx로 알려 준다.
     * 2xx인데 success가 false면 실패로 처리해야 한다.
     */
    private fun checkSuccess(response: ApiResponse<*>) {
        // success가 false인 경우 실패로 처리하도록 exception 발생.
        check(response.success) {
            "$NOT_SUCCESS_MESSAGE ${response.error}"
        }
    }

    /**
     * throwable을 우리가 정의한 [NetworkResult.Failure]로 parsing한다.
     */
    private fun toFailure(throwable: Throwable): NetworkResult.Failure = when (throwable) {
        // runCatching은 코루틴 cancel까지 catch한다. 따라서 이때만 다시 던진다.
        is CancellationException -> throw throwable

        is HttpException -> toHttpFailure(throwable)

        is IOException -> NetworkResult.Failure.Connection(throwable)

        else -> NetworkResult.Failure.Unknown(throwable)
    }

    /**
     * HTTP Error parsing.
     */
    private fun toHttpFailure(exception: HttpException): NetworkResult.Failure.Http {
        val error = runCatching {
            parseError(exception)
        }.getOrNull()

        // Http Fail Data class로 변환하여 반환.
        return NetworkResult.Failure.Http(
            status = exception.code(),
            errorCode = error?.code,
            message = error?.message
        )
    }

    private fun parseError(exception: HttpException): ErrorDetail? {
        // exception에서 실패 정보를 읽어내기 위해 error body를 꺼내옴.
        val body = exception.response()?.errorBody()?.string() ?: return null
        // error body에서 error를 꺼내 읽는다.
        return NetworkProvider.json.decodeFromString(ErrorResponse.serializer(), body).error
    }
}
