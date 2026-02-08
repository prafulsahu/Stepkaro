package com.socialsellers.stepkaro.activity

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.spinners.AddressAdapter
import com.socialsellers.stepkaro.databinding.ActivityQuickOrderBinding
import com.socialsellers.stepkaro.models.address.get.AddressGetResponse
import com.socialsellers.stepkaro.models.address.post.AddressAddReq
import com.socialsellers.stepkaro.models.order.OrderSingleResponse
import com.socialsellers.stepkaro.models.order.SingleOrderBody
import com.socialsellers.stepkaro.models.pincode.PostOffice
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.workers.AddressWorker
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.OrderWorker
import com.socialsellers.stepkaro.workers.PostalPinCode
import kotlinx.coroutines.launch
import org.json.JSONObject

class QuickOrderActivity : AppCompatActivity(), PaymentResultWithDataListener {

    private lateinit var bind: ActivityQuickOrderBinding
    private lateinit var viewModel: QuickOrderVM
    private var productPrice: Double = 0.0
    private var areaList: MutableList<String> = mutableListOf()
    private lateinit var areaSpinner: Spinner
    private lateinit var addressInfo: AddressGetResponse


    private lateinit var resellingPriceET: TextInputEditText
    private lateinit var conNameET: TextInputEditText
    private lateinit var conPhoneET: TextInputEditText
    private lateinit var conEmailET: TextInputEditText
    private lateinit var nameET: TextInputEditText
    private lateinit var houseNoET: TextInputEditText
    private lateinit var addressLine1ET: TextInputEditText
    private lateinit var addressLine2ET: TextInputEditText
    private lateinit var pincodeET: TextInputEditText
    private lateinit var cityET: TextInputEditText
    private lateinit var stateET: TextInputEditText

    private lateinit var resellingPriceETL: TextInputLayout
    private lateinit var conNameETL: TextInputLayout
    private lateinit var conPhoneETL: TextInputLayout
    private lateinit var conEmailETL: TextInputLayout
    private lateinit var nameETL: TextInputLayout
    private lateinit var houseNoETL: TextInputLayout
    private lateinit var addressLine1ETL: TextInputLayout
    private lateinit var addressLine2ETL: TextInputLayout
    private lateinit var pincodeETL: TextInputLayout

    private lateinit var token:String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        bind = ActivityQuickOrderBinding.inflate(layoutInflater)
        setContentView(bind.root)

        token = DataStore(this).getUserToken()

        viewModel = ViewModelProvider(this)[QuickOrderVM::class.java]

        bind.backBtn.setOnClickListener { finish() }

        areaSpinner = bind.areaSpinner
        resellingPriceET = bind.resellingPriceText
        nameET = bind.addNameET
        houseNoET = bind.houseNoET
        addressLine1ET = bind.addLine1ET
        addressLine2ET = bind.addLine2ET
        pincodeET = bind.pincodeET
        cityET = bind.cityET
        stateET = bind.stateET
        conNameET = bind.conNameET
        conPhoneET = bind.conPhoneET
        conEmailET = bind.conEmailET


        resellingPriceETL = bind.resellingPriceLayout
        nameETL = bind.addNameETL
        houseNoETL = bind.houseNoETL
        addressLine1ETL = bind.addLine1ETL
        addressLine2ETL = bind.addLine2ETL
        pincodeETL = bind.pincodeETL
        conNameETL = bind.conNameETL
        conPhoneETL = bind.conPhoneETL
        conEmailETL = bind.conEmailETL

        bind.loadingPincode.isVisible = false

        bind.selectAddressLayout.isVisible = true
        bind.wrapperAddressForm.isVisible = false
        bind.consumerInfoLayout.isVisible = false

        bind.showAddressFormBtn.isVisible = true
        bind.showAddressListBtn.isVisible = false

        bind.showAddressFormBtn.setOnClickListener {
            bind.selectAddressLayout.isVisible = false
            bind.showAddressFormBtn.isVisible = false
            bind.showAddressListBtn.isVisible = true
            bind.wrapperAddressForm.isVisible = true
        }

