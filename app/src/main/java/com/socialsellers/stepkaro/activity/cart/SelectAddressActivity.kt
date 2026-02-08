package com.socialsellers.stepkaro.activity.cart

import android.R
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.phonepe.intent.sdk.api.B2BPGRequestBuilder
import com.phonepe.intent.sdk.api.PhonePe
import com.phonepe.intent.sdk.api.models.PhonePeEnvironment
import com.razorpay.Checkout
import com.razorpay.ExternalWalletListener
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.Temp.userInfoGlobal
import com.socialsellers.stepkaro.activity.profile.BankDetailsVM
import com.socialsellers.stepkaro.activity.profile.OrdersActivity
import com.socialsellers.stepkaro.activity.profile.ProfileInfoVM
import com.socialsellers.stepkaro.adapters.address.AddressSelectionAdapter
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.ActivitySelectAddressBinding
import com.socialsellers.stepkaro.databinding.FragmentAddAddressBinding
import com.socialsellers.stepkaro.dialog.UpdateUserRequest
import com.socialsellers.stepkaro.models.address.post.AddressAddReq
import com.socialsellers.stepkaro.models.global.GlobalResponse
import com.socialsellers.stepkaro.models.global_brand.Attributes
import com.socialsellers.stepkaro.models.order.OrderSingleResponse
import com.socialsellers.stepkaro.models.pincode.PostOffice
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyVMFactory
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.setSharedPreferencesBoolean
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.utils.toastInfo
import com.socialsellers.stepkaro.workers.AddressWorker
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.OrderWorker
import com.socialsellers.stepkaro.workers.PostalPinCode
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.regex.Pattern
import kotlin.getValue

