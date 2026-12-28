package com.ilkinbayramov.psst.data.dto

/** Sent to the backend by name. Keep in sync with ReportReason there. */
enum class ReportReason {
    HARASSMENT,
    SEXUAL_CONTENT,
    SPAM,
    UNDERAGE,
    OTHER
}
