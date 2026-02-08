package com.socialsellers.stepkaro.frags

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.models.CategoryData
import com.socialsellers.stepkaro.models.WhatsAppGroup
import com.socialsellers.stepkaro.models.banner.BannerAttributes
import com.socialsellers.stepkaro.models.category.list.Category
import com.socialsellers.stepkaro.models.category.list.CategoryList
import com.socialsellers.stepkaro.models.collection.SingleCollectionResponse
import com.socialsellers.stepkaro.models.collection_static.Datum
import com.socialsellers.stepkaro.models.marquee.MarqueeData
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.models.product.all.toThumbnail
import com.socialsellers.stepkaro.models.product.all.toVariant
import com.socialsellers.stepkaro.models.product.search.DataSearchList
import com.socialsellers.stepkaro.utils.ConstantVariable
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.adds
import com.socialsellers.stepkaro.utils.MyUtils.removes
import com.socialsellers.stepkaro.workers.BannerWorker
import com.socialsellers.stepkaro.workers.CategoryWorker
import com.socialsellers.stepkaro.workers.CollectionWorker
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.GroupsWorker
import com.socialsellers.stepkaro.workers.ProductWorker
import com.socialsellers.stepkaro.workers.SubCategoryWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeVM : ViewModel() {

    private var _selectedProductData: MutableStateFlow<MutableList<ProductListItem>> =
        MutableStateFlow(mutableListOf())
    val selectedProductData: StateFlow<MutableList<ProductListItem>> = _selectedProductData

    private var _marqueeData: MutableStateFlow<List<MarqueeData>?> = MutableStateFlow(listOf())
    val marqueeData: StateFlow<List<MarqueeData>?> = _marqueeData

    private val _headerBannerData = MutableLiveData<List<BannerAttributes>>()
    val headerBannerData: LiveData<List<BannerAttributes>> get() = _headerBannerData

    private val _separatorBannerData = MutableLiveData<List<BannerAttributes>>()
    val separatorBannerData: LiveData<List<BannerAttributes>> get() = _separatorBannerData

    private var _isMarqueeLoaded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isMarqueeLoaded: StateFlow<Boolean> = _isMarqueeLoaded

    private var _productData: MutableStateFlow<List<ProductListItem>?> = MutableStateFlow(null)
    val productData: StateFlow<List<ProductListItem>?> = _productData

    private var _sellingProducts: MutableStateFlow<List<com.socialsellers.stepkaro.models.product.all.ProductListItem>?> = MutableStateFlow(null)
    val sellingProducts: StateFlow<List<com.socialsellers.stepkaro.models.product.all.ProductListItem>?> = _sellingProducts


    private var _categoryList: MutableStateFlow<CategoryList?> = MutableStateFlow(null)
    val categoryList: StateFlow<CategoryList?> = _categoryList

    private var _groupsList: MutableStateFlow<List<WhatsAppGroup>?> = MutableStateFlow(listOf())
    val groupsList: StateFlow<List<WhatsAppGroup>?> = _groupsList

    private var _allCollection: MutableStateFlow<List<Datum>?> = MutableStateFlow(emptyList())
    val allCollection: StateFlow<List<Datum>?> = _allCollection

    private var _isCategoryLoaded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isCategoryLoaded: StateFlow<Boolean> = _isCategoryLoaded

    private var _isProductLoaded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isProductLoaded: StateFlow<Boolean> = _isProductLoaded

    private var _isBannerLoaded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isBannerLoaded: StateFlow<Boolean> = _isBannerLoaded

    private var _isStaticCollectionLoaded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isStaticCollectionLoaded: StateFlow<Boolean> = _isStaticCollectionLoaded

    private var _sortByValue: MutableStateFlow<String?> = MutableStateFlow(null)
    val sortByValue: StateFlow<String?> = _sortByValue

    var _minPrice: MutableStateFlow<Int> = MutableStateFlow(10)

    var _maxPrice: MutableStateFlow<Long> = MutableStateFlow(1000000)

    var _selectedCategory: MutableStateFlow<List<Int>> = MutableStateFlow(emptyList())
    val selectedCategory: StateFlow<List<Int>> = _selectedCategory

    private val _searchList = MutableStateFlow<List<ProductListItem>>(emptyList())
    val searchList: StateFlow<List<ProductListItem>> = _searchList

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isBrandLogoVisible = MutableStateFlow(false)
    val isBrandLogoVisible: StateFlow<Boolean> = _isBrandLogoVisible

    private val _brandLogoUrl = MutableStateFlow<String?>(null)
    val brandLogoUrl: StateFlow<String?> = _brandLogoUrl

    private var fullProductList: List<ProductListItem> = emptyList() // Store full list of products

    // Method to update the full product list when products are fetched
    fun updateFullProductList(products: List<ProductListItem>) {
        fullProductList = products
    }
    fun fetchBrandAndCategory() {
        viewModelScope.launch {
            // Show loading state
            _isLoading.value = true

            // Fetch brand info
            val brandInfo = async(Dispatchers.IO) { GlobalWorker().getBrand() }
            val categoryInfo = async { getCategory() }

            // Await results
            val brand = brandInfo.await()
            Temp.brandInfo = brand

            // Handle brand logo
            val logoUrl = brand?.data?.logo_dark?.url
            if (!logoUrl.isNullOrEmpty()) {
                _isBrandLogoVisible.value = true
                _brandLogoUrl.value = logoUrl
            } else {
                _isBrandLogoVisible.value = false
            }

            // Fetch categories
            categoryInfo.await()

            // Hide loading state after data is fetched
            _isLoading.value = false
        }
    }


    // Method to filter products based on user input
    fun searchProduct(query: String) {
        viewModelScope.launch {
            val filteredList = if (query.isEmpty()) {
                fullProductList  // Show all products if search query is empty
            } else {
                fullProductList.filter { it.name.contains(query, ignoreCase = true) }
            }
            _searchList.value = filteredList
            Log.d("SearchDebug", "Filtered results: ${filteredList.size} items found") // Debugging filtered results
        }
    }


    private var _collectionList: MutableStateFlow<SingleCollectionResponse?> =
        MutableStateFlow(null)
    val collectionList: StateFlow<SingleCollectionResponse?> = _collectionList

    private var _collectionStaticList: MutableStateFlow<com.socialsellers.stepkaro.models.collection_static.CollectionResponse?> =
        MutableStateFlow(null)
    val collectionStaticList: StateFlow<com.socialsellers.stepkaro.models.collection_static.CollectionResponse?> =
        _collectionStaticList

    private var _selectedCategoryId: MutableStateFlow<Int?> = MutableStateFlow(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId

    fun setSelectedCategory(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun getSelectedCategoryId(): Int? {
        return _selectedCategoryId.value
    }

    fun getCollection(id: Int?) {
        viewModelScope.launch {
            _collectionList.value = CollectionWorker().getCollection(id.toString())
        }
    }


    suspend fun getOneStaticCollection(id: Int) {
        _collectionStaticList.value = CollectionWorker().getOneStaticCollection(id)

    }

    fun selectDeselectProduct(product: ProductListItem) {
        if (_selectedProductData.value.contains(product)) {
            _selectedProductData.value.remove(product)
        } else {
            _selectedProductData.value.add(product)
        }
    }

    private val worker = SubCategoryWorker()

    private val _subCategories = MutableStateFlow<CategoryData?>(null)
    val subCategories: StateFlow<CategoryData?> = _subCategories

    fun loadSubCategoryById(subCategoryId: Int) {
        viewModelScope.launch {
            val response = worker.fetchCategoryById(subCategoryId) // Returns List<SubCategory>?
            _subCategories.value = response // Assign the full list to StateFlow
        }
    }
    fun getSelectedCategoryIds(): List<Int> {
        return _selectedCategory.value  // _selectedCategory is a list of selected category IDs
    }


    init {
        viewModelScope.launch {
            if (_marqueeData.value.isNullOrEmpty()) {
                getMarquee()
            }
            if (_headerBannerData .value.isNullOrEmpty()) {
                getBannerData()
            }
            if (_separatorBannerData  .value.isNullOrEmpty()) {
                getBannerData()
            }
            if (_categoryList.value != null) {
                getCategory()
            }
            if (_allCollection.value.isNullOrEmpty()) {
                getCollection()
            }
            if (Temp.token != "") {
                getProducts(token = Temp.token)
            }

            viewModelScope.launch {
                getSellingProducts() // Fetch selling products when the ViewModel is initialized
            }

            getGroups2()
        }
    }


    suspend fun getBannerData() {
        if (_isBannerLoaded.value) return // Return early if data is already loaded

        val res: List<BannerAttributes> = BannerWorker().getBanner()
        val headerBanners = res.filter { it.type == "HEADER" }
        val separatorBanners = res.filter { it.type == "SEPARATOR" }

        _headerBannerData.value = headerBanners
        _separatorBannerData.value = separatorBanners
        _isBannerLoaded.value = true
    }


    fun removeAllSelectedProducts() {
        _selectedProductData.value.clear()
    }

    suspend fun getMarquee() {
        val res = BannerWorker().getMarquee()
        _isMarqueeLoaded.value = false
        _marqueeData.value = res
        _isMarqueeLoaded.value = true
    }

    suspend fun getGroups2() {
        val res = GroupsWorker().getGroups2()
        res?.groups?.let { groupList ->
            _groupsList.value = groupList.map { group ->
                WhatsAppGroup( // Assuming WhatsAppGroupItem is the correct model
                    id = group.id,
                    name = group.name,
                    url = group.url
                )
            }
        }
    }

    suspend fun getProducts(token: String, pageNo: Int = 0) {
//        _productData.value = ProductWorker().getRandom(token)
        _productData.value = ProductWorker().getAll(token, getQueryMap("", pageNo))
        _isProductLoaded.value = true
    }

    suspend fun getSellingProducts() {
        _sellingProducts.value = ProductWorker().getSellingProducts()
    }


    suspend fun getCategory() {
        _categoryList.value = CategoryWorker().getAll()
        _isCategoryLoaded.value = true
    }

    suspend fun getCollection() {
        _allCollection.value = CollectionWorker().getAllCollections()
        _isStaticCollectionLoaded.value = true
    }

    fun getSortViewId() = when (_sortByValue.value) {
        MyUtils.SortOptions.newest -> R.id.newest
        MyUtils.SortOptions.oldest -> R.id.oldest
        MyUtils.SortOptions.priceH2L -> R.id.high2Low
        MyUtils.SortOptions.priceL2H -> R.id.low2High
        else -> R.id.defaultSort
    }

    fun setSortValue(viewId: Int) = run {
        _sortByValue.value = when (viewId) {
            R.id.newest -> MyUtils.SortOptions.newest
            R.id.oldest -> MyUtils.SortOptions.oldest
            R.id.high2Low -> MyUtils.SortOptions.priceH2L
            R.id.low2High -> MyUtils.SortOptions.priceL2H
            else -> null
        }
    }

    fun add(category: Category) {
        _selectedCategory.value = _selectedCategory.value.adds(category.id)
    }

    fun remove(category: Category) {
        _selectedCategory.value = _selectedCategory.value.removes(category.id)
    }

    fun contains(category: Category): Boolean = _selectedCategory.value.contains(category.id)

    suspend fun applyFilterAndSort() {
        _productData.value = ProductWorker().filterSort(getQueryMap("", 0))?.data
    }

    suspend fun applyPriceFilter() {
        _productData.value = listOf()
        _productData.value = ProductWorker().filterMap(getQueryMap("", 0))?.data
    }
    fun addSelectedCategory(categoryId: Int) {
        _selectedCategory.value = _selectedCategory.value.toMutableList().apply {
            if (!contains(categoryId)) {
                add(categoryId)
            }
        }
    }
    fun removeSelectedCategory(categoryId: Int) {
        _selectedCategory.value = _selectedCategory.value.toMutableList().apply {
            remove(categoryId)
        }
    }
    fun containsCategory(categoryId: Int): Boolean {
        return _selectedCategory.value.contains(categoryId)
    }
    fun applyFilters() {
        viewModelScope.launch {
            // Apply category and price filters on the current search results
            val filteredByCategoryAndPrice = _searchList.value.filter { product ->
                val price = product.variants?.firstOrNull()?.price?.toInt() ?: Int.MAX_VALUE
                val isInPriceRange = price in _minPrice.value.._maxPrice.value
                val isInCategory = _selectedCategory.value.isEmpty() || _selectedCategory.value.contains(product.CategoryId)
                isInPriceRange && isInCategory
            }

            _searchList.value = filteredByCategoryAndPrice // Update the filtered list
            Log.d("SearchDebug", "Filtered by category and price: ${filteredByCategoryAndPrice.size} items found")
        }
    }

    private fun getQueryMap2(): Map<String, String> {
        val queryMap = hashMapOf<String, String>()

        // Price filter
        queryMap["price[min]"] = _minPrice.value.toString()
        queryMap["price[max]"] = _maxPrice.value.toString()

        // Categories filter (only if there are selected categories)
        if (_selectedCategory.value.isNotEmpty()) {
            queryMap["category"] = _selectedCategory.value.joinToString(",")
        }

        // Sort filter
        when (sortByValue.value) {
            MyUtils.SortOptions.newest -> queryMap["orderBy[date]"] = "desc"
            MyUtils.SortOptions.oldest -> queryMap["orderBy[date]"] = "asc"
            MyUtils.SortOptions.priceL2H -> queryMap["orderBy[price]"] = "asc"
            MyUtils.SortOptions.priceH2L -> queryMap["orderBy[price]"] = "desc"
        }

        return queryMap
    }

    private fun getQueryMap(key: String?, pageNo: Int): Map<String, String> {
        val queryMap = hashMapOf<String, String>()
        queryMap["pagination[page]"] = pageNo.toString()
        queryMap["pagination[pageSize]"] = ConstantVariable.LIST_LIMIT_HOME_PRODUCT.toString()
        if (_selectedCategory.value.isNotEmpty()) queryMap["category"] =
            _selectedCategory.value.toString()

//        if (key != "") {
        queryMap["qs"] = key ?: " "
//        }


        queryMap["price[min]"] = _minPrice.value.toString()
        queryMap["price[max]"] = _maxPrice.value.toString()

        when (sortByValue.value) {
            null -> {}
            MyUtils.SortOptions.newest -> queryMap["orderBy[date]"] = MyUtils.SortOptions.newest
            MyUtils.SortOptions.oldest -> queryMap["orderBy[date]"] = MyUtils.SortOptions.oldest
            MyUtils.SortOptions.priceL2H -> queryMap["orderBy[price]"] =
                MyUtils.SortOptions.priceL2H

            MyUtils.SortOptions.priceH2L -> queryMap["orderBy[price]"] =
                MyUtils.SortOptions.priceH2L
        }
        return queryMap
    }

    fun resetSortAndFilters() {
        _minPrice.value = 0
        _maxPrice.value = 1000000
        _selectedCategory.value = emptyList()
        _sortByValue.value = null

    }
}

private fun List<DataSearchList>.toProductList(): List<ProductListItem> {
    return this.map { dataSearchList ->
        ProductListItem(
            id = dataSearchList.id,
            slug = dataSearchList.slug,
            name = dataSearchList.name,
            description = dataSearchList.desc,
            thumbnail = dataSearchList.thumbnail.toThumbnail(),
            variants = dataSearchList.variants.toVariant(),
            createdAt = dataSearchList.createdAt,
            updatedAt = dataSearchList.updatedAt,
            CategoryId = dataSearchList.CategoryId ?: 0
        )
    }
}
