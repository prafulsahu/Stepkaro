package com.socialsellers.stepkaro.activity.profile

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.databinding.ActivityWithdrawBinding
import com.socialsellers.stepkaro.models.user.UserInfo
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.workers.UserWorker
import kotlinx.coroutines.launch

class WithdrawActivity : AppCompatActivity() {

    lateinit var bind: ActivityWithdrawBinding
    lateinit var token: String
    lateinit var loading: LinearProgressIndicator
    lateinit var viewModel: WithdrawVM
    lateinit var scrollView: ScrollView
    lateinit var bankLayout: LinearLayout
    lateinit var upiLayout: LinearLayout
    lateinit var paymentRG: RadioGroup


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivityWithdrawBinding.inflate(layoutInflater)
        setContentView(bind.root)

        bind.backbtn.setOnClickListener { finish() }

        viewModel = ViewModelProvider(this)[WithdrawVM::class.java]

        token = DataStore(this).getUserToken()

        scrollView = bind.scrollView
        paymentRG = bind.paymentRG
        bankLayout = bind.formBank
        upiLayout = bind.formUPI
        loading = bind.loading

        scrollView.isVisible = false
        loading.isVisible = false
        bankLayout.isVisible = false
        upiLayout.isVisible = false

        lifecycleScope.launchWhenStarted {
            viewModel.userInfo.collect {
                if (it == null) {
                    loading.isVisible = true
                    viewModel.getWalletInfo(token)
                    loading.isVisible = false
                } else {
                    setData(it)
                    scrollView.isVisible = true
                }
            }
        }

        paymentRG.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.upiRB -> {
                    bankLayout.isVisible = false
                    upiLayout.isVisible = true
                }

                R.id.bankRB -> {
                    bankLayout.isVisible = true
                    upiLayout.isVisible = false
                }

                else -> {
                    bankLayout.isVisible = false
                    upiLayout.isVisible = false
                }
            }
        }


        bind.sendUPI.setOnClickListener {
            val isValid = checkUpiValidation()

            if (isValid) {
                //Call API
                lifecycleScope.launch {
                    val result = UserWorker(token).withdrawUpi(bind.upiET.text.toString())
                    if (result) {
                        MyUtils.toastSuccess(
                            this@WithdrawActivity,
                            "Withdrawal has been processed."
                        )
                    } else {
                        MyUtils.toastError(this@WithdrawActivity, "Withdrawal processing failed.")
                    }
                }
            }

        }

    }

    private fun checkUpiValidation(): Boolean {

        val upi = bind.upiET
        val upiL = bind.upiL

        var isValid: Boolean
        upiL.error = null

        if (upi.text.isNullOrEmpty()) {
            isValid = false
            upiL.error = "This Can not be empty."
        } else if (!upi.text.toString().contains('@')) {
            isValid = false
            upiL.error = "Invalid Upi Address"
        } else if (upi.text.toString().length < 6) {
            isValid = false
            upiL.error = "Invalid Upi Address"
        } else {
            isValid = true
            upiL.error = null
        }
        return isValid
    }

    private fun setData(userInfo: UserInfo) {

        bind.balance.text = "₹ ${userInfo.wallet_balance}"

        val charges = if (userInfo.wallet_balance <= 1000.00) {
            1.5
        } else if (userInfo.wallet_balance <= 25000.00) {
            3.0
        } else {
            7.0
        }

        bind.charges.text = "(-) ₹ $charges"

        val sum = userInfo.wallet_balance - charges
        bind.sum.text = "₹ $sum"

    }
}