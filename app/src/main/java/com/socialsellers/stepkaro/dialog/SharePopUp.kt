package com.socialsellers.stepkaro.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.text.Html
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.lifecycle.LifecycleCoroutineScope
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.models.product.one.ProductDTO
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.downloadFile
import com.socialsellers.stepkaro.utils.isAppInstalled
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.saveBitmapImage
import com.socialsellers.stepkaro.utils.shareData
import com.socialsellers.stepkaro.utils.toastWarning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL
import java.util.Date

class SharePopUp(
    val context: Context,
    val productItem: ProductDTO,
    val lifecycleScope: LifecycleCoroutineScope,
    val activity: Activity,
) {

    fun show() {
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.pop_up_share_product)
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT
        lp.gravity = Gravity.CENTER
        dialog.window!!.attributes = lp
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()

        dialog.findViewById<ImageView>(R.id.closeBS).setOnClickListener {
            dialog.dismiss()
        }

        dialog.findViewById<LinearLayout>(R.id.wpShareProductInfo).setOnClickListener {
            shareToWp("com.whatsapp", 0, dialog)
        }

        dialog.findViewById<LinearLayout>(R.id.wpShareProductImages).setOnClickListener {
            shareToWp("com.whatsapp", 1, dialog)
        }

        dialog.findViewById<LinearLayout>(R.id.w4bShareProductInfo).setOnClickListener {
            shareToWp("com.whatsapp.w4b", 0, dialog)
        }

        dialog.findViewById<LinearLayout>(R.id.w4bShareProductImages).setOnClickListener {
            shareToWp("com.whatsapp.w4b", 1, dialog)
        }

        dialog.findViewById<LinearLayout>(R.id.downloadPDF).setOnClickListener {
            val url =
                "${ApiInstance.DOMAIN}/api/catalogue/${productItem.id}/${Temp.userInfoGlobal!!.phone!!}"
            Log.d("okhttp SharePopUp", "show: ${url}")
            val fileName = "RX_Catalogue_${Date().time}.pdf"
            context.downloadFile(url, fileName)
            dialog.dismiss()
        }

        dialog.findViewById<LinearLayout>(R.id.shareProductInfo).setOnClickListener {
            context.shareData(makeInfoText(), "Share Product", "")
            dialog.dismiss()
        }
    }

    private fun makeInfoText(): String {
        val line1 = "_*Name:*_ ${productItem.name}\n\n"
        val line2 = "_*Variants:*_\n"
        var variantsLine = ""
        productItem.variants.forEach {
            variantsLine += "    ${it.name} ➡️ ₹ ${it.price}\n"
        }
        val plainDescription = Html.fromHtml(productItem.description, Html.FROM_HTML_MODE_LEGACY).toString()
        val line3 = "\n_*Description:*_ $plainDescription\n"

        return line1 + line2 + variantsLine + line3
    }

    private fun shareToWp(packageName: String, type: Int, dialog: Dialog) {
        if (context.isAppInstalled(packageName)) {
            if (type == 1 && productItem.gallery.isNullOrEmpty()) {
                context.toastWarning( "There are no images in the gallery.")
                return
            }
            if (context.isNetworkAvailable()) {
                if (type == 0)
                    whatsAppShareProductInfoWithImage(packageName)
                else
                    whatsAppShareAllImages(packageName)
                dialog.dismiss()
            } else
                context.toastWarning(context.getString(R.string.check_network))
        } else
            context.toastWarning(context.getString(R.string.please_install_whatsapp))
        /* if(context.isAppInstalled(packageName)) {
             if(type==1 && productItem.gallery.isNullOrEmpty()){
                 MyUtils.toastWarning(context, "There are no images in the gallery.")
                 return
             }
             if(context.isNetworkAvailable()){
                 if ((context as ProductInfoActivity).checkPermission()){
                     if(type==0)
                         whatsAppShareProductInfoWithImage(packageName)
                     else
                         whatsAppShareAllImages(packageName)
                     dialog.dismiss()
                 }
             }else
                 context.showToast(context.getString(R.string.check_network))
         }else
             context.showToast(context.getString(R.string.please_install_whatsapp))*/
    }

    private fun whatsAppShareProductInfoWithImage(
        packageName: String
    ) {
        if (productItem.thumbnail.url.trim().isNullOrEmpty()) {
            context.toastWarning(context.getString(R.string.no_product_image))
            return
        }
        lifecycleScope.launch {
            val msg = MyUtils.makeShareTexts(mutableListOf(productItem))
            var imagePath: String? = null
            var loader = MyLoader()
            loader.init(context)
            loader.show(context.getString(R.string.wait))
            val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                var fileName = "supersourcing"
                if (!productItem.thumbnail.name.trim().isNullOrEmpty())
                    fileName = productItem.thumbnail.name.trim().replace(".", "")
                imagePath = downloadImageKotlinStock(
                    productItem.thumbnail.url.addImageBaseUrl(),
                    "$fileName.png"
                )
            }
            dataDone.join()
            loader.dismiss()
            if (imagePath != null) {
                try {
                    val shareIntent = Intent()
                    shareIntent.action = Intent.ACTION_SEND
                    shareIntent.setPackage(packageName)
                    shareIntent.putExtra(Intent.EXTRA_TEXT, msg)
                    shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(imagePath))
                    shareIntent.type = "image/*"
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(shareIntent)
                } catch (ex: Exception) {
                    MyUtils.toastWarning(
                        context,
                        context.getString(R.string.please_install_whatsapp)
                    )
                }
            }
        }
    }

    private fun whatsAppShareAllImages(
        packageName: String
    ) {
        lifecycleScope.launch {
            var loader = MyLoader()
            loader.init(context)
            loader.show(context.getString(R.string.wait))
            var imageArrayList = arrayListOf<Uri>()
            productItem.gallery?.forEach {
                val imageUrl = it.url.trim()
                if (!imageUrl.isNullOrEmpty()) {
                    val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                        var fileName = "supersourcing"
                        if (!it.name.trim().isNullOrEmpty())
                            fileName = it.name.trim().replace(".", "")
                        val dataImage = downloadImageKotlinStock(
                            imageUrl.addImageBaseUrl(),
                            "$fileName.png"
                        )
                        if (!dataImage.isNullOrEmpty())
                            imageArrayList?.add(Uri.parse(dataImage))
                    }
                    dataDone.join()
                }
            }
            loader.dismiss()

            if (!imageArrayList.isNullOrEmpty()) {
                try {
                    val shareIntent = Intent()
                    shareIntent.action = Intent.ACTION_SEND_MULTIPLE
                    shareIntent.setPackage(packageName)
                    shareIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, imageArrayList)
                    shareIntent.type = "image/*"
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(shareIntent)
                } catch (ex: Exception) {
                    MyUtils.toastWarning(
                        context,
                        context.getString(R.string.please_install_whatsapp)
                    )
                }
            }
        }
    }

    private suspend fun downloadImageKotlinStock(path: String, fileName: String): String? {
        return try {
            val url = URL(path)
            // val bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream())
            val byteArray = url.readBytes()
            val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
            return context.saveBitmapImage(bitmap, fileName)
        } catch (ex: Exception) {
            null
        }
    }


}