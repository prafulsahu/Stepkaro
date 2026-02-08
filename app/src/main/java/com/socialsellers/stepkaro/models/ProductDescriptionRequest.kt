package com.socialsellers.stepkaro.models

class ProductDescriptionRequest constructor(var products: List<String> = emptyList()) {
    constructor(id: Int) : this(listOf(id.toString()))
    constructor(id: String) : this(listOf(id))
}
