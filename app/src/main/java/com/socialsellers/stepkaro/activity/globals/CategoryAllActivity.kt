package com.socialsellers.stepkaro.activity.globals

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.adapters.category.CategoryAllAdapter
import com.socialsellers.stepkaro.databinding.ActivityCategoryAllBinding
import com.socialsellers.stepkaro.models.category.list.Category
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.textChanges
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CategoryAllActivity : AppCompatActivity() {

    private lateinit var bind: ActivityCategoryAllBinding
    private val viewModel: CategoryAllVM by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityCategoryAllBinding.inflate(layoutInflater)
        supportActionBar?.hide()
        setContentView(bind.root)
        bind.backbtn.setOnClickListener { finish() }
        bind.searchET.isEnabled = false
        bind.searchET.textChanges().debounce(300)
            .onEach { viewModel.searchCategory(it.toString().trim()) }.launchIn(lifecycleScope)

        lifecycleScope.launchWhenStarted {
            viewModel.categoryList.collect {
                if (it == null) {
                    bind.loading.isVisible = true
                    viewModel.getCategories()
                }else
                    setData(it.data)
            }
        }

        lifecycleScope.launch {
            viewModel.searchList.collect {
                if (it.isNullOrEmpty()) setData(emptyList())
                else setData(it)
            }
        }

    }

    private suspend fun setData(categoryList: List<Category>) {
        bind.searchET.isEnabled = true
        bind.txtNoCategories.hide()
//        if (categoryList.isEmpty())
//            bind.txtNoCategories.apply { setText(R.string.category_not_found) }.show()
        bind.categoryAllRV.adapter = CategoryAllAdapter(categoryList, this@CategoryAllActivity)
        delay(1000)
        bind.loading.isVisible = false
    }

}