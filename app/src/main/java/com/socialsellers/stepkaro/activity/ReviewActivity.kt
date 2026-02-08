package com.socialsellers.stepkaro.activity

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.ReviewAdapter
import com.socialsellers.stepkaro.databinding.ActivityReviewBinding
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.getScreenWidth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReviewActivity : AppCompatActivity() {
    private lateinit var bind: ActivityReviewBinding
    private val viewmodel: ProductInfoVM by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityReviewBinding.inflate(layoutInflater)
        setContentView(bind.root)
        val pid = intent.getStringExtra("pid")
        val name = intent.getStringExtra("name")
        val url = intent.getStringExtra("url")
        val rating = intent.getStringExtra("rating") ?: "0.0"
        if (name != null) bind.productName.text = name
        if (url != null) {
            Glide.with(this).load(url)
                .placeholder(R.drawable.svg_loading_text)
                .error(R.drawable.broken_image)
                .into(bind.productImage)
        }
        if (pid == null) finish()
        else {
            bind.backBtn.setOnClickListener { finish() }
            lifecycleScope.launch {
                viewmodel.getProductReview(
                    pid.toInt(), DataStore(this@ReviewActivity).getUserToken()
                )
                viewmodel.reviewList.collectLatest {
                    if (it?.data != null) {
                        bind.ratingCountText.text = "$rating(${it.data.size} reviews)"
                        bind.reviewRv.layoutManager =
                            LinearLayoutManager(this@ReviewActivity, RecyclerView.VERTICAL, false)
                        bind.reviewRv.adapter = ReviewAdapter(
                            it.data,
                            this@ReviewActivity
                        ) { reviewCardBinding, position ->
                            reviewCardBinding.reviewContent.maxLines = 1
                            val lp =
                                reviewCardBinding.root.layoutParams as ViewGroup.MarginLayoutParams
                            lp.width = getScreenWidth(this@ReviewActivity)
                            lp.setMargins(0, 0, 0, 20)
                            reviewCardBinding.root.layoutParams = lp
                        }
                    }
                }
            }
        }


    }
}