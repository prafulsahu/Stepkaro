package com.socialsellers.stepkaro.activity.globals

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.product.BulkPricingAdapter
import com.socialsellers.stepkaro.adapters.product.ProductVariantAdapter
import com.socialsellers.stepkaro.databinding.ActivityAddToCartBinding
import com.socialsellers.stepkaro.dialog.CartAddedPopUp
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.getFileNameFromUri
import com.socialsellers.stepkaro.utils.getFileType
import com.socialsellers.stepkaro.utils.prepareFilePart
import okhttp3.MultipartBody

class AddToCartActivity : AppCompatActivity() {
    lateinit var bind: ActivityAddToCartBinding
    lateinit var variantAdapter: ProductVariantAdapter
    val viewModel: AddToCartVM by viewModels()
    var filePart: MultipartBody.Part? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityAddToCartBinding.inflate(layoutInflater)
        supportActionBar?.hide()
        setContentView(bind.root)

        bind.resellingCheckBox.hide()

        bind.loading.show()
        bind.content.hide()

        bind.addToCartBtn.isEnabled = false

        val pid = intent.getStringExtra("pid")
        val vid = intent.getStringExtra("vid")
        if (pid == null) finish()

        bind.errorLayout.isVisible = false
        bind.errorText.text = null
        bind.addToCartBtn.isEnabled = false

        val token = DataStore(this).getUserToken()
        bind.closeBS.setOnClickListener { finish() }

        val resellingPriceEntered = bind.resellingPriceET.text.toString().trim()
        bind.resellingCheckBox.setOnCheckedChangeListener { myView, isChecked ->
            bind.resellingPriceET.visibility = if (isChecked) View.VISIBLE else View.GONE
            setSumData(viewModel.quantity.value, resellingPriceEntered)
        }

        lifecycleScope.launchWhenStarted {
            viewModel.productInfo.collect {
                bind.addToCartBtn.isEnabled = false
                if (it?.data != null) {
                    variantAdapter =
                        ProductVariantAdapter(it.data.product.variants, this@AddToCartActivity)
                    bind.variantRv.adapter = variantAdapter

                    if (vid != null) variantAdapter.selectVariant(vid.toInt())
                    else {
                        variantAdapter.selectVariant(it.data.product.variants[0].id)
                    }

                    variantAdapter.selectedVariant.collect { pv ->
                        if (pv == null) {
                            bind.addToCartBtn.isEnabled = false
                            bind.cartSumCard.isVisible = false
                            bind.bulkPricingHeader.isVisible = false
                            bind.headerBulkPrices.isVisible = false
                            bind.bulkPricingRv.isVisible = false
                        } else {
                            bind.addToCartBtn.isEnabled = true
                            bind.cartSumCard.isVisible = true
                            viewModel.getVariantInfo(pv.id)
                        }
                    }
                } else viewModel.getProductInfo(pid!!.toInt(), token)
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.variantInfo.collect {
                bind.errorLayout.isVisible = false
                bind.errorText.text = null

                if (it != null && !it.bulk_pricings.isNullOrEmpty()) {
                    bind.bulkPricingRv.isVisible = true
                    bind.headerBulkPrices.isVisible = true
                    bind.bulkPricingHeader.isVisible = true
                    bind.bulkPricingRv.adapter = BulkPricingAdapter(it.bulk_pricings)
                } else {
                    bind.bulkPricingHeader.isVisible = false
                    bind.bulkPricingRv.isVisible = false
                    bind.headerBulkPrices.isVisible = false
                }
                setSumData(viewModel.quantity.value, resellingPriceEntered)
            }

        }

        lifecycleScope.launchWhenStarted {
            viewModel.quantity.collect { qty ->
                if (bind.itemQuantity.text.toString() != qty.toString()) {
                    bind.itemQuantity.setText(qty.toString())
                }
                setSumData(qty, bind.resellingPriceET.text.toString().trim())
                if (!viewModel.isFirstTime) callSetQTY(qty)
            }
        }

        bind.itemQuantity.addTextChangedListener {
            val input = it.toString().trim()
            val newQty = input.toIntOrNull()
            if (newQty != null && newQty > 0) {
                callSetQTY(newQty)
            }
        }

        bind.increaseQty.setOnClickListener {
            callSetQTY(viewModel.quantity.value + 1)
        }

        bind.decreaseQty.setOnClickListener {
            callSetQTY(viewModel.quantity.value - 1)
        }

        bind.resellingPriceET.addTextChangedListener {
            setSumData(viewModel.quantity.value, resellingPrice = it.toString().trim())
        }

        bind.addToCartBtn.setOnClickListener {
            try {
                val variant = viewModel.variantInfo.value
                if (variant != null) {
                    if (variant.is_active) {
                        val vID = variant.id
                        val qty = viewModel.quantity.value

                        var resellingPrice = 0.0
                        resellingPrice = variant.price
                        Log.d("AddTOCart", "onCreate: $variant")
                        if (bind.resellingCheckBox.isChecked) {
                            resellingPriceEntered
                            if (resellingPriceEntered.isNotEmpty() && (resellingPriceEntered.toDoubleOrNull()
                                    ?: -1.0) > 0
                            ) resellingPrice = resellingPriceEntered.toDouble()
                        }


                        val res = DataStore(this).addToCart(
                            vID, qty, resellingPrice, bind.addNoteET.text.toString().trim()
                        )
                        if (res) CartAddedPopUp(this).show()
                        else MyUtils.toastError(this, "⚔️ Failed to Add to the cart.")
                    } else {
                        MyUtils.toastWarning(this, "Variant is not active")
                    }

                }

            } catch (e: Exception) {
                MyUtils.toastInfo(this, "Try Again.")
            }

        }
        bind.addImgCard.setOnClickListener {
            pickDocumentLauncher.launch(arrayOf("*/*"))

        }
        bind.attachFileBtn.setOnClickListener {
            pickDocumentLauncher.launch(arrayOf("*/*"))
        }
    }


