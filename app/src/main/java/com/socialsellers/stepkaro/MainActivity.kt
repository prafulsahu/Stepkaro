package com.socialsellers.stepkaro

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.razorpay.Checkout
import com.rommansabbir.animationx.AnimationX
import com.rommansabbir.animationx.Zoom
import com.socialsellers.stepkaro.activity.HomeActivity
import com.socialsellers.stepkaro.activity.WalkthroughActivity
import com.socialsellers.stepkaro.activity.globals.BanActivity
import com.socialsellers.stepkaro.databinding.ActivityMainBinding
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.isNetworkAvailable
import com.socialsellers.stepkaro.utils.toastError
import com.socialsellers.stepkaro.workers.AuthWorker
import com.socialsellers.stepkaro.workers.GlobalWorker
import com.socialsellers.stepkaro.workers.StoreSettingWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : AppCompatActivity() {
    enum class LOADED {
        BRAND_INFO_LOADED, SETTINGS_LOADED, GLOBAL_DATA_LOADED
    }

    var gData: Int? = null
//    var gData: GlobalBrand? = null


    private var onWork: Boolean = false
    val loadedList = mutableListOf<LOADED>()
    lateinit var bind: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        bind = ActivityMainBinding.inflate(layoutInflater)
        setContentView(bind.root)

        Temp.token = DataStore(this).getUserToken()

        if (isNetworkAvailable()) {
            Checkout.preload(this@MainActivity)
            bind.mainLoading.isVisible = true
            lifecycleScope.launch {
                gData = 1
                Temp.globalData = GlobalWorker().getGlobalData()
                Temp.brandInfo = GlobalWorker().getBrand()
                if (Temp.brandInfo == null) {
                    bind.maintenanceLayout.isVisible = true
                    bind.mainLoading.isVisible = false
                    return@launch
                } else {
                    bind.brandInfoLayout.isVisible = true
                    /*if (gData.data.attributes.homescreen_logo?.data?.attributes?.url.isNullOrEmpty()) {
                        bind.brandName.text = gData.data.attributes.name
                        bind.mainLogo.isVisible = false
                          startNewActivity()
                    } else {*/
                    bind.brandName.isVisible = false
                    bind.logoImg.show()
                    /*bind.logoImg.imageTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this@MainActivity as Context, R.color.client_color)
                )*/ // to set tint as per client needs
                    val inDownAnimationSet =
                        Zoom.`in`(bind.mainLogo, AnimationX().getNewAnimatorSet())
                    AnimationX().setDuration(500)
                        .setAnimation(inDownAnimationSet)
                        .start()
//                    }
//                    lifecycleScope.launch {
//                        delay(800)
//                        bind.tagLine.text = gData?.data?.tagline ?: "The silver shines..."
//                    }
                }
                checkAllLoaded(LOADED.BRAND_INFO_LOADED)
            }
            lifecycleScope.launch {
                val brandInfo = withContext(Dispatchers.IO) {
                    GlobalWorker().getBrand()
                }
                Temp.brandInfo = brandInfo
                val logoUrl = brandInfo?.data?.logo_dark?.url

                if (!logoUrl.isNullOrEmpty()) {
                    bind.logoImg.isVisible = true
                    bind.brandInfoLayout.isVisible = true  // Ensure parent layout is visible
                    Glide.with(this@MainActivity)
                        .load(logoUrl)
                        .into(bind.logoImg)


                    val inDownAnimationSet =
                        Zoom.`in`(bind.mainLogo, AnimationX().getNewAnimatorSet())
                    AnimationX().setDuration(500)
                        .setAnimation(inDownAnimationSet)
                        .start()
                } else {
                    bind.logoImg.visibility = View.GONE
                    bind.brandName.visibility = View.VISIBLE
                    bind.brandName.text = brandInfo?.data?.name ?: "Brand Name"
                }
            }


            lifecycleScope.launch {
                Temp.storeSettings = StoreSettingWorker().get()
                checkAllLoaded(LOADED.SETTINGS_LOADED)
            }
            lifecycleScope.launch {
                Temp.globalData = GlobalWorker().getGlobalData()
                checkAllLoaded(LOADED.GLOBAL_DATA_LOADED)
            }
        } else {
            toastError(getString(R.string.check_network))
        }
    }

    private suspend fun checkAllLoaded(loaded: LOADED) {
        if (onWork) {
            while (onWork) delay(100)
        }
        onWork = true
        loadedList.add(loaded) // simple element adddition to list
        if (loadedList.size == LOADED.values().size) {
            startNewActivity()
        }
        onWork = false
    }


    private fun startNewActivity() {
        if (Temp.brandInfo == null) {
            bind.maintenanceLayout.isVisible = true
            bind.mainLoading.isVisible = false
            return
        }
        lifecycleScope.launch {
            delay(500)
            val userData = DataStore(this@MainActivity).getUserData()
//            bind.mainLoading.isVisible = false

            if (userData.jwt == null)
                startActivity(
                    Intent(
                        this@MainActivity,
                        WalkthroughActivity::class.java
                    )
                )
            else {
                //Get Info
                val res =
                    AuthWorker(this@MainActivity).getUserServer("Bearer " + userData.jwt)
                if (res) {
                    //Check Store
                    val userDatum = DataStore(this@MainActivity).getUserData()

                    if (userDatum.blocked == true)
                        startActivity(
                            Intent(
                                this@MainActivity,
                                BanActivity::class.java
                            )
                        )
                    else {
                        /*val brandVerification =
                            DataStore(applicationContext).isBrandUpdated()*/
                        startActivity(
                            /*if (brandVerification)*/
                            Intent(this@MainActivity, HomeActivity::class.java)
                            /*else Intent(this@MainActivity,VerifyBrandInfoActivity::class.java)*/
                        )
                    }
                } else
                    startActivity(
                        Intent(
                            this@MainActivity,
                            WalkthroughActivity::class.java
                        )
                    )
            }
            finish()
        }
    }
}


