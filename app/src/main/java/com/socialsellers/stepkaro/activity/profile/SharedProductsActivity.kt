package com.socialsellers.stepkaro.activity.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.databinding.ActivitySharedProductsBinding
import com.socialsellers.stepkaro.models.product.all.ProductListItem
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SharedProductsActivity : AppCompatActivity() {

    lateinit var bind: ActivitySharedProductsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivitySharedProductsBinding.inflate(layoutInflater)
        setContentView(bind.root)

        setNoData()
        bind.backBtn.setOnClickListener { finish() }
        val data = listOf<ProductListItem>()
        bind.refreshBtn.setOnClickListener {
            lifecycleScope.launch {
                setLoading()
                delay(2000)
            }
        }
    }

    private fun setLoading() {
        bind.nothingLayout.hide()
        bind.swiper.show()
        bind.swiper.isRefreshing = true
    }

    private fun setNoData() {
        bind.nothingLayout.show()
        bind.swiper.hide()
    }

    private fun setData() {
        bind.nothingLayout.hide()
        bind.swiper.show()
    }


}