        bind.showAddressListBtn.setOnClickListener {
            bind.selectAddressLayout.isVisible = true
            bind.showAddressFormBtn.isVisible = true
            bind.showAddressListBtn.isVisible = false
            bind.wrapperAddressForm.isVisible = false
        }

        Checkout.preload(this)

        val token = DataStore(this@QuickOrderActivity).getUserToken()!!
        val userInfo = DataStore(this@QuickOrderActivity).getUserData()

        val vid = intent.getStringExtra("VID")


        lifecycleScope.launchWhenStarted {
            viewModel.addressList.collect {
                run {
                    if (it != null && !it.data.isNullOrEmpty()) {
                        addressInfo = it
                        bind.selectAddressLayout.isVisible = true
                        bind.addressSpinner.adapter =
                            AddressAdapter(it, this@QuickOrderActivity)
                    } else {
                        bind.selectAddressLayout.isVisible = false
                    }
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.variantInfo.collect { variant ->

                if (variant != null) {

                    val st = viewModel.quantity.value * variant.price
                    viewModel.setSubTotal(st)

                    println("Variant Info: $variant")

                    Picasso.get()
                                .load(variant.product.data.attributes.thumbnail.data.attributes.url.addImageBaseUrl())
                        .into(bind.pImage)

                    bind.pName.text = variant.product.data.attributes.name

                    val priceText = "₹ " + variant.price.toString()
                    bind.pPrice.text = priceText
                    productPrice = variant.price.toString().toDouble()

                    bind.pVariant.text = variant.name

                    val stockText = variant.quantity.toString() + " PCS Left"
                    bind.stockAmount.text = stockText
                    runOnUiThread {
                        bind.variantCard.isVisible = true
                        val bounceAnimation = AnimationUtils.loadAnimation(
                            this@QuickOrderActivity,
                            R.anim.bounce_view
                        )
                        bind.stockAmount.startAnimation(bounceAnimation)
                    }

                    bind.increaseQty.setOnClickListener {
                        val maxQTY = variant.quantity
                        if (viewModel.quantity.value < maxQTY) {
                            viewModel.incQty()
                            val st4 = viewModel.quantity.value * variant.price
                            viewModel.setSubTotal(st4)
                        }
                    }

                    bind.decreaseQty.setOnClickListener {
                        if (viewModel.quantity.value > 1) {
                            viewModel.decQty()
                            val st2 = viewModel.quantity.value * variant.price
                            viewModel.setSubTotal(st2)
                        }
                    }


                }
            }
        }

        lifecycleScope.launchWhenStarted {

            viewModel.globalInfo.collect {
                if (it != null) {
                    bind.codPrepaidAmount.text = it.data?.cod_prepaid.toString()
                    bind.shippingPrice.text = it?.data?.shippingPrice.toString()
                }
            }

        }

        lifecycleScope.launchWhenStarted {

            viewModel.quantity.collect {
                bind.pQty.text = it.toString()
            }

        }

        lifecycleScope.launchWhenStarted {

            viewModel.subTotal.collect {
                bind.subTotal.text = it.toString()
            }

        }

        lifecycleScope.launchWhenStarted {
            viewModel.totalSum.collect {
                bind.totalSum.text = it.toString()
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.isCOD.collect {
                bind.codPrepaidLayout.isVisible = it
            }
        }

        lifecycleScope.launch {
            viewModel.getGlobalInfo(token)
            viewModel.getVariantInfo(vid!!.toInt())
            viewModel.getAddressList(token, userInfo)
            viewModel.setQty(intent.getStringExtra("QTY")?.toIntOrNull()?:1)
            bind.paymentRadioGroup.check(R.id.prePaidBtn)

        }

        pincodeET.addTextChangedListener {
            if (!it.isNullOrEmpty()) {
                if (it.toString().length == 6) {
                    lifecycleScope.launch {
                        bind.loadingPincode.isVisible = true
                        val pinInfo = PostalPinCode().get(it.toString())
                        if (pinInfo != null) {
                            //Set State & City
                            stateET.setText(pinInfo[0].State)
                            cityET.setText(pinInfo[0].District)
                            pincodeETL.error = null
                            setAreaSpinner(pinInfo)
                            //Set Area Spinner
                        } else {
                            pincodeETL.error = "Invalid Pincode"
                        }
                        bind.loadingPincode.isVisible = false
                    }
                }
            }
        }

        resellingPriceET.addTextChangedListener {

            bind.consumerInfoLayout.isVisible =
                !it.isNullOrEmpty() && it.toString().toDouble() > productPrice

        }

        bind.paymentRadioGroup.setOnCheckedChangeListener { _, i ->
            if (i == R.id.codBtn) {
                viewModel.setCOD(true)
            } else {
                viewModel.setCOD(false)
            }
        }

        bind.continueBtn.setOnClickListener {
            //Validate Data
            val validationResult = validateData()
            if (validationResult) {
                //Prepare Data
                lifecycleScope.launch {
                    prepareData()
                }
            }
        }


    }

    private fun setAreaSpinner(pinInfo: List<PostOffice>) {

        pinInfo.forEach {
            areaList.add(it.Name)
        }

        if (pinInfo.isNotEmpty()) {
            val areaAdapter =
                ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, areaList)
            areaSpinner.adapter = areaAdapter
        }


    }

    private fun validateData(): Boolean {
        var isAllValid = true

        val reqMsg = "It's Required"

        //Reselling Price Validation
        if (!resellingPriceET.text.isNullOrEmpty()) {
            if (resellingPriceET.text.toString().toDouble() <= productPrice) {
                resellingPriceETL.error = "This can't be smaller than $productPrice"
                isAllValid = false
            } else {
                resellingPriceETL.error = null
            }

            if (conNameET.text.isNullOrEmpty()) {
                conNameETL.error = reqMsg
                isAllValid = false
            } else if (conNameET.text.toString().length < 4) {
                conNameETL.error = lengthError(4)
                isAllValid = false
            } else {
                conNameETL.error = null
            }

            if (conPhoneET.text.isNullOrEmpty()) {
                conPhoneETL.error = reqMsg
                isAllValid = false
            } else if (conPhoneET.text.toString().length < 10) {
                conPhoneETL.error = lengthError(10)
                isAllValid = false
            } else {
                conPhoneETL.error = null
            }

        }
        if (bind.wrapperAddressForm.isVisible) {
            //Name Validation
            if (nameET.text.isNullOrEmpty()) {
                nameETL.error = reqMsg
                isAllValid = false
            } else if (nameET.text.toString().length < 4) {
                nameETL.error = lengthError(4)
                isAllValid = false
            } else {
                nameETL.error = null
            }

            //House No Validation
            if (houseNoET.text.isNullOrEmpty()) {
                houseNoETL.error = reqMsg
                isAllValid = false
            } else {
                houseNoETL.error = null
            }

            //Add Line 1 Validation
            if (addressLine1ET.text.isNullOrEmpty()) {
                addressLine1ETL.error = reqMsg
                isAllValid = false
            } else if (addressLine1ET.text.toString().length <= 6) {
                addressLine1ETL.error = lengthError(6)
                isAllValid = false
            } else {
                addressLine1ETL.error = null
            }

            //PINCODE Validation
            if (pincodeET.text.isNullOrEmpty()) {
                addressLine2ETL.error = reqMsg
                isAllValid = false
            } else if (pincodeET.text.toString().length != 6) {
                addressLine2ETL.error = lengthError(6)
                isAllValid = false
            } else {
                addressLine2ETL.error = null
            }
        }
        return isAllValid
    }

    private fun lengthError(length: Int): String {
        return "It Should be at least $length characters long."
    }

    private suspend fun prepareData() {
        val addressID = if (bind.wrapperAddressForm.isVisible) {
            val addressReq = AddressAddReq(
                addressLine1 = addressLine1ET.text.toString(),
                addressLine2 = addressLine1ET.text.toString(),
                city = cityET.text.toString(),
                country = "INDIA",
                houseNumber = houseNoET.text.toString(),
                name = nameET.text.toString(),
                phone = conPhoneET.text.toString(),
//                email = conEmailET.text.toString(),
                area = areaList[bind.areaSpinner.selectedItemPosition],
                pincode = pincodeET.text.toString(),
                state = stateET.text.toString()
            )
            val token = DataStore(this).getUserToken()
            val resAddress = AddressWorker(token).addAddress( addressReq)
            resAddress?.id ?: 0

        } else {
            addressInfo.data?.get(bind.addressSpinner.selectedItemPosition)?.id.toString().toInt()
        }

        val paymentMode = if (bind.codBtn.isChecked) {
            "COD"
        } else {
            "PREPAID"
        }

        val user = DataStore(this).getUserData()
        val conName = user.username
        val conEmail = user.email
        val isResellerOrder = !resellingPriceET.text.isNullOrEmpty()
        val sellingPrice = if (isResellerOrder) {
            resellingPriceET.text.toString().toDouble()
        } else {
            0.0
        }

        val productVariantID = intent.getStringExtra("VID")
        val quantity = viewModel.quantity.value

        val order = SingleOrderBody(
            addressID = addressID,
            product_variant_id = productVariantID.toString(),
            quantity = quantity.toString(),
            isResellerOrder = isResellerOrder,
            sellingPrice = sellingPrice,
            conName = conName.toString(),
            conEmail = conEmail.toString(),
            payment_mode = paymentMode

        )

        startPlacingOrder(order)
    }

    private suspend fun startPlacingOrder(order: SingleOrderBody) {
        val loadingOrder = ProgressDialog(this)
        loadingOrder.setTitle("Placing Order")
        loadingOrder.setMessage("please wait while we verify your data . .")
        loadingOrder.show()

        val token = DataStore(this).getUserToken()

        val res = OrderWorker().placeSingleOrder(token, order)
        loadingOrder.dismiss()

        if (res == null) {
            //Show Error Dialog
            MyUtils.alert(this, "Order Failed", "Your order failed to initiate.", null)

        } else {
            //Start Payment
            startPayment(res)
        }

    }

    private suspend fun startPayment(res: OrderSingleResponse) {
        val data = GlobalWorker(token).getGlobalData()
        if (data != null) {
            val keyID = data.data?.razorpay_key
            val checkout = Checkout()
            Log.d("okhttp QuickOrderActivity", "startPayment: ${keyID}")
            checkout.setKeyID(keyID)

            val options = JSONObject()
            options.put("name", "WholeSale Daddy")
            options.put("description", "Product Sale")
            //You can omit the image option to fetch the image from the dashboard
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.jpg")
            options.put("theme.color", "#3399cc")
            options.put("currency", "INR")
            options.put("order_id", res.id)
            options.put("amount", res.amount.toString())//pass amount in currency subunits

            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 4)
            options.put("retry", retryObj)


            val userData = DataStore(this).getUserData()

            val prefill = JSONObject()
            prefill.put("email", userData.email)

            options.put("prefill", prefill)
            checkout.open(this, options)


        }

    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        lifecycleScope.launch {
            val token = DataStore(this@QuickOrderActivity).getUserToken()
            val verifyRes = OrderWorker().verifyOrder(paymentData!!,token)
            if (verifyRes){
                MyUtils.alert(this@QuickOrderActivity, "Payment Success", "Your order has been placed successfully. ✅"
                ) { finish() }

            }else{
                MyUtils.alert(
                    this@QuickOrderActivity,
                    "Payment Verification Error",
                    "Failed to verify your order.",
                    null
                )
            }
        }
    }

    override fun onPaymentError(errorCode: Int, response: String?, paymentData: PaymentData?) {


        val errorMSG = when (errorCode) {
            Checkout.NETWORK_ERROR -> {
                "There was a network error or loss of internet connectivity."
            }
            Checkout.INVALID_OPTIONS -> {
                "There was an issue with options passed."
            }
            Checkout.PAYMENT_CANCELED -> {
                "It seems you canceled the payment."
            }
            Checkout.TLS_ERROR -> {
                "The device does not support TLS v1.1 or TLS v1.2."
            }
            else -> {
                "Unknown Error Occurred."
            }
        }

        MyUtils.alert(this, "Payment Failure", errorMSG, null)
    }
}