    private val pickDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { processDocumentUri(it) }
    }


    private fun processDocumentUri(uri: Uri) {
        bind.attachFileBtn.hide()
        bind.fileAttachTxt.show()
        bind.fileTypeL.show()
        filePart = prepareFilePart(uri, contentResolver)
        val fileType = getFileType(uri, contentResolver)
        Log.d("AddToCarTDocFileType", "processDocumentUri: $fileType")
        when (fileType) {
            in listOf("jpg", "jpeg", "png", "svg", "webp") -> {
                bind.imgFileType.setImageResource(R.drawable.svg_image_placeholder)
            }

            in listOf("pdf") -> {
                bind.imgFileType.setImageResource(R.drawable.ic_download_pdf)
            }

            in listOf("mp4", "mkv", "avi", "webm") -> {
                bind.imgFileType.setImageResource(R.drawable.svg_video_placeholder)
            }

            else -> {
                bind.imgFileType.setImageResource(R.drawable.svg_docs_placeholder)
            }
        }
        bind.fileName.text = getFileNameFromUri(uri, contentResolver)
//        val inputStream = contentResolver.openInputStream(uri)
//        inputStream?.let {
//            val content = it.bufferedReader().use { reader -> reader.readText() }
//            Log.d("DocumentContent", content)
//    }


    }

    private fun setSumData(qty: Int, resellingPrice: String) {
        try {
            val vInfo = viewModel.variantInfo.value ?: return

            val piecesPerUnit = vInfo.pieces ?: 1   // ✅ default safety
            val totalPieces = qty * piecesPerUnit   // ✅ FINAL QUANTITY

            var selectedRate = vInfo.price
            val bulkInfo = vInfo.bulk_pricings

            // Bulk pricing logic stays SAME but uses qty (packs)
            if (!bulkInfo.isNullOrEmpty()) {
                for (bpi in bulkInfo) {
                    if (qty >= bpi.from && qty <= bpi.to) {
                        selectedRate = bpi.price
                        break
                    }
                }
            }

            // ✅ FINAL CALCULATION
            val sum = selectedRate * totalPieces.toDouble()

            // UI updates
            bind.sumRatePer.text = "₹ $selectedRate / pairs"
            bind.sum.text = "₹ $sum"
            bind.sumQTY.text = "$totalPieces PRS (${qty} × $piecesPerUnit)"

            // Reset errors
            bind.errorRPrice.text = null
            bind.addToCartBtn.isEnabled = true

            // --------------------
            // Reselling logic (fixed too)
            // --------------------
            if (bind.resellingCheckBox.isChecked && resellingPrice.isNotEmpty()) {
                val rsDouble = resellingPrice.toDouble()
                if (rsDouble > selectedRate) {
                    val resellSum = rsDouble * totalPieces
                    val margin = resellSum - sum

                    bind.resellerSumLayout.isVisible = true
                    bind.resellingSumTitle.isVisible = true
                    bind.marginSum.isVisible = true

                    bind.resellingSumRatePer.text = "₹ $rsDouble / pairs"
                    bind.resellingSumQTY.text = "$totalPieces PRS"
                    bind.resellingSum.text = "₹ $resellSum"
                    bind.marginSum.text = "Margin: ₹ $margin"
                } else {
                    bind.errorRPrice.text =
                        "Reselling Price needs to be greater than product price."
                    bind.addToCartBtn.isEnabled = false
                }
            }

            bind.content.show()
            bind.loading.hide()

        } catch (e: Exception) {
            bind.content.show()
            bind.loading.hide()
            e.printStackTrace()
        }
    }


//    private fun setSumData(qty: Int, resellingPrice: String) {
//
//        try {
//            if (viewModel.variantInfo.value != null) {
//                var selectedRate = 0.0
//                val vInfo = viewModel.variantInfo.value
//                val bulkInfo = viewModel.variantInfo.value?.bulk_pricings
//                selectedRate = vInfo?.price ?: 0.0
//
//                if (!bulkInfo.isNullOrEmpty()) {
//
//                    for (bpi in bulkInfo) {
//                        if (qty >= bpi.from && qty <= bpi.to) {
//                            selectedRate = bpi.price
//                            break
//                        }
//                    }
//
//                    /*bulkInfo.forEach { bpi ->
//                        if (qty >= bpi.attributes.from && qty <= bpi.attributes.to)
//                            selectedRate = bpi.attributes.price
//                    }*/
//                }
//                val sum = selectedRate * qty.toDouble()
//                bind.sumRatePer.text = "₹ $selectedRate"
//                bind.sum.text = "₹ $sum"
//                bind.sumQTY.text = "$qty PCS"
//
//                bind.errorRPrice.text = null
//                bind.resellerSumLayout.isVisible = false
//                bind.resellingSumTitle.isVisible = false
//                bind.marginSum.isVisible = false
//                bind.addToCartBtn.isEnabled = true
//
//                if (bind.resellingCheckBox.isChecked && !resellingPrice.isNullOrEmpty()) {
//                    val rsDouble = resellingPrice.toDouble()
//                    if (rsDouble > selectedRate) {
//                        bind.resellerSumLayout.isVisible = true
//                        bind.resellingSumTitle.isVisible = true
//                        bind.marginSum.isVisible = true
//
//                        val resellSum = rsDouble * qty.toDouble()
//                        val margin = resellSum - sum
//
//                        bind.resellingSumRatePer.text = "₹ $rsDouble"
//                        bind.resellingSumQTY.text = "$qty PCS"
//                        bind.resellingSum.text = "₹ $resellSum"
//                        bind.marginSum.text = "Margin: $margin"
//                    } else {
//                        bind.errorRPrice.text =
//                            "Reselling Price needs to be greater than product price."
//                        bind.addToCartBtn.isEnabled = false
//                    }
//                }
//
//                bind.content.show()
//                bind.loading.hide()
//            }
//        } catch (e: Exception) {
//            bind.content.show()
//            bind.loading.hide()
//            e.printStackTrace()
//        }
//    }

    private fun callSetQTY(newQty: Int) {
        if (!::variantAdapter.isInitialized || variantAdapter.selectedVariant.value == null) {
            bind.errorLayout.isVisible = true
            bind.errorText.text = "Select a variant first."
            return
        }
        val err = viewModel.setQTY(newQty)
        if (err != null) {
            bind.errorLayout.isVisible = true
            bind.errorText.text = err
        } else {
            bind.errorLayout.isVisible = false
            bind.errorText.text = null
        }
    }


    private val multipleImagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) {
            if (it != null) {
                Log.d("Pdf path", ": $it")
            }
        }

}