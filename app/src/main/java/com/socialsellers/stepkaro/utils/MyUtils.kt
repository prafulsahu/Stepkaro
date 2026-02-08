package com.socialsellers.stepkaro.utils

import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.database.Cursor
import android.graphics.Outline
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.Html
import android.util.DisplayMetrics
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.webkit.MimeTypeMap
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.shashank.sony.fancytoastlib.FancyToast
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.models.product.one.ProductDTO
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.util.regex.Pattern

object MyUtils {
    fun RecyclerView.clearItemDecorations() {
        for (i in itemDecorationCount - 1 downTo 0) {
            removeItemDecorationAt(i)
        }
    }

    fun isAllEmpty(vararg textField: TextInputEditText): Boolean {
        return textField.all { it.text.toString().trim().isEmpty() }
    }

    // opriginal list will not change new object will return
    fun <T> List<T>.adds(t: T): List<T> {
        return toMutableList().apply { add(t) }.toList()
    }

    fun <T> List<T>.adds(t: List<T>): List<T> {
        return toMutableList().apply { addAll(t) }.toList()
    }

    fun <T> List<T>.removes(t: T): List<T> {
        return toMutableList().apply {
            val remove = remove(t)
            Log.d("okhttp MyUtils", "removes: ${remove}")
        }.toList()
    }

    fun RadioGroup.getRadioButtonFromChild(index: Int): RadioButton? {
        if (index < 0 || index >= childCount) {
            return null
        }

        return when (val childView = getChildAt(index)) {
            is RadioButton -> childView
            is ViewGroup -> findRadioButtonInGroup(childView)
            else -> null
        }
    }

    fun findRadioButtonInGroup(viewGroup: ViewGroup): RadioButton? {
        for (i in 0 until viewGroup.childCount) {
            when (val childView = viewGroup.getChildAt(i)) {
                is RadioButton -> {
                    return childView
                }

                is ViewGroup -> {
                    val radioButton = findRadioButtonInGroup(childView)
                    if (radioButton != null) {
                        return radioButton
                    }
                }
            }
        }
        return null
    }

