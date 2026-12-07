package com.example.ucp2pam_0188.ui.hewan

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val BULAN_INDO = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

fun formatRupiah(amount: Int): String = formatRupiah(amount.toLong())

fun formatRupiah(amount: Long): String {
    val negative = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    val grouped = buildString {
        for (i in digits.indices) {
            if (i > 0 && (digits.length - i) % 3 == 0) append('.')
            append(digits[i])
        }
    }
    return if (negative) "-Rp $grouped" else "Rp $grouped"
}

fun formatTanggalIndo(raw: String?): String {
    val cleaned = raw?.trim().orEmpty()
    if (cleaned.isEmpty()) return "Belum dicatat"

    val datePart = cleaned.take(10)
    if (!ISO_DATE_REGEX.matches(datePart)) return cleaned

    val parts = datePart.split('-')
    val year = parts[0]
    val month = parts[1].toIntOrNull() ?: return cleaned
    val day = parts[2].toIntOrNull() ?: return cleaned
    if (month !in 1..12 || day !in 1..31) return cleaned

    return "$day ${BULAN_INDO[month - 1]} $year"
}

fun millisToIsoDate(utcMillis: Long): String =
    utcIsoDateFormat().format(Date(utcMillis))

fun isoDateToMillis(isoDate: String?): Long? {
    val cleaned = isoDate?.trim().orEmpty()
    if (!ISO_DATE_REGEX.matches(cleaned)) return null
    return runCatching { utcIsoDateFormat().parse(cleaned)?.time }.getOrNull()
}

private fun utcIsoDateFormat(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }

object HewanValidator {
    const val MAX_HARGA = Int.MAX_VALUE // Batas INT bertanda pada MySQL

    fun validateNama(value: String): String? =
        if (value.trim().isEmpty()) "Nama hewan wajib diisi" else null

    fun validateJenis(value: String): String? =
        if (value.trim().isEmpty()) "Jenis hewan wajib diisi" else null

    fun validateHarga(value: String): String? {
        val cleaned = value.trim()
        if (cleaned.isEmpty()) return "Harga wajib diisi"
        val parsed = cleaned.toLongOrNull()
            ?: return "Harga harus berupa angka bulat"
        if (parsed < 1 || parsed > MAX_HARGA) {
            return "Harga harus antara 1 sampai 2.147.483.647"
        }
        return null
    }

    fun validateTanggalLahir(value: String): String? {
        val cleaned = value.trim()
        if (cleaned.isEmpty()) return null
        if (!ISO_DATE_REGEX.matches(cleaned) || isoDateToMillis(cleaned) == null) {
            return "Format tanggal salah (YYYY-MM-DD)"
        }
        return null
    }
}
