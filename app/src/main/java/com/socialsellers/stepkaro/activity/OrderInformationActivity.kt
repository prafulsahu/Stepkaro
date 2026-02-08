package com.socialsellers.stepkaro.activity

import android.Manifest
import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.profile.OrdersVM
import com.socialsellers.stepkaro.adapters.OrderVariantAdapter
import com.socialsellers.stepkaro.databinding.ActivityOrderInformationBinding
import com.socialsellers.stepkaro.models.order.single.OrderAddress
import com.socialsellers.stepkaro.models.order.single.SingleOrderDatas
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.api_call_helper.ApiState
import com.socialsellers.stepkaro.utils.showSnackbar
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

class OrderInformationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderInformationBinding
    private lateinit var viewModel: OrdersVM
    private lateinit var adapter: OrderVariantAdapter
    private val NOTIFICATION_ID = 1
    private val CHANNEL_ID = "download_channel"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOrderInformationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[OrdersVM::class.java]

        setupRecyclerView()
        observeOrderDetails()
        fetchOrderDetails()
        clickListeners()
        observeInvoice()

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    // ---------------- RecyclerView ----------------

    private fun setupRecyclerView() {
        adapter = OrderVariantAdapter(this, emptyList())
        binding.recyclerProducts.layoutManager = LinearLayoutManager(this)
        binding.recyclerProducts.adapter = adapter
    }

    // ---------------- API Call ----------------

    private fun fetchOrderDetails() {
        val orderId = intent.getStringExtra("order_id") ?: return
        val token = DataStore(this).getUserToken()

        lifecycleScope.launch {
            viewModel.getOrderDetails(token, orderId)
        }
    }

    // ---------------- Observer ----------------

    private fun observeOrderDetails() {
        lifecycleScope.launchWhenStarted {
            viewModel.orderInfo.collect { response ->
                response?.let {
                    bindOrderData(it.data)
                }
            }
        }
    }

    // ---------------- Bind UI ----------------

    private fun bindOrderData(order: SingleOrderDatas) {

        // Header
        binding.txtOrderNumber.text = "Order #${order.slug}"
        binding.txtPaymentMode.text = "Payment Mode: ${order.payment_mode}"

        // RecyclerView data
        adapter = OrderVariantAdapter(this, order.orderVariants)
        binding.recyclerProducts.adapter = adapter

        // Calculations
        val totalItems = order.orderVariants.sumOf { it.quantity }
        val subTotal = order.orderVariants.sumOf { it.price }

        // Order summary
        binding.txtSubtotalItems.text = "Subtotal ($totalItems items)"
        binding.txtSubtotalAmount.text = "₹ $subTotal"
        binding.txtTotalAmount.text = "₹ $subTotal"

        // Address
        val address = order.address
        binding.txtName.text = address.name
        binding.txtNumber.text = address.phone
        binding.txtAddress.text = buildAddress(address)
    }

    // ---------------- Address Builder ----------------

    private fun buildAddress(address: OrderAddress): String {
        val sb = StringBuilder()

        if (address.houseNumber.isNotEmpty())
            sb.append(address.houseNumber).append(", ")

        sb.append(address.addressLine1)

        if (address.addressLine2.isNotEmpty())
            sb.append(", ").append(address.addressLine2)

        sb.append("\n")
            .append(address.area).append(", ")
            .append(address.city).append(", ")
            .append(address.state).append(" - ")
            .append(address.pincode)

        return sb.toString()
    }

    // ---------------- Clicks ----------------

    private fun clickListeners() {
        binding.btnDownloadInvoice.setOnClickListener {
            Toast.makeText(this, "Download invoice clicked", Toast.LENGTH_SHORT).show()
            // call invoice API here

            val orderId = intent.getStringExtra("order_id") ?: return@setOnClickListener
            val token = DataStore(this).getUserToken()

            lifecycleScope.launch {
                viewModel.getInvoice(token, orderId)
            }
        }
    }

    private fun observeInvoice() {
        lifecycleScope.launchWhenStarted {
            viewModel.invoice.collect { state ->
                when (state) {

                    is ApiState.Loading -> {
                        // DO NOTHING
                        // or show loader if you want
                    }
                    is ApiState.Failure -> {
                        Toast.makeText(
                            this@OrderInformationActivity,
                            state.errorMessage ?: "Failed to download invoice",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is ApiState.Success -> {
                        state.data?.let {
//                            saveInvoiceFile(it)
                            saveFile(this@OrderInformationActivity,it, "Invoice_${System.currentTimeMillis()}.pdf")
                        }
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
                    this@OrderInformationActivity, Manifest.permission.POST_NOTIFICATIONS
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

            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                this@OrderInformationActivity,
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


}