    fun RadioGroup.setNewChecked(context: Context, checkedId: Int) {

        if (checkedId != -1) {
            for (i in 0 until childCount) {
                getRadioButtonFromChild(i)?.apply {
                    isChecked = id == checkedId
                    buttonTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(
                            context, if (isChecked) R.color.client_color else R.color.divider
                        )
                    )
                }
            }
        }
    }

    object SortOptions {
        const val priceL2H = "low-to-high"
        const val priceH2L = "high-to-low"
        const val oldest = "asc"
        const val newest = "desc"
    }

    enum class StatsType {
        TEXT,
        EARNING,
        ORDER,
        SHARE,
        LOADING
    }

    data class StatProfile(val tag: String, val value: String, val type: StatsType = StatsType.TEXT)

    fun toastInfo(context: Context, message: String) {
        FancyToast.makeText(
            context,
            message,
            FancyToast.LENGTH_SHORT,
            FancyToast.INFO,
            R.drawable.ic_info_white,
            false
        ).show()
    }

    fun outlineProvider(cornerRadius: Float) = object : ViewOutlineProvider() {
        override fun getOutline(view: View?, outline: Outline?) {
            view?.height?.let { height ->
                view.width.let { width ->
                    outline?.setRoundRect(
                        0, 0, width, height, cornerRadius
                    )
                }
            }
        }
    }

    fun toastSuccess(context: Context, message: String) {
        FancyToast.makeText(
            context,
            message,
            FancyToast.LENGTH_SHORT,
            FancyToast.SUCCESS,
            R.drawable.ic_check_white,
            false
        ).show()
    }

    fun toastWarning(context: Context, message: String) {
        FancyToast.makeText(
            context,
            message,
            FancyToast.LENGTH_SHORT,
            FancyToast.WARNING,
            R.drawable.ic_cross_white,
            false
        ).show()
    }

    fun View.hide() {
        visibility = GONE
    }

    fun View.replaceWith(view: View) {
        hide()
        view.show()
    }

    fun View.replaceFrom(view: View) {
        show()
        view.hide()
    }


    fun View.show() {
        visibility = VISIBLE
    }

    fun toastError(context: Context, message: String) {
        FancyToast.makeText(
            context,
            message,
            FancyToast.LENGTH_SHORT,
            FancyToast.ERROR,
            R.drawable.ic_cross_white,
            false
        ).show()
    }

    fun alert(context: Context, title: String, message: String, action: (() -> Unit)?) {
        MaterialAlertDialogBuilder(context).setTitle(title).setMessage(message).setCancelable(false)
            .setNegativeButton("OK") { _, _ ->
                if (action != null) {
                    action()
                }
            }.show()
    }

    fun showDialog(
        context: Context,
        title: String,
        message: String,
        positiveButtonAction: (() -> Unit)?,
        @DrawableRes icon: Int? = null,
        showCancelButton: Boolean = true,
        positiveButtonText: String = "Confirm",
    ) {
        val themedContext =
            ContextThemeWrapper(context, R.style.ThemeOverlay_MaterialComponents_Dialog)
        MaterialAlertDialogBuilder(themedContext).setTitle(title).also { dialog ->
            icon?.let { icon ->
                dialog.setIcon(icon)
            }
        }.setMessage(message).setCancelable(true)
            .setPositiveButton(positiveButtonText) { d, _ ->
                if (positiveButtonAction != null) {
                    positiveButtonAction()
                }
            }.also {
                if (showCancelButton) it.setNegativeButton("Cancel") { d, _ ->

                }
            }.show()
    }

    fun makeShareText(data: MutableList<ProductListItem>): String {
        var msg: String = ""
        data.forEach { product ->
            msg += product.description?.let { formatData2(product.id, product.name, it) }

        }

        return msg
    }

    fun makeShareTexts(data: MutableList<ProductDTO>): String {
        var msg = ""
        data.forEach { product ->
            msg += product.description?.let { formatData(product.id, product.name, it) }
        }
        return msg
    }

    private fun formatData(
        id: Int, name: String, description: String
    ): String = buildString {
        append("*${name}*")
        appendLine(); appendLine()
        append("*Description:* ")
        appendLine()
        append(Html.fromHtml(description, Html.FROM_HTML_MODE_LEGACY).toString().trim())
        appendLine(); appendLine()
    }

    private fun formatData2(
        id: Int, name: String, description: String
    ): String = buildString {
        append("*${name}*")
        appendLine(); appendLine()
        append("*Description:* ")
        appendLine()
        append(Html.fromHtml(description, Html.FROM_HTML_MODE_LEGACY).toString().trim())
        appendLine(); appendLine()
        append("________________________________")
        appendLine(); appendLine()
    }


    fun dateFormatter(date: String): String {
        val dt = Instant.parse(date).atZone(ZoneId.of("Asia/Kolkata"))
        return "${dt.dayOfMonth}/${dt.monthValue}/${dt.year} ${dt.hour}:${dt.minute}"
    }

    fun setTextAndDrawable(context: Context, textView: TextView, data: Boolean) {
        if (data) {
            textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.tick_green, 0, 0, 0);
        } else {
            textView.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.cross_red, 0, 0, 0
            );
        }
    }

    fun getProductLayoutManager(context: Context): GridLayoutManager {
        return GridLayoutManager(
            context, Temp.storeSettings?.data?.product_list_span_mobile ?: 2
        )
    }

    fun moneyFormatter(minPrice: Double) = minPrice.toInt().toString().moneyFormatter()

    fun String.moneyFormatter(): CharSequence = "₹ $this"

    fun durationFormatter(days: Int): String = days.durationFormatter().toString()
    fun Int.durationFormatter(): CharSequence {
        val days = this
        val years = days / 365
        val months = (days % 365) / 30
        val remainingDays = (days % 365) % 30
        val builder = StringBuilder("per ")
        if (years > 0) {
            builder.append("$years ${if (years == 1) "year" else "years"}")
            if (months > 0 || remainingDays > 0) {
                builder.append(", ")
            }
        }
        if (months > 0) {
            builder.append("$months ${if (months == 1) "month" else "months"}")
            if (remainingDays > 0) {
                builder.append(", ")
            }
        }
        if (remainingDays > 0) {
            builder.append("$remainingDays ${if (remainingDays == 1) "day" else "days"}")
        }
        return builder.toString()
    }
}

