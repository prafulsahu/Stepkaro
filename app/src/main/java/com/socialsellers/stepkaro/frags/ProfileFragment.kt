package com.socialsellers.stepkaro.frags

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.whenStarted
import com.socialsellers.stepkaro.MainActivity
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.activity.BookedProductActivity
import com.socialsellers.stepkaro.activity.TermsActivity
import com.socialsellers.stepkaro.activity.profile.AddressActivity
import com.socialsellers.stepkaro.activity.profile.BankDetailsActivity
import com.socialsellers.stepkaro.activity.profile.MyEnquiresActivity
import com.socialsellers.stepkaro.activity.profile.OrdersActivity
import com.socialsellers.stepkaro.activity.profile.OrdersVM
import com.socialsellers.stepkaro.activity.profile.PlansActivity
import com.socialsellers.stepkaro.activity.profile.ProfileInfoActivity
import com.socialsellers.stepkaro.activity.profile.ReturnRequestListActivity
import com.socialsellers.stepkaro.activity.profile.SharedProductsActivity
import com.socialsellers.stepkaro.activity.profile.TransactionsActivity
import com.socialsellers.stepkaro.activity.profile.TutorialActivity
import com.socialsellers.stepkaro.activity.profile.WalletActivity
import com.socialsellers.stepkaro.activity.profile.WalletVM
import com.socialsellers.stepkaro.activity.profile.WithdrawVM
import com.socialsellers.stepkaro.adapters.StatsAdapter
import com.socialsellers.stepkaro.databinding.FragmentProfileBinding
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyLoader
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.addImageBaseUrl
import com.socialsellers.stepkaro.utils.hideKeyboard
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.toastInfo
import com.squareup.picasso.Callback
import com.squareup.picasso.Picasso
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    lateinit var bind: FragmentProfileBinding
    lateinit var viewModel: ProfileVM
    lateinit var ordersVM: OrdersVM
    lateinit var viewModelWalletVM: WalletVM
    private lateinit var token: String

    var walletBalance: String = "0.0"
    var orderCount : Int =0


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        bind = FragmentProfileBinding.inflate(layoutInflater, container, false)
        return bind.root
    }

    override fun onResume() {
        super.onResume()

        lifecycleScope.launch {
            viewModelWalletVM.getWalletInfo(token)
            viewModelWalletVM.userInfo.collect {
                if (it != null) {
                    Temp.userInfoGlobal = it
                    walletBalance = it.wallet_balance.toString()

                    val statsList = listOf(
//                    MyUtils.StatProfile("Wallet", walletAmount.toString(), MyUtils.StatsType.EARNING),
                        MyUtils.StatProfile("Wallet", walletBalance, MyUtils.StatsType.EARNING),
                        MyUtils.StatProfile("Orders", orderCount.toString(), MyUtils.StatsType.ORDER)
                    )
                    Log.d("StatsAdapterData", statsList.toString())
                    bind.statsRv.adapter = StatsAdapter(requireContext(), statsList)
                    bind.statsRv.show()
                } else {
                    viewModelWalletVM.getWalletInfo(token)
                }
            }
        }

        lifecycleScope.launch {
            ordersVM.getStoreUsers(token, 1, 20)
            ordersVM.storeUsers.collect { orderResponse ->

                val orders = orderResponse?.data.orEmpty()

                val totalOrders = orders
                    .filter { it.status != "PAYMENT_INITIATED" } // ❌ exclude
                    .groupBy { it.OrderId }                       // ✅ group by order
                    .size                                         // 🔢 count orders

                orderCount = totalOrders
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireContext().hideKeyboard(bind.root)
        token = DataStore(requireContext()).getUserToken()
        viewModel = ViewModelProvider(requireActivity())[ProfileVM::class.java]
        ordersVM = ViewModelProvider(requireActivity())[OrdersVM::class.java]
        viewModelWalletVM = ViewModelProvider(this)[WalletVM::class.java]

        bind.loading.isVisible = false
        bind.statsRv.isVisible = false
        val storeData = Temp.storeSettings?.data

        bind.walletBalanceCard.isVisible = storeData?.is_wallet_enabled ?: false
        bind.walletCard.isVisible = storeData?.is_wallet_enabled ?: false
        bind.orderCard.isVisible = true
//        bind.bankDetailsCard.show()
        bind.enquireCard.isVisible = false
        bind.returnRequestCard.hide()
//        bind.plansCard.show()


        bind.statsRv.show()





//        if (storeData?.store_type
//                .equals(com.socialsellers.ssa.Constants.StoreMode.WHATSAPP.value, true)
//        ) {
//            bind.orderCard.isVisible = false
//            bind.returnRequestCard.isVisible = false
//            bind.enquireCard.isVisible = false
//        } else if (storeData?.store_type
//                .equals(com.socialsellers.ssa.Constants.StoreMode.B2B.value, true)
//        ) {
//            bind.orderCard.isVisible = false
//            bind.returnRequestCard.isVisible = false
//        } else if (storeData?.store_type.equals(
//                com.socialsellers.ssa.Constants.StoreMode.ECOM.value,
//                true
//            )
//        ) {
//            bind.orderCard.isVisible = true
//            bind.bankDetailsCard.hide()
//            bind.enquireCard.isVisible = false
//            bind.returnRequestCard.hide()
//            bind.plansCard.hide()
//        } else if (storeData?.store_type
//                .equals(
//                    com.socialsellers.ssa.Constants.StoreMode.RESELLER_ECOM.value,
//                    true
//                )
//        ) {
//            bind.statsRv.isVisible = true
//
//            lifecycleScope.launchWhenStarted {
//                viewModel.statsData.collect {
//                    if (it == null) {
//                        bind.loading.isVisible = true
//                        viewModel.getStats(requireContext(), token)
//                        bind.loading.isVisible = false
//                    } else {
//                        bind.statsRv.adapter = StatsAdapter(
//                            listOf(
//                                MyUtils.StatProfile("Turnover", it.totalTurnOver),
//                                MyUtils.StatProfile("Profit", it.totalProfit),
//                                MyUtils.StatProfile("On Hold", it.onHold),
//                                MyUtils.StatProfile("Orders", it.totalOrders),
//                                MyUtils.StatProfile("Cod Orders", it.codOrders),
//                                MyUtils.StatProfile("Prepaid Orders", it.prepaidOrders),
//                            )
//                        )
//                    }
//                }
//            }
//        } else {
//            bind.orderCard.isVisible = false
//            bind.returnRequestCard.isVisible = false
//            bind.enquireCard.isVisible = false
//        }


        bind.termsCard.setOnClickListener {
            lifecycleScope.launch {
                viewLifecycleOwner.lifecycle.whenStarted {
                    viewModel.fetchTermsAndConditions(requireContext())
                    viewModel.termsData.firstOrNull()?.let { termsText ->
                        val intent = Intent(requireContext(), TermsActivity::class.java).apply {
                            putExtra("TERMS_TEXT", termsText)
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK

                        }
                        startActivity(intent)
                    }
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.userData.collect {
                if (it == null) {
                    bind.loading.isVisible = true
                    viewModel.getUser(requireContext(), token)
                    bind.loading.isVisible = false
                } else {
                    bind.userName.text = it.name
                    bind.userEmail.text = it.email
                    bind.userPhone.text = it.phone
                    val avatar = it.avatar?.url?.addImageBaseUrl()
                    Log.d("okhttp ProfileFragment", "onViewCreated:avatar  =  ${avatar}")
                    Picasso.get().load(avatar).into(bind.profileImage, object : Callback {
                        override fun onSuccess() {
                            bind.profileImage.show()
                            bind.profileImage.scaleType = ImageView.ScaleType.CENTER_CROP
                            bind.initialAvatar.hide()
                        }

                        override fun onError(p0: Exception?) {
                            it.name?.let { name ->
                                bind.profileImage.hide()
                                bind.initialAvatar.show()
                                bind.initialAvatar.text = name[0].toString().uppercase()
                            } ?: run {
                                bind.profileImage.show()
                                bind.initialAvatar.hide()
                                bind.profileImage.setImageResource(R.drawable.broken_image)
                            }
                            bind.profileImage.scaleType = ImageView.ScaleType.FIT_XY
                        }

                    })
                    bind.initialAvatar.text = it.name?.get(0)?.toString()
                    bind.walletBalance.text = "₹ ${it.wallet_balance}"

                }
            }
        }

        if (bind.bankDetailsCard.isVisible) bind.bankDetailsCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), BankDetailsActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }
        if (bind.profileInfoCard.isVisible) bind.profileInfoCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), ProfileInfoActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }
        if (bind.addressCard.isVisible) bind.addressCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), AddressActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.orderCard.isVisible) bind.orderCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), OrdersActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.returnRequestCard.isVisible) bind.returnRequestCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), ReturnRequestListActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.enquireCard.isVisible) bind.enquireCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), MyEnquiresActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }
        if (bind.tutorialSection.isVisible) bind.tutorialSection.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), TutorialActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.plansCard.isVisible) bind.plansCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), PlansActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.walletCard.isVisible) bind.walletCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), WalletActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }
        if (bind.transactionCard.isVisible) bind.transactionCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), TransactionsActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.sharedProductsCard.isVisible) bind.sharedProductsCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), SharedProductsActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.appInfoCard.isVisible) bind.appInfoCard.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), SharedProductsActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        if (bind.logoutCard.isVisible) bind.logoutCard.setOnClickListener {
            MyUtils.showDialog(
                requireContext(), "Logout", "Do you really want to logout.", ::logoutAction
            )
        }

        if (bind.bookedProduct.isVisible) bind.bookedProduct.setOnClickListener {
            if (requireContext().isNetworkAvailable()) startActivity(
                Intent(
                    requireContext(), BookedProductActivity::class.java
                )
            )
            else MyUtils.toastInfo(requireContext(), getString(R.string.check_network))
        }

        val userToken = "$token"
        Log.d("TOKEN_CHECK", "Token: $token")
        lifecycleScope.launch {
            val loader = MyLoader()
            loader.init(requireContext())
            bind.loading.isVisible = true
            try {
                ordersVM.getStoreUsers(userToken, 1, 20)
            } catch (e: Exception) {
                MyUtils.toastInfo(requireContext(), "Failed to load orders")
            }
            bind.loading.isVisible = false
            Log.d("TOKEN_CHECK", "Token: $token")
        }

        lifecycleScope.launchWhenStarted {
            ordersVM.storeUsers.collect { orderResponse ->
                val orderCount = orderResponse?.meta?.pagination?.total ?: 0
//                val walletAmount = Temp.userInfoGlobal?.wallet_balance ?: "0.0"

//                val statsList = listOf(
////                    MyUtils.StatProfile("Wallet", walletAmount.toString(), MyUtils.StatsType.EARNING),
//                    MyUtils.StatProfile("Wallet", walletBalance, MyUtils.StatsType.EARNING),
//                    MyUtils.StatProfile("Orders", orderCount.toString(), MyUtils.StatsType.ORDER)
//                )
//                Log.d("StatsAdapterData", statsList.toString())
//                bind.statsRv.adapter = StatsAdapter(requireContext(), statsList)
//                bind.statsRv.show()
            }
        }

    }

    private fun logoutAction() {
        requireContext().toastInfo("Please Restart App")


        val res =
            DataStore(requireContext()).deleteStorage()

        if (res) {
            val context = requireContext()
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            Temp._isLoginCompleted.value = false
            startActivity(intent)
            requireActivity().finish()
        } else {
            MyUtils.toastError(requireContext(), "Some Error Occurred")
        }
    }


}