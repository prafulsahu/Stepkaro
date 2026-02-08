package com.socialsellers.stepkaro.activity.profile

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.FeaturesAdapter
import com.socialsellers.stepkaro.adapters.NewDesignPlansAdapter
import com.socialsellers.stepkaro.api.ApiInstance
import com.socialsellers.stepkaro.databinding.ActivityPlansBinding
import com.socialsellers.stepkaro.models.plan.PlanAttributes
import com.socialsellers.stepkaro.models.plan.PlansResponse
import com.socialsellers.stepkaro.models.plan_free.PlanFreeResponse
import com.socialsellers.stepkaro.models.subscription.SubscriptionOrderRes
import com.socialsellers.stepkaro.models.user.Plan
import com.socialsellers.stepkaro.models.user.UserInfoX
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.GridSpacingItemDecoration
import com.socialsellers.stepkaro.utils.HorizontalDividerItemDecoration
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.UserWorker
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch
import org.json.JSONObject

class PlansActivity : AppCompatActivity(), PaymentResultWithDataListener {

    lateinit var bind: ActivityPlansBinding
    lateinit var viewModel: PlansVM
    lateinit var loader: LinearProgressIndicator
    lateinit var adapter: NewDesignPlansAdapter
    lateinit var token: String


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivityPlansBinding.inflate(layoutInflater)
        setContentView(bind.root)

        bind.backbtn.setOnClickListener { finish() }

        viewModel = ViewModelProvider(this)[PlansVM::class.java]

        loader = bind.loader
        loader.isVisible = false

        token = DataStore(this).getUserToken()

