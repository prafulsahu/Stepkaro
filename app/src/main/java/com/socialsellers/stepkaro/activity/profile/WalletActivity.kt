
package com.socialsellers.stepkaro.activity.profile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.adapters.WalletAdapter
import com.socialsellers.stepkaro.databinding.ActivityWalletBinding
import com.socialsellers.stepkaro.models.transactions.TransactionsData
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.toastInfo
import kotlinx.coroutines.launch

class WalletActivity : AppCompatActivity() {

    lateinit var bind: ActivityWalletBinding
    lateinit var viewModel: WalletVM
    lateinit var token: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(bind.root)

        viewModel = ViewModelProvider(this)[WalletVM::class.java]
        token = DataStore(this).getUserToken()

        bind.backbtn.setOnClickListener { finish() }

        bind.swiper.isVisible = true
        bind.emptyLayout.isVisible = false
        lifecycleScope.launch {
            viewModel.userInfo.collect {
                if (it != null) {
                    setInfo(it)
                }
            }
        }
        lifecycleScope.launch {
            bind.swiper.isRefreshing = true
            viewModel.getWalletInfo(token)
            bind.swiper.isRefreshing = false
            viewModel.walletInfo.collect {
                if (it == null) {
                    bind.swiper.isRefreshing = true
                    viewModel.getWalletInfo(token)
                    bind.swiper.isRefreshing = false
                } else if (it.isEmpty()) {
                    bind.swiper.isVisible = false
                    bind.emptyLayout.isVisible = true
                } else {
                    setData(it)
                }
            }
        }
        bind.swiper.setOnRefreshListener {
            bind.swiper.isRefreshing = false
        }
    }


    private fun setInfo(userInfo: UserInfoX) {
        Temp.userInfoGlobal = userInfo
        bind.walletText.text = "Your Earnings: "
        bind.walletBalance.text = "₹ ${userInfo.wallet_balance}"

        bind.withdrawBtn.setOnClickListener {

            if (viewModel.globalInfo.value != null) {
                if (userInfo.wallet_balance >= (viewModel.globalInfo.value?.data?.withdrawLimit
                        ?: 1000.0)
                )
                    startActivity(Intent(this, WithdrawActivity::class.java))
                else toastInfo("Not enough balance to withdraw")
            } else MyUtils.toastError(this, "Something went wrong try again after sometime.")
        }
    }

    private fun setData(data: List<TransactionsData>) {
        bind.walletRv.adapter = WalletAdapter(data = data, context = this)
        bind.swiper.isVisible = true
        bind.swiper.isRefreshing = false
        bind.emptyLayout.isVisible = false
    }
}