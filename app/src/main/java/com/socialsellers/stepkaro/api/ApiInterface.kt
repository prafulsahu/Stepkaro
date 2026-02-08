package com.socialsellers.stepkaro.api

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.socialsellers.stepkaro.dialog.UpdateGSTRequest
import com.socialsellers.stepkaro.dialog.UpdateUserRequest
import com.socialsellers.stepkaro.models.FCM
import com.socialsellers.stepkaro.models.MyEnquiresListModal
import com.socialsellers.stepkaro.models.PhoneNumberAndOTP
import com.socialsellers.stepkaro.models.ProductDescriptionRequest
import com.socialsellers.stepkaro.models.ProductDescriptionResponse
import com.socialsellers.stepkaro.models.ProductRandomResponse
import com.socialsellers.stepkaro.models.ReturnRequestListModal
import com.socialsellers.stepkaro.models.SelectedProductsRequest
import com.socialsellers.stepkaro.models.SelectedProductsVariantRequest
import com.socialsellers.stepkaro.models.SingleSubCategoryResponse
import com.socialsellers.stepkaro.models.SubCategoryProductResponse
import com.socialsellers.stepkaro.models.WhatsAppGroupResponse
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse
import com.socialsellers.stepkaro.models.address.post.AddressAddReq
import com.socialsellers.stepkaro.models.address.post.AddressAddResponse
import com.socialsellers.stepkaro.models.address.put.AddressDTO
import com.socialsellers.stepkaro.models.auth.AuthResponse
import com.socialsellers.stepkaro.models.auth.AuthResponseDatum
import com.socialsellers.stepkaro.models.auth.LoginRequest
import com.socialsellers.stepkaro.models.auth.RegisterRequest
import com.socialsellers.stepkaro.models.auth.UserInfoResponse
import com.socialsellers.stepkaro.models.banner.BannerResponse
import com.socialsellers.stepkaro.models.cart.cart_request.CartRequest
import com.socialsellers.stepkaro.models.cart.cart_response.CartResponse
import com.socialsellers.stepkaro.models.category.CategoryProductsResponse
import com.socialsellers.stepkaro.models.category.CategorySubCategoryResponse
import com.socialsellers.stepkaro.models.category.list.CategoryList
import com.socialsellers.stepkaro.models.collection.SingleCollectionResponse
import com.socialsellers.stepkaro.models.collection_static.AllCollectionResponse
import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.global_brand.GlobalBrand
import com.socialsellers.stepkaro.models.lead.Data
import com.socialsellers.stepkaro.models.marquee.MarqueeResponse
import com.socialsellers.stepkaro.models.order.BankDetailsResponse
import com.socialsellers.stepkaro.models.order.CheckOutOrderRes
import com.socialsellers.stepkaro.models.order.FileUploadResponse
import com.socialsellers.stepkaro.models.order.OrderSingleResponse
import com.socialsellers.stepkaro.models.order.PaymentVerifyReq
import com.socialsellers.stepkaro.models.order.SingleOrderBody
import com.socialsellers.stepkaro.models.order.addMoneyResponse
import com.socialsellers.stepkaro.models.order.listing.UploadImagesModal
import com.socialsellers.stepkaro.models.order.listing.newOrderRes.OrderListingResponseNew
import com.socialsellers.stepkaro.models.order.multi.MultiOrderReq
import com.socialsellers.stepkaro.models.order.single.SingleOrderRes
import com.socialsellers.stepkaro.models.order.single.SingleOrderResponse
import com.socialsellers.stepkaro.models.pincode.PinCodeResult
import com.socialsellers.stepkaro.models.plan.PlanId
import com.socialsellers.stepkaro.models.plan.PlansResponse
import com.socialsellers.stepkaro.models.plan_free.PlanFreeResponse
import com.socialsellers.stepkaro.models.product.ReviewBody
import com.socialsellers.stepkaro.models.product.SelectProductResponse
import com.socialsellers.stepkaro.models.product.one.ProductOneResponse
import com.socialsellers.stepkaro.models.product.one.review.ReviewList
import com.socialsellers.stepkaro.models.product.selected.listing.SelectedProductListing
import com.socialsellers.stepkaro.models.store_setting.StoreSettingResponse
import com.socialsellers.stepkaro.models.stories.Stories
import com.socialsellers.stepkaro.models.subscription.SubscriptionOrderResponse
import com.socialsellers.stepkaro.models.terms.StorePolicyResponse
import com.socialsellers.stepkaro.models.transactions.TransactionsResponse
import com.socialsellers.stepkaro.models.transactions.single.SingleTransactionResponse
import com.socialsellers.stepkaro.models.tutorials.TutorialResponse
import com.socialsellers.stepkaro.models.user.UserInfo
import com.socialsellers.stepkaro.models.user.UserStatsModel
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetails
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetailsAddUpdateResponse
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetailsGetResponse
import com.socialsellers.stepkaro.models.variant.one.VariantInfoOneResponse
import com.socialsellers.stepkaro.models.whatsapp_group.WhatsAppGroupsResponse
import com.socialsellers.stepkaro.utils.ConstantVariable.LIST_LIMIT_HOME_PRODUCT
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface ApiInterface {

    //Store Setting
    @GET("store-settings")
    suspend fun storeSetting(): Response<StoreSettingResponse>

    @GET("store-globals")
    suspend fun getGlobalInfo(@Header("Authorization") token: String? = null): Response<GlobalResponse>

    @GET("store-global-brands")
    suspend fun globalBrand(): Response<GlobalBrand>

    //AUTHENTICATION
    //Login
    @POST("store-users/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<AuthResponse>

    //Register
    @POST("store-users")
    suspend fun register(@Body registerRequest: RegisterRequest): Response<AuthResponseDatum>

    //USER
    @GET("store-users/me")
    suspend fun getUserInfo(@Header("Authorization") token: String): Response<UserInfoResponse>

    //USER
    @GET("users/stats")
    suspend fun getUserStats(@Header("Authorization") token: String): Response<UserStatsModel>

    @GET("users/me?populate=businessLogo")
    suspend fun getUserInfoWithBrand(@Header("Authorization") token: String): Response<UserInfo>

    @GET("users/me?populate=transactions")
    suspend fun getUserTransactions(@Header("Authorization") token: String): Response<UserInfo>

    @GET("users/me?populate=wallets")
    suspend fun getUserWallet(@Header("Authorization") token: String): Response<UserInfo>

    @GET("users/me?populate=notifications.image")
    suspend fun getUserNotification(@Header("Authorization") token: String): Response<UserInfo>

    //Leads
    @POST("store-leads")
    suspend fun createEnquiry(
        @Header("Authorization") token: String,
        @Body data: Data
    ): Response<Any>

    @POST("store-users/send-otp")
    suspend fun sendOTPMsg91(
        @Body phoneNumber: PhoneNumberAndOTP
    ): Response<Unit>

    @POST("store-users/verify-otp")
    suspend fun verifyOtpMsg91(
        @Body phoneNumber: PhoneNumberAndOTP
    ): Response<AuthResponse>

    @FormUrlEncoded
    @POST("custom/user/verify")
    suspend fun verifyOTP(
        @Field("verificationId") verificationId: String, @Field("phoneNumber") phoneNumber: String
    ): Response<AuthResponseDatum>

    @POST("store-users/fcm/register")
    fun addFcmToken(
        @Header("Authorization") token: String, @Body fcmToken: FCM
    ): Call<AuthResponseDatum>

    @FormUrlEncoded
    @PUT("store-users/{id}")
    suspend fun updateBrandInfo(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Field("businessLogo") businessLogo: Int?,
        @Field("businessName") businessName: String,
    ): Response<Any>

    @FormUrlEncoded
    @PUT("users/withdraw")
    suspend fun withdrawFromWallet(
        @Header("Authorization") token: String,
        @Field("upiId") upiId: String? = null,
        @Field("accountNumber") accountNumber: String? = null,
        @Field("accountName") accountName: String? = null,
        @Field("ifscCode") ifscCode: String? = null,
    ): Response<AuthResponseDatum>

    //PRODUCTS
    //Get All
    @GET("products")
    suspend fun getProducts(
        @Header("Authorization") token: String,
        @QueryMap(encoded = false) map: Map<String, String>
    ): Response<ProductRandomResponse>

    @GET("products/{id}/selling")
    suspend fun getProductSellingDetails(
        @Path("id") productId: Int,
    ): Response<com.socialsellers.stepkaro.models.product.all.ProductResponse>

    //Search All
//    @GET("custom/search_products/{key}")
//    suspend fun searchProducts(@Path("key") key: String): Response<ProductList>

    //Search With Query Map
    /* @GET("products")
     suspend fun searchProductsMap(@QueryMap(encoded = false) map: Map<String, String>): Response<ProductSearchList>*/
    @GET("search/products")
    suspend fun searchProductsMap(@QueryMap(encoded = false) map: Map<String, String>): Response<ProductRandomResponse>

    @GET("products")
    suspend fun sortFilterProducts(@QueryMap(encoded = false) map: Map<String, String>): Response<ProductRandomResponse>

    @GET("products")
    suspend fun filterProductsMap(@QueryMap(encoded = false) map: Map<String, String>): Response<ProductRandomResponse>

    //Get Random N products
    @GET("products/{num}/random")
    suspend fun getRandomProducts(
        @Header("Authorization") token: String,
        @Path("num") num: Int = LIST_LIMIT_HOME_PRODUCT
    ): Response<ProductRandomResponse>


    //Get One
    @GET("products/{id}")
    suspend fun getOneProductCustom(
        @Path("id") id: Int, @Header("Authorization") token: String
    ): Response<ProductOneResponse>

    @GET("product-reviews/products/{id}")
    suspend fun getProductReviews(
        @Path("id") id: Int, @Header("Authorization") token: String
    ): Response<ReviewList>

    /*//Get One
    @GET("products/{id}")
    suspend fun getOneProduct(
        @Path("id") id: Int,
        @Header("Authorization") token: String
    ): Response<ProductDTO>*/

    //Get Selected
    @POST("products/selected")
    suspend fun getSelectedProduct(@Body data: SelectedProductsRequest): Response<SelectProductResponse>

    @POST("products/selected")
    suspend fun getSelectedProductVariant(@Body data: SelectedProductsVariantRequest): Response<SelectedProductListing>

    //Category
    //Get All
    @GET("categories")
    suspend fun getCategories(
        @Query("pagination[page]") page: Int = 1,
        @Query("pagination[pageSize]") pageSize: Int = 20,
    ): Response<CategoryList>

    @GET("categories/{id}/products")
    suspend fun getCategoryProducts(@Path("id") id: String): Response<CategoryProductsResponse>

//    @GET("categories/{id}?populate[0]=sub_categories.thumbnail")
//    suspend fun getSubCategoryOfCategory(@Path("id") id:String):Response<Any>

    //SubCategory Product Info
    @GET("sub-categories/category/{id}")
    suspend fun getSubCategoryCategory(@Path("id") id: String): Response<CategorySubCategoryResponse>

    //Static Collections
    //GET ALL
//    @GET("collection-statics")
//    suspend fun getStaticCollections(): Response<StaticCollectionResponse>
    @GET("collections")
    suspend fun getCollections(): Response<AllCollectionResponse>

    //Banner
    //GET ALL
    @GET("store-banners")
    suspend fun getBanners(): Response<BannerResponse>

    @GET("store-banners")
    suspend fun getSeparatorBanners(): Response<BannerResponse>

    //Get One Static Collection
    @GET("collection-statics/{id}")
    suspend fun getStaticCollection(@Path("id") id: Int): Response<com.socialsellers.stepkaro.models.collection_static.CollectionResponse>

    //Get Collection By ID
    @GET("collections/{id}/products")
    suspend fun getCollection(@Path("id") id: String): Response<SingleCollectionResponse>

    //Get Collection By TAG
    @FormUrlEncoded
    @POST("collection")
    suspend fun getCollectionByTag(@Field("tag") id: String): Response<SingleCollectionResponse>

    //Address
    //Add Address
    @POST("address")
    suspend fun addAddresses(
        @Header("Authorization") token: String, @Body addressAdd: AddressAddReq
    ): Response<AddressAddResponse>

    @DELETE("address/{id}")
    suspend fun deleteAddress(
        @Header("Authorization") token: String, @Path("id") id: Int
    ): Response<Any>


    @PUT("address/{id}")
    suspend fun updateAddress(
        @Header("Authorization") token: String, @Path("id") id: Int, @Body data: AddressDTO
    ): Response<Any>

    //Get Address User
    @GET("address")
    suspend fun getAddressList(
        @Header("Authorization") token: String,
    ): Response<AddressGetResponse>


    //GET Product Variant Info
    @GET("variants/{id}")
    suspend fun getVariantInfo(
        @Path("id") id: Int,
        @Query("populate[0]", encoded = true) data: String = "product.thumbnail",
//        @Query("populate[1]", encoded = true) data2: String = "bulk_pricings",
    ): Response<VariantInfoOneResponse>


    @POST("custom/createOrder")
    suspend fun createSingleOrder(
        @Header("Authorization") token: String, @Body data: SingleOrderBody
    ): Response<OrderSingleResponse>

    @POST("orders/checkout/wallet")
    suspend fun checkoutCartWallet(
        @Header("Authorization") token: String, @Body data: MultiOrderReq
    ): Response<CheckOutOrderRes>

    @POST("orders/checkout/razorpay")
    suspend fun checkoutCartRazorPay(
        @Header("Authorization") token: String, @Body data: MultiOrderReq
    ): Response<CheckOutOrderRes>

    @POST("add-money-request")
    suspend fun addMoneyRequest(
        @Header("Authorization") token: String, @Body data: MultiOrderReq
    ): Response<addMoneyResponse>

    @POST("orders/checkout/phonepe") // to be updated
    suspend fun checkoutCartPhonePe(
        @Header("Authorization") token: String, @Body data: MultiOrderReq
    ): Response<CheckOutOrderRes>

    @GET("admin/bank-details")
    suspend fun getBankDetails(@Header("Authorization") token: String): Response<BankDetailsResponse>

    @Multipart
    @POST("uploads")
    suspend fun uploadFile(
        @Part file: MultipartBody.Part
    ): Response<List<FileUploadResponse>>

    @POST("orders/verify/razorpay")
    suspend fun verifyOrder(
        @Header("Authorization") token: String, @Body data: PaymentVerifyReq
    ): Response<Any>

    /* @FormUrlEncoded
     @POST("custom/listOrders")
     suspend fun listOrders(
         @Header("Authorization") token: String,
         @Field("tag") tag: String
     ): Response<List<SingleOrderObject>>*/

    @GET("order-variants/store-users")
    suspend fun listOrders(
        @Header("Authorization") token: String, @QueryMap(encoded = false) map: Map<String, String>
    ): Response<OrderListingResponseNew>

    @GET("order-variants/store-users")
    suspend fun getStoreUsers(
        @Query("pagination[page]") page: Int,
        @Query("pagination[pageSize]") pageSize: Int,
        @Header("Authorization") authHeader: String
    ): Response<OrderListingResponseNew>

//    @GET("order-variants/{id}/store-users")
//    suspend fun orderDetails(
//        @Header("Authorization") token: String, @Path("id") id: String
//    ): Response<SingleOrderRes>
    @GET("orders/{id}")
    suspend fun orderDetails(
        @Header("Authorization") token: String, @Path("id") id: String
    ): Response<SingleOrderResponse>


    //POSTAL PIN DATA
    @GET("pincode/{pincode}")
    suspend fun getPostalInfo(@Path("pincode") pincode: String): Response<PinCodeResult>

    @GET("groups")
    suspend fun groups(): Response<WhatsAppGroupsResponse>

    @GET("tutorials?populate=thumbnail")
    suspend fun tutorials(@Header("Authorization") token: String): Response<TutorialResponse>

    @GET("plans?filters[isActive][\$eq]=true&populate=*")
    suspend fun getPlansList(): Response<PlansResponse>

    @GET("free-plans")
    suspend fun getFreePlan(): Response<PlanFreeResponse>

    @POST("subscriptions/checkout")
    suspend fun createSubscriptionOrder(
        @Header("Authorization") token: String, @Body planId: PlanId
    ): Response<SubscriptionOrderResponse>

    @FormUrlEncoded
    @POST("subscriptions/verify")
    suspend fun verifySubscriptionOrder(
        @Header("Authorization") token: String,
        @Field("razorpay_payment_id") razorpay_payment_id: String,
        @Field("razorpay_order_id") razorpay_order_id: String,
        @Field("razorpay_signature") razorpay_signature: String,
    ): Response<Any>

    @Multipart
    @POST("uploads")
    suspend fun uploadImages(
        @Header("Authorization") token: String, @Part files: Array<MultipartBody.Part?>
    ): Response<List<UploadImagesModal>>

    @POST("uploads")
    suspend fun uploadReviewImages(
        @Header("Authorization") token: String, @Body files: RequestBody
    ): Response<List<UploadImagesModal>>

    @PUT("orders/{id}/return")
    suspend fun returnRequest(
        @Header("Authorization") token: String, @Path("id") id: String, @Body data: JsonObject
    ): Response<JsonElement>

    @GET("users/return-orders")
    suspend fun returnRequestListData(@Header("Authorization") token: String): Response<List<ReturnRequestListModal>>

    @GET("user/leads")
    suspend fun myEnquiresListData(
        @Header("Authorization") token: String, @QueryMap(encoded = false) map: Map<String, String>
    ): Response<MyEnquiresListModal>

    @PUT("store-users/{id}")
    suspend fun updateUser(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body data: UpdateUserRequest
    ): Response<UpdateUserRequest>


    @PUT("store-users/{id}")
    suspend fun updateGST(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body data: UpdateGSTRequest
    ): Response<UpdateUserRequest>

    @POST("/api/account-details")
    suspend fun addBankDetails(
        @Header("Authorization") token: String,
        @Body data: BankDetails,
    ): Response<BankDetailsAddUpdateResponse>

    @PUT("/api/account-details/ {id}")
    suspend fun updateBankDetails(
        @Header("Authorization") token: String, @Path("id") id: String, @Body data: BankDetails
    ): Response<BankDetailsAddUpdateResponse>

    @GET("/api/account-details/user")
    suspend fun getBankDetailsList(@Header("Authorization") token: String): Response<BankDetailsGetResponse>

    @DELETE("/api/account-details/{id}")
    suspend fun deleteBankDetails(
        @Header("Authorization") token: String,
        @Path("id") id: String,
    ): Response<BankDetailsGetResponse>

    @POST("/api/share/products")
    suspend fun getProductDescription(@Body productDescriptionRequest: ProductDescriptionRequest): Response<ProductDescriptionResponse>

    //Cart

    @GET("/api/cart/me")
    suspend fun getConsumerCart(
        @Header("Authorization") token: String
    ): Response<CartResponse>

    @POST("/api/cart/add")
    suspend fun addToCart(
        @Header("Authorization") token: String,
        @Body body: CartRequest
    ): Response<Any>

    @DELETE("/api/cart/remove/{id}")
    suspend fun removeFromCart(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<Any>

    @POST("/api/cart/empty")
    suspend fun emptyCart(): Response<Any>

    @GET("marquees")
    suspend fun getMarquee(): Response<MarqueeResponse>

    @GET("orders/{id}/invoice")
    suspend fun getInvoice(
        @Header("Authorization") token: String, @Path("id") id: String
    ): Response<ResponseBody>

    @GET("stories")
    suspend fun getStories(
        @Header("Authorization") token: String,
    ): Response<Stories>

    @GET("store-transactions/store-users/{id}")
    suspend fun getSingleTransaction(
        @Header("Authorization") token: String, @Path("id") id: String
    ): Response<SingleTransactionResponse>

    @GET("store-transactions/store-users")
    suspend fun getTransactions(@Header("Authorization") token: String): Response<TransactionsResponse>

    @POST("wallets/withdraw")
    suspend fun withDraw(
        @Header("Authorization") token: String, @Path("id") id: String
    ): Response<Any>

    @POST("product-reviews")
    suspend fun createReview(
        @Header("Authorization") token: String, @Body body: ReviewBody
    ): Response<Any>

    @PUT("order-variants/{id}/cancel")
    suspend fun cancelOrderVariant(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Unit>

    @GET("store-policy")
    suspend fun getStorePolicy(@Query("tag") tag: String): Response<StorePolicyResponse>

    @GET("groups")
    suspend fun getWhatsAppGroups(): Response<WhatsAppGroupResponse>


    @GET("categories/{id}")
    suspend fun getCategoryById(@Path("id") subCategoryId: Int): Response<SingleSubCategoryResponse>

//    @GET("products")
//    suspend fun getProductsBySubCategory(@Query("sub_category_id") subCategoryId: Int): Response<ProductRandomResponse>

    @GET("sub-categories/{id}/products")
    suspend fun getProductsBySubCategory(@Path("id") subCategoryId: Int): Response<SubCategoryProductResponse>
}

