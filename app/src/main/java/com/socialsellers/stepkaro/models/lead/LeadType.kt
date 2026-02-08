package com.socialsellers.stepkaro.models.lead

object Lead {

    enum class Status(val value: String) {
        NEW("NEW"),
        CALLING("CALLING"),
        CALLED("CALLED"),
        CONVERTED("CONVERTED"),
        COMPLETED("COMPLETED"),
    }

    enum class Source(val value: String) {
        WHATSAPP("WHATSAPP"),
        APP("APP"),
        INSTAGRAM("INSTAGRAM"),
        SOCIAL_SELLER_WEBSITE("SOCIAL_SELLER_WEBSITE"),
        YOUTUBE_CHANNEL("YOUTUBE_CHANNEL"),
    }
}