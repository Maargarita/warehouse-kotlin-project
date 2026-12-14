package org.example.warehouse.core.ui

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val displayFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")

fun formatDateTime(iso: String?): String {
    if (iso.isNullOrBlank()) return "—"
    val parsed = runCatching {
        OffsetDateTime.parse(iso)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(displayFormatter)
    }.getOrNull() ?: runCatching {
        java.time.LocalDateTime.parse(iso).format(displayFormatter)
    }.getOrNull()
    return parsed ?: iso
}
