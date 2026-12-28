package com.ilkinbayramov.psst.data.dto

import kotlinx.serialization.Serializable

/**
 * A blocked chat. If the other person wrote anonymously, [displayName] is their anon name; the
 * server does not tell who they are.
 */
@Serializable
data class BlockedUser(
        /** Id of the block, not of the user. */
        val id: String,
        val conversationId: String? = null,
        val displayName: String,
        val bio: String? = null
)