        lifecycleScope.launchWhenStarted {
            viewModel.userInfo.collect {
                if (it == null) {
                    loader.isVisible = true
                    viewModel.getUserInfo(token)
                    loader.isVisible = false
                } else {
                    if (it.subscription == null) freeUserLayout(userInfo = it)
                    else premiumUserLayout(userInfo = it)
                }
            }
        }
        bind.plansRv.layoutManager = GridLayoutManager(this, 2)
        val spacingInPixels = resources.getDimensionPixelSize(R.dimen.plan_spacing)
        bind.plansRv.addItemDecoration(GridSpacingItemDecoration(2, spacingInPixels, false))
    }

    private fun premiumUserLayout(userInfo: UserInfoX) {
        bind.title.text = "Hey ${userInfo.name},\nyou already have one of our premium plans active."
//        val subscription = userInfo.subscription
        val subscription = null
//        val plan = subscription ?: run { toastError("Something in wrong"); return }
        run { toastError("Something in wrong"); return }
//        setPlanData(plan)
    }

    private fun buySubscription(planId: String) {
        lifecycleScope.launch {
            val loadingOrder = ProgressDialog(this@PlansActivity)
            loadingOrder.setTitle("Processing Information")
            loadingOrder.setMessage("please wait while we verify your data . .")
            loadingOrder.show()

            val subOrder = UserWorker(token).createSubscriptionOrder(planId)

            loadingOrder.dismiss()

            if (subOrder == null) {
                MyUtils.toastError(this@PlansActivity, "Error occurred while plan payment.")
                return@launch
            }

            startPayment(subOrder)
        }

    }

    private suspend fun startPayment(res: SubscriptionOrderRes) {
        val data = GlobalWorker(token).getGlobalData()
        val brand = GlobalWorker(token).getBrand()?.data
        val logo = ApiInstance.DOMAIN + brand?.favicon?.url

        if (data != null) {
            val keyID = data.data?.razorpay_key ?: "--"
            Log.d("okhttp PlansActivity", "startPayment: ${data}")
            Log.d("okhttp PlansActivity", "startPayment: ${keyID}")
            val checkout = Checkout()
            checkout.setKeyID(keyID)

            val options = JSONObject()
            options.put("name", brand?.name ?: getString(R.string.app_name))
            options.put("description", brand?.tagline ?: "")
            //You can omit the image option to fetch the image from the dashboard
            options.put("image", logo)
            options.put("theme.color", "#000000")
            options.put("currency", "INR")
            options.put("order_id", res.id)
            options.put("amount", res.amount.toString())//pass amount in currency subunits

            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 4)
            options.put("retry", retryObj)
            Log.d("okhttp PlansActivity", "startPayment: ${options}")
            val userData = viewModel.userInfo.value

            val prefill = JSONObject()
            prefill.put("email", userData?.email)
            prefill.put("phone", userData?.phone)
            options.put("prefill", prefill)
            checkout.open(this, options)

        }

    }

    private fun freeUserLayout(userInfo: UserInfoX) {

        bind.title.text = "Hey ${userInfo.name},\nBecome a Premium Member now."

        lifecycleScope.launchWhenStarted {
            viewModel.planFree.collect {
                if (it == null) {
                    loader.isVisible = true
                    bind.freeLayout.hide()
                    viewModel.getFreePlan()
                    bind.freeLayout.show()
                    loader.isVisible = false
                } else {
                    setFreeData(it)
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.planList.collect {
                if (it == null) {
                    bind.plansRv.adapter = null
                    loader.isVisible = true
                    viewModel.getPlans()
                    loader.isVisible = false
                } else {
                    setPlansList(data = it)
                }
            }
        }


    }

    private fun setPlansList(data: PlansResponse) {
        if (data.data.isNullOrEmpty()) {
            bind.plansRv.adapter = null
        } else {
            bind.plansRv.adapter =
                NewDesignPlansAdapter(data = data.data, context = this, action = ::buySubscription)
        }
    }

    private fun setFreeData(data: PlanFreeResponse) {
        val item = data.data
        bind.name.text = item?.name ?: "Free"
        var urls = data.data?.thumbnail?.data?.attributes?.url
        if (urls.isNullOrEmpty()) urls = null
        urls
            ?.let { url ->
                val image = url
                Picasso.get()
                    .load(image)
                    .into(bind.planImg)
                bind.planImg.scaleType = ImageView.ScaleType.CENTER_INSIDE
            }
            ?: run {
                bind.planImg.setImageResource(R.drawable.ic_launcher_foreground)
                bind.planImg.scaleType = ImageView.ScaleType.FIT_CENTER
            }

        data.data?.let { setFeaturesRecyclerView(it) }
    }

    private fun setFeaturesRecyclerView(data: PlanAttributes) {
        bind.userPlanFeatures.apply {
            layoutManager =
                LinearLayoutManager(this@PlansActivity, LinearLayoutManager.VERTICAL, false)
            adapter = (FeaturesAdapter(data, null))
            clearItemDecorations()
            addItemDecoration(
                HorizontalDividerItemDecoration(
                    context, R.color.divider, R.dimen.divider_height,
                    showAtTop = true, showAtBottom = false
                )
            )
        }
    }

    private fun setPlanData(plan: Plan) {
        bind.name.text = plan.name
        val image = plan.thumbnail.url.addImageBaseUrl()
        Picasso.get()
            .load(image)
            .into(bind.planImg)
        setFeaturesRecyclerView(plan.toPlanItem())
        bind.planImg.layoutParams = bind.planImg.layoutParams.apply {
            width = FrameLayout.LayoutParams.MATCH_PARENT
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        lifecycleScope.launch {

            if (paymentData == null) {
                MyUtils.toastError(this@PlansActivity, "Payment Data is Invalid")
                return@launch
            }

            val verifyRes = UserWorker(token).verifySubscriptionOrder(
                paymentData.paymentId,
                paymentData.orderId,
                paymentData.signature
            )
            if (verifyRes) {

                viewModel.refreshPage()

                MyUtils.alert(
                    this@PlansActivity,
                    "Success",
                    "Payment Verification successfully completed.",
                    null
                )

            } else {
                MyUtils.alert(
                    this@PlansActivity,
                    "Payment Verification Error",
                    "Failed to verify your order.",
                    null
                )
            }
        }
    }


    override fun onPaymentError(errorCode: Int, response: String?, paymentData: PaymentData?) {

        val errorMSG = when (errorCode) {
            Checkout.NETWORK_ERROR -> {
                "There was a network error or loss of internet connectivity."
            }

            Checkout.INVALID_OPTIONS -> {
                "There was an issue with options passed."
            }

            Checkout.PAYMENT_CANCELED -> {
                "It seems you canceled the payment."
            }

            Checkout.TLS_ERROR -> {
                "The device does not support TLS v1.1 or TLS v1.2."
            }

            else -> {
                "Unknown Error Occurred."
            }
        }
        Log.d("okhttp PlansActivity", "onPaymentError: ${response}")
        Log.d("okhttp PlansActivity", "onPaymentError: ${paymentData?.data}")
        MyUtils.toastError(this, "Payment Failed: $errorMSG")
    }


}

