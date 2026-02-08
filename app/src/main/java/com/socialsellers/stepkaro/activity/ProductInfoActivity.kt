package com.socialsellers.stepkaro.activity

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.socialsellers.stepkaro.Constants
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.ShareProductsFragment2
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.cart.CartActivity
import com.socialsellers.stepkaro.activity.cart.SelectAddressActivity
import com.socialsellers.stepkaro.activity.globals.AddToCartActivity
import com.socialsellers.stepkaro.activity.profile.PlansActivity
import com.socialsellers.stepkaro.adapters.ReviewAdapter
import com.socialsellers.stepkaro.adapters.product.BulkPricingAdapter
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.adapters.product.ProductGalleryAdapter
import com.socialsellers.stepkaro.adapters.product.ProductVariantAdapter
import com.socialsellers.stepkaro.databinding.ActivityProductInfoBinding
import com.socialsellers.stepkaro.dialog.QueryCreatePopUp
import com.socialsellers.stepkaro.dialog.SharePopUp
import com.socialsellers.stepkaro.models.order.multi.Consumer
import com.socialsellers.stepkaro.models.order.multi.MultiOrderReq
import com.socialsellers.stepkaro.models.order.multi.Product
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.models.product.one.ProductDTO
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.DialogApp
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.PermissionsUtils
import com.socialsellers.stepkaro.utils.ZoomActivity
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.chageLocal_ToUTCDate
import com.socialsellers.stepkaro.utils.chageUTC_ToLocalDate
import com.socialsellers.stepkaro.utils.extractVideoId
import com.socialsellers.stepkaro.utils.extractYouTubeVideoId
import com.socialsellers.stepkaro.utils.getHexStringFromColor
import com.socialsellers.stepkaro.utils.getMinutesBetween2Dates
import com.socialsellers.stepkaro.utils.getScreenWidth
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.setHtmlText
import com.socialsellers.stepkaro.utils.showSnackbar
import com.socialsellers.stepkaro.utils.toastInfo
import com.socialsellers.stepkaro.utils.toastSuccess
import com.socialsellers.stepkaro.utils.toastWarning
import com.socialsellers.stepkaro.workers.StoreSettingWorker
import com.socialsellers.stepkaro.workers.VariantWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductInfoActivity : AppCompatActivity() {
    private lateinit var bind: ActivityProductInfoBinding
    private lateinit var productVariantAdapter: ProductVariantAdapter
    private val viewmodel: ProductInfoVM by viewModels()
    private var imageIndex = -1
    private lateinit var productData: ProductDTO

    override fun onResume() {
        super.onResume()
        checkCartCount()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        bind = ActivityProductInfoBinding.inflate(layoutInflater)
        setContentView(bind.root)
//        bind.loadingLayout.show()

        bind.swiper.isRefreshing = true
        bind.backBtn.setOnClickListener { finish() }
        var pid: String =
            intent.getStringExtra("pid") ?: intent.data?.getQueryParameter("pid")?.toIntOrNull()
                ?.toString() ?: intent.data?.path?.split("/")?.last()?.toIntOrNull()?.toString()
            ?: "1"
        if (pid.isNullOrEmpty()) finish()

        bind.book.setOnClickListener {
            toastSuccess("This product is now booked")
        }
        lifecycleScope.launch {
            viewmodel.reviewList.collectLatest {
                if (it?.data != null) {
                    bind.reviewRecycler.layoutManager = LinearLayoutManager(
                        this@ProductInfoActivity, RecyclerView.HORIZONTAL, false
                    )
                    bind.reviewRecycler.adapter = ReviewAdapter(
                        it.data, this@ProductInfoActivity
                    ) { reviewCardBinding, position ->
                        reviewCardBinding.reviewContent.maxLines = 1
                        val lp = reviewCardBinding.root.layoutParams as ViewGroup.MarginLayoutParams
                        lp.width = (getScreenWidth(this@ProductInfoActivity) - 300)
                        if (position == 0) {
                            lp.setMargins(60, 0, 26, 0)
                        } else {
                            lp.setMargins(0, 0, 26, 0)
                        }
                        reviewCardBinding.root.layoutParams = lp
                    }
                    bind.reviewRecycler.show()
                    bind.reviewTitle.show()
                    if (it.data.isNullOrEmpty()) {
                        bind.reviewTitle.hide()
                    } else {
                        bind.sellAll.setOnClickListener {
                            startActivity(
                                Intent(
                                    this@ProductInfoActivity, ReviewActivity::class.java
                                ).putExtra("pid", productData.id.toString())
                                    .putExtra("url", productData.thumbnail.url)
                                    .putExtra("name", productData.name)
                                    .putExtra("rating", productData.rating.toString())
                            )
                        }
                    }
                } else {
                    bind.reviewRecycler.hide()
                    bind.reviewTitle.hide()
                }
            }
        }
        lifecycleScope.launch {
            viewmodel.productInfo.collectLatest {
                if (it?.data == null) {
//                    bind.loadingLayout.show()
                    bind.swiper.isRefreshing = true
                    bind.productLayout.hide()

                } else {
                    bind.productLayout.show()
//                    bind.loadingLayout.hide()
                    bind.swiper.isRefreshing = false

                    productData = it.data.product
                    if (Temp.storeSettings == null) {
                        Temp.storeSettings = StoreSettingWorker().get()
                    }
                    if (!it.data.product.yt_video_link.isNullOrEmpty()) {
                        lifecycle.addObserver(bind.youTubePlayerView)
                        val videoId = extractYouTubeVideoId(it.data.product.yt_video_link)
                        if (videoId != null) {
                            Log.d("YouTube", "Video ID = $videoId")
                            val videoId = "GmAO42TtPRE"
//                            bind.youTubePlayerView.isVisible = true
//                            bind.youTubePlayerView2.isVisible = true
                            bind.youTubePlayerView.addYouTubePlayerListener(object :
                                AbstractYouTubePlayerListener() {
                                override fun onReady(youTubePlayer: YouTubePlayer) {
                                    youTubePlayer.cueVideo(videoId, 0f)
                                }
                            })
                        }
//                        else {
//                            toastInfo("Cannot Play Youtube Video")
//                        }
                    }
                    setProductInfo()
                    setSimilarProducts(randomProducts = it.data.randomProducts)
                }
            }
        }
        lifecycleScope.launch {
            val userToken = DataStore(this@ProductInfoActivity).getUserToken()
            viewmodel.getProductInfo(pid.toIntOrNull() ?: 0, userToken)
            viewmodel.getProductReview(pid.toIntOrNull() ?: 0, userToken)
        }

        bind.swiper.setOnRefreshListener {
            lifecycleScope.launch {
                viewmodel.getProductInfo(
                    pid.toIntOrNull() ?: 0, DataStore(this@ProductInfoActivity).getUserToken()
                )
                bind.swiper.isRefreshing = false
            }
        }

    }

    private fun checkCartCount() {
        val cartItem = DataStore(this).getCartListNew()
        bind.txtCartCount.isVisible = true
        if (cartItem != null && !cartItem!!.data.isNullOrEmpty()) bind.txtCartCount.text =
            cartItem?.data?.size.toString()
        else bind.txtCartCount.isVisible = false
    }

    private fun setSimilarProducts(randomProducts: List<ProductListItem>?) {
        if (randomProducts.isNullOrEmpty()) {
            bind.similarProductRv.isVisible = false
            bind.randomProductsTitle.isVisible = false
        } else {
            bind.similarProductRv.isVisible = true
            bind.randomProductsTitle.isVisible = true
            val spacingInPixels = resources.getDimensionPixelSize(R.dimen.home_product_spacing)
            val productLayoutManager = MyUtils.getProductLayoutManager(this)
            bind.similarProductRv.layoutManager = productLayoutManager
            bind.similarProductRv.clearItemDecorations()
            val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
            val itemDecoration = GridSpacingItemDecoration(spanCount, 24, false)
            bind.similarProductRv.addItemDecoration(itemDecoration)
//            bind.similarProductRv.addItemDecoration(
//                GridSpacingItemDecoration(productLayoutManager.spanCount, spacingInPixels, true)
//            )
            val adapter = ProductAdapter(randomProducts, this, lifecycleScope)
            bind.similarProductRv.adapter = adapter

            val fragment = ShareProductsFragment2(adapter)
            this?.supportFragmentManager?.beginTransaction()?.replace(R.id.shareFragment, fragment)
                ?.commit()
        }
    }



    private fun setProductInfo() {
        bind.productLayout.hide()
        val wishList = DataStore(this@ProductInfoActivity).getWishList()

        if (wishList != null && wishList.contains(productData.id)) bind.wishListBtn.setImageResource(
            R.drawable.ic_bookmark_added
        )
        else bind.wishListBtn.setImageResource(R.drawable.ic_book_mark)

        bind.playVideoCard.isVisible = false

        val clientColor = "#30" + getHexStringFromColor(resources.getColor(R.color.client_color))
        bind.cardSecurePayment.setCardBackgroundColor(Color.parseColor(clientColor))
        bind.cardTrustedPlat.setCardBackgroundColor(Color.parseColor(clientColor))
        bind.guranteed.setCardBackgroundColor(Color.parseColor(clientColor))
        bind.cardAllIndia.setCardBackgroundColor(Color.parseColor(clientColor))

        bind.productName.text = productData.name

        if (productData.description != null) {
            bind.productDesc.setHtmlText(productData.description)
            bind.productDesc.show()
            bind.productDetailsLayout.show()
        }

        bind.isCodAvailable.visibility = View.GONE
        if (productData?.cod_enabled == true) bind.isCodAvailable.visibility = View.VISIBLE

        bind.productSelectedImage.setOnClickListener { it ->
            if (isNetworkAvailable()) {
                if (imageIndex >= 0) {
                    if (!productData?.gallery?.get(imageIndex)?.url.isNullOrEmpty()) {
                        startActivity(
                            Intent(this, ZoomActivity::class.java).putExtra(
                                "data", productData?.gallery?.get(imageIndex)?.url.toString()
                            )
                        )
                    }
                } else if (!productData?.thumbnail?.url.isNullOrEmpty()) {
                    startActivity(
                        Intent(this, ZoomActivity::class.java).putExtra(
                            "data", productData?.thumbnail?.url.addImageBaseUrl()
                        )
                    )
                }
            } else showSnackbar(it, getString(R.string.check_network))
        }

        Glide.with(this).load(productData?.thumbnail?.url.addImageBaseUrl())
            .placeholder(R.mipmap.ic_launcher_foreground).error(R.drawable.broken_image)
            .diskCacheStrategy(
                DiskCacheStrategy.ALL
            ).into(bind.productSelectedImage)

        if (!productData.gallery.isNullOrEmpty()) bind.productImagesRv.adapter =
            ProductGalleryAdapter(this, productData.gallery!!, bind.productSelectedImage)

        if (!productData.variants.isNullOrEmpty()) {

            productVariantAdapter =
                ProductVariantAdapter(productData.variants, this@ProductInfoActivity)

            bind.variantRv.adapter = productVariantAdapter

            lifecycleScope.launch {
                productVariantAdapter.selectedVariant.collectLatest { variant ->
                    val pricingMode = Temp.storeSettings?.data?.is_pricing_enabled ?: false

                    if (variant != null) {
                        bind.productPrice.text = "₹ ${variant.price}"
                        bind.strikePrice.text = "₹ ${variant.strike_price}"
                        bind.premiumPrice.text = "₹ ${variant.premiumPrice}"
                        bind.stockVariant.text = "Stock left: ${variant.quantity}"
                    }

                    if (!pricingMode) {
                        bind.bulkPricingLayout.isVisible = false
                        return@collectLatest
                    }

                    if (variant == null) {
                        bind.bulkPricingRv.isVisible = false
                        bind.bulkPricingTitle.isVisible = false
                    } else {
                        val vInfo = VariantWorker().getOneVariantInfo(variant.id)
                        if (vInfo != null && !vInfo.bulk_pricings.isNullOrEmpty()) {
                            bind.bulkPricingRv.adapter = BulkPricingAdapter(vInfo.bulk_pricings)
                            bind.bulkPricingRv.isVisible = true
                            bind.bulkPricingTitle.isVisible = true
                        } else {
                            bind.bulkPricingRv.isVisible = false
                            bind.bulkPricingTitle.isVisible = false
                        }
                    }
                }
            }


            val isPricingVisible = true
            bind.productPrice.isVisible = isPricingVisible
            bind.strikePrice.isVisible = isPricingVisible
            bind.premiumPrice.isVisible = isPricingVisible
            Log.d("okhttp ProductInfoActivity", "setProductInfo: ${productData?.variants}")
            bind.productPrice.text = "₹ " + productData?.variants?.get(0)?.price
            bind.strikePrice.text = "₹ " + productData?.variants?.get(0)?.strike_price
            bind.strikePrice.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG
            bind.premiumPrice.text = "₹ " + productData?.variants?.get(0)?.premiumPrice
            bind.stockVariant.text = "Stock left: ${productData?.variants?.get(0)?.quantity}"


        }

        val storeMode = Temp.storeSettings?.data?.store_type

        bind.redirectToWhatsApp.isVisible = false
        bind.createEnquiry.isVisible = true
        bind.addToCartBtn.isVisible = true
        bind.goToCartBtn.isVisible = true

        lifecycleScope.launch {
            delay(1000)
            withContext(Dispatchers.Main) {
                setClickListeners()
            }
        }
        bind.productLayout.show()
        bind.bottomBar.show()
        bind.bookService.hide()
        bind.swiper.isRefreshing = false
    }

    private fun gotoNextScreen(coupon: String) {
        var isResellerOrder = false
        val reqProductList: MutableList<Product> = mutableListOf()
        val obj = Product(
            VariantId = productData.variants[0].id.toString().toInt(),
            quantity = "1",
            sellingPrice = 0.0,
            coupon_code = coupon,
//                    note = it.note
        )
        reqProductList.add(obj)
        val consumerInfo = Consumer(isResellerOrder = isResellerOrder)

        Selections.orderReq = MultiOrderReq(
            variants = reqProductList,
            consumer = consumerInfo,
            AddressId = null,
            payment_mode = Constants.MODE_OF_PAYMENT.PREPAID.value
        )

        val intent = Intent(this, SelectAddressActivity::class.java)
        startActivity(intent)
        finish()
    }



    private fun setClickListeners() {

        bind.goToCartBtnImv.setOnClickListener {
            if (this.isNetworkAvailable()) startActivity(Intent(this, CartActivity::class.java))
            else showSnackbar(it, getString(R.string.check_network))
        }

        bind.txtCartCount.setOnClickListener {
            if (this.isNetworkAvailable()) startActivity(Intent(this, CartActivity::class.java))
            else showSnackbar(it, getString(R.string.check_network))
        }
        bind.playVideoCard.setOnClickListener {
            if (!productData.yt_video_link.isNullOrEmpty()) {
                if (this.isNetworkAvailable()) {
                    val youtubUrl = productData.yt_video_link.toString().trim()
                    val extractVideoId = extractVideoId(youtubUrl)
                    if (extractVideoId.isNullOrEmpty()) {
                        MyUtils.toastInfo(this, "Video not available")
                        return@setOnClickListener
                    }
                    val intent = Intent(this, YoutubVideoPlay::class.java)
                    intent.putExtra("yid", productData.yt_video_link)
                    startActivity(intent)
                } else showSnackbar(it, getString(R.string.check_network))
            }
        }
        bind.wishListBtn.setOnClickListener {
            val wList = DataStore(this@ProductInfoActivity).getWishList()
            if (!wList.isNullOrEmpty() && wList.contains(productData.id)) {
                //Remove From Wish List
                val task = DataStore(this@ProductInfoActivity).removeFromWishList(productData.id)
                if (task) bind.wishListBtn.setImageResource(R.drawable.ic_book_mark)
            } else {
                //Add To Wish List
                val task = DataStore(this@ProductInfoActivity).addToWishList(productData.id)
                if (task) bind.wishListBtn.setImageResource(R.drawable.ic_bookmark_added)
            }
        }
        bind.premiumPriceCard.setOnClickListener {
            if (this.isNetworkAvailable()) startActivity(Intent(this, PlansActivity::class.java))
            else showSnackbar(it, getString(R.string.check_network))
        }

        bind.addToCartBtn.setOnClickListener {
            if (this.isNetworkAvailable()) {
                val i = Intent(this@ProductInfoActivity, AddToCartActivity::class.java)
                i.putExtra("pid", productData.id.toString())
                if (!productData.variants.isNullOrEmpty() && productVariantAdapter.selectedVariant.value != null) {
                    i.putExtra("vid", productVariantAdapter.selectedVariant.value!!.id.toString())
                }
                startActivity(i)
            } else showSnackbar(it, getString(R.string.check_network))
        }


        bind.createEnquiry.setOnClickListener {
            if (productData.enquiry_utc.isNullOrEmpty() || productData.enquiry_timegap.isNullOrEmpty()) QueryCreatePopUp(
                this, lifecycleScope, ::enquirySendDone
            ).show(productData)
            else getMinutesBetween2Dates(
                ConstantVariable.dateFormaterServer,
                productData.enquiry_utc,
                chageLocal_ToUTCDate(ConstantVariable.dateFormaterServer)
            ).let { diffMinutes ->
                if (diffMinutes.toInt() <= productData.enquiry_timegap.toInt()) {
                    val time = chageUTC_ToLocalDate(
                        ConstantVariable.dateFormaterServer,
                        productData.enquiry_utc,
                        ConstantVariable.shiprocketDateFormaterConvert
                    )
                    var showMinutes = "1 minute"
                    val checkDiff = productData.enquiry_timegap.toInt() - diffMinutes.toInt()
                    if (checkDiff > 1) showMinutes = "$checkDiff minutes"
                    var msg =
                        "You send enquiry for this product at $time. Please wait $showMinutes for send new enquiry."
                    DialogApp.alertDialog(this, getString(R.string.alert), msg)
                } else QueryCreatePopUp(this, lifecycleScope, ::enquirySendDone).show(productData)
            }
        }

        bind.redirectToWhatsApp.setOnClickListener {
            openWhatsApp(productData.name)
        }

        bind.shareBtn.setOnClickListener {
            SharePopUp(
                context = this@ProductInfoActivity,
                activity = this@ProductInfoActivity,
                productItem = productData,
                lifecycleScope = lifecycleScope
            ).show()
        }

        bind.shareSmallBtn.setOnClickListener {
            SharePopUp(
                context = this@ProductInfoActivity,
                activity = this@ProductInfoActivity,
                productItem = productData,
                lifecycleScope = lifecycleScope
            ).show()
        }

        bind.shareTop.setOnClickListener {
            SharePopUp(
                context = this@ProductInfoActivity,
                activity = this@ProductInfoActivity,
                productItem = productData,
                lifecycleScope = lifecycleScope
            ).show()
        }

        bind.copyDetails.setOnClickListener {

            val line1 = "Name: ${productData.name}\n\n"
            val line2 = productData.description?.let {
                "Description: ${productData.description}\n\n"
            } ?: ""
            val line3 = "Variants: ${
                productData.variants.map {
                    "${it.name},"
                }
            }"

            val msg = line1 + line2 + line3

            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Copy Product Info", msg)
            clipboard.setPrimaryClip(clip)
            MyUtils.toastSuccess(this, "Text copied to clipboard")
        }

    }

    private fun enquirySendDone() {
        productData.enquiry_utc = chageLocal_ToUTCDate(ConstantVariable.dateFormaterServer)
    }

    private fun openWhatsApp(name: String) {
        val phone = Temp.brandInfo?.data?.whatsapp_number ?: "9898989898"
        val msg = "Hie, I want to Buy *${name}*."
        val url = "https://api.whatsapp.com/send/?phone=%2B91$phone&text=$msg"
        val i = Intent(Intent.ACTION_VIEW)
        i.data = Uri.parse(url)
        startActivity(i)
    }

    fun changeIndexValue(position: Int) {
        imageIndex = position
    }

    public fun checkPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (Environment.isExternalStorageManager()) return true
                else requestPermission()
                return false
            } else if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
                    this, Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ), PermissionsUtils.REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS
                )
                toastWarning("Give Permissions and Click again on share button.")
                return false
            } else return true
        } else return true
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionsUtils.REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS -> {
                if (PermissionsUtils.areAllPermissionsGranted(grantResults)) {
                } else DialogApp.checkIfPermissionsGranted(this)
            }

            else -> super.onRequestPermissionsResult(requestCode, permissions!!, grantResults!!)
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    private fun requestPermission() {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            intent.addCategory("android.intent.category.DEFAULT")
            //intent.data = Uri.parse(String.format("package:%s", mContext.packageName))
            intent.data = Uri.fromParts("package", this.packageName, null)
            startActivityForResult(intent, 2296)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            intent.addCategory("android.intent.category.DEFAULT")
            //intent.data = Uri.parse(String.format("package:%s", mContext.packageName))
            intent.data = Uri.fromParts("package", this.packageName, null)
            startActivityForResult(intent, 2296)
        }
    }
}