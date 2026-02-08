package com.socialsellers.stepkaro.models.transactions

import com.socialsellers.stepkaro.models.banner.Meta

data class TransactionsResponse(
    val `data`: List<TransactionsData>,
    val meta: Meta
)