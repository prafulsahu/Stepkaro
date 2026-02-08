package com.socialsellers.stepkaro.activity.profile

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.socialsellers.stepkaro.Constants.KEY_NAME_UPLOADS
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.databinding.ReturnRequestActivityBinding
import com.socialsellers.stepkaro.models.order.listing.OrderDetailsModel
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.DialogApp
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.PermissionsUtils
import com.socialsellers.stepkaro.utils.getFileRequestBody_part
import com.socialsellers.stepkaro.utils.hideKeyboard
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.openURL
import com.socialsellers.stepkaro.utils.setSharedPreferencesBoolean
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastInfo
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.json.JSONObject
import java.io.File

class ReturnRequestActivity : AppCompatActivity() {
    private lateinit var viewModel: OrdersVM
    private lateinit var binding: ReturnRequestActivityBinding
    private lateinit var token: String
    private lateinit var mContext: Context
    private var mainData: OrderDetailsModel?=null
    private var loader = MyLoader()
    private var imageFile1: File? = null
    private var imageFile2: File? = null
    var imageSelected=0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        binding = ReturnRequestActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        init()
    }

    private fun init() {
        mainData = intent.getSerializableExtra("data") as OrderDetailsModel
        mContext = this
        loader.init(mContext)
        clickListner()
        viewModel = ViewModelProvider(this)[OrdersVM::class.java]
        token = DataStore(mContext).getUserToken()
        setData()

        lifecycleScope.launch {
            viewModel.imagesData.collect { it ->
                loader.dismiss()
                if(!it.isNullOrEmpty()){
                    loader.show(getString(R.string.wait))
                    var jsonObject = JsonObject()
                    jsonObject.addProperty("note", binding.addIssueET.text.toString().trim())

                    var idData= JsonArray()
                    it.forEach{
                        idData.add(it.id)
                    }
                    jsonObject.add("media", idData)
                    viewModel.returnRequest(mContext,loader,token,mainData?.id.toString(),jsonObject)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.returnRequestData.collect {
                loader.dismiss()
                if(it!=null){
                    toastInfo(JSONObject(it.toString()).getString("message"))
                    setSharedPreferencesBoolean(ConstantVariable.hideReturnRequestBTN,true)
                    finish()
                }
            }
        }
    }

    private fun setData() {
        binding.txtProductName.text=mainData?.product_variant?.product?.name
        binding.txtProductId.text=mainData?.product_variant?.product?.id.toString()
        binding.txtOrderId.text="#" +mainData?.order?.slug

        binding.txtName.text=mainData?.order?.address?.name?.trim()
        if(!mainData?.order?.address?.email?.trim().isNullOrEmpty())
            binding.txtEmail.text= mainData?.order?.address?.email?.trim()
        if(!mainData?.order?.address?.phone?.trim().isNullOrEmpty())
            binding.txtPhone.text= mainData?.order?.address?.phone?.trim()

        var addressData=mainData?.order?.address?.houseNumber?.trim()
        if(!mainData?.order?.address?.addressLine1?.trim().isNullOrEmpty())
            addressData += ", "+mainData?.order?.address?.addressLine1?.trim()
        if(!mainData?.order?.address?.addressLine2?.trim().isNullOrEmpty())
            addressData += ", "+mainData?.order?.address?.addressLine2?.trim()

        addressData +="\n"
        if(!mainData?.order?.address?.area?.trim().isNullOrEmpty())
            addressData += mainData?.order?.address?.area?.trim()+", "
        if(!mainData?.order?.address?.city?.trim().isNullOrEmpty())
            addressData += mainData?.order?.address?.city?.trim()+", "
        if(!mainData?.order?.address?.state?.trim().isNullOrEmpty())
            addressData += mainData?.order?.address?.state?.trim()+", "
        if(!mainData?.order?.address?.country?.trim().isNullOrEmpty())
            addressData += mainData?.order?.address?.country?.trim()+", "
        if(!mainData?.order?.address?.pincode?.trim().isNullOrEmpty())
            addressData += mainData?.order?.address?.pincode?.trim()

        binding.txtAddress.text=addressData
    }

    private fun clickListner() {
        binding.backBtn.setOnClickListener{
            finish()
        }

        binding.imvProduct1.setOnClickListener{
            hideKeyboard(it)
            imageSelected=1
            checkPermissions()
        }

        binding.closeBtn1.setOnClickListener{
            binding.imvProduct1.setImageDrawable(resources.getDrawable(R.drawable.ic_plus))
            binding.closeBtn1.isVisible=false
            imageFile1 = null
        }

        binding.imvProduct2.setOnClickListener{
            hideKeyboard(it)
            imageSelected=2
            checkPermissions()
        }

        binding.closeBtn2.setOnClickListener{
            binding.imvProduct2.setImageDrawable(resources.getDrawable(R.drawable.ic_plus))
            binding.closeBtn2.isVisible=false
            imageFile2 = null
        }

        binding.txtTerm.setOnClickListener{
            if(!Temp.brandInfo!!.data.terms_conditions_url.trim().isNullOrEmpty()){
                if(isNetworkAvailable())
                    openURL(Temp.brandInfo!!.data.terms_conditions_url.trim())
                else
                    showSnackbar(it,getString(R.string.check_network))
            }
        }

        binding.bntSendReturnRequest.setOnClickListener{
            if(binding.addIssueET.text.toString().trim().isNullOrEmpty())
                showSnackbar(it,getString(R.string.please_issue))
            else if(imageFile1==null && imageFile2==null)
                showSnackbar(it,getString(R.string.please_picture))
            else if(!binding.checkTerms.isChecked)
                showSnackbar(it,getString(R.string.select_tc))
            else if(isNetworkAvailable()) {
                lifecycleScope.launch {
                    loader.show(getString(R.string.wait))
                    var imagesParts: Array<MultipartBody.Part?> = arrayOfNulls<MultipartBody.Part>(2)
                    if(imageFile1!=null && imageFile2!=null){
                        imagesParts[0] =getFileRequestBody_part(KEY_NAME_UPLOADS, imageFile1!!)
                        imagesParts[1] =getFileRequestBody_part(KEY_NAME_UPLOADS, imageFile2!!)
                    }else if (imageFile1 != null) imagesParts[0] =
                        getFileRequestBody_part(KEY_NAME_UPLOADS, imageFile1!!)
                    else if (imageFile2 != null) imagesParts[0] =
                        getFileRequestBody_part(KEY_NAME_UPLOADS, imageFile2!!)
                    viewModel.uploadImages(mContext,loader,token,imagesParts)
                }
            }else
                showSnackbar(it,getString(R.string.check_network))
        }
    }

    private fun checkPermissions(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(mContext,
                    Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.CAMERA
                    ), PermissionsUtils.REQUEST_CODE_ASK_PERMISSIONS
                )
            } else pickImage()
        } else pickImage()
    }

    private fun pickImage() {
        ImagePicker.with(this@ReturnRequestActivity).compress(1024)
            .maxResultSize(300, 300)
            .crop()
            .galleryMimeTypes(  //Exclude gif images
                mimeTypes = arrayOf(
                    "image/webp",
                    "image/png",
                    "image/jpg",
                    "image/jpeg"
                )
            )
            .createIntent { intent ->
                startForProfileImageResult.launch(intent)
            }
    }

    private val startForProfileImageResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            val resultCode = result.resultCode
            val data = result.data

            if (resultCode == Activity.RESULT_OK) {
                //Image Uri will not be null for RESULT_OK
                if(imageSelected==1){
                    var imageUri = data?.data!!
                    binding.imvProduct1.setImageURI(imageUri)
                    binding.closeBtn1.isVisible=true
                    imageFile1 = File(imageUri.path!!)
                }else if(imageSelected==2){
                    var imageUri = data?.data!!
                    binding.imvProduct2.setImageURI(imageUri)
                    binding.closeBtn2.isVisible=true
                    imageFile2 = File(imageUri.path!!)
                }
            } else if (resultCode == ImagePicker.RESULT_ERROR) {
            }
        }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionsUtils.REQUEST_CODE_ASK_PERMISSIONS -> {
                if (PermissionsUtils.areAllPermissionsGranted(grantResults))
                    pickImage()
                else DialogApp.checkIfPermissionsGranted(mContext)
            }
            else -> super.onRequestPermissionsResult(requestCode, permissions!!, grantResults!!)
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }
}