fun extractVideoId(youtubeUrl: String?): String? {
    if (youtubeUrl != null) {
        val patterns = arrayOf(
            "(?<=watch\\?v=|/videos/|embed\\/|youtu.be\\/|\\/v\\/|\\/e\\/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%2Fvideos%2F|youtu.be%2F|%2Fv%2F)[^#\\&\\?\\n]*",
            "^([0-9a-zA-Z_-]{11})\$"
        )

        for (pattern in patterns) {
            val compiledPattern = Pattern.compile(pattern)
            val matcher = compiledPattern.matcher(youtubeUrl)
            if (matcher.find()) {
                return matcher.group()
            }
        }
    }
    return null
}

//fun extractYouTubeVideoId(url: String): String? {
//    val regex =
//        "(?:https?://)?(?:www\\.)?(?:youtube\\.com/(?:[^/\\n\\s]+/.+/|(?:v|e(?:mbed)?)|.*[?&]v=)|youtu\\.be/)([a-zA-Z0-9_-]{11})".toRegex()
//    val matchResult = regex.find(url)
//    return matchResult?.groups?.get(1)?.value
//}

fun extractYouTubeVideoId(url: String): String? {
    return try {
        val uri = Uri.parse(url)
        when {

            uri.host?.contains("youtube.com") == true -> {
                uri.getQueryParameter("v")
            }

            url.contains("shorts") -> {
                url.substringAfter("shorts/").take(11)
            }

            else -> null
        }
    } catch (e: Exception) {
        null
    }
}


fun Context.toastInfo(message: String) = MyUtils.toastInfo(this, message)
fun Context.toastError(message: String) = MyUtils.toastError(this, message)
fun Context.toastWarning(message: String) = MyUtils.toastWarning(this, message)
fun Context.toastSuccess(message: String) = MyUtils.toastSuccess(this, message)

fun MutableList<Int>.intListToString() {
    var s = ""
    for (i in this) {
        s += "$i,"
    }
}

fun Context.openWhatsAppChat(phoneNumber: String) {
    val context = this
    val uri = Uri.parse("https://wa.me/+91$phoneNumber")
    val whatsappIntent = Intent(Intent.ACTION_VIEW, uri)
    whatsappIntent.setPackage("com.whatsapp")

    try {
        context.startActivity(whatsappIntent)
    } catch (e: ActivityNotFoundException) {
        // WhatsApp app is not installed, open in browser
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            context.toastInfo("Not a Valid Link")
        }
    }

}


fun getScreenWidth(context: Context): Int {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val displayMetrics = DisplayMetrics()
    windowManager.defaultDisplay.getMetrics(displayMetrics)
    return displayMetrics.widthPixels
}

fun getScreenHeightBasedOnRatio(context: Context, ratioWidth: Int = 3, ratioHeight: Int = 2): Int {
    // Get the screen width
    val screenWidth = getScreenWidth(context)

    // Calculate height based on the provided ratio
    val screenHeight = (screenWidth * ratioHeight) / ratioWidth

    return screenHeight
}


fun getRealPathFromURI(context: Context, uri: Uri): String? {
    when {
        // DocumentProvider
        DocumentsContract.isDocumentUri(context, uri) -> {
            when {
                // ExternalStorageProvider
                isExternalStorageDocument(uri) -> {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":").toTypedArray()
                    val type = split[0]
                    // This is for checking Main Memory
                    return if ("primary".equals(type, ignoreCase = true)) {
                        if (split.size > 1) {
                            Environment.getExternalStorageDirectory()
                                .toString() + "/" + split[1]
                        } else {
                            Environment.getExternalStorageDirectory().toString() + "/"
                        }
                        // This is for checking SD Card
                    } else {
                        "storage" + "/" + docId.replace(":", "/")
                    }
                }

                isDownloadsDocument(uri) -> {
                    val fileName = getFilePath(context, uri)
                    if (fileName != null) {
                        return Environment.getExternalStorageDirectory()
                            .toString() + "/Download/" + fileName
                    }
                    var id = DocumentsContract.getDocumentId(uri)
                    if (id.startsWith("raw:")) {
                        id = id.replaceFirst("raw:".toRegex(), "")
                        val file = File(id)
                        if (file.exists()) return id
                    }
                    val contentUri = ContentUris.withAppendedId(
                        Uri.parse("content://downloads/public_downloads"),
                        java.lang.Long.valueOf(id)
                    )
                    return getDataColumn(context, contentUri, null, null)
                }

                isMediaDocument(uri) -> {
                    val docId = DocumentsContract.getDocumentId(uri)
                    val split = docId.split(":").toTypedArray()
                    val type = split[0]
                    var contentUri: Uri? = null
                    when (type) {
                        "image" -> {
                            contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                        }

                        "video" -> {
                            contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        }

                        "audio" -> {
                            contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                        }
                    }
                    val selection = "_id=?"
                    val selectionArgs = arrayOf(split[1])
                    return getDataColumn(context, contentUri, selection, selectionArgs)
                }
            }
        }

        "content".equals(uri.scheme, ignoreCase = true) -> {
            // Return the remote address
            return if (isGooglePhotosUri(uri)) uri.lastPathSegment else getDataColumn(
                context, uri, null, null
            )
        }

        "file".equals(uri.scheme, ignoreCase = true) -> {
            return uri.path
        }
    }
    return null
}

