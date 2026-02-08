package com.socialsellers.stepkaro.activity.profile

import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialsellers.stepkaro.adapters.TransactionAdapter
import com.socialsellers.stepkaro.databinding.ActivityTransactionsBinding
import com.socialsellers.stepkaro.models.transactions.TransactionsData
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TransactionsActivity : AppCompatActivity() {

    lateinit var bind: ActivityTransactionsBinding
    private val viewModel: TransactionsVM by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivityTransactionsBinding.inflate(layoutInflater)
        supportActionBar?.hide()
        setContentView(bind.root)

        bind.backbtn.setOnClickListener { finish() }

        bind.swiper.setOnRefreshListener {
            lifecycleScope.launch {
                bind.swiper.isRefreshing = true
                viewModel.getTxnList(DataStore(this@TransactionsActivity).getUserToken())
                bind.swiper.isRefreshing = false
            }
        }


        val token = DataStore(this).getUserToken()

        lifecycleScope.launch {
            viewModel.txnList.collectLatest {
                Log.d("TRANSACTION_ACTIVITY", "onCreate: $it")
                if (it == null) {
                    bind.swiper.isRefreshing = true
                    viewModel.getTxnList(token)
                    bind.swiper.isRefreshing = false
                } else {
                    setTxn(data = it)
                }
            }
        }


    }

    private fun setTxn(data: List<TransactionsData>) {
        Log.d("TransactionActivity", "setTxn: $data")
        if (data.isEmpty()) {
            bind.apply {
                emptyLayout.show()
                txRv.hide()
            }
        } else {
            bind.apply {
                emptyLayout.hide()
                txRv.show()
                txRv.layoutManager = LinearLayoutManager(this@TransactionsActivity)
                txRv.adapter = TransactionAdapter(data)
            }
        }
    }
}