package com.socialsellers.stepkaro.models.terms

import com.google.gson.annotations.SerializedName

data class StorePolicyResponse(
    @SerializedName("data")
    val data: TermsData
)

data class TermsData(
    @SerializedName("terms_and_conditions")
    val termsAndConditions: String
)

