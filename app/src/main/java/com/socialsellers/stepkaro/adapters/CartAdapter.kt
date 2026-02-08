package com.socialsellers.stepkaro.adapters

import android.app.AlertDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.cart.CartVM
import com.socialsellers.stepkaro.databinding.CartItemBinding
import com.socialsellers.stepkaro.databinding.CouponPopUpBinding
import com.socialsellers.stepkaro.models.CartItem
import com.socialsellers.stepkaro.models.CartList
import com.socialsellers.stepkaro.models.product.one.coupon.AppliedCoupon
import com.socialsellers.stepkaro.models.product.selected.listing.SelectedProductData
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.shippingType
import com.socialsellers.stepkaro.utils.toastWarning
import kotlin.reflect.KFunction0

class CartAdapter(
    private val cartList: CartList,
    private val products: MutableList<SelectedProductData>,
    private val context: Context,
    private val viewModel: CartVM,
    private val refreshCart: () -> Unit,
    private val applyDiscount: () -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: CartItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            CartItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = cartList.data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bind = holder.binding
        val cartItem = cartList.data[position]

        // 🔹 Find product that owns this variant
        val product = products.firstOrNull { product ->
            product.variants.any { it.id == cartItem.variantId }
        } ?: return

        // 🔹 Find exact variant
        val variant = product.variants.firstOrNull {
            it.id == cartItem.variantId
        } ?: return

        /* ---------------- IMAGE ---------------- */
        if (!product.thumbnail?.url.isNullOrEmpty()) {
            Glide.with(context)
                .load(product.thumbnail!!.url.addImageBaseUrl())
                .placeholder(R.mipmap.ic_launcher_foreground)
                .into(bind.cartImage)
        } else {
            bind.cartImage.setImageResource(R.mipmap.ic_launcher_foreground)
        }

        /* ---------------- BASIC INFO ---------------- */
        bind.cartProdName.text = product.name
        bind.cartItemVariant.text = "Variant: ${variant.name ?: variant.id}"

        bind.isCOD.isVisible = product.cod_enabled == true
        bind.isCODicon.isVisible = product.cod_enabled == true

        /* ---------------- PRICE & PIECES ---------------- */
        val price = variant.price.toDouble()
        val pieces = variant.pieces ?: 1

        bind.cartItemPrice.text = "Price: ₹ $price"
        bind.cartItemPieces.text = "Pieces: $pieces"

        /* ---------------- SHIPPING ---------------- */
        bind.cartItemShippingPrice.setTextColor(context.getColor(R.color.text_color))

        val shippingText = when {
            product.shipping_value.isNullOrEmpty() ||
                    product.shipping_value.toDouble() <= 0 ||
                    product.shipping_value_type.equals(context.shippingType()[1], true) -> {
                bind.cartItemShippingPrice.setTextColor(context.getColor(R.color.blue_main))
                "Free Shipping"
            }

            product.shipping_value_type.equals(context.shippingType()[2], true) -> {
                "Shipping Charges: ₹ ${product.shipping_value}"
            }

            product.shipping_value_type.equals(context.shippingType()[3], true) -> {
                val itemTotal = price * cartItem.quantity * pieces
                val percent = product.shipping_value.toDouble()
                val shippingAmount = (itemTotal * percent) / 100
                "Shipping Charges ($percent%): ₹ $shippingAmount"
            }

            else -> "Free Shipping"
        }

        bind.cartItemShippingPrice.text = shippingText

        /* ---------------- RESELLING ---------------- */
        bind.cartItemResellingPrice.isVisible = cartItem.resellingPrice > 0
        bind.cartItemResellingPrice.text =
            "Reselling Price: ₹ ${cartItem.resellingPrice}"

        /* ---------------- QUANTITY SPINNER ---------------- */
        val maxQty = variant.quantity ?: 1
        val quantityList = (1..maxQty).map { it.toString() }

        val spinnerAdapter = ArrayAdapter(
            context,
            android.R.layout.simple_spinner_dropdown_item,
            quantityList
        )
        spinnerAdapter.setDropDownViewResource(R.layout.custom_spinner_dropdown)
        bind.cartQty.adapter = spinnerAdapter

        bind.cartQty.setSelection(quantityList.indexOf(cartItem.quantity.toString()))

        bind.cartQty.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    pos: Int,
                    id: Long
                ) {
                    val newQty = quantityList[pos].toInt()
                    if (newQty != cartItem.quantity) {
                        cartItem.quantity = newQty
                        DataStore(context)
                            .updateCartQuantity(cartItem.variantId, newQty)
                        refreshCart()
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

        /* ---------------- DELETE ITEM ---------------- */
        bind.deleteCartItem.setOnClickListener {
            deleteItem(cartItem, product, position)
        }

        /* ---------------- APPLIED COUPON ---------------- */
        if (cartItem.selectedCoupon != null) {
            bind.appliedCoupon.show()
            bind.activeCode.text = cartItem.selectedCoupon!!.coupon_code
            bind.activeMessage.text = cartItem.selectedCoupon!!.message

            viewModel.addCoupon(
                AppliedCoupon(
                    variantId = variant.id,
                    coupon = cartItem.selectedCoupon!!,
                    amount = price,
                    quantity = cartItem.quantity
                )
            )
            applyDiscount()
        } else {
            bind.appliedCoupon.hide()
        }

        /* ---------------- APPLY COUPON ---------------- */
        bind.applyCoupon.setOnClickListener {
            if (product.coupons.isNullOrEmpty()) {
                context.toastWarning("No Coupons Available")
                return@setOnClickListener
            }

            val dialogBind =
                CouponPopUpBinding.inflate(LayoutInflater.from(context))
            val dialog = AlertDialog.Builder(context)
                .setView(dialogBind.root)
                .create()

            val couponAdapter =
                CouponAdapter(product.coupons, cartItem.selectedCoupon) { coupon ->
                    cartItem.selectedCoupon = coupon
                    DataStore(context).applyCoupon(variant.id, coupon)

                    viewModel.addCoupon(
                        AppliedCoupon(
                            variantId = variant.id,
                            coupon = coupon,
                            amount = price,
                            quantity = cartItem.quantity
                        )
                    )

                    applyDiscount()
                    dialog.dismiss()
                }

            dialogBind.recyclerCoupon.apply {
                adapter = couponAdapter
                layoutManager =
                    GridLayoutManager(context, 2, RecyclerView.VERTICAL, false)
            }

            dialogBind.removeCoupons.setOnClickListener {
                DataStore(context).removeCoupon(variant.id)
                cartItem.selectedCoupon = null
                viewModel.removeCoupon(
                    AppliedCoupon(variant.id, cartItem.selectedCoupon!!)
                )
                applyDiscount()
                dialog.dismiss()
            }

            dialogBind.close.setOnClickListener { dialog.dismiss() }
            dialog.show()
        }
    }

    private fun deleteItem(
        cartItem: CartItem,
        product: SelectedProductData,
        position: Int
    ) {
        MaterialAlertDialogBuilder(context)
            .setTitle("Remove Item from Cart?")
            .setMessage("Do you really want to remove ${product.name}?")
            .setPositiveButton("OK") { dialog, _ ->
                if (DataStore(context).removeFromCart(cartItem.variantId)) {
                    cartList.data.removeAt(position)
                    notifyItemRemoved(position)
                    viewModel.setRefresh(true)
                } else {
                    MyUtils.toastError(context, "Unable to remove item.")
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}

