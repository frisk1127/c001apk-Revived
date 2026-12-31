package com.example.c001apk.compose.logic.model

data class VoteResponse(
    val status: Int? = null,
    val error: Int? = null,
    val message: String? = null,
    val data: HomeFeedResponse.Vote? = null,
)
