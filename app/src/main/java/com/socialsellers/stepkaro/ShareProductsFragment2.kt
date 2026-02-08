package com.socialsellers.stepkaro

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.FragmentShareProductsBinding
import com.socialsellers.stepkaro.utils.DialogApp
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.PermissionsUtils
import com.socialsellers.stepkaro.utils.downloadFile
import com.socialsellers.stepkaro.utils.isAppInstalled
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.saveBitmapImage
import com.socialsellers.stepkaro.utils.shareData
import com.socialsellers.stepkaro.utils.toastInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL
import java.util.Date

class ShareProductsFragment2(val adapter: ProductAdapter? = null) : Fragment() {
    lateinit var bind: FragmentShareProductsBinding
    private lateinit var mContext: Context
    private lateinit var packageType: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = FragmentShareProductsBinding.inflate(layoutInflater, container, false)
        mContext = requireContext()
        return bind.root
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launchWhenStarted {
            adapter?.isListChanged?.collect { isChanged ->
                if (isChanged) {
                    bind.selectedItemsCount.text = adapter.selectedItems.size.toString()
                    adapter._isListChanged.value = false
                }
            }
        }
        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                adapter?.isSelectionMode?.collect {
                    bind.shareCard.isVisible = it
                    if (!it) {
                        adapter.selectedItems = mutableListOf()
                        adapter.notifyDataSetChanged()
                    }
                }
            }
        }

        bind.shareBtn.setOnClickListener {
            adapter?.let {
                mContext.shareData(
                    MyUtils.makeShareText(adapter.selectedItems),
                    "Share Products",
                    ""
                )
                adapter._isSelectionMode.value = false
            }
        }

        bind.wpBtn.setOnClickListener {
            checkConditions("com.whatsapp")
        }

        bind.wpBusinessBtn.setOnClickListener {
            checkConditions("com.whatsapp.w4b")
        }

        bind.btnDownload.setOnClickListener {
            var url = "${ApiInstance.DOMAIN}/api/catalogue/"
            adapter?.selectedItems?.forEach {
                url += "${it.id}_"
            }
            url += "/${Temp.userInfoGlobal?.phone?:""}"
            val fileName = "RX_Catalogue_${Date().time}.pdf"
            mContext.downloadFile(url, fileName)
            adapter?._isSelectionMode?.value = false
        }

        bind.sharePDFBtn.setOnClickListener {
            /*if(mContext.isNetworkAvailable()) {
                sharePDF()
                adapter._isSelectionMode.value = false
            }else
                mContext.showToast(mContext.getString(R.string.check_network))*/
        }

    }

    private fun sharePDF() {
        var url = "${ApiInstance.DOMAIN}/api/catalogue/"
        adapter?.selectedItems?.forEach {
            url += "${it.id}_"
        }

        val phone = Temp.userInfoGlobal?.phone?:""
        url += "/$phone"

        val fileName = "product_catalogue_${Date().time}.pdf"

        lifecycleScope.launch {
            var imagePath: String? = null
            val loader = MyLoader()
            loader.init(mContext)
            loader.show(mContext.getString(R.string.wait))
            val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                imagePath = downloadImageKotlinStock(url, fileName)
            }
            dataDone.join()
            loader.dismiss()
            if (imagePath != null) {
                val shareIntent = Intent(Intent.ACTION_SEND)
                shareIntent.type = "*/*"
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Share Products")
                shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(imagePath))
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                mContext.startActivity(Intent.createChooser(shareIntent, "Share Via"))
            }
        }
    }

    private fun checkConditions(appPackage: String) {
        packageType = appPackage
        if (mContext.isAppInstalled(packageType)) {
            if (mContext.isNetworkAvailable())
                shareToWp()
            else
                mContext.toastInfo(mContext.getString(R.string.check_network))
        } else
            mContext.toastInfo(mContext.getString(R.string.please_install_whatsapp))
        /*packageType=appPackage
        if(mContext.isAppInstalled(packageType)) {
            if(mContext.isNetworkAvailable())
                checkPermission()
            else
                mContext.showToast(mContext.getString(R.string.check_network))
        }else
            mContext.showToast(mContext.getString(R.string.please_install_whatsapp))*/
    }

    private fun shareToWp() {
        if (adapter?.selectedItems?.size == 1)
            whatsAppShareProductInfoWithImage()
        else
            whatsAppShareAllImages()
        adapter?._isSelectionMode?.value = false
    }

    private fun whatsAppShareProductInfoWithImage() {
        if (adapter?.selectedItems?.get(0)?.thumbnail?.url?.trim().isNullOrEmpty()) {
            mContext.toastInfo(mContext.getString(R.string.no_product_image))
            return
        }
        lifecycleScope.launch {
            adapter?.let {
                val msg = MyUtils.makeShareText(mutableListOf(adapter.selectedItems[0]))
                var imagePath: String? = null
                val loader = MyLoader()
                loader.init(mContext)
                loader.show(mContext.getString(R.string.wait))
                val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                    var fileName = "supersourcing"
                    if (!adapter.selectedItems[0].thumbnail.name.trim().isNullOrEmpty())
                        fileName = adapter.selectedItems[0].thumbnail.name.trim().replace(".", "")
                    imagePath = downloadImageKotlinStock(
                        adapter.selectedItems[0].thumbnail.url,
                        "$fileName.png"
                    )
                }
                dataDone.join()
                loader.dismiss()
                if (imagePath != null) {
                    try {
                        val shareIntent = Intent()
                        shareIntent.action = Intent.ACTION_SEND
                        shareIntent.setPackage(packageType)
                        shareIntent.putExtra(Intent.EXTRA_TEXT, msg)
                        shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(imagePath))
                        shareIntent.type = "image/*"
                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        mContext.startActivity(shareIntent)
                    } catch (ex: Exception) {
                        MyUtils.toastWarning(
                            mContext,
                            mContext.getString(R.string.please_install_whatsapp)
                        )
                    }
                }
            }
        }
    }

    private fun whatsAppShareAllImages() {
        adapter?.let {
            lifecycleScope.launch {
                var loader = MyLoader()
                loader.init(mContext)
                loader.show(mContext.getString(R.string.wait))
                var imageArrayList = arrayListOf<Uri>()
                adapter.selectedItems?.forEach {
                    val imageUrl = it.thumbnail.url.trim()
                    if (!imageUrl.isNullOrEmpty()) {
                        val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                            var fileName = "supersourcing"
                            if (!it.thumbnail.name?.trim().isNullOrEmpty())
                                fileName = it.thumbnail.name?.trim()?.replace(".", "").toString() + Math.random()
                            val dataImage = downloadImageKotlinStock(
                                imageUrl,
                                "$fileName.png"
                            )
                            if (!dataImage.isNullOrEmpty())
                                imageArrayList.add(Uri.parse(dataImage))
                        }
                        dataDone.join()
                    }
                }
                loader.dismiss()

                if (!imageArrayList.isNullOrEmpty()) {
                    try {
                        val shareIntent = Intent()
                        shareIntent.action = Intent.ACTION_SEND_MULTIPLE
                        shareIntent.setPackage(packageType)
                        shareIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, imageArrayList)
                        shareIntent.type = "image/*"
                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        mContext.startActivity(shareIntent)
                    } catch (ex: Exception) {
                        MyUtils.toastWarning(
                            mContext,
                            mContext.getString(R.string.please_install_whatsapp)
                        )
                    }
                }
            }
        }
    }

    private fun downloadImageKotlinStock(path: String, fileName: String): String? {
        return try {
            val url = URL(path)
            // val bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream())
            val byteArray = url.readBytes()
            val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
            return mContext.saveBitmapImage(bitmap, fileName)
        } catch (ex: Exception) {
            null
        }
    }

    fun checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (Environment.isExternalStorageManager())
                    shareToWp()
                else
                    requestPermission()
            } else if (ContextCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ), PermissionsUtils.REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS
                )
            } else
                shareToWp()
        } else
            shareToWp()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionsUtils.REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS -> {
                if (PermissionsUtils.areAllPermissionsGranted(grantResults))
                    shareToWp()
                else DialogApp.checkIfPermissionsGranted(mContext)
            }

            else -> super.onRequestPermissionsResult(requestCode, permissions!!, grantResults!!)
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    private fun requestPermission() {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            intent.addCategory("android.intent.category.DEFAULT")
            //intent.data = Uri.parse(String.format("package:%s", mContext.packageName))
            intent.data = Uri.fromParts("package", mContext.packageName, null)
            startActivityForResult(intent, 2296)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            intent.addCategory("android.intent.category.DEFAULT")
            //intent.data = Uri.parse(String.format("package:%s", mContext.packageName))
            intent.data = Uri.fromParts("package", mContext.packageName, null)
            startActivityForResult(intent, 2296)

        }
    }

}
