package com.socialsellers.stepkaro.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleCoroutineScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.models.lead.Data
import com.socialsellers.stepkaro.models.lead.EnquiryRequest
import com.socialsellers.stepkaro.models.product.one.ProductDTO
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.setHtmlText
import com.socialsellers.stepkaro.workers.EnquiryWorker
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

class QueryCreatePopUp(
    val context: Context,
    val lifecycleScope: LifecycleCoroutineScope,
    private val enquirySend: () -> Unit
) {
    lateinit var queryL: TextInputLayout
    lateinit var submitBtn: MaterialButton
    lateinit var loading: LinearProgressIndicator
    val token = DataStore(context).getUserToken()

    fun show(productItem: ProductDTO) {
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.pop_up_create_query)
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT
        lp.gravity = Gravity.CENTER
        dialog.window!!.attributes = lp
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()

        queryL = dialog.findViewById<TextInputLayout>(R.id.queryL)
        submitBtn = dialog.findViewById<MaterialButton>(R.id.submitBtn)
        loading = dialog.findViewById<LinearProgressIndicator>(R.id.loading)

        loading.isVisible = false
        var quantity = 1
        dialog.findViewById<TextView>(R.id.itemQuantity).text = "$quantity"

        dialog.findViewById<ImageView>(R.id.closeBtn).setOnClickListener { dialog.dismiss() }

        dialog.findViewById<ImageView>(R.id.increaseQty).setOnClickListener {
            quantity += 1
            dialog.findViewById<TextView>(R.id.itemQuantity).text = "$quantity"
        }

        dialog.findViewById<ImageView>(R.id.decreaseQty).setOnClickListener {
            if (quantity == 1)
                MyUtils.toastWarning(context, "Quantity Can not be Zero.")
            else {
                quantity -= 1
                dialog.findViewById<TextView>(R.id.itemQuantity).text = "$quantity"
            }
        }

        Picasso.get()
            .load(productItem.thumbnail?.url?.addImageBaseUrl())
            .into(dialog.findViewById<ImageView>(R.id.productImage))


        dialog.findViewById<TextView>(R.id.productName).text = productItem.name
        dialog.findViewById<TextView>(R.id.productDesc).setHtmlText(productItem.description)

        submitBtn.setOnClickListener {
            val userID = Temp.userInfoGlobal!!.id.toString()
            val productID = productItem.id.toString()

            val data = EnquiryRequest(
                data = Data(
                    name = Temp.userInfoGlobal!!.name,
                    phone = Temp.userInfoGlobal!!.phone,
                    ProductId = productID,
                    consumer_note = dialog.findViewById<TextInputEditText>(R.id.query).text.toString(),
                    quantity = quantity
                )
            )

            lifecycleScope.launch {
                setLoading(true)
                val res = EnquiryWorker(token).create(data)

                if (res) {
                    enquirySend()
                    MyUtils.showDialog(
                        icon = R.drawable.ic_address_check_mark,
                        positiveButtonText = "OK",
                        showCancelButton = false,
                        context = context,
                        title = "Enquiry Submitted",
                        message = "Your enquiry has been submitted successfully.\nOur team will be reaching out to you regarding your enquiry shortly.",
                        positiveButtonAction = { dialog.dismiss() })
                    MyUtils.toastSuccess(context, "Enquiry Submitted")
                    dialog.dismiss()
                    return@launch
                }
                MyUtils.toastError(context, "Failed to submit Enquiry")
                setLoading(false)
            }

        }

    }

    private fun setLoading(status: Boolean) {
        loading.isVisible = status
        queryL.isEnabled = !status
        submitBtn.isEnabled = !status
    }

}