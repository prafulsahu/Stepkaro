package com.socialsellers.stepkaro.activity.auth

import android.Manifest
import android.app.Activity
import android.content.Intent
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
import com.socialsellers.stepkaro.Constants.KEY_NAME_UPLOADS
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.HomeActivity
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.ActivityVerifyBrandInfoBinding
import com.socialsellers.stepkaro.models.user.UserInfo
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.DialogApp
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.PermissionsUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.getFileRequestBody_part
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.workers.UserWorker
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import java.io.File

class VerifyBrandInfoActivity : AppCompatActivity() {
    lateinit var bind: ActivityVerifyBrandInfoBinding
    lateinit var viewModel: BrandInfoVM
    lateinit var token: String
    var uid: Int? = null
    private var imageFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivityVerifyBrandInfoBinding.inflate(layoutInflater)
        setContentView(bind.root)
        viewModel = ViewModelProvider(this)[BrandInfoVM::class.java]
        token = DataStore(this).getUserToken()
        bind.brandInfoLayout.isVisible = false
        bind.loading.isVisible = false

        lifecycleScope.launchWhenStarted {
            viewModel.userInfo.collect {
                if (it == null) {
                    bind.loading.isVisible = true
                    viewModel.getUser(token)
                    bind.loading.isVisible = false
                } else
                    setData(it)
            }
        }

        bind.uploadImageBtn.setOnClickListener {
            checkPermissions()
        }

        bind.finishBtn.setOnClickListener {
            if (validateInput()) {
                if (isNetworkAvailable())
                    startSettingBrandInfo()
                else
                    toastError(getString(R.string.check_network))
            }
        }
    }

    private fun setData(it: UserInfo) {
        bind.brandInfoLayout.isVisible = true
        uid = it.id

        if (it.businessLogo != null) {
            Picasso.get()
                .load(it.businessLogo.url.addImageBaseUrl())
                .into(bind.businessAvatar)
        } else {
            Picasso.get()
                .load(R.drawable.ic_default_logo_reseller)
                .into(bind.businessAvatar)
        }
        bind.businessNameET.setText(it.businessName)
    }

    private fun validateInput(): Boolean {
        var isValid = true
        bind.businessNameLT.error = null

        if (bind.businessNameET.text.toString().trim().isNullOrEmpty()) {
            bind.businessNameLT.error = "Business Name can not be empty."
            isValid = false
        } else if (bind.businessNameET.text.toString().trim().length < 2) {
            bind.businessNameLT.error = "Too Short to be a Name."
            isValid = false
        } else
            bind.businessNameLT.error = null
        return isValid
    }

    private fun startSettingBrandInfo() {
        bind.loading.isVisible = true
        if (imageFile != null)
            uploadImage()
        else
            uploadBrand(null)
    }

    private fun pickImage() {
        ImagePicker.with(this@VerifyBrandInfoActivity).compress(1024)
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

    fun uploadImage() {
        lifecycleScope.launch {
            val api = ApiInstance.get()
            var imagesParts: Array<MultipartBody.Part?> = arrayOfNulls<MultipartBody.Part>(1)
            imagesParts[0] = getFileRequestBody_part(KEY_NAME_UPLOADS, imageFile!!)
            val call = api.uploadImages(token, imagesParts)
            if (call.isSuccessful) {
                if (call.code() == 200)
                    uploadBrand(call.body()?.get(0)?.id?.toInt())
                else
                    uploadBrand(null)
            } else
                uploadBrand(null)
        }
    }

    private fun uploadBrand(imageID: Int?) {
        lifecycleScope.launch {
            val res = UserWorker(token).updateUserBrandInfo(
                uid = uid!!,
                imageID,
                bind.businessNameET.text.toString().trim()
            )
            bind.loading.isVisible = false

            if (!res)
                MyUtils.toastError(applicationContext, "Error Updating User.")
            else {
                DataStore(applicationContext).setIsBrandUpdated(true)
                MyUtils.toastSuccess(applicationContext, "Sync Success.")
                startActivity(Intent(this@VerifyBrandInfoActivity, HomeActivity::class.java))
                finish()
            }
        }
    }

    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.CAMERA
                    ), PermissionsUtils.REQUEST_CODE_ASK_PERMISSIONS
                )
            } else pickImage()
        } else pickImage()
    }

    private val startForProfileImageResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            val resultCode = result.resultCode
            val data = result.data
            if (resultCode == Activity.RESULT_OK) {
                var imageUri = data?.data!!
                bind.businessAvatar.setImageURI(imageUri)
                imageFile = File(imageUri.path!!)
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
                else DialogApp.checkIfPermissionsGranted(this)
            }

            else -> super.onRequestPermissionsResult(requestCode, permissions!!, grantResults!!)
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

}