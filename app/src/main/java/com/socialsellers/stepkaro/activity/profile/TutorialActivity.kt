package com.socialsellers.stepkaro.activity.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.socialsellers.stepkaro.adapters.TutorialAdapter
import com.socialsellers.stepkaro.databinding.ActivityTutorialBinding
import com.socialsellers.stepkaro.utils.DataStore

class TutorialActivity : AppCompatActivity() {

    private lateinit var bind: ActivityTutorialBinding
    private lateinit var adapter: TutorialAdapter
    private lateinit var viewModel: TutorialVM
    private lateinit var tutorialRv: RecyclerView
    private lateinit var swiper: SwipeRefreshLayout
    lateinit var token: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(bind.root)

        token = DataStore(this).getUserToken()

        viewModel = ViewModelProvider(this)[TutorialVM::class.java]

        swiper = bind.swiper
        tutorialRv =bind.tutorialRv

        bind.backBtn.setOnClickListener { finish() }



        lifecycleScope.launchWhenStarted {
            viewModel.tutorialList.collect {
                if (it.isEmpty()) {
                    swiper.isRefreshing = true
                    viewModel.getTutorials(token)
                    swiper.isRefreshing = false
                } else {
                    adapter = TutorialAdapter(it, this@TutorialActivity)
                    tutorialRv.adapter = adapter
                }
            }
        }

        swiper.setOnRefreshListener{
            viewModel.refreshList()
        }



    }
}