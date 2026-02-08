package com.socialsellers.stepkaro.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.AsyncTask
import android.webkit.URLUtil
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class WhatsAppSender(private val msg: String) {

    fun shareImageToWhatsApp(context: Context, imageUrl: String) {
        DownloadImageTask(context,msg).execute(imageUrl)
    }

    private class DownloadImageTask(private val context: Context,val msg:String) : AsyncTask<String, Void, Uri?>() {

        override fun doInBackground(vararg params: String): Uri? {
            val imageUrl = params[0]

            if (!URLUtil.isValidUrl(imageUrl)) {
                return null
            }

            try {
                val url = URL(imageUrl)
                val connection: HttpURLConnection = url.openConnection() as HttpURLConnection
                connection.connect()

                val inputStream: InputStream = BufferedInputStream(connection.inputStream)

                val cacheDir = context.cacheDir
                val tempFile = File.createTempFile("temp_image", ".jpg", cacheDir)
                tempFile.deleteOnExit()

                val outputStream: FileOutputStream = FileOutputStream(tempFile)
                val buffer = ByteArray(1024)
                var bytesRead: Int
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                }
                outputStream.close()
                inputStream.close()

                return Uri.fromFile(tempFile)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return null
        }

        override fun onPostExecute(result: Uri?) {
            if (result != null) {
                shareImageViaWhatsApp(result)
            } else {
                MyUtils.toastError(context, "Failed to download the image.")
            }
        }

        private fun shareImageViaWhatsApp(imageUri: Uri) {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "image/*"
            shareIntent.putExtra(Intent.EXTRA_TEXT, msg)
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri)
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.setPackage("com.whatsapp") // Specify the package name for WhatsApp

            try {
                context.startActivity(shareIntent)
            } catch (e: ActivityNotFoundException) {
                MyUtils.toastError(context, "WhatsApp is not installed on your device.")
            }
        }
    }

}