package com.example.ucp2pam_0188.data.model

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>
    data class Error(
        val message: String,
        val statusCode: Int? = null,
        val isUnauthorized: Boolean = false
    ) : ApiResult<Nothing>
}

private data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

private data class ApiErrorEnvelope(
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

object ApiErrorParser {
    private val gson = Gson()

    fun parse(errorBody: String?, statusCode: Int): String {
        if (!errorBody.isNullOrBlank()) {
            val parsed = runCatching {
                gson.fromJson(errorBody, ApiErrorEnvelope::class.java)
            }.getOrNull()

            val directMessage = parsed?.message?.trim()
            if (!directMessage.isNullOrEmpty()) return directMessage

            val validationMessage = parsed?.errors?.firstOrNull { !it.msg.isNullOrBlank() }?.msg?.trim()
            if (!validationMessage.isNullOrEmpty()) return validationMessage
        }

        return when (statusCode) {
            400 -> "Data yang dikirim tidak valid."
            401, 403 -> "Sesi habis atau token tidak valid. Silakan login ulang."
            404 -> "Data tidak ditemukan."
            409 -> "Data sudah terdaftar."
            in 500..599 -> "Terjadi kesalahan pada server."
            else -> "Permintaan gagal (kode $statusCode)."
        }
    }

    fun fromThrowable(throwable: Throwable): ApiResult.Error {
        if (throwable is CancellationException) throw throwable

        return when (throwable) {
            is HttpException -> {
                val code = throwable.code()
                val raw = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
                ApiResult.Error(
                    message = parse(raw, code),
                    statusCode = code,
                    isUnauthorized = code == 401 || code == 403
                )
            }
            is SocketTimeoutException -> ApiResult.Error(
                "Koneksi ke server timeout. Pastikan backend berjalan dan izin jaringan lokal aktif."
            )
            is ConnectException, is UnknownHostException ->
                ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan.")
            is IOException -> ApiResult.Error("Gangguan koneksi jaringan. Periksa koneksi Anda.")
            else -> ApiResult.Error(throwable.message ?: "Terjadi kesalahan yang tidak diketahui.")
        }
    }
}

suspend inline fun <T, R> safeApiCall(
    crossinline call: suspend () -> Response<T>,
    crossinline messageOf: (T) -> String? = { null },
    crossinline transform: (T) -> R?
): ApiResult<R> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            val mapped = body?.let(transform)
            if (mapped != null) {
                ApiResult.Success(data = mapped, message = body.let(messageOf))
            } else {
                ApiResult.Error("Respons server kosong.", statusCode = response.code())
            }
        } else {
            val code = response.code()
            val raw = runCatching { response.errorBody()?.string() }.getOrNull()
            ApiResult.Error(
                message = ApiErrorParser.parse(raw, code),
                statusCode = code,
                isUnauthorized = code == 401 || code == 403
            )
        }
    } catch (t: Throwable) {
        ApiErrorParser.fromThrowable(t)
    }
}