private fun getDataColumn(
    context: Context, uri: Uri?, selection: String?, selectionArgs: Array<String>?
): String? {
    var cursor: Cursor? = null
    val column = "_data"
    val projection = arrayOf(
        column
    )
    try {
        if (uri == null) return null
        cursor = context.contentResolver.query(
            uri, projection, selection, selectionArgs, null
        )
        if (cursor != null && cursor.moveToFirst()) {
            val index = cursor.getColumnIndexOrThrow(column)
            return cursor.getString(index)
        }
    } finally {
        cursor?.close()
    }
    return null
}

private fun getFilePath(context: Context, uri: Uri?): String? {
    var cursor: Cursor? = null
    val projection = arrayOf(
        MediaStore.MediaColumns.DISPLAY_NAME
    )
    try {
        if (uri == null) return null
        cursor = context.contentResolver.query(
            uri, projection, null, null, null
        )
        if (cursor != null && cursor.moveToFirst()) {
            val index = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            return cursor.getString(index)
        }
    } finally {
        cursor?.close()
    }
    return null
}


private fun isExternalStorageDocument(uri: Uri): Boolean {
    return "com.android.externalstorage.documents" == uri.authority
}


private fun isDownloadsDocument(uri: Uri): Boolean {
    return "com.android.providers.downloads.documents" == uri.authority
}


private fun isMediaDocument(uri: Uri): Boolean {
    return "com.android.providers.media.documents" == uri.authority
}


private fun isGooglePhotosUri(uri: Uri): Boolean {
    return "com.google.android.apps.photos.content" == uri.authority
}


//convert url to temp file

fun createTempFileFromUrl(url: String): File {
    val tempFile = File.createTempFile("temp_", ".tmp")
    tempFile.deleteOnExit() // Delete the file when the JVM exits

    val inputStream = URL(url).openStream()
    val outputStream = tempFile.outputStream()

    inputStream.use { input ->
        outputStream.use { output ->
            input.copyTo(output)
        }
    }

    return tempFile
}

fun prepareFilePart(fileUri: Uri, contentResolver: ContentResolver): MultipartBody.Part {
    // Get the file type from the URI
    val fileType = getFileType(fileUri, contentResolver)

    // Convert URI to File
    val file = File(fileUri.path!!)

    // Create RequestBody instance from file
    val requestFile = RequestBody.create(fileType.toMediaTypeOrNull(), file)

    // MultipartBody.Part is used to send also the actual file name
    return MultipartBody.Part.createFormData("file", file.name, requestFile)
}

fun getFileType(uri: Uri, contentResolver: ContentResolver): String {
    val mime = MimeTypeMap.getSingleton()
    return mime.getExtensionFromMimeType(contentResolver.getType(uri)) ?: "*/*"
}

fun getFileNameFromUri(uri: Uri, contentResolver: ContentResolver): String? {
    var fileName: String? = null

    // Use the content resolver to query the file information
    val cursor: Cursor? = contentResolver.query(uri, null, null, null, null)

    cursor?.use {
        // Retrieve the name of the file (in the column OpenableColumns.DISPLAY_NAME)
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) {
                fileName = it.getString(nameIndex)
            }
        }
    }

    return fileName
}