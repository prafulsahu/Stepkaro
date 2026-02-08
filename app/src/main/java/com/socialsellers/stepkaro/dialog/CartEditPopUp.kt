package com.socialsellers.stepkaro.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.squareup.picasso.Picasso
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.models.CartItem
import com.socialsellers.stepkaro.models.product.selected.listing.SelectedProductData
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.addImageBaseUrl

class CartEditPopUp(val context: Context) {
    lateinit var variantItemGlobal: SelectedProductData
    var quantity:Int = 1
    lateinit var itemQuantity: TextView

    fun show(variantItem: SelectedProductData, cartItem: CartItem, refreshCart: () -> Unit) {

        variantItemGlobal = variantItem
        quantity = cartItem.quantity

        val dialog = Dialog(context)
        dialog.setContentView(R.layout.pop_up_edit_cart_item)
        val lp = WindowManager.LayoutParams()
        lp.copyFrom(dialog.window!!.attributes)
        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT
        lp.gravity = Gravity.CENTER
        dialog.window!!.attributes = lp
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()

        itemQuantity = dialog.findViewById(R.id.itemQuantity)
        itemQuantity.text = quantity.toString()

        Picasso.get()
            .load(variantItemGlobal.thumbnail.url.addImageBaseUrl())
            .into(dialog.findViewById<ImageView>(R.id.productImage))
        dialog.findViewById<TextView>(R.id.productName).text = variantItemGlobal.name
        dialog.findViewById<TextView>(R.id.variantName).text = variantItemGlobal.name

        dialog.findViewById<LinearLayout>(R.id.bulkLayout).isVisible = false
//        if (!variantItemGlobal.bulk_pricings.isNullOrEmpty()){
//            dialog.findViewById<RecyclerView>(R.id.bulkPricingRv).adapter = BulkPricingAdapter2(variantItemGlobal.bulk_pricings)
//            dialog.findViewById<LinearLayout>(R.id.bulkLayout).isVisible = true
//        }

        dialog.findViewById<MaterialCheckBox>(R.id.resellingCheckBox).setOnCheckedChangeListener{myView,isChecked ->
            if(isChecked)
                dialog.findViewById<EditText>(R.id.resellingPriceET).visibility= View.VISIBLE
            else
                dialog.findViewById<EditText>(R.id.resellingPriceET).visibility= View.GONE
            setSumData(dialog)
        }

        if(cartItem.resellingPrice>0) {
            dialog.findViewById<EditText>(R.id.resellingPriceET)
                .setText(cartItem.resellingPrice.toString())
            dialog.findViewById<MaterialCheckBox>(R.id.resellingCheckBox).isChecked=true
        }

        dialog.findViewById<EditText>(R.id.resellingPriceET).addTextChangedListener {
            setSumData(dialog)
        }

        if(!cartItem.note.isNullOrEmpty())
            dialog.findViewById<TextInputEditText>(R.id.addNoteET).setText(cartItem.note)

        dialog.findViewById<ImageView>(R.id.increaseQty).setOnClickListener {
            setQuantityBox(quantity + 1,dialog)
        }

        dialog.findViewById<ImageView>(R.id.decreaseQty).setOnClickListener {
            setQuantityBox(quantity - 1,dialog)
        }

        dialog.findViewById<ImageView>(R.id.closeBtn).setOnClickListener { dialog.dismiss() }

        dialog.findViewById<MaterialButton>(R.id.submitBtn).setOnClickListener {
            var resellingPrice=0.0
            if(dialog.findViewById<MaterialCheckBox>(R.id.resellingCheckBox).isChecked) {
                if (!dialog.findViewById<EditText>(R.id.resellingPriceET).text.toString().trim()
                        .isNullOrEmpty() && dialog.findViewById<EditText>(R.id.resellingPriceET).text.toString().trim()
                        .toDouble() > 0
                )
                    resellingPrice = dialog.findViewById<EditText>(R.id.resellingPriceET).text.toString().trim().toDouble()
            }
            val res = DataStore(context).addToCart(variantItemGlobal.variants[0].id,quantity,resellingPrice,dialog.findViewById<TextInputEditText>(R.id.addNoteET).text.toString().trim())
            if (res){
                dialog.dismiss()
                refreshCart()
            }else
                MyUtils.toastWarning(context,"Error occurred while updating cart.")
        }

        setSumData(dialog)
    }

    private fun setSumData(dialog: Dialog) {
        var selectedRate = variantItemGlobal.variants[0].price.toDouble()
//        val bulkInfo = variantItemGlobal.bulk_pricings


//        if (!bulkInfo.isNullOrEmpty()) {
//            for(bpi in bulkInfo){
//                if (quantity >= bpi.from && quantity <= bpi.to) {
//                    selectedRate = bpi.price
//                    break
//                }
//            }
//            /*bulkInfo.forEach { bpi ->
//                if (quantity >= bpi.from && quantity <= bpi.to)
//                    selectedRate = bpi.price
//            }*/
//        }
        val sum = selectedRate * quantity.toDouble()
        dialog.findViewById<TextView>(R.id.sumRatePer).text = "₹ $selectedRate"
        dialog.findViewById<TextView>(R.id.sum).text = "₹ $sum"
        dialog.findViewById<TextView>(R.id.sumQTY).text = "$quantity PCS"

        dialog.findViewById<MaterialButton>(R.id.submitBtn).isEnabled=true
        dialog.findViewById<LinearLayout>(R.id.errorLayout).visibility=View.GONE
        dialog.findViewById<LinearLayout>(R.id.resellerSumLayout).isVisible = false
        dialog.findViewById<TextView>(R.id.resellingSumTitle).isVisible = false
        dialog.findViewById<TextView>(R.id.marginSum).isVisible = false
//
//        if (dialog.findViewById<MaterialCheckBox>(R.id.resellingCheckBox).isChecked && !dialog.findViewById<EditText>(R.id.resellingPriceET).text.toString().trim().isNullOrEmpty()) {
//            val rsDouble = dialog.findViewById<EditText>(R.id.resellingPriceET).text.toString().trim().toDouble()
//            if (rsDouble > selectedRate) {
//                dialog.findViewById<LinearLayout>(R.id.resellerSumLayout).isVisible = true
//                dialog.findViewById<TextView>(R.id.resellingSumTitle).isVisible = true
//                dialog.findViewById<TextView>(R.id.marginSum).isVisible = true
//
//                val resellSum = rsDouble * quantity.toDouble()
//                val margin = resellSum - sum
//
//                dialog.findViewById<TextView>(R.id.resellingSumRatePer).text = "₹ $rsDouble"
//                dialog.findViewById<TextView>(R.id.resellingSumQTY).text = "$quantity PCS"
//                dialog.findViewById<TextView>(R.id.resellingSum).text = "₹ $resellSum"
//                dialog.findViewById<TextView>(R.id.marginSum).text = "Margin: $margin"
//            } else {
//                dialog.findViewById<TextView>(R.id.errorText).text =
//                    "Reselling Price needs to be greater than product price."
//                dialog.findViewById<MaterialButton>(R.id.submitBtn).isEnabled=false
//                dialog.findViewById<LinearLayout>(R.id.errorLayout).visibility=View.VISIBLE
//            }
//        }
    }

    private fun setQuantityBox(newQTY: Int,dialog: Dialog) {
        if (newQTY <= variantItemGlobal.variants[0].quantity && newQTY > 0) {
            quantity = newQTY
            itemQuantity.text = quantity.toString()
            setSumData(dialog)
        }
    }

}