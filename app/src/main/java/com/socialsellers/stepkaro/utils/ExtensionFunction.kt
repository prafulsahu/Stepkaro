package com.socialsellers.stepkaro.utils

import android.app.Activity
import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.webkit.MimeTypeMap
import android.webkit.URLUtil
import android.widget.EditText
import android.widget.TextView
import androidx.annotation.CheckResult
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.text.HtmlCompat
import com.google.android.material.snackbar.Snackbar
import com.socialsellers.stepkaro.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.onStart
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import java.util.concurrent.TimeUnit


fun String?.addImageBaseUrl() = this.toString()
fun TextView.setHtmlText(htmlString: String?) {
    htmlString?.let {
        text = if (htmlString.startsWith("<")) {
            val spannedHtml = Html.fromHtml(htmlString, Html.FROM_HTML_MODE_LEGACY)
            spannedHtml
        } else htmlString
    }
}

fun CharSequence.getPlainTextFromHtml(): String =
    HtmlCompat.fromHtml(toString(), HtmlCompat.FROM_HTML_MODE_LEGACY).toString()

// String value SET on SharedPreferences
fun Context.setSharedPreferencesString(name: String?, value: String?) {
    val settings = this.getSharedPreferences(this.getString(R.string.app_name), 0)
    val editor = settings.edit()
    editor.putString(name, value)
    editor.commit()
}

// Integer value SET on SharedPreferences
fun Context.setSharedPreferencesInteger(name: String?, value: Int) {
    val settings = this.getSharedPreferences(this.getString(R.string.app_name), 0)
    val editor = settings.edit()
    editor.putInt(name, value)
    editor.commit()
}

// Boolean value SET on SharedPreferences
fun Context.setSharedPreferencesBoolean(name: String?, value: Boolean) {
    val settings = this.getSharedPreferences(this.getString(R.string.app_name), 0)
    val editor = settings.edit()
    editor.putBoolean(name, value)
    editor.commit()
}

// String value GET on SharedPreferences
fun Context.getSharedPreferencesString(name: String?): String? {
    val settings = this.getSharedPreferences(this.getString(R.string.app_name), 0)
    return settings.getString(name, "")
}

// Integer value GET on SharedPreferences
fun Context.getSharedPreferencesInteger(name: String?): Int {
    val settings = this.getSharedPreferences(this.getString(R.string.app_name), 0)
    return settings.getInt(name, 0)
}

// Boolean value GET on SharedPreferences
fun Context.getSharedPreferencesBoolean(name: String?): Boolean {
    val settings = this.getSharedPreferences(this.getString(R.string.app_name), 0)
    return settings.getBoolean(name, false)
}

@ExperimentalCoroutinesApi
@CheckResult
fun EditText.textChanges(): Flow<CharSequence?> {
    return callbackFlow {
        val listener = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = Unit
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) =
                Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                trySend(s)
            }
        }
        addTextChangedListener(listener)
        awaitClose { removeTextChangedListener(listener) }
    }.onStart { emit(text) }
}

fun Context.shippingType(): HashMap<Int, String> {
    val hashMap: HashMap<Int, String> = HashMap<Int, String>()
    hashMap[1] = "FREE_SHIPPING"
    hashMap[2] = "SHIPPING_PRICE"
    hashMap[3] = "SHIPPING_PERCENTAGE"
    return hashMap
}

fun Context.codType(): HashMap<Int, String> {
    val hashMap: HashMap<Int, String> = HashMap<Int, String>()
    hashMap[1] = "PRICE"
    hashMap[2] = "PERCENTAGE"
    return hashMap
}

fun Context.returnRequestStatus(): HashMap<Int, String> {
    val hashMap: HashMap<Int, String> = HashMap<Int, String>()
    hashMap[1] = "SUBMITTED"
    hashMap[2] = "APPROVED"
    hashMap[3] = "DECLINED"
    hashMap[4] = "RETURNED"
    return hashMap
}

fun Context.hideKeyboard(view: View) {
    val imm = this.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(view.windowToken, 0)
}

// Soft keyboard open
fun Context.showKeyboard(view: View) {
    view.requestFocus()
    view.isFocusableInTouchMode = true
    val imm = this.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.showSoftInput(view, InputMethodManager.SHOW_FORCED)
}

// Check internet connection
fun Context.isNetworkAvailable(): Boolean {
    val connectivityManager =
        this.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetworkInfo = connectivityManager.activeNetworkInfo
    return activeNetworkInfo != null && activeNetworkInfo.isConnected
}

fun Context.showSnackbar(view: View, msg: String, OnClick: (() -> Unit)? = null) {
    var snackbar: Snackbar = Snackbar.make(view, msg, Snackbar.LENGTH_LONG)
        .setAction(this.getString(R.string.ok)) { OnClick?.invoke() }
    snackbar.setActionTextColor(ContextCompat.getColor(this, R.color.client_color))
    val snackbarView: View = snackbar.view
    val snackbarTextId: Int = com.google.android.material.R.id.snackbar_text
    val textView = snackbarView.findViewById<View>(snackbarTextId) as TextView
    textView.maxLines = 3
    snackbar.show()
}

// Copy text
fun Context.copyText(txt: String, msg: String) {
    val clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipData = ClipData.newPlainText("text", txt)
    clipboardManager.setPrimaryClip(clipData)
    toastInfo(msg)
}


fun Context.shareData(msg: String, subject: String, packageName: String) {
    if (isNetworkAvailable()) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/*"
        intent.putExtra(Intent.EXTRA_TEXT, msg)
        if (subject.isNotEmpty())
            intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        else
            intent.setPackage(packageName)
        if (intent.resolveActivity(
                packageManager
            ) == null
        ) {
            toastError((this.getString(R.string.please_install_whatsapp)))
            return
        }
        //startActivity(intent)
        startActivity(Intent.createChooser(intent, "Share Via"))
    } else
        toastError(this.getString(R.string.check_network))
}

// Open url
fun Context.openURL(url: String) {
    if (URLUtil.isValidUrl(url)) {
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(browserIntent)
    }
}

fun Context.getFileRequestBody_part(key: String, file: File): MultipartBody.Part {
    val userPhotoRequestBody =
        file.asRequestBody(getMimeType(file.absolutePath)?.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(key, file.name, userPhotoRequestBody)
}

// Get mime type
fun getMimeType(url: String): String? {
    var type: String? = null
    val extension = MimeTypeMap.getFileExtensionFromUrl(url)
    if (extension != null) {
        type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
    }
    return type
}

fun Context.getMinutesBetween2Dates(
    dateFormaterServer: SimpleDateFormat,
    startDate: String, endDate: String
): String {
    var returnValue = ""
    if (!startDate.isNullOrEmpty() && !endDate.isNullOrEmpty()) {
        val d1: Date = dateFormaterServer.parse(startDate)
        val d2: Date = dateFormaterServer.parse(endDate)
        val difference_In_Time = d2.time - d1.time
        val diffSeconds: Long = TimeUnit.MILLISECONDS.toMinutes(difference_In_Time)
        returnValue = diffSeconds.toString()
    }
    return returnValue
}

// Local to UTC date
fun Context.chageLocal_ToUTCDate(
    dateFormaterConvert: SimpleDateFormat
): String {
    var returnValue = ""
    try {
        dateFormaterConvert.timeZone = TimeZone.getTimeZone("UTC")
        returnValue = dateFormaterConvert.format(Date())
    } catch (e: ParseException) {
        e.printStackTrace()
    }
    return returnValue
}

// Change date on specific formate
fun Context.changeDateFormate(
    dateFormaterServer: SimpleDateFormat,
    date: String,
    dateFormaterConvert: SimpleDateFormat
): String {
    try {
        val NewDate = dateFormaterServer.parse(date)
        return dateFormaterConvert.format(NewDate)
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return ""
}

// UTC to local date
fun Context.chageUTC_ToLocalDate(
    dateFormaterServer: SimpleDateFormat,
    date: String,
    dateFormaterConvert: SimpleDateFormat
): String {
    var returnValue = ""
    try {
        if (date == null || date.isNullOrEmpty()) return ""
        dateFormaterServer.timeZone = TimeZone.getTimeZone("UTC")
        val value = dateFormaterServer.parse(date)
        dateFormaterConvert.timeZone = TimeZone.getDefault()
        returnValue = dateFormaterConvert.format(value)
    } catch (e: ParseException) {
        e.printStackTrace()
    }
    return returnValue
}

fun Context.getHexStringFromColor(color: Int): String {
    return Integer.toHexString(color).substring(2)
}

// Download file
fun Context.downloadFile(url: String, fileName: String) {
    if (isNetworkAvailable()) {
        try {
            toastInfo(this.getString(R.string.downloading_started))
            val downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val imageLink = Uri.parse(url)
            val request = DownloadManager.Request(imageLink)
            request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_MOBILE or DownloadManager.Request.NETWORK_WIFI)
                .setMimeType("*/*")
                .setAllowedOverRoaming(true)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setTitle(fileName)
                .setAllowedOverMetered(true)
                .setDescription(this.getString(R.string.downloading))
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    File.separator + fileName
                )
            downloadManager.enqueue(request)
            toastInfo(this.getString(R.string.download_complete))
        } catch (e: Exception) {
            toastError(this.getString(R.string.try_again))
        }
    } else
        toastError(this.getString(R.string.check_network))
}

/*fun Context.getBitmapFromURL(src: String): Bitmap? {
    try {
        val url = URL(src)
        val connection = url.openConnection() as HttpURLConnection
        connection.doInput = true
        connection.connect()
        val input = connection.inputStream
        val myBitmap = BitmapFactory.decodeStream(input)
        return myBitmap
    } catch (ex: Exception) {
        ex.printStackTrace();
        return null
    }
}*/

fun Context.isAppInstalled(packageName: String): Boolean {
    return try {
        packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
        true
    } catch (ignored: PackageManager.NameNotFoundException) {
        false
    }
}

fun Context.saveBitmapImage(bitmap: Bitmap, filename: String): String? {
    val values = ContentValues()
    values.put(MediaStore.Images.Media.MIME_TYPE, "image/png")

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            values.put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            values.put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + File.separator + this.getString(R.string.app_name)
            )
            values.put(MediaStore.Images.Media.IS_PENDING, true)
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                val outputStream = contentResolver.openOutputStream(uri)
                if (outputStream != null) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    outputStream.close()
                }
                values.put(MediaStore.Images.Media.IS_PENDING, false)
                contentResolver.update(uri, values, null, null)
                return uri.toString()
            } else return null
        } catch (e: Exception) {
            return null
        }
    } else {
        try {
            val imageFileFolder = File(
                Environment.getExternalStorageDirectory()
                    .toString() + File.separator + this.getString(R.string.app_name)
            )
            if (!imageFileFolder.exists())
                imageFileFolder.mkdirs()
            val imageFile = File(imageFileFolder, filename)
            val outputStream: OutputStream = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.close()
            values.put(MediaStore.Images.Media.DATA, imageFile.absolutePath)
            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            return imageFile.toUri().toString()
        } catch (e: Exception) {
            return null
        }
    }
}