class SelectAddressActivity : AppCompatActivity(), PaymentResultWithDataListener,
    ExternalWalletListener {

    lateinit var bind: ActivitySelectAddressBinding
    private var areaList: MutableList<String> = mutableListOf()
    private val B2B_PG_REQUEST_CODE = 777

    val viewModel: ProfileInfoVM by lazy{
        ViewModelProvider(this, MyVMFactory(application))[ProfileInfoVM::class.java]
    }


    private lateinit var conNameET: TextInputEditText
    private lateinit var conPhoneET: TextInputEditText
    private lateinit var conEmailET: TextInputEditText
    private lateinit var conNameETL: TextInputLayout
    private lateinit var conPhoneETL: TextInputLayout
    private lateinit var conEmailETL: TextInputLayout
    private lateinit var token: String
    private lateinit var user: UserInfoX
    private var imageId = 0

    private lateinit var nameET: TextInputEditText
    private lateinit var transportNameET: TextInputEditText
    private lateinit var bookingET: TextInputEditText
    private lateinit var gstET: TextInputEditText
    private lateinit var mobileET: TextInputEditText
    private lateinit var emailET: TextInputEditText
    private lateinit var houseNoET: TextInputEditText
    private lateinit var addressLine1ET: TextInputEditText
    private lateinit var addressLine2ET: TextInputEditText
    private lateinit var pincodeET: TextInputEditText
    private lateinit var cityET: TextView
    private lateinit var stateET: TextView

    private lateinit var nameETL: TextInputLayout
    private lateinit var transportNameETL: TextInputLayout
    private lateinit var bookingETL: TextInputLayout
    private lateinit var mobileETL: TextInputLayout
    private lateinit var emailETL: TextInputLayout
    private lateinit var houseNoETL: TextInputLayout
    private lateinit var addressLine1ETL: TextInputLayout
    private lateinit var addressLine2ETL: TextInputLayout
    private lateinit var pincodeETL: TextInputLayout
    private lateinit var areaSpinner: Spinner
    private lateinit var loadingOrder: ProgressDialog

    private var documentId:Int? = null
    val api = ApiInstance.get()

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val name = getFileName(this, selectedUri)
//            bind.tvUploadDocument.text = name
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
            val file = File(cacheDir, getFileName(this, uri))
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

    private fun uploadFile(filePart: MultipartBody.Part) {
        Toast.makeText(this, "Uploading........", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val call = api.uploadFile(filePart)
            if (call.isSuccessful) {
                val data = call.body()?.first()
                Toast.makeText(
                    this@SelectAddressActivity,
                    "Document uploaded successfully done!!",
                    Toast.LENGTH_SHORT
                ).show()
                documentId = data?.id

            } else {
                Toast.makeText(this@SelectAddressActivity, "Something is wrong!!", Toast.LENGTH_SHORT).show()
            }
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.hide()
        bind = ActivitySelectAddressBinding.inflate(layoutInflater)
        setContentView(bind.root)

        bind.addressSwiper.setOnRefreshListener {
            lifecycleScope.launch {
                getData()
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userData.collect { data ->
                    if (data == null) viewModel.getUser(this@SelectAddressActivity, token)
                    else Log.d("SelectAddress", "onCreate: $data")
                }
            }
        }

        loadingOrder = ProgressDialog(this)

//        viewModel = ViewModelProvider(this)[ProfileInfoVM::class.java]

        Checkout.preload(this)
        if (Temp.globalData != null) {
            PhonePe.init(
                this,
                PhonePeEnvironment.RELEASE,
                Temp.globalData?.data?.phonepe_merchant_id ?: "",
                Temp.globalData?.data?.phonepe_appID ?: ""
            )
            val string_signature = PhonePe.getPackageSignature()
        } else toastInfo("Something is wrong")

        bind.backbtn.setOnClickListener { finish() }

        token = DataStore(this).getUserToken()
        user = userInfoGlobal!!

        conNameET = bind.conNameET
        conPhoneET = bind.conPhoneET
        conEmailET = bind.conEmailET
        conNameETL = bind.conNameETL
        conPhoneETL = bind.conPhoneETL
        conEmailETL = bind.conEmailETL

        bind.consumerInfoLayout.isVisible = Selections.orderReq!!.consumer.isResellerOrder
        Selections.selectedAddress = null

        conNameET.setText(userInfoGlobal?.name ?: "")
        var phone = userInfoGlobal?.phone ?: ""
        if (!phone.isNullOrEmpty()) conPhoneET.setText(phone.replace("+91", ""))
        conEmailET.setText(userInfoGlobal?.email ?: "")

        lifecycleScope.launch {
            getData()
        }

        conNameET.doOnTextChanged { _, _, _, _ ->
            conNameETL.error = null
            if (conNameET.text.isNullOrEmpty()) conNameETL.error = "It's Required"
            else {
                if (conNameET.text.toString().length < 4) {
                    conNameETL.error = "Min Length 4"
                    conNameETL.endIconDrawable = null
                } else conNameETL.error = null
            }

        }

        conPhoneET.doOnTextChanged { _, _, _, _ ->
            conPhoneETL.error = null
            if (conPhoneET.text.isNullOrEmpty()) conPhoneETL.error = "It's Required"
            else {
                if (conPhoneET.text.toString().length < 10) {
                    conPhoneETL.error = "Phone Number needs to be of 10 Digits."
                    conPhoneETL.endIconDrawable = null
                } else conPhoneETL.error = null
            }

        }

        conEmailET.doOnTextChanged { _, _, _, _ ->
            conEmailETL.error = null

            if (!conEmailET.text.isNullOrEmpty()) {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(conEmailET.text).matches()) {
                    conEmailETL.error = "Invalid Email Pattern"
                }
            } else conEmailETL.error = "It's Required"
        }

        bind.checkOutBtnAddress.setOnClickListener {

            if (Selections.selectedAddress == null) {
                MyUtils.toastWarning(this, "Select an address to Proceed")
            }

            val resValidation = if (!Selections.orderReq!!.consumer.isResellerOrder) {
                Selections.orderReq!!.consumer.name = userInfoGlobal!!.name
                Selections.orderReq!!.consumer.phone = userInfoGlobal!!.phone
                Selections.orderReq!!.consumer.gst_number = userInfoGlobal!!.gst_Number
                true
            } else validateConInfo()

            if (resValidation && Selections.selectedAddress != null) {

                Selections.orderReq!!.AddressId = Selections.selectedAddress

                when (Selections.orderReq!!.payment_mode) {
                    com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.PREPAID.value -> {
                        lifecycleScope.launch {
                            startPlacingPrepaidOrder()
                        }
                    }

                    com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.COD.value -> {
                        lifecycleScope.launch {
                            startPlacingCODOrder()
                        }
                    }

                    com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.WALLET.value -> {
                        lifecycleScope.launch {
//                            startPlacingWalletOrder()
                            startPlacingWalletOrder()
                        }
                    }

                    com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.QR_AND_BANK.value -> {
                        if (imageId == 0){
                            Toast.makeText(this, "You have not uploaded screenshot of payment!! Please upload firs!!", Toast.LENGTH_SHORT).show()
                            return@setOnClickListener
                        }
                        lifecycleScope.launch {
                            startPlacingQRAndBankOrder(imageId)
                        }
                    }

                    else -> {
                        MyUtils.toastWarning(this, "Payment Mode Not Selected")
                    }
                }
            }else{
                Toast.makeText(this, "Validation error!!", Toast.LENGTH_SHORT).show()
            }

        }
        imageId = intent.getIntExtra("screenshotId", 0)

        val addAddress = bind.addNewAddressBtn

        addAddress.setOnClickListener {
            popAddAddress()
        }
    }

    private fun updateUser(gst:String, documentId:Int) {
        val id = viewModel.userData.value?.id ?: return // not possible
        lifecycleScope.launch {
            val api = ApiInstance.get()
            val call = api.updateUser(
                token, id.toString(), UpdateUserRequest(
                    name = userInfoGlobal?.name,
                    email = userInfoGlobal?.email,
                    phone = userInfoGlobal?.phone,
                    gst_Number=gst,
                    AvatarId=userInfoGlobal?.verificationId,
                    verificationId = documentId
                )
            )
            if (call.isSuccessful && call.code() == 200) {
                toastInfo("Updated successfully")
            } else toastError("Something went wrong")
        }
    }

    private suspend fun getData() {

        bind.txtNoAddress.visibility = View.VISIBLE
        val swiper = bind.addressSwiper
        val rv = bind.addressRv

        swiper.isRefreshing = true
        val addressList = AddressWorker(token).getAddressList(user.id)
        if (addressList != null && !addressList.data.isNullOrEmpty()) {
            bind.txtNoAddress.visibility = View.GONE
            val adapter = AddressSelectionAdapter(addressList)
            rv.adapter = adapter
        } else
            popAddAddress()

        swiper.isRefreshing = false
    }

    private fun popAddAddress() {
        val dialog = BottomSheetDialog(this)
        val bindBS = FragmentAddAddressBinding.inflate(layoutInflater)
        val view = bindBS.root

        val pinLoad = bindBS.loadingPincode
        pinLoad.isVisible = false

        val addLoad = bindBS.loadingAddAddress
        addLoad.isVisible = false

        bindBS.closeBS.setOnClickListener {
            dialog.dismiss()
        }
        nameET = bindBS.addNameET
        gstET = bindBS.gstET
        mobileET = bindBS.addMobileET
        transportNameET = bindBS.transportET
        bookingET = bindBS.bookingStationET
//        emailET = bindBS.addEmailET
        houseNoET = bindBS.houseNoET
        addressLine1ET = bindBS.addLine1ET
        addressLine2ET = bindBS.addLine2ET
        pincodeET = bindBS.pincodeET
        cityET = bindBS.cityTXT
        stateET = bindBS.stateTXT

        nameETL = bindBS.addNameETL
        transportNameETL = bindBS.transportETL
        bookingETL = bindBS.bookingStationETL
        mobileETL = bindBS.addMobileETL
//        emailETL = bindBS.addEmailETL
        houseNoETL = bindBS.houseNoETL
        addressLine1ETL = bindBS.addLine1ETL
        addressLine2ETL = bindBS.addLine2ETL
        pincodeETL = bindBS.pincodeETL

        areaSpinner = bindBS.areaSpinner

        nameET.setText(userInfoGlobal?.name ?: "")
        var phone = userInfoGlobal?.phone ?: ""
        if (!phone.isNullOrEmpty()) mobileET.setText(phone.replace("+91", ""))
        gstET.setText(userInfoGlobal?.gst_Number ?: "")

        if (userInfoGlobal?.verificationData != null){
            Log.d("SelectedActivity", "popAddAddress: ${userInfoGlobal?.verificationData}")
            bindBS.documentImage.visibility= View.VISIBLE
            Glide.with(this).load(userInfoGlobal?.verificationData?.url).into(bindBS.documentImage)
            bindBS.btnChooseFileDocument.isEnabled = false
            bindBS.gstET.isEnabled = false
        }

        bindBS.btnChooseFileDocument.setOnClickListener {
            // Create a chooser that filters to only image and PDF
            val mimeTypes = arrayOf("image/*", "application/pdf")

            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // needed to use multiple MIME types
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }

            // Use the Activity Result launcher
            filePickerLauncher.launch("*/*")
        }




        pincodeET.addTextChangedListener {
            if (!it.isNullOrEmpty()) {
                if (it.toString().length == 6) {
                    lifecycleScope.launch {
                        pinLoad.isVisible = true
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
                        pinLoad.isVisible = false
                    }
                }
            }
        }

        bindBS.submitBtnAddAddress.setOnClickListener {
            val valRes = validateAddBox()
            if (valRes) {
                lifecycleScope.launch {
                    addLoad.isVisible = true
                    val result = startAddingAddress()
                    if (userInfoGlobal?.verificationData == null){
                        updateUser(gstET.text.toString().trim(),documentId!!)
                    }
                    addLoad.isVisible = false

                    if (result) {
                        MyUtils.toastSuccess(this@SelectAddressActivity, "Address Added")
                        getData()
                        dialog.dismiss()
                    } else {
                        MyUtils.toastWarning(
                            this@SelectAddressActivity, "Failed to add address try again !!"
                        )
                    }
                }

            }else{
                Toast.makeText(this, "Please enter all the fields!!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.setOnShowListener {
            val d = it as BottomSheetDialog
            d.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
        dialog.create()
        dialog.setCancelable(false)
        dialog.setContentView(view)
        dialog.show()


    }

    private fun lengthError(length: Int): String {
        return "It Should be at least $length characters long."
    }

    private fun validateAddBox(): Boolean {
        var isAllValid = true
        val reqMsg = "It's Required"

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

        //Mobile Validation
        if (mobileET.text.isNullOrEmpty()) {
            mobileETL.error = reqMsg
            isAllValid = false
        } else if (mobileET.text.toString().length < 10) {
            mobileETL.error = "Phone Number needs to be of 10 Digits."
            isAllValid = false
        } else {
            mobileETL.error = null
        }

        fun isMailReg(): Boolean {
            val pattern = Pattern.compile(".+@.+\\.[a-z]+")
            val matcher = pattern.matcher(emailET.text.toString())
            return matcher.matches()
        }

        //Email Validation
//        if (emailET.text.isNullOrEmpty()) {
//            emailETL.error = reqMsg
//            isAllValid = false
//        } else if (isMailReg()) {
//            emailETL.error = null
//        } else {
//            emailETL.error = "Invalid Email"
//            isAllValid = false
//        }

        //House No Validation
//        if (houseNoET.text.isNullOrEmpty()) {
//            houseNoETL.error = reqMsg
//            isAllValid = false
//        } else {
//            houseNoETL.error = null
//        }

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

        return isAllValid
    }

    private fun setAreaSpinner(pinInfo: List<PostOffice>) {

        pinInfo.forEach {
            areaList.add(it.Name)
        }

        if (pinInfo.isNotEmpty()) {
            val areaAdapter = ArrayAdapter(this, R.layout.simple_dropdown_item_1line, areaList)
            areaSpinner.adapter = areaAdapter
        }

    }

    private suspend fun startAddingAddress(): Boolean {
        try {
            val addressReq = AddressAddReq(
                addressLine1 = addressLine1ET.text.toString(),
                addressLine2 = addressLine2ET.text.toString(),
                city = cityET.text.toString(),
                country = "INDIA",
                houseNumber = houseNoET.text.toString(),
                name = nameET.text.toString(),
                phone = mobileET.text.toString(),
//                email = emailET.text.toString(),
                area = areaList[areaSpinner.selectedItemPosition],
                pincode = pincodeET.text.toString(),
                state = stateET.text.toString(),
                transportName = transportNameET.text.toString().trim(),
                bookingStation = bookingET.text.toString().trim()
            )
            val resAddress = AddressWorker(token).addAddress(addressReq)
            return resAddress != null
        } catch (ex: Exception) {
            ex.printStackTrace()
            return false
        }

    }

    private fun validateConInfo(): Boolean {
        var isAllValid = true

        conNameET.error = null
        conPhoneET.error = null
        conEmailETL.error = null

        if (conNameET.text.isNullOrEmpty()) {
            conNameETL.error = "It's Required"
            isAllValid = false
        } else if (conNameET.text.toString().length < 4) {
            conNameETL.error = "Min length 4"
            isAllValid = false
        } else {
            conEmailETL.error = null
        }

        if (conPhoneET.text.isNullOrEmpty()) {
            conPhoneETL.error = "It's Required"
            isAllValid = false
        } else if (conPhoneET.text.toString().length < 10) {
            conPhoneETL.error = "Phone Number needs to be of 10 Digits."
            isAllValid = false
        } else {
            conPhoneETL.error = null
        }

//        if (conEmailET.text.isNullOrEmpty()) {
//            conEmailETL.error = "It's Required"
//            isAllValid = false
//        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(conEmailET.text).matches()) {
//            conEmailETL.error = "Invalid Email Pattern"
//            isAllValid = false
//        } else {
//            conEmailETL.error = null
//        }

//        if (gstET.text.isNullOrEmpty()) {
//            gstET.error = "It's Required"
//            isAllValid = false
//        } else if (gstET.text.toString().length !in 15..15) {
//            gstET.error = "GST Number length should be 15 characters"
//            isAllValid = false
//        } else {
//            gstET.error = null
//        }



        if (isAllValid) {
            Selections.orderReq!!.consumer.name = conNameET.text.toString()
            Selections.orderReq!!.consumer.phone = conPhoneET.text.toString()
            Selections.orderReq!!.consumer.email = conEmailET.text.toString()
        }

        return isAllValid

    }

    private suspend fun startPlacingPrepaidOrder() {

        loadingOrder.setTitle("Placing Order")
        loadingOrder.setMessage("please wait while we verify your data ..")
        loadingOrder.show()


        val res = OrderWorker().placeMultiOrder(token, Selections.orderReq!!)

        if (res == null) {
            //Show Error Dialog
            MyUtils.alert(this, "Order Failed", "Your order failed to initiate.", null)
            loadingOrder.dismiss()
        } else {
            if (res.amount != null && res.amount > 0) {
                if (Temp.globalData?.data?.selected_payment_gateway == com.socialsellers.stepkaro.Constants.PaymentGateway.PhonePe.value) startPaymentPhonePe(
                    res
                )
                else startPaymentRazorPay(res)
            } else orderSuccess("Success", "Your Order has been placed successfully.")
        }
    }

    private suspend fun startPlacingCODOrder() {
        loadingOrder.setTitle("Placing Order")
        loadingOrder.setMessage("please wait while we verify your data ..")
        loadingOrder.show()

        val res = OrderWorker().placeMultiOrder(token, Selections.orderReq!!)
        loadingOrder.dismiss()

        if (res == null) {
            //Show Error Dialog
            MyUtils.alert(this, "Order Failed", "Your order failed to initiate.", null)
        } else {
            if (res.amount != null && res.amount > 0) {
                if (Temp.globalData?.data?.selected_payment_gateway == com.socialsellers.stepkaro.Constants.PaymentGateway.PhonePe.value) startPaymentPhonePe(
                    res
                )
                else startPaymentRazorPay(res)
            } else orderSuccess("Success", "Your Order has been placed successfully.")
        }
    }

    private suspend fun startPlacingQRAndBankOrder(imageId: Int) {
        loadingOrder.setTitle("Placing Order")
        loadingOrder.setMessage("please wait while we verify your data ..")
        loadingOrder.show()
        Selections.orderReq!!.amount = Selections.orderReq!!.variants[0].sellingPrice.toInt()
        Selections.orderReq!!.screenshotId = imageId

        val res = OrderWorker().addMoneyRequest(token, Selections.orderReq!!)
        loadingOrder.dismiss()

        if (res == null) {
            //Show Error Dialog
            MyUtils.alert(this, "Order Failed", "Your order failed to initiate.", null)
        } else if (res.success) {
            orderSuccess("Success", "Your Order will be confirm once payment is verified!!")
        }
    }

    private suspend fun startPlacingWalletOrder() {
        loadingOrder.setTitle("Placing Order")
        loadingOrder.setMessage("please wait while we verify your data ..")
        loadingOrder.show()

        val res = OrderWorker().placeMultiWallet(token, Selections.orderReq!!)
        loadingOrder.dismiss()

        if (res == null) {
            //Show Error Dialog
            MyUtils.alert(this, "Order Failed", "Your order failed to initiate.", null)
        } else if (res.message != null) {
            MyUtils.alert(this, "Message", "${res.message}") {
                //Nothing
            }
        } else orderSuccess("Success", "Your Order has been placed successfully.")
    }

    private fun startPaymentPhonePe(res: OrderSingleResponse) {

        try {
            //if(PhonePe.isPhonePeAppInstalled(true)){
            val b2BPGRequest =
                B2BPGRequestBuilder().setData(res.base64!!).setChecksum(res.checksum!!)
                    .setUrl(res.apiEndPoint!!).build()

            startActivityForResult(
                PhonePe.getImplicitIntent(this, b2BPGRequest, "com.phonepe.app")!!,
                B2B_PG_REQUEST_CODE
            )/* }else
                 MyUtils.toastWarning(this,"PhonePay not installed.")*/
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == B2B_PG_REQUEST_CODE) {
            MyUtils.toastWarning(this, "PhonePay Successful.")
        }
    }

    private suspend fun startPaymentRazorPay(res: OrderSingleResponse) {
        val data = GlobalWorker(token).getGlobalData()
        val brand = GlobalWorker(token).getBrand()?.data
        val logo = brand?.favicon?.attributes?.url.addImageBaseUrl()
        startRazorPay(data, brand, logo, res)
    }

    private fun startRazorPay(
        data: GlobalResponse?, brand: Attributes?, logo: String, orderResponse: OrderSingleResponse
    ) {
        if (data?.data?.razorpay_key != null) {
            val keyID = data.data.razorpay_key
            Log.d("okhttp SelectAddressActivity", "startRazorPay: ${data}")
            Log.d("okhttp SelectAddressActivity", "startRazorPay: ${keyID}")
            val checkout = Checkout()
            checkout.setKeyID(keyID)

            val options = JSONObject()
            options.put("name", brand?.name ?: "Brand")
            options.put("description", brand?.tagline ?: "Tagline")
            //You can omit the image option to fetch the image from the dashboard
            options.put("image", logo)
            options.put("theme.color", "#000000")
            options.put("currency", "INR")
            options.put("order_id", orderResponse.id)
            options.put("amount", orderResponse.amount.toString())//pass amount in currency subunits

            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 4)
            options.put("retry", retryObj)

            val userData = DataStore(this).getUserData()
            val prefill = JSONObject()
            //  prefill.put("email", userData.email)
            prefill.put("email", userInfoGlobal?.email ?: "")
            var phone = userInfoGlobal?.phone ?: ""
            if (!phone.isNullOrEmpty()) prefill.put("contact", phone.replace("+91", ""))
            options.put("prefill", prefill)

            checkout.open(this, options)
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        lifecycleScope.launch {
            val verifyRes = OrderWorker().verifyOrder(paymentData!!, token)
            if (verifyRes) orderSuccess(
                "Payment Success",
                "Your order has been placed successfully. ✅"
            )
            else {
                MyUtils.alert(
                    this@SelectAddressActivity,
                    "Payment Verification Error",
                    "Failed to verify your order.",
                    null
                )
            }
            loadingOrder.dismiss()
        }
    }

    override fun onExternalWalletSelected(razorpayPaymentId: String?, paymentData: PaymentData?) {
        lifecycleScope.launch {
            val verifyRes = OrderWorker().verifyOrder(paymentData!!, token)
            if (verifyRes) orderSuccess(
                "Payment Success",
                "Your order has been placed successfully. ✅"
            )
            else {
                MyUtils.alert(
                    this@SelectAddressActivity,
                    "Payment Verification Error",
                    "Failed to verify your order.",
                    null
                )
            }
            loadingOrder.dismiss()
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
        loadingOrder.dismiss()
    }

    private fun doOnSuccess() {
        Checkout.clearUserData(this)
        if (Selections.orderReq!!.payment_mode.equals(
                com.socialsellers.stepkaro.Constants.MODE_OF_PAYMENT.COD.value, true
            )
        ) {
            var products = Selections.orderReq!!.variants
            products.forEach { cartItem ->
                Log.d("SelectAddress", "doOnSuccess: $cartItem")
                try {
                    DataStore(this).removeFromCart(cartItem.VariantId)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

            }

            val productList = DataStore(this).getCartListNew()
            if (!productList?.data.isNullOrEmpty()) setSharedPreferencesBoolean(
                ConstantVariable.cartScreenRefresh,
                true
            )
            else setSharedPreferencesBoolean(ConstantVariable.cartScreenClose, true)
        } else {
            DataStore(this).deleteCart()
            setSharedPreferencesBoolean(ConstantVariable.cartScreenClose, true)
        }
        loadingOrder.dismiss()
    }

    private fun orderSuccess(title: String, msg: String) {
        doOnSuccess()

        var builder = AlertDialog.Builder(this)
        builder.setView(com.socialsellers.stepkaro.R.layout.dialog_order_success)
        var dialogAlert: AlertDialog = builder.create()

        dialogAlert.apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            window?.setBackgroundDrawableResource(com.socialsellers.stepkaro.R.color.colorTransparent)
            window?.attributes?.windowAnimations =
                com.socialsellers.stepkaro.R.style.DialogAnimation
            setCanceledOnTouchOutside(false)
            setCancelable(false)
            window?.setGravity(Gravity.BOTTOM)
        }.show()

        dialogAlert.findViewById<TextView>(com.socialsellers.stepkaro.R.id.txtMsg)?.text = msg
//            "Your Order is successfully Placed."
        dialogAlert.findViewById<MaterialButton>(com.socialsellers.stepkaro.R.id.btnTrackOrder)
            ?.setOnClickListener(View.OnClickListener {
                if (isNetworkAvailable()) {
                    startActivity(Intent(this, OrdersActivity::class.java))
                    finish()
                    dialogAlert.dismiss()
                } else showSnackbar(
                    bind.root, getString(com.socialsellers.stepkaro.R.string.check_network)
                )
            })
        dialogAlert.findViewById<MaterialButton>(com.socialsellers.stepkaro.R.id.btnGoBack)
            ?.setOnClickListener(View.OnClickListener {
                finish()
                dialogAlert.dismiss()
            })

    }

}