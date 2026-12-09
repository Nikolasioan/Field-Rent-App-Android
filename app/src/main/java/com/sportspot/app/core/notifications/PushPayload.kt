package com.sportspot.app.core.notifications

import java.time.OffsetDateTime

/** The data of a push message (all strings), as sent by the API. */
data class PushPayload(
    val id: String,
    val type: String,
    val category: NotificationCategory,
    val title: String,
    val body: String,
    val link: String?,
    val tag: String,
    val sentAtMillis: Long?,
) {
    companion object {
        fun from(data: Map<String, String>): PushPayload? {
            val title = data["title"]?.takeIf { it.isNotBlank() } ?: return null
            val category = NotificationCategory.from(data["category"]) ?: return null
            val id = data["id"].orEmpty()
            return PushPayload(
                id = id,
                type = data["type"].orEmpty(),
                category = category,
                title = title.take(200),
                body = data["body"].orEmpty().take(600),
                link = data["link"]?.takeIf { it.isNotBlank() },
                tag = data["tag"]?.takeIf { it.isNotBlank() } ?: id,
                sentAtMillis = data["sent_at"]?.let { runCatching { OffsetDateTime.parse(it).toInstant().toEpochMilli() }.getOrNull() },
            )
        }
    }
}
