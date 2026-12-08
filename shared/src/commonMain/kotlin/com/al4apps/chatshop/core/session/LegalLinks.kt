package com.al4apps.chatshop.core.session

/** Ссылки на юридические документы, полученные из `/me`. */
data class LegalLinks(
    val privacyUrl: String,
    val termsUrl: String,
    val deleteAccountUrl: String,
)
