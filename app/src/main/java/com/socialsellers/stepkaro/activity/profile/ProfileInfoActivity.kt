package com.socialsellers.stepkaro.activity.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.socialsellers.stepkaro.Constants
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.ActivityProfileInfoBinding
import com.socialsellers.stepkaro.dialog.UpdateUserRequest
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.getFileRequestBody_part
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.utils.toastInfo
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.FileOutputStream

class ProfileInfoActivity : AppCompatActivity() {

    lateinit var bind: ActivityProfileInfoBinding
    lateinit var viewModel: ProfileInfoVM
    lateinit var token: String
    private var imageFile: File? = null
    private var documentId:Int? = null

    val api = ApiInstance.get()

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val name = getFileName(this, selectedUri)
            bind.tvUploadDocument.text = name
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
                    this@ProfileInfoActivity,
                    "Document uploaded successfully done!!",
                    Toast.LENGTH_SHORT
                ).show()
                documentId = data?.id

            } else {
                Toast.makeText(this@ProfileInfoActivity, "Something is wrong!!", Toast.LENGTH_SHORT).show()
            }
        }

    }
    private val startForProfileImageResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            val resultCode = result.resultCode
            val data = result.data

            if (resultCode == Activity.RESULT_OK) {
                var imageUri = data?.data!!
                Picasso.get()
                    .load(imageUri)
                    .into(bind.userAvatar, object : Callback {
                        override fun onSuccess() {
                            bind.userAvatar.show()
                            bind.initialAvatar.hide()
                        }

                        override fun onError(p0: Exception?) {
                            viewModel.userData.value?.name
                                ?.let { name ->
                                    bind.userAvatar.hide()
                                    bind.initialAvatar.show()
                                    bind.initialAvatar.text = name[0].toString().uppercase()
                                }
                                ?: run {
                                    bind.userAvatar.show()
                                    bind.initialAvatar.hide()
                                    bind.userAvatar.setImageResource(R.drawable.broken_image)
                                }
                        }

                    })
                bind.initialAvatar.hide()
                bind.userAvatar.show()
                imageFile = File(imageUri.path!!)
            } else if (resultCode == ImagePicker.RESULT_ERROR) {
                toastInfo("Something went wrong")
                bind.initialAvatar.show()
                bind.userAvatar.hide()
            }
        }


    override fun onResume() {
        super.onResume()
        // Status bar visible and layout not overlapping status bar
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )
        // Agar aapko transparent status bar chahiye to yeh bhi use kar sakte hain
        window.statusBarColor = Color.TRANSPARENT
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityProfileInfoBinding.inflate(layoutInflater)
        setContentView(bind.root)
        supportActionBar?.hide()
        bind.backbtn.setOnClickListener { finish() }
        prepareWindowForImagePicker()
        bind.editImageBtn.setOnClickListener { pickImage() }
        token = DataStore(this).getUserToken()
        viewModel = ViewModelProvider(this)[ProfileInfoVM::class.java]
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userData.collect {
                    if (it == null) viewModel.getUser(this@ProfileInfoActivity, token)
                    else setData(it)
                }
            }
        }

        bind.submitBtn.setOnClickListener {
            if (imageFile != null) uploadImage()
            else updateUser(null)
        }

        bind.btnChooseFileDocument.setOnClickListener {
            // Create a chooser that filters to only image and PDF
            val mimeTypes = arrayOf("image/*", "application/pdf")

            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // needed to use multiple MIME types
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }

            // Use the Activity Result launcher
            filePickerLauncher.launch("*/*")
        }
    }

    private fun prepareWindowForImagePicker() {
        // Remove fullscreen or translucent flags
        window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.statusBarColor =
            ContextCompat.getColor(this, R.color.client_color) // your app status bar color
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
    }


    private fun setData(userInfo: UserInfoX) {
        bind.nameET.setText(userInfo.name)
        bind.emailET.setText(userInfo.email)
        bind.phoneET.setText(userInfo.phone)
        bind.gstET.setText(userInfo.gst_Number)
        val avatar = userInfo.avatar?.url?.addImageBaseUrl()
        if (userInfo.verificationData != null){
            bind.documentImage.visibility = View.VISIBLE
            Glide.with(this).load(userInfo.verificationData.url).placeholder(R.drawable.dummy_image).error(R.drawable.dummy_image).into(bind.documentImage)
        }

        Picasso.get()
            .load(avatar)
            .into(bind.userAvatar, object : Callback {
                override fun onSuccess() {
                    bind.userAvatar.show()
                    bind.initialAvatar.hide()
                }

                override fun onError(p0: Exception?) {
                    userInfo.name
                        ?.let { name ->
                            bind.userAvatar.hide()
                            bind.initialAvatar.show()
                            bind.initialAvatar.text = name[0].toString().uppercase()
                        }
                        ?: run {
                            bind.userAvatar.show()
                            bind.initialAvatar.hide()
                            bind.userAvatar.setImageResource(R.drawable.broken_image)
                        }
                }

            })
    }

    private fun pickImage() {
        // Reset window flags before launching picker
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        window.statusBarColor = ContextCompat.getColor(this, R.color.client_color) // normal color

        ImagePicker.with(this@ProfileInfoActivity).compress(1024)
            .maxResultSize(300, 300)
            .compress(1024)
            .galleryMimeTypes(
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
        val imageFile = imageFile
        if (viewModel.userData.value?.id == null) {
            toastInfo("Something went wrong Praful")
            return
        }
        lifecycleScope.launch {
            val api = ApiInstance.get()
            var imagesParts: Array<MultipartBody.Part?> = arrayOfNulls(1)
            imagesParts[0] = getFileRequestBody_part(Constants.KEY_NAME_UPLOADS, imageFile!!)
            val call = api.uploadImages(token, imagesParts)
            val imageId = call.body()?.get(0)?.id?.toIntOrNull()
            if (call.isSuccessful && call.code() == 200 && imageId != null)
                updateUser(imageId)
            else updateUser(null)
        }
    }

    private fun updateUser(imageId: Int?) {
        val id = viewModel.userData.value?.id ?: return // not possible
        lifecycleScope.launch {
            val api = ApiInstance.get()
            val updateData = UpdateUserRequest(
                bind.nameET.text.toString().trim(),
                null,
                bind.phoneET.text.toString().trim(),
                bind.gstET.text.toString().trim() ,
                imageId,
                verificationId= documentId
            )
            val call = api.updateUser(token, id.toString(), updateData)

            Log.d("ProfileInfoActivity", "updateUser: $call")
            Log.d("ProfileInfoActivity", "updateUser: ${call.errorBody()}")
            if (call.isSuccessful && call.code() == 200) {
                toastInfo("Updated successfully")
                finish()
            } else toastError("Something went wrong")
        }
    }
}