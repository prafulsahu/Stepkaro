package com.socialsellers.stepkaro.activity.profile

import android.Manifest
import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.socialsellers.stepkaro.Constants
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.adapters.ReviewImagesAdapter
import com.socialsellers.stepkaro.adapters.order.TrackOrderAdapter
import com.socialsellers.stepkaro.databinding.OrdersDetailsActivityBinding
import com.socialsellers.stepkaro.databinding.ReviewBtmSheetBinding
import com.socialsellers.stepkaro.models.order.listing.ShipmentTrackActivity
import com.socialsellers.stepkaro.models.order.single.SingleOrderData
import com.socialsellers.stepkaro.models.product.ReviewBody
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.ZoomActivity
import com.socialsellers.stepkaro.utils.api_call_helper.ApiState
import com.socialsellers.stepkaro.utils.getRealPathFromURI
import com.socialsellers.stepkaro.utils.getSharedPreferencesBoolean
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.setSharedPreferencesBoolean
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.utils.toastSuccess
import com.socialsellers.stepkaro.workers.OrderWorker
import com.squareup.picasso.Picasso
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.LinkedList

class OrderDetailsNewActivity : AppCompatActivity() {

    private lateinit var reviewImageAdapter: ReviewImagesAdapter

    private val CHANNEL_ID = "download_channel"
    private val NOTIFICATION_ID = 1

    private lateinit var viewModel: OrdersVM
    private lateinit var binding: OrdersDetailsActivityBinding
    private lateinit var token: String
    private lateinit var mContext: Context
    private var mainData: SingleOrderData? = null
    private var loader = MyLoader()

    override fun onResume() {
        super.onResume()
        if (getSharedPreferencesBoolean(ConstantVariable.hideReturnRequestBTN)) {
            setSharedPreferencesBoolean(ConstantVariable.hideReturnRequestBTN, false)
            mainData?.variant?.product?.product_return = false
            checkBTNstatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        binding = OrdersDetailsActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        reviewImageAdapter = ReviewImagesAdapter(this, mutableListOf("")) {
            multipleImagePicker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }
        init()
    }

    private fun init() {
        val orderID = intent.getStringExtra("order_id").toString().trim()
        mContext = this
        loader.init(mContext)
        viewModel = ViewModelProvider(this)[OrdersVM::class.java]
        token = DataStore(mContext).getUserToken()
        clickListner()
        setSharedPreferencesBoolean(ConstantVariable.hideReturnRequestBTN, false)

        lifecycleScope.launchWhenStarted {
            viewModel.orderDetails.collect {
                if (it != null) {
                    loader.dismiss()
                    binding.nestedSV.isVisible = true
                    binding.layLinBtn.isVisible = true
                    mainData = it.data
                    setData()
                }
            }
        }

        lifecycleScope.launch {
            loader.show(getString(R.string.wait))
//            viewModel.getOrderDetails(token, orderID)
            //viewModel.getOrderDetails(token,"1378")//1369
            // viewModel.getOrderDetails(token,"1369")//1369
        }
        binding.writeReview.setOnClickListener {
            val bottomSheet = BottomSheetDialog(mContext)
            val btm = ReviewBtmSheetBinding.inflate(layoutInflater)
            bottomSheet.setContentView(btm.root)

            btm.title.doOnTextChanged { text, start, before, count ->
                if (text.isNullOrEmpty()) {
                    btm.titleL.error = "Cannot be empty"
                } else {
                    btm.titleL.error = null
                }
            }
            btm.message.doOnTextChanged { text, start, before, count ->
                if (text.isNullOrEmpty()) {
                    btm.messageL.error = "Cannot be empty"
                } else {
                    btm.messageL.error = null
                }
            }
            btm.reviewImagesRv.adapter = reviewImageAdapter
            btm.reviewImagesRv.layoutManager = GridLayoutManager(this, 4)

            bottomSheet.setOnShowListener {
                val dialog = it as BottomSheetDialog
                dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            }

            btm.rating.rating = 5.0f

            btm.title.doOnTextChanged { text, _, _, _ ->
                if (text.isNullOrEmpty()) {
                    btm.titleL.error = "Cannot be empty"
                } else {
                    btm.titleL.error = null
                }

            }
            btm.message.doOnTextChanged { text, _, _, _ ->
                if (text.isNullOrEmpty()) {
                    btm.messageL.error = "Cannot be empty"
                } else {
                    btm.messageL.error = null
                }
            }

            btm.submit.setOnClickListener {
                if (btm.title.text.isNullOrEmpty()) {
                    toastError("Title is required")
                    btm.title.requestFocus()
                    btm.titleL.error = "Cannot be empty"
                    return@setOnClickListener
                } else if (btm.message.text.isNullOrEmpty()) {
                    toastError("Message is required")
                    btm.message.requestFocus()
                    btm.messageL.error = "Cannot be empty"
                    return@setOnClickListener
                } else if (reviewImageAdapter.data.size == 1) {
                    toastError("Atleast one image is required")
                    return@setOnClickListener
                } else if (btm.rating.rating == 0f) {
                    toastError("Rating is required")
                    return@setOnClickListener
                } else {
                    lifecycleScope.launch {
                        loader.show("Please wait")
                        val body = getRequestBody()
                        viewModel.uploadReviewImages(
                            this@OrderDetailsNewActivity,
                            DataStore(this@OrderDetailsNewActivity).getUserToken(),
                            body
                        )
                        viewModel.imagesData.collectLatest { data ->
                            if (data.isNullOrEmpty()) {
                                toastError("Error while uploading images")
                            } else {
                                val imageList = data.map { it.id.toInt() }
                                val status = OrderWorker().createReview(
                                    DataStore(this@OrderDetailsNewActivity).getUserToken(),
                                    body = ReviewBody(
                                        ProductId = mainData!!.variant.ProductId,
                                        gallery = imageList,
                                        rating = btm.rating.rating.toFloat(),
                                        review = btm.message.text.toString(),
                                        title = btm.title.text.toString()
                                    )
                                )
                                if (status != null) {
                                    toastSuccess("Review Submitted Successfully")
                                    loader.dismiss()
                                    bottomSheet.dismiss()
                                } else {
                                    toastError("Error while creating ")
                                }
                            }                        }

                    }
                }


            }
            bottomSheet.create()
            bottomSheet.show()
        }
    }

    private fun getRequestBody(): RequestBody {
        val multipartBody = MultipartBody.Builder().setType(MultipartBody.FORM)
        for (imageUri in reviewImageAdapter.data) {
            if (reviewImageAdapter.data.indexOf(imageUri) != 0) {
                Log.d("ReviewErrors", "getRequestBody: $imageUri")
                if (imageUri.isNotEmpty()) {
                    val realPath = getRealPathFromURI(this, Uri.parse(imageUri))
                    Log.d("ReviewErrors", "getRequestBody: $realPath")
                    if (!realPath.isNullOrEmpty()) {
                        val file = File(realPath)
                        multipartBody.addFormDataPart(
                            Constants.KEY_NAME_UPLOADS,
                            file.name,
                            file.asRequestBody("image/*".toMediaTypeOrNull())
                        )
                        Log.d("ReviewErrors", "getRequestBody: ${file.name}")
//                    val requestFile = getFileRequestBody_part(Constants.KEY_NAME_UPLOADS, file)
//                    data.add(requestFile)
                    }
                }
            }
        }
        val body: RequestBody = multipartBody.build()
        return body
    }

    private fun setData() {
        binding.txtOrderIdValue.text = "#" + mainData?.order?.slug
        binding.txtPaymentModeValue.text = mainData?.order?.payment_mode
        Picasso.get().load(mainData?.variant?.product?.thumbnail?.url.toString())
            .into(binding.imvProduct)
        binding.txtProductName.text = mainData?.variant?.product?.name
        binding.txtVariantName.text = "Variant " + mainData?.variant?.name
        binding.txtQuantity.text = "Quantity " + mainData?.quantity?.toString()
        binding.txtPrice.text = "Price ₹ " + mainData?.price.toString()

        var msgText: String = String.format(
            mContext.getString(R.string.subtotal_item), mainData?.quantity?.toString()
        )
        binding.txtSubtotalItem.text = msgText
        binding.txtSubtotalItemValue.text = "₹ " + mainData?.price.toString()

        var totalAmount = mainData?.price

        if (!mainData?.variant?.product?.shipping_value?.trim().isNullOrEmpty()) {
            binding.txtShippingCharges.text =
                "₹ " + mainData?.variant?.product?.shipping_value?.trim()
            totalAmount = totalAmount?.plus(
                mainData?.variant?.product?.shipping_value?.trim()?.toDouble()!!
            )?.toInt()
        } else binding.layRelShipping.visibility = View.GONE

//        if (!mainData?.cod_price?.trim().isNullOrEmpty()) {
//            binding.txtCodCharges.text = "₹ " + mainData?.cod_price?.trim()
//            totalAmount =
//                totalAmount?.plus(mainData?.cod_price?.trim()?.toDouble()!!)
//        } else
//            binding.layRelCod.visibility = View.GONE

        binding.layRelCod.visibility = View.GONE

        binding.txtTotalAmount.text = "₹ " + totalAmount.toString()

        var addressData = mainData?.order?.address?.name?.trim()
        if (!mainData?.order?.address?.phone?.trim()
                .isNullOrEmpty()
        ) addressData += "\n" + mainData?.order?.address?.phone?.trim()
        if (!mainData?.order?.consumer_email?.trim()
                .isNullOrEmpty()
        ) addressData += "\n" + mainData?.order?.consumer_email?.trim()
        if (!mainData?.order?.address?.houseNumber?.trim()
                .isNullOrEmpty()
        ) addressData += "\n" + mainData?.order?.address?.houseNumber?.trim()
        if (!mainData?.order?.address?.addressLine1?.trim()
                .isNullOrEmpty()
        ) addressData += ", " + mainData?.order?.address?.addressLine1?.trim()
        if (!mainData?.order?.address?.addressLine2?.trim()
                .isNullOrEmpty()
        ) addressData += ", " + mainData?.order?.address?.addressLine2?.trim()

        addressData += "\n"
        if (!mainData?.order?.address?.area?.trim()
                .isNullOrEmpty()
        ) addressData += mainData?.order?.address?.area?.trim() + ", "
        if (!mainData?.order?.address?.city?.trim()
                .isNullOrEmpty()
        ) addressData += mainData?.order?.address?.city?.trim() + ", "
        if (!mainData?.order?.address?.state?.trim()
                .isNullOrEmpty()
        ) addressData += mainData?.order?.address?.state?.trim() + ", "
        if (!mainData?.order?.address?.country?.trim()
                .isNullOrEmpty()
        ) addressData += mainData?.order?.address?.country?.trim() + ", "
        if (!mainData?.order?.address?.pincode?.trim()
                .isNullOrEmpty()
        ) addressData += mainData?.order?.address?.pincode?.trim()

        binding.txtAddress.text = addressData

        if (mainData?.shipRocketOrderItem != null) {
            binding.layLinXpress.visibility = View.GONE

            val orderPlaced = ShipmentTrackActivity("Order Placed", "", "", "", "")
            val orderAccepted = ShipmentTrackActivity("Order Accepted", "", "", "", "")
            var mainItemList = LinkedList<ShipmentTrackActivity>()
            mainItemList.clear()
//            mainItemList.addLast(orderPlaced)
//            mainItemList.addLast(orderAccepted)

//            if (mainData?.shiprocket_courier != null) {
//                val dateShipRocket =
//                    mainData?.shiprocket_courier?.tracking_data?.shipment_track!![0]?.edd?.trim()
//                binding.txtDeliveryDate.text =
//                    getString(R.string.es_delivery_at) + " " + changeDateFormate(
//                        ConstantVariable.shiprocketDateFormaterServer,
//                        dateShipRocket!!,
//                        ConstantVariable.shiprocketDateFormaterConvert
//                    ) + " (" + mainData?.shiprocket_courier?.tracking_data?.shipment_track!![0]?.delivered_to + ")"
//
//                if (!mainData?.shiprocket_courier?.tracking_data?.shipment_track_activities?.isNullOrEmpty()!!) mainItemList.addAll(
//                    mainData?.shiprocket_courier?.tracking_data?.shipment_track_activities?.reversed()!!
//                )
//            }
            binding.rcvTrackItem.adapter = TrackOrderAdapter(mContext, mainItemList)
        } else {
            binding.layLinTrackOrder.visibility = View.GONE
//            if (mainData?.custom_courier != null) {
//                binding.txtTrackingId.text = "#" + mainData?.custom_courier?.trackingId?.trim()
//                binding.txtName.text = mainData?.custom_courier?.courierName
//                binding.txtPhone.text = mainData?.custom_courier?.phone?.trim()
//                binding.bntXpressStatus.text = mainData?.status
//
//                if (mainData?.custom_courier?.image != null && !mainData?.custom_courier?.image?.url.isNullOrEmpty()) {
//                    Picasso.get().load(mainData?.custom_courier?.image?.url.addImageBaseUrl())
//                        .into(binding.imvXpress)
//                } else {
//                    binding.txtXpressImv.visibility = View.GONE
//                    binding.imvXpress.visibility = View.GONE
//                }
//            } else binding.layLinXpress.visibility = View.GONE
            binding.layLinXpress.visibility = View.GONE
        }

        checkBTNstatus()
    }

    private fun checkBTNstatus() {
        var btnLayStatus = 0

        val isProductActive = mainData?.variant?.product?.is_active
        if (isProductActive == false) {
            binding.bntReorderProduct.visibility = View.GONE
            btnLayStatus++
        }

//        if (!mainData?.return_request!!) {
//            binding.bntReturnRequest.visibility = View.GONE
//            btnLayStatus++
//        }
        if (mainData?.id != null && isOrderCancelled(mainData!!.id.toString())) {
            binding.bntCancelOrder.visibility = View.GONE
            binding.layoutOrderStatus.visibility=View.VISIBLE
        }
        btnLayStatus++

        if (btnLayStatus == 2) binding.layLinBtn.visibility = View.GONE
    }

    private fun saveOrderCancelledStatus(orderId: String) {
        val sharedPref = getSharedPreferences("ORDER_STATUS_PREF", Context.MODE_PRIVATE)
        sharedPref.edit().putBoolean("ORDER_CANCELLED_$orderId", true).apply()
    }

    private fun isOrderCancelled(orderId: String): Boolean {
        val sharedPref = getSharedPreferences("ORDER_STATUS_PREF", Context.MODE_PRIVATE)
        return sharedPref.getBoolean("ORDER_CANCELLED_$orderId", false)
    }


    private fun clickListner() {
        binding.imvProduct.setOnClickListener {
            if (isNetworkAvailable()) {
                if (!mainData?.variant?.product?.thumbnail?.url?.isNullOrEmpty()!!) {
                    startActivity(
                        Intent(mContext, ZoomActivity::class.java).putExtra(
                            "data", mainData?.variant?.product?.thumbnail?.url.toString()
                        )
                    )
                }
            } else showSnackbar(it, getString(R.string.check_network))
        }
        binding.imvXpress.setOnClickListener {
            if (isNetworkAvailable()) {
//                startActivity(
//                    Intent(mContext, ZoomActivity::class.java).putExtra(
//                        "data", mainData?.custom_courier?.image?.url.toString()
//                    )
//                )
            } else showSnackbar(it, getString(R.string.check_network))
        }

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.bntDownloadInvoice.setOnClickListener {
            downloadInvoice()
            showSnackbar(binding.root, "work in progress..")
        }

        binding.bntXpressStatus.setOnClickListener {

        }

        binding.imvCopy.setOnClickListener {
//            copyText(
//                "#" + mainData?.custom_courier?.trackingId?.trim().toString(),
//                getString(R.string.id_copied)
//            )
        }

        binding.btnShareTracking.setOnClickListener {
//            var message = mainData?.order.mes
//            if (mainData?.shiprocket_order == true && mainData?.shiprocket_courier != null) message =
//                message + "\n" + mainData?.shiprocket_courier?.tracking_data?.track_url
//            if (isAppInstalled("com.whatsapp")) shareData(message.toString(), "", "com.whatsapp")
//            else if (isAppInstalled("com.whatsapp.w4b")) shareData(
//                message.toString(),
//                "",
//                "com.whatsapp.w4b"
//            )
//            else toastError(getString(R.string.please_install_whatsapp))
        }

//        binding.bntReturnRequest.setOnClickListener {
//            startActivity(
//                Intent(mContext, ReturnRequestActivity::class.java).putExtra(
//                    "data", mainData as Serializable
//                )
//            )
//        }

        binding.bntReorderProduct.setOnClickListener {
            if (isNetworkAvailable()) {
                val intent = Intent(mContext, ProductInfoActivity::class.java)
                intent.putExtra("pid", mainData?.variant?.product?.id?.toString())
                startActivity(intent)
                // finish()
            } else showSnackbar(it, getString(R.string.check_network))
        }

        binding.bntCancelOrder.setOnClickListener {
            if (mainData?.id != null) {
                lifecycleScope.launch {
                    loader.show("Cancelling Order...")
                    val isCancelled = OrderWorker().cancelOrderVariant(token, mainData!!.id)

                    if (isCancelled) {
                        toastSuccess("Order Cancelled Successfully")
                        saveOrderCancelledStatus(mainData!!.id.toString())
                        checkBTNstatus()
                    } else {
                        toastError("Failed to cancel order. Please try again.")
                    }
                    loader.dismiss()
                }
            } else {
                toastError("Invalid Order ID")
            }
        }
    }

    private fun downloadInvoice() {

        val invoice = "Invoice_${mainData?.order?.slug}.pdf"
        lifecycleScope.launch {
            viewModel.getInvoice(
                DataStore(mContext).getUserToken(), mainData?.order?.id.toString()
            )
            viewModel.invoice.collect {
                when (it) {

                    is ApiState.Success -> {
                        if (it.data != null) {
                            saveFile(this@OrderDetailsNewActivity, it.data, invoice)
                        } else {
                            showSnackbar(binding.root, "The Data is Empty")
                        }
                    }

                    is ApiState.Failure -> {

                    }

                    else -> {
                        showSnackbar(
                            binding.root, "Something went wrong cannot download invoice now"
                        )
                    }
                }
            }
        }
    }


    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Download Channel"
            val descriptionText = "Channel for file download notifications"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun saveFile(context: Context, body: ResponseBody, fileName: String) {
        createNotificationChannel(context)


        val file = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName
        )
        var inputStream: InputStream? = null
        var outputStream: OutputStream? = null

        val contentLength = body.contentLength()
        var downloadedBytes: Long = 0


        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Downloading $fileName").setContentText("Download in progress")
            .setPriority(NotificationCompat.PRIORITY_LOW).setOngoing(true)
            .setProgress(100, 0, false)

        with(NotificationManagerCompat.from(context)) {

            if (ActivityCompat.checkSelfPermission(
                    this@OrderDetailsNewActivity, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(
                    Settings.EXTRA_APP_PACKAGE, context.packageName
                ).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return
            }
            notify(NOTIFICATION_ID, notificationBuilder.build())
        }

        try {
            val buffer = ByteArray(4096)
            var bytesRead: Int
            inputStream = body.byteStream()
            outputStream = FileOutputStream(file)

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                downloadedBytes += bytesRead
                val progress = (downloadedBytes * 100 / contentLength).toInt()

                notificationBuilder.setProgress(100, progress, false)
                with(NotificationManagerCompat.from(context)) {
                    notify(NOTIFICATION_ID, notificationBuilder.build())
                }
            }

            notificationBuilder.setContentText("Download complete").setProgress(0, 0, false)
                .setOngoing(false).setSmallIcon(android.R.drawable.stat_sys_download_done)

            val uri =
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

//            val intent = Intent(Intent.ACTION_VIEW).apply {
//                setDataAndType(uri, "application/octet-stream")
//                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
//            }

            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                this@OrderDetailsNewActivity,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            notificationBuilder.setContentIntent(pendingIntent)

            with(NotificationManagerCompat.from(context)) {
                notify(NOTIFICATION_ID, notificationBuilder.build())
            }

            runOnUiThread {
                showSnackbar(binding.root, "Download Completed")
            }
        } catch (e: IOException) {
            e.printStackTrace()
            notificationBuilder.setContentText("Download failed").setProgress(0, 0, false)
                .setOngoing(false)

            with(NotificationManagerCompat.from(context)) {
                notify(NOTIFICATION_ID, notificationBuilder.build())
            }
        } finally {
            inputStream?.close()
            outputStream?.close()
        }
    }

    private val multipleImagePicker =
        registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) {
            if (it != null) {
                for (uri in it) {
                    reviewImageAdapter.addData(uri.toString())
                }
            }
        }

}