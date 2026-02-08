package com.socialsellers.stepkaro.activity.globals

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Selections
import com.socialsellers.stepkaro.ShareProductsFragment2
import com.socialsellers.stepkaro.adapters.product.ProductAdapter
import com.socialsellers.stepkaro.databinding.ActivityCollectionStaticBinding
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import kotlinx.coroutines.launch

class CollectionStaticActivity : AppCompatActivity() {

    lateinit var bind: ActivityCollectionStaticBinding
    private lateinit var viewModel: CollectionVM

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        bind = ActivityCollectionStaticBinding.inflate(layoutInflater)
        setContentView(bind.root)

        viewModel = ViewModelProvider(this)[CollectionVM::class.java]
        val rv = bind.collectionRv


        val collectionId = Selections.selectedCollectionID
        if (collectionId == null) {
            finish()
            return
        }

        lifecycleScope.launchWhenStarted {
            bind.swiperCollection.isRefreshing = true
            viewModel.getOneStaticCollection(collectionId)
            bind.swiperCollection.isRefreshing = false
            viewModel.collectionStaticList.collect {
                if (it != null) {
                    bind.tagText.text = "${it.tag} Collection"
                    if (!it.products.isNullOrEmpty()) {
                        bind.swiperCollection.isRefreshing = true
                        val adapter = ProductAdapter(
                            it.products,
                            this@CollectionStaticActivity, lifecycleScope = lifecycleScope
                        )
                        rv.layoutManager = MyUtils.getProductLayoutManager(this@CollectionStaticActivity)
                        rv.adapter = adapter

                        val fragment = ShareProductsFragment2(adapter)
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.shareFragment, fragment)
                            .commit();

                        bind.swiperCollection.isRefreshing = false
                        bind.collectionRv.show()
                        bind.txtNoProduct.hide()
                    }else{
                        bind.collectionRv.hide()
                        bind.txtNoProduct.show()
                    }
                } else {
                    bind.collectionRv.hide()
                    bind.txtNoProduct.show()
                }
            }
        }


        bind.swiperCollection.setOnRefreshListener {
            lifecycleScope.launch {
                viewModel.getOneStaticCollection(collectionId)
                bind.swiperCollection.isRefreshing = false
            }
        }

        bind.backBtn.setOnClickListener {
            finish()
        }

    }
}