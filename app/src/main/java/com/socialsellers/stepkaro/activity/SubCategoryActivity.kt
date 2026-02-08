package com.socialsellers.stepkaro.activity

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.ShareProductsFragment3
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.globals.CategoryVM
import com.socialsellers.stepkaro.adapters.category.SubCategoryAdapter
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.adapters.product.ProductAdapter3
import com.socialsellers.stepkaro.databinding.ActivitySubCategoryBinding
import com.socialsellers.stepkaro.frags.HomeVM
import com.socialsellers.stepkaro.models.Category
import com.socialsellers.stepkaro.models.SubCategory
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.HorizontalSpaceItemDecoration
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.isAppInstalled
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.saveBitmapImage
import com.socialsellers.stepkaro.utils.textChanges
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.utils.toastInfo
import com.socialsellers.stepkaro.workers.SubCategoryWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale

class SubCategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubCategoryBinding
    private lateinit var adapter: SubCategoryAdapter
    private val worker = SubCategoryWorker()
    private lateinit var viewModel: CategoryVM
    private lateinit var subCategoryRv: RecyclerView
    private lateinit var productRv: RecyclerView
    private lateinit var swiper: SwipeRefreshLayout
    private val searchQuery = MutableStateFlow("") // Holds search query state
    private var allProducts: List<ProductListItem> = listOf()
    private lateinit var viewModel2: HomeVM
    private lateinit var adapter3: ProductAdapter3
    private lateinit var packageType: String

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[CategoryVM::class.java]
        viewModel2 = ViewModelProvider(this)[HomeVM::class.java]

        productRv = binding.categoryProductRv
        swiper = binding.swiperCategoryProducts

        val categoryId = intent.getIntExtra("category_id", -1)

        if (categoryId != -1) {
            fetchCategoryDetails(categoryId)
            fetchSubCategories(categoryId)
        } else {
            Toast.makeText(this, "Invalid Category", Toast.LENGTH_SHORT).show()
            finish()
        }

        setupRecyclerView()
        setupSearchView()

        binding.backbtn.setOnClickListener{
            finish()
        }
//        swiper.setOnRefreshListener {
//            swiper.isRefreshing = false
//        }
        lifecycleScope.launch {
            viewModel.getOneCategoryPopulated(categoryId)
        }
        lifecycleScope.launch {
            Log.d("SubCategoryActivity", "Received categoryId: $categoryId")

            // ✅ Show loader before API call starts
            binding.loadingProductLayout2.visibility = View.VISIBLE
            binding.loadingProductLayout.visibility = View.VISIBLE
            binding.txtNoProduct.visibility = View.GONE

            viewModel.categoryOneFullData.collect { categoryData ->
                if (categoryData != null) {
                    binding.categoryName.text = categoryData.name
                    binding.loadingProductLayout2.visibility = View.GONE // ✅ Hide after API response
                    binding.loadingProductLayout.visibility = View.GONE

                    if (!categoryData.products.isNullOrEmpty()) {
                        setProductData(categoryData.products)
                    } else {
                        binding.txtNoProduct.visibility = View.VISIBLE
                    }

                    if (!categoryData.sub_categories.isNullOrEmpty()) {
                        val newSubCategories = categoryData.sub_categories.toMutableList()
                        newSubCategories.add(0, SubCategory(0, "All", null, "", "", Category(0, "All")))

                        subCategoryRv.apply {
                            adapter = SubCategoryAdapter(newSubCategories, this@SubCategoryActivity)
                            layoutManager = LinearLayoutManager(this@SubCategoryActivity, LinearLayoutManager.HORIZONTAL, false)
                            clearItemDecorations()
                            addItemDecoration(
                                HorizontalSpaceItemDecoration(
                                    resources.getDimensionPixelSize(R.dimen.home_horizontal_padding_half),
                                    resources.getDimensionPixelSize(R.dimen.home_horizontal_padding)
                                )
                            )
                        }
                    }
                    swiper.isRefreshing = false
                }
            }
        }

        binding.shareCard.setOnClickListener{
            val selectProducts = viewModel2.selectedProductData.value ?:return@setOnClickListener
            if(selectProducts.isEmpty()){
                this.toastInfo("No product selected for sharing")
                return@setOnClickListener
            }

        }

        binding.shareBtn.setOnClickListener {
            val selectedProducts = viewModel2.selectedProductData.value ?: return@setOnClickListener

            if (selectedProducts.isEmpty()) {
                this.toastInfo("No product selected for sharing")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val loader = MyLoader()
                loader.init(this@SubCategoryActivity)
                loader.show("Preparing images...")

                val shareImagesUris = mutableListOf<Uri>()

                val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                    for (product in selectedProducts) {
                        val imageUrl = product.thumbnail?.url?.trim()
                        if (!imageUrl.isNullOrEmpty()) {
                            val fileName = "product_${product.id}.png"
                            val imagePath = downloadImageKotlinStock(imageUrl, fileName)
                            if (imagePath != null) {
                                shareImagesUris.add(Uri.parse(imagePath))
                            }
                        }
                    }
                }

                dataDone.join()
                loader.dismiss()

                if (shareImagesUris.isNotEmpty()) {
                    try {
                        val shareIntent = Intent().apply {
                            action = if (shareImagesUris.size == 1) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE
                            type = "image/*"
                            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(shareImagesUris))
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        this@SubCategoryActivity.startActivity(Intent.createChooser(shareIntent, "Share Images"))
                    } catch (ex: Exception) {
                        this@SubCategoryActivity.toastError("Error while sharing: ${ex.message}")
                    }
                } else {
                    this@SubCategoryActivity.toastInfo("No images available to share")
                }
            }
        }



        binding.wpBtn.setOnClickListener {
            checkConditions("com.whatsapp")
        }

        binding.wpBusinessBtn.setOnClickListener {
            checkConditions("com.whatsapp.w4b")
        }
        binding.close.setOnClickListener {
            binding.shareCard.hide()
            lifecycleScope.launch {
                viewModel2.removeAllSelectedProducts()
            }
        }
        binding.shareCard.hide()


    }
    private fun checkConditions(appPackage: String) {
        packageType = appPackage
        if (this.isAppInstalled(packageType)) {
            if (this.isNetworkAvailable()) shareToWp()
            else this.toastInfo(this.getString(R.string.check_network))
        } else this.toastInfo(this.getString(R.string.please_install_whatsapp))/*packageType=appPackage
        if(mContext.isAppInstalled(packageType)) {
            if(mContext.isNetworkAvailable())
                checkPermission()
            else
                mContext.showToast(mContext.getString(R.string.check_network))
        }else
            mContext.showToast(mContext.getString(R.string.please_install_whatsapp))*/
    }
    private fun shareToWp() {
        if (viewModel2.selectedProductData.value.size == 1) whatsAppShareProductInfoWithImage()
        else whatsAppShareMultipleProductsImagesOnly()
//        else whatsAppShareAllImages()
    }
    private fun whatsAppShareMultipleProductsImagesOnly() {
        val selectedProducts = viewModel2.selectedProductData.value ?: return

        if (selectedProducts.isEmpty()) {
            this.toastInfo(this.getString(R.string.no_product_selected))
            return
        }

        val productsWithImages = selectedProducts.filter {
            !it.thumbnail?.url?.trim().isNullOrEmpty()
        }

        if (productsWithImages.isEmpty()) {
            this.toastInfo(this.getString(R.string.no_product_image))
            return
        }

        lifecycleScope.launch {
            val loader = MyLoader()
            loader.init(this@SubCategoryActivity)
            loader.show(this@SubCategoryActivity.getString(R.string.wait))

            val shareImagesUris = mutableListOf<Uri>()

            val dataDone = lifecycleScope.launch(Dispatchers.IO) {
                for (product in productsWithImages) {
                    val fileName = product.thumbnail.name?.trim()?.replace(".", "") ?: "supersourcing"
                    val imagePath = downloadImageKotlinStock(product.thumbnail.url, "$fileName.png")
                    if (imagePath != null) {
                        shareImagesUris.add(Uri.parse(imagePath))
                    }
                }
            }

            dataDone.join()
            loader.dismiss()

            if (shareImagesUris.isNotEmpty()) {
                try {
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND_MULTIPLE
                        setPackage(packageType)
                        type = "image/*"
                        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(shareImagesUris))
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    this@SubCategoryActivity.startActivity(shareIntent)
                } catch (ex: Exception) {
                    MyUtils.toastWarning(
                        this@SubCategoryActivity,
                        this@SubCategoryActivity.getString(R.string.please_install_whatsapp)
                    )
                }
            } else {
                this@SubCategoryActivity.toastInfo(this@SubCategoryActivity.getString(R.string.no_product_image))
            }
        }
    }
    private fun whatsAppShareProductInfoWithImage() {
        val selectedProduct = viewModel2.selectedProductData.value.getOrNull(0)
        if (selectedProduct == null || selectedProduct.thumbnail?.url?.trim().isNullOrEmpty()) {
            this.toastInfo(this.getString(R.string.no_product_image))
            return
        }

        val msg = MyUtils.makeShareText(mutableListOf(selectedProduct)) // ✅ Now safe


        val activityRef = this@SubCategoryActivity // strong reference

        lifecycleScope.launch {
            val msg = MyUtils.makeShareText(mutableListOf(selectedProduct))
            var imagePath: String? = null
            val loader = MyLoader()

            try {
                withContext(Dispatchers.Main) {
                    if (!activityRef.isFinishing && !activityRef.isDestroyed) {
                        loader.init(activityRef)
                        loader.show(activityRef.getString(R.string.wait))
                    }
                }
            } catch (e: Exception) {
                Log.e("MyLoader", "Failed to show loader: ${e.message}")
            }

            val dataDone = launch(Dispatchers.IO) {
                val fileName = selectedProduct?.thumbnail?.name?.trim()?.replace(".", "") ?: "product"
                if (selectedProduct != null) {
                    imagePath = downloadImageKotlinStock(
                        selectedProduct.thumbnail.url,
                        "$fileName.png"
                    )
                }
            }

            dataDone.join()

            try {
                withContext(Dispatchers.Main) {
                    if (!activityRef.isFinishing && !activityRef.isDestroyed) {
                        loader.dismiss()
                    }
                }
            } catch (e: Exception) {
                Log.e("MyLoader", "Failed to dismiss loader: ${e.message}")
            }

            if (imagePath != null) {
                try {
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        setPackage(packageType)
                        putExtra(Intent.EXTRA_TEXT, msg)
                        putExtra(Intent.EXTRA_STREAM, Uri.parse(imagePath))
                        type = "image/*"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(shareIntent)
                } catch (ex: Exception) {
                    MyUtils.toastWarning(
                        activityRef,
                        getString(R.string.please_install_whatsapp)
                    )
                }
            }
        }
    }



    private fun downloadImageKotlinStock(path: String, fileName: String): String? {
        return try {
            val url = URL(path)
            // val bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream())
            val byteArray = url.readBytes()
            val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
            return this.saveBitmapImage(bitmap, fileName)
        } catch (ex: Exception) {
            null
        }
    }
    private fun setupSearchView() {
        binding.searchET.textChanges()
            .debounce(300)
            .onEach {
                searchQuery.value = it.toString().trim()
                filterProducts()
            }
            .launchIn(lifecycleScope)
    }



    private fun setProductData(products: List<ProductListItem>) {
        binding.loadingProductLayout2.visibility = View.VISIBLE // ✅ Show loader before setting data
        binding.loadingProductLayout.visibility = View.VISIBLE
        binding.txtNoProduct.visibility = View.GONE

        if (products.isNullOrEmpty()) {
            binding.txtNoProduct.visibility = View.VISIBLE
        } else {
            binding.txtNoProduct.visibility = View.GONE
        }

        binding.loadingProductLayout2.visibility = View.GONE // ✅ Hide loader after setting data
        binding.loadingProductLayout.visibility = View.GONE

        adapter3 = ProductAdapter3(
            context = this,
            productData = products.toMutableList(),
            ::onCLickProduct,
            ::onLongClickProduct
        )
        productRv.adapter = adapter3
        val spanCount = Temp.storeSettings?.data?.product_list_span_mobile ?: 2
        productRv.layoutManager = GridLayoutManager(this, spanCount)
        productRv.clearItemDecorations()
        productRv.addItemDecoration(GridSpacingItemDecoration(spanCount, 24, false))

        val fragment = ShareProductsFragment3(adapter3)
        supportFragmentManager.beginTransaction()
            .replace(R.id.shareFragment, fragment)
            .commit()

        allProducts = products
    }
    private fun onCLickProduct(product: ProductListItem, cardView: CardView) {
        if (viewModel2.selectedProductData.value.isEmpty()) {
            if (this.isNetworkAvailable()) {
                val intent = Intent(this, ProductInfoActivity::class.java)
                intent.putExtra("pid", "${product.id}")
                this@SubCategoryActivity.startActivity(intent)
            } else this.toastError(this.getString(R.string.check_network))
        } else {
            viewModel2.selectDeselectProduct(product)
        }
        lifecycleScope.launch {
            viewModel2.selectedProductData.collectLatest {
                if (!it.isEmpty()) {
                    cardView.isVisible = !cardView.isVisible
                }
                if (it.isEmpty()) {
                    binding.shareCard.hide()
                    cardView.isVisible = false
                } else {
                    binding.shareCard.show()
                }
                binding.selectedItemsCount.text = it.size.toString()
            }
        }
    }

    private fun onLongClickProduct(product: ProductListItem, cardView: CardView) {
        cardView.isVisible = !cardView.isVisible

        // ✅ Log the clicked product
        Log.d("ProductSelection", "Long clicked Product: ID=${product.id}, Name=${product.name}")

        viewModel2.selectDeselectProduct(product) // Add or remove from selection

        lifecycleScope.launch {
            viewModel2.selectedProductData.collectLatest { selectedProducts ->
                // ✅ Log the updated selected product list
                Log.d("ProductSelection", "Total selected products: ${selectedProducts.size}")

                if (selectedProducts.isEmpty()) {
                    binding.shareCard.hide()
                } else {
                    binding.selectedItemsCount.text = selectedProducts.size.toString()
                    binding.shareCard.show()
                }

                // ✅ Log each selected product
                selectedProducts.forEach { selectedProduct ->
                    Log.d("ProductSelection", "Selected: ID=${selectedProduct.id}, Name=${selectedProduct.name}, Variant=${selectedProduct.variants}")
                }
            }
        }
    }

    private fun updateShareCard() {
        lifecycleScope.launch {
            viewModel2.selectedProductData.collectLatest {
                binding.shareCard.visibility = if (it.isEmpty()) View.GONE else View.VISIBLE
                binding.selectedItemsCount.text = it.size.toString()
            }
        }
    }


    private fun filterProducts() {
        val query = searchQuery.value.lowercase(Locale.getDefault())
        val filteredProducts = if (query.isEmpty()) {
            allProducts
        } else {
            allProducts.filter { it.name.lowercase(Locale.getDefault()).contains(query) }
        }

        binding.loadingProductLayout2.visibility = View.GONE // ✅ Hide after filtering
        binding.loadingProductLayout.visibility = View.GONE

        val adapter = ProductAdapter(filteredProducts, this, lifecycleScope)
        productRv.adapter = adapter
    }


    private fun setupRecyclerView() {
        adapter = SubCategoryAdapter(listOf(), this@SubCategoryActivity)

        binding.recyclerView.layoutManager = LinearLayoutManager(this@SubCategoryActivity, LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerView.adapter = adapter

        // Optional: Remove GridSpacingItemDecoration as it's meant for GridLayoutManager
        binding.recyclerView.clearItemDecorations()
    }


    private fun fetchCategoryDetails(categoryId: Int) {
        lifecycleScope.launch {
            val categoryData = worker.fetchCategoryById(categoryId)
            categoryData?.let {
                binding.categoryName.text = it.name
            } ?: run {
                Toast.makeText(this@SubCategoryActivity, "Category not found", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun fetchSubCategories(categoryId: Int) {
        lifecycleScope.launch {
            val categoryData = worker.fetchCategoryById(categoryId)
            val subCategories = categoryData?.subCategories

            if (!subCategories.isNullOrEmpty()) {
                adapter = SubCategoryAdapter(subCategories, this@SubCategoryActivity)
                binding.recyclerView.adapter = adapter
                binding.recyclerView.visibility = View.VISIBLE
                binding.noDataText.visibility = View.GONE
            } else {
                binding.recyclerView.visibility = View.GONE
//                binding.noDataText.visibility = View.VISIBLE
            }
        }
    }

    fun getNSetProductSubCategory(subCategoryId: String) {
        val intent = android.content.Intent(this, ProductActivity::class.java)
        intent.putExtra("sub_category_id", subCategoryId.toInt())
        startActivity(intent)
    }
}


