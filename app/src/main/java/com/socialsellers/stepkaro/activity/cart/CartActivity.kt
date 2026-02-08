package com.socialsellers.stepkaro.activity.cart

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.gif.GifOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.socialsellers.stepkaro.Constants
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.adapters.CartAdapter
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.ActivityCartBinding
import com.socialsellers.stepkaro.models.CartList
import com.socialsellers.stepkaro.models.order.multi.Consumer
import com.socialsellers.stepkaro.models.order.multi.MultiOrderReq
import com.socialsellers.stepkaro.models.order.multi.Product
import com.socialsellers.stepkaro.models.product.selected.listing.SelectedProductData
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.codType
import com.socialsellers.stepkaro.utils.getSharedPreferencesBoolean
import com.socialsellers.stepkaro.utils.setSharedPreferencesBoolean
import com.socialsellers.stepkaro.utils.shippingType
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.FileOutputStream

class CartActivity : AppCompatActivity() {
    lateinit var bind: ActivityCartBinding
    private lateinit var loading: ProgressBar
    private lateinit var viewModel: CartVM
    private lateinit var token: String
    private var cartListNew: CartList? = null
    var totalCartPrice = 0.0
    var isDocument = false
    var imageId = 0

    val api = ApiInstance.get()
    //applyCoupon

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val name = getFileName(this@CartActivity, selectedUri)
            bind.tvUpload.text = name
            bind.btnUploadFile.setOnClickListener {

                // ✅ Convert URI to File
                val file = createFileFromUri(selectedUri)
                file?.let {
                    val requestFile =
                        RequestBody.create("multipart/form-data".toMediaTypeOrNull(), file)
                    val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)
                    uploadFile(filePart)
                }
            }

        }
    }

    private fun uploadFile(filePart: MultipartBody.Part) {
        Toast.makeText(this, "Uploading........", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val call = api.uploadFile(filePart)
            if (call.isSuccessful) {
                val data = call.body()?.first()
                Toast.makeText(
                    this@CartActivity,
                    "Image uploaded successfully done!!",
                    Toast.LENGTH_SHORT
                ).show()
                imageId = data?.id ?: 0

            } else {
                Toast.makeText(this@CartActivity, "Something is wrong!!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (getSharedPreferencesBoolean(ConstantVariable.cartScreenRefresh)) {
            setSharedPreferencesBoolean(ConstantVariable.cartScreenRefresh, false)
            viewModel.setRefresh(true)
        }

        if (getSharedPreferencesBoolean(ConstantVariable.cartScreenClose)) {
            setSharedPreferencesBoolean(ConstantVariable.cartScreenClose, false)
            finish()
        }
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "selected_file"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    private fun createFileFromUri(uri: Uri): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(cacheDir, getFileName(this@CartActivity, uri))
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        bind = ActivityCartBinding.inflate(layoutInflater)
        setContentView(bind.root)

        setSharedPreferencesBoolean(ConstantVariable.cartScreenClose, false)
        setSharedPreferencesBoolean(ConstantVariable.cartScreenRefresh, false)

//        val storeInfo = Temp.storeSettings?.data
//        bind.walletBtn.isVisible = true

        token = DataStore(this).getUserToken()
        viewModel = ViewModelProvider(this)[CartVM::class.java]

        loading = bind.cartLoading
        loading.isVisible = false

        bind.emptyCartLayout.isVisible = false
        bind.cartInfo.isVisible = false
        bind.checkOutCardBtn.isVisible = false
        bind.clearAllBtn.visibility = View.INVISIBLE

        bind.backbtn.setOnClickListener { finish() }

        bind.cartItemsRV.isNestedScrollingEnabled = true

        bind.btnChooseFile.setOnClickListener {
            // Create a chooser that filters to only image and PDF
            val mimeTypes = arrayOf("image/*", "application/pdf")

            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // needed to use multiple MIME types
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }

            // Use the Activity Result launcher
            filePickerLauncher.launch("*/*")
        }

        lifecycleScope.launchWhenStarted {
            viewModel.globalData.collect {
                if (it == null) viewModel.getGlobalData(token)
                attachCartItems()
            }
        }

        lifecycleScope.launch {
            val call = api.getBankDetails(token)
            if (call.isSuccessful) {
                val data = call.body()?.data?.firstOrNull()
                bind.bankDetailsLayout.visibility = View.VISIBLE
                Glide.with(this@CartActivity).load(data?.qr).into(bind.qrCode)
                bind.tvBankNumber.text = "BANK NAME - ${data?.bank_name ?: "N/A"}"
                bind.tvAccountNumber.text = "ACCOUNT NUMBER - ${data?.account_number ?: "N/A"}"
                bind.tvIFSC.text = "IFSC CODE - ${data?.ifsc_code ?: "N/A"}"
                bind.tvAccountHolderName.text =
                    "AC HOLDER NAME - ${data?.account_holder_name ?: "N/A"}"
            } else {
                Log.d("Cartfragment", "onViewCreated: Nothing is happened")
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.refreshCart.collect {
                if (it) {
                    viewModel.setRefresh(false)
                    refreshCart()
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.modeOfPayment.collect {
                if (it == null) {
                    bind.checkOutCardBtn.isEnabled = false
                    bind.sumCard.isVisible = false
                    bind.txtNoCodItem.visibility = View.INVISIBLE
                } else {
                    bind.txtNoCodItem.visibility = View.INVISIBLE
                    bind.checkOutCardBtn.isEnabled = true
                    bind.sumCard.isVisible = true
                    setSumInfoNew(cartListNew)
                }
            }
        }
        bind.toggleButtonGroup.check(R.id.prepaidBtn)
        bind.toggleButtonGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.prepaidBtn -> {
                        viewModel.setModeOfPayment(com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.PREPAID)
                    }

                    R.id.codBtn -> {
                        viewModel.setModeOfPayment(com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.COD)
                    }

                    R.id.walletBtn -> {
                        viewModel.setModeOfPayment(Constants.MODE_OF_PAYMENT.WALLET)
                        bind.qrCode.visibility = View.GONE
                        bind.bankDetail.visibility = View.GONE
                        bind.bankInstruction.visibility = View.GONE
                        bind.qrCodeInstructions.visibility = View.GONE
                    }
                    R.id.QRBtn->{
                        viewModel.setModeOfPayment(Constants.MODE_OF_PAYMENT.QR_AND_BANK)
                        bind.qrCode.visibility = View.VISIBLE
                        bind.bankDetail.visibility = View.GONE
                        bind.qrCodeInstructions.visibility = View.VISIBLE
                        bind.bankInstruction.visibility = View.GONE
                    }
                    R.id.bankDetails ->{
                        viewModel.setModeOfPayment(Constants.MODE_OF_PAYMENT.QR_AND_BANK)
                        bind.qrCode.visibility = View.GONE
                        bind.bankDetail.visibility = View.VISIBLE
                        bind.bankInstruction.visibility = View.VISIBLE
                        bind.qrCodeInstructions.visibility = View.GONE
                    }
                }
            }

            if (group.checkedButtonIds.isNullOrEmpty()) {
                viewModel.setModeOfPayment(null)
            }

        }

        bind.clearAllBtn.setOnClickListener {
            MaterialAlertDialogBuilder(this).setMessage("Do you really want to empty the cart ??")
                .setNegativeButton("No") { _, _ -> }.setPositiveButton("Yes") { _, _ ->
                    val res = DataStore(this).deleteCart()
                    if (res) finish()
                }.show()
        }


        bind.checkOutCardBtn.setOnClickListener {

            if (viewModel.modeOfPayment.value == null) {
                MyUtils.toastWarning(this, "Select a payment mode to continue")
                return@setOnClickListener
            }

            if (viewModel.modeOfPayment.value == com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.COD) {
                var containNonCodItem = false
                viewModel.cartVariantInfo.value!!.forEach { productInfo ->
                    if (productInfo.cod_enabled == null || !productInfo.cod_enabled) containNonCodItem =
                        true
                }
                if (containNonCodItem) {
                    MaterialAlertDialogBuilder(this).setTitle("Alert")
                        .setMessage("COD enabled products will be checkout first.")
                        .setNegativeButton("No") { dialog, which ->
                        }.setPositiveButton("Yes") { dialog, which ->
                            gotoNextScreen()
                        }.show()
                } else gotoNextScreen()
            } else gotoNextScreen()
        }

    }

    private fun calculateItemTotal(
        price: Double,
        quantity: Int,
        pieces: Int?
    ): Double {
        val pieceCount = if (pieces == null || pieces == 0) 1 else pieces
        return price * quantity * pieceCount
    }

    @SuppressLint("SetTextI18n")
    fun applyDiscount() {
        lifecycleScope.launch {

            val appliedCoupons = viewModel.totalAppliedCoupon.value

            if (appliedCoupons.isEmpty()) {
                bind.couponRow.visibility = View.GONE
                bind.totalAmount.text = "₹ $totalCartPrice"
                return@launch
            }

            bind.couponRow.visibility = View.VISIBLE
            var totalDiscount = 0.0

            appliedCoupons.forEach { applied ->

                // Find product for which coupon is applied
                val product = viewModel.cartVariantInfo.value
                    ?.find { it.variants[0].id == applied.variantId }

                val variant = product?.variants?.get(0) ?: return@forEach

                val itemTotal = calculateItemTotal(
                    price = variant.price.toDouble(),
                    quantity = applied.quantity,
                    pieces = variant.pieces
                )

                val discount = when (applied.coupon.discount_type) {

                    Constants.COUPON.PERCENTAGE.value -> {
                        (itemTotal * applied.coupon.discount_value.toDouble()) / 100
                    }

                    Constants.COUPON.FLAT.value -> {
                        applied.coupon.discount_value.toDouble()
                    }

                    else -> 0.0
                }

                // ❗ Important: coupon applies ONLY to this item
                totalDiscount += minOf(discount, itemTotal)
            }

            bind.totalCouponApplied.text = "- ₹ $totalDiscount"
            bind.totalAmount.text = "₹ ${totalCartPrice - totalDiscount}"
        }
    }
    private fun refreshCart() {
        viewModel.makeVariantEmpty()
        attachCartItems()
        applyDiscount()
    }

    private fun gotoNextScreen() {
        val productList = DataStore(this).getCartListNew()?.data
        var isResellerOrder = false
        val reqProductList: MutableList<Product> = mutableListOf()

        if (viewModel.modeOfPayment.value == com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.COD) {
            viewModel.cartVariantInfo.value!!.forEach { productInfo ->
                productList?.forEach { cartItem ->
                    if (cartItem.variantId == productInfo.variants[0].id) {
                        if (productInfo.cod_enabled != null && productInfo.cod_enabled) {
                            if (cartItem.resellingPrice > 0.0) isResellerOrder = true

                            val obj = Product(
                                VariantId = cartItem.variantId.toString().toInt(),
                                quantity = cartItem.quantity.toString(),
                                sellingPrice = cartItem.resellingPrice,
//                                note = cartItem.note
                            )
                            reqProductList.add(obj)
                        }
                    }
                }
            }
        } else {
            productList?.forEach {
                if (it.resellingPrice > 0.0) isResellerOrder = true
                val coupon = viewModel.totalAppliedCoupon.value.find { cp ->
                    cp.variantId == it.variantId
                }

                var couponText = coupon?.coupon?.coupon_code
                val obj = Product(
                    VariantId = it.variantId.toString().toInt(),
                    quantity = it.quantity.toString(),
                    sellingPrice = it.resellingPrice,
                    coupon_code = couponText,
//                    note = it.note
                )
                reqProductList.add(obj)
            }
        }

        val consumerInfo = Consumer(isResellerOrder = isResellerOrder)

        Selections.orderReq = MultiOrderReq(
            variants = reqProductList,
            consumer = consumerInfo,
            AddressId = null,
            payment_mode = viewModel.modeOfPayment.value.toString()
        )

        val intent = Intent(this, SelectAddressActivity::class.java)
        intent.putExtra("screenshotId", imageId)
        startActivity(intent)
    }

    private fun attachCartItems() {

        cartListNew = DataStore(this).getCartListNew()


        if (cartListNew != null && !cartListNew!!.data.isNullOrEmpty()) {
            bind.totalCartItems.text = "${cartListNew?.data?.size.toString()} Items"

            lifecycleScope.launch {
                viewModel.cartVariantInfo.collect { pInfo ->

                    Log.d("Cart Activity", "attachCartItems: $pInfo")

                    if (pInfo == null) {
                        loading.show()
                        val keyStringList: MutableList<Int> = mutableListOf()
                        cartListNew?.data?.forEach { ci ->
                            keyStringList.add(ci.variantId)
                        }
                        Log.d("Selected product", "attachCartItems: $keyStringList")
                        viewModel.getCartVariantInfo(keyStringList)
                    } else if (pInfo.isEmpty()) {
                        loading.hide()
                        bind.emptyCartLayout.show()

                    } else {
                        loading.isVisible = false
                        bind.cartItemsRV.adapter = CartAdapter(
                            cartListNew!!,
                            pInfo.toMutableList(),
                            this@CartActivity,
                            viewModel,
                            refreshCart = ::refreshCart,
                            ::applyDiscount
                        )
                        setSumInfoNew(cartListNew)
                        bind.emptyCartLayout.isVisible = false
                        bind.cartInfo.isVisible = true
                        bind.checkOutCardBtn.isVisible = true
                        bind.clearAllBtn.visibility = View.VISIBLE
                    }

                    loading.isVisible = false
                }
            }

        } else {
            bind.emptyCartLayout.isVisible = true
            bind.cartInfo.isVisible = false
            bind.checkOutCardBtn.isVisible = false
            loading.hide()
            bind.clearAllBtn.visibility = View.INVISIBLE
        }
    }

    @SuppressLint("SetTextI18n")
    private fun setSumInfoNew(cartListNew: CartList?) {

        var codItemAvailable = false

        var subTotal = 0.0
        var totalMargin = 0.0
        var totalResellingPrice = 0.0
        var shippingAmount = 0.0

        viewModel.cartVariantInfo.value?.forEach { productInfo ->

            if (productInfo.cod_enabled == true) codItemAvailable = true

            cartListNew?.data?.forEach { cartItem ->

                val variant = productInfo.variants.firstOrNull {
                    it.id == cartItem.variantId
                } ?: return@forEach

                val pieces = if (variant.pieces == null || variant.pieces == 0) 1 else variant.pieces
                val itemAmount =
                    variant.price.toDouble() * cartItem.quantity * pieces

                // ---------- COD ----------
                if (viewModel.modeOfPayment.value ==
                    Constants.MODE_OF_PAYMENT.COD
                ) {

                    if (productInfo.cod_enabled == true) {

                        subTotal += itemAmount

                        if (cartItem.resellingPrice > 0.0) {
                            val rsPrice = cartItem.resellingPrice * cartItem.quantity
                            totalResellingPrice += rsPrice
                            totalMargin += rsPrice - itemAmount
                        }

                        shippingAmount += returnShippingAmount(
                            productInfo,
                            cartItem.quantity,
                            itemAmount
                        )
                    }

                } else {
                    // ---------- PREPAID / WALLET / QR / BANK ----------
                    subTotal += itemAmount

                    if (cartItem.resellingPrice > 0.0) {
                        val rsPrice = cartItem.resellingPrice * cartItem.quantity
                        totalResellingPrice += rsPrice
                        totalMargin += rsPrice - itemAmount
                    }

                    shippingAmount += returnShippingAmount(
                        productInfo,
                        cartItem.quantity,
                        itemAmount
                    )
                }
            }
        }

        // ---------- UI BINDING ----------
        bind.subTotalAmount.text = "₹ $subTotal"

        if (shippingAmount > 0) {
            bind.shippingAmount.setTextColor(getColor(R.color.black_50))
            bind.shippingAmount.text = "₹ $shippingAmount"
        } else {
            bind.shippingAmount.setTextColor(getColor(R.color.blue_main))
            bind.shippingAmount.text = "Free Shipping"
        }

        bind.marginRow.visibility = View.GONE
        if (totalResellingPrice > 0.0) {
            bind.marginRow.visibility = View.GONE
            bind.totalMarginAmount.text = "₹ $totalMargin"
        }

        val sum = subTotal + shippingAmount
        totalCartPrice = sum

        var codPrePayAmount = 0.0
        val globalData = viewModel.globalData.value?.data

        if (globalData?.cod_prepaid != null && globalData.cod_prepaid > 0) {

            val codValue = globalData.cod_prepaid

            codPrePayAmount =
                if (globalData.codPrepaidAmountType.equals(codType()[2], true)) {
                    (sum * codValue) / 100
                } else {
                    codValue
                }
        }

        // ---------- PAYMENT MODE HANDLING ----------
        when (viewModel.modeOfPayment.value) {

            Constants.MODE_OF_PAYMENT.COD -> {
                bind.bankDetailsLayout.visibility = View.GONE
                bind.codPrepaidRow.isVisible = true
                bind.codPrepaidAmount.text = "₹ $codPrePayAmount"
                bind.totalAmount.text = "₹ ${sum + codPrePayAmount}"

                if (!codItemAvailable) {
                    bind.checkOutCardBtn.isEnabled = false
                    bind.sumCard.isVisible = false
                    bind.txtNoCodItem.visibility = View.VISIBLE
                    bind.txtNoCodItem.text = "COD is not available in this product."
                }
            }

            Constants.MODE_OF_PAYMENT.QR_AND_BANK -> {
                bind.bankDetailsLayout.visibility = View.VISIBLE
                bind.codPrepaidRow.isVisible = false
                bind.totalAmount.text = "₹ $sum"
            }

            Constants.MODE_OF_PAYMENT.WALLET -> {
                bind.bankDetailsLayout.visibility = View.GONE
                bind.codPrepaidRow.isVisible = false
                bind.totalAmount.text = "₹ $sum"

                val walletBalance = Temp.userInfoGlobal?.wallet_balance ?: 0
                if (walletBalance < sum) {
                    bind.checkOutCardBtn.isEnabled = false
                    bind.sumCard.isVisible = false
                    bind.txtNoCodItem.visibility = View.VISIBLE
                    bind.txtNoCodItem.text = "You do not have enough coins."
                }
            }

            else -> {
                // PREPAID
                bind.bankDetailsLayout.visibility = View.GONE
                bind.codPrepaidRow.isVisible = false
                bind.totalAmount.text = "₹ $sum"
            }
        }
    }


//    @SuppressLint("SetTextI18n")
//    private fun setSumInfoNew(cartListNew: CartList?) {
//        var codItemAvailable = false
//
//        var subTotal = 0.0
//        var totalMargin = 0.0
//        var totalResellingPrice = 0.0
//        var shippingAmount = 0.0
//
//        viewModel.cartVariantInfo.value?.forEach { productInfo ->
//            if (productInfo.cod_enabled) codItemAvailable = true
//            cartListNew?.data?.forEach { cartItem ->
//                if (cartItem.variantId == productInfo.variants[0].id) {
//                    if (viewModel.modeOfPayment.value == com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.COD) {
//
//                        if (productInfo.cod_enabled != null && productInfo.cod_enabled) {
//
//                            var amt = 0.0
//                            amt = if (productInfo.variants[0].pieces != null){
//                                productInfo.variants[0].price.toDouble() * cartItem.quantity * productInfo.variants[0].pieces!!
//                            }else{
//                                productInfo.variants[0].price.toDouble() * cartItem.quantity
//                            }
//                            subTotal += amt.toDouble()
//
//                            if (cartItem.resellingPrice > 0.0) {
//                                val rsPrice = cartItem.resellingPrice * cartItem.quantity
//                                totalResellingPrice += rsPrice
//                                totalMargin += rsPrice - amt
//                            }
//
//                            shippingAmount += returnShippingAmount(
//                                productInfo, cartItem.quantity, amt
//                            )
//
//                        }
//                    } else {
//
//
//                        //remove for bulk pricing
//
//                        var amt = 0.0
//                        amt = if (productInfo.variants[0].pieces != null){
//                            productInfo.variants[0].price.toDouble() * cartItem.quantity * productInfo.variants[0].pieces!!
//                        }else{
//                            productInfo.variants[0].price.toDouble() * cartItem.quantity
//                        }
//                        subTotal += amt
//
//
//                        if (cartItem.resellingPrice > 0.0) {
//                            val rsPrice = cartItem.resellingPrice * cartItem.quantity
//                            totalResellingPrice += rsPrice
//                            totalMargin += rsPrice - amt
//                        }
//
//                        shippingAmount += returnShippingAmount(
//                            productInfo, cartItem.quantity, amt
//                        )
//
//                        Log.d("CartActivity", "setSumInfoNew: $amt")
//                    }
//                }
//            }
//        }
//
//        bind.subTotalAmount.text = "₹ $subTotal"
//
//        if (shippingAmount > 0) {
//            bind.shippingAmount.setTextColor(resources.getColor(R.color.black_50))
//            bind.shippingAmount.text = "₹ $shippingAmount"
//        } else {
//            bind.shippingAmount.setTextColor(resources.getColor(R.color.blue_main))
//            bind.shippingAmount.text = "Free Shipping"
//        }
//
//        bind.marginRow.visibility = View.GONE
//        if (totalResellingPrice > 0.0) {
//            bind.marginRow.visibility = View.GONE
//            bind.totalMarginAmount.text = "₹ $totalMargin"
//        }
//
//        val sum = subTotal + shippingAmount
//
//        var codPrePayAmount = 0.0
//        if (viewModel.globalData.value?.data?.cod_prepaid != null && (viewModel.globalData.value?.data?.cod_prepaid
//                ?: 0.0) > 0
//        ) {
//            val codValue = viewModel.globalData.value?.data?.cod_prepaid ?: 0.0
//            if (viewModel.globalData.value?.data?.codPrepaidAmountType.isNullOrEmpty() || viewModel.globalData.value?.data?.codPrepaidAmountType.equals(
//                    codType()[1], true
//                )
//            ) codPrePayAmount = codValue
//            if (viewModel.globalData.value?.data?.codPrepaidAmountType.equals(
//                    codType()[2], true
//                )
//            ) codPrePayAmount = (sum * codValue) / 100
//        }
//
//        if (viewModel.modeOfPayment.value == com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.COD) {
//            bind.bankDetailsLayout.visibility = View.GONE
//            val codValue = viewModel.globalData.value?.data?.cod_prepaid?: 0.0
//            bind.codPrepaidRow.isVisible = true
//            bind.codPrepaidAmount.text = "₹ $codValue"
//            bind.totalAmount.text = "₹ ${sum + codPrePayAmount}"
//
//            if (!codItemAvailable) {
//                bind.checkOutCardBtn.isEnabled = false
//                bind.sumCard.isVisible = false
//                bind.txtNoCodItem.visibility = View.VISIBLE
//                bind.txtNoCodItem.text = "COD is not available in this product."
//            }
//
//        }else if (viewModel.modeOfPayment.value == Constants.MODE_OF_PAYMENT.QR_AND_BANK) {
//            bind.bankDetailsLayout.visibility = View.VISIBLE
//
//        } else {
//            bind.bankDetailsLayout.visibility = View.GONE
//            bind.totalAmount.text = "₹ $sum"
//            bind.codPrepaidRow.isVisible = false
//
//            if (viewModel.modeOfPayment.value == com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.WALLET) {
//                var walletBalance = Temp.userInfoGlobal?.wallet_balance ?: 0
//                if (walletBalance < sum) {
//                    bind.checkOutCardBtn.isEnabled = false
//                    bind.sumCard.isVisible = false
//                    bind.txtNoCodItem.visibility = View.VISIBLE
//                    bind.txtNoCodItem.text = "You do not have enough coins."
//                }
//            }
//
//        }
//        totalCartPrice = sum
//
//    }

    private fun returnShippingAmount(productInfo: SelectedProductData, quantity: Int, amt: Double): Double {
        if (!productInfo.shipping_value_type.isNullOrEmpty()) {
            if (productInfo.shipping_value.isNullOrEmpty() || productInfo.shipping_value.toDouble() <= 0) return 0.0
            else if (productInfo.shipping_value_type.equals(this.shippingType()[1], true)) {
                // Free shipping
                return 0.0
            }
            else if (productInfo.shipping_value_type.equals(this.shippingType()[2], true)) {
                // Per quantity —> change to flat rate (per product, not multiplied by quantity)
                return productInfo.shipping_value.toDouble()
            }
            else if (productInfo.shipping_value_type.equals(this.shippingType()[3], true)) {
                // Percentage based shipping
                return (amt * productInfo.shipping_value.toDouble()) / 100
            }
        }
        return 0.0
    }
}