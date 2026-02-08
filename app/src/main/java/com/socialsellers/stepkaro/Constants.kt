package com.socialsellers.stepkaro

object Constants {
    val KEY_NAME_UPLOADS = "file"

    enum class MODE_OF_PAYMENT(val value: String) {
        PREPAID("PREPAID"),
        COD("COD"),
        QR_AND_BANK("QR_AND_BANK"),
        WALLET("WALLET"),
        QR("QR"),
        BANK("BANK")
    }

    enum class COUPON(val value: String) {
        PERCENTAGE("PERCENTAGE"),
        FLAT("FLAT"),
    }

    enum class PRODUCT_TYPE(val value: String) {
        PRODUCT("PRODUCT"),
        SERVICE("SERVICE"),
    }

    enum class ORDER_TYPE(val value: String) {
        All("all"),
        NEW("new"),
        Confirm("confirm"),
        Accepted("accepted"),
        Declined("declined"),
        Dispatched("dispatched"),
        Delivered("delivered"),
        Book_Transport("book_transport"),
        Rto("rto"),
        Return_Accepted("return_accepted"),
    }


    enum class StoreMode(val value: String) {
        WHATSAPP("WHATSAPP"),
        B2B("B2B"),
        ECOM("E-COMMERCE"),
        RESELLER_ECOM("RESELLER_ECOM"),
        RESELLER_ECOMMERCE("RESELLER-ECOMMERCE"),
    }

    enum class UserAuth(val value: String) {
        Firebase("FIREBASE"),
        Msg91("MSG91"),
    }

    enum class PaymentGateway(val value: String) {
        PhonePe("PHONEPE"),
        RazorPay("RAZORPAY"),
        CashFree("CASHFREE"),
        None("NONE"),
    }
}