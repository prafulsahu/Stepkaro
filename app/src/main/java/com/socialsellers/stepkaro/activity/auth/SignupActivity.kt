package com.socialsellers.stepkaro.activity.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.socialsellers.stepkaro.databinding.ActivitySignupBinding
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.workers.AuthWorker
import kotlinx.coroutines.launch
import java.util.regex.Pattern


class SignupActivity : AppCompatActivity() {

    private lateinit var bind: ActivitySignupBinding

    private lateinit var email: TextInputEditText
    private lateinit var pass: TextInputEditText
    private lateinit var phone: TextInputEditText
    private lateinit var name: TextInputEditText
    private lateinit var state: TextInputEditText
    private lateinit var city: TextInputEditText

    private lateinit var emailLT: TextInputLayout
    private lateinit var passLT: TextInputLayout
    private lateinit var phoneLT: TextInputLayout
    private lateinit var nameLT: TextInputLayout
    private lateinit var stateLT: TextInputLayout
    private lateinit var cityLT: TextInputLayout

    private lateinit var submit: Button
    private lateinit var loading: ProgressBar
    private lateinit var back: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(bind.root)
        supportActionBar?.hide()

        email = bind.emailET
        pass = bind.passET
        phone = bind.phoneET
        name = bind.nameET
        state = bind.stateET
        city = bind.cityET

        emailLT = bind.emailLT
        passLT = bind.passLT
        phoneLT = bind.phoneLT
        nameLT = bind.nameLT
        stateLT = bind.stateLT
        cityLT = bind.cityLT

        back = bind.backBtn

        submit = bind.submitBtn

        loading = bind.loading
        loading.isVisible = false

        back.setOnClickListener { finish() }

        submit.setOnClickListener {
            val isValid = validateInfo()
            if (isValid) {
                loadingStart()
                lifecycleScope.launch {
                    var res = false
                    try {

                        res = AuthWorker(this@SignupActivity).signup(
                            username = email.text.toString().lowercase(),
                            email = email.text.toString().lowercase(),
                            name = name.text.toString(),
                            phone = "+91${phone.text}",
                            password = pass.text.toString(),
                            state = state.text.toString().trim(),
                            city = city.text.toString().trim()
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    if (res) {
                        runOnUiThread {
                            MyUtils.toastInfo(this@SignupActivity, "Login with mobile number to continue.")
                            startActivity(Intent(this@SignupActivity, AuthOTPActivity::class.java))
                            finish()
                        }
                    }

                    runOnUiThread {
                        loadingStop()
                    }
                }

                //Call Register API
                //On Failure Show Error
                //On Success Proceed to fill info PHONE & NAME
            }
        }

    }

    private fun loadingStart() {
        loading.isVisible = true
        submit.isEnabled = false
        emailLT.isEnabled = false
        nameLT.isEnabled = false
    }

    private fun loadingStop() {
        loading.isVisible = false
        submit.isEnabled = true
        emailLT.isEnabled = true
        nameLT.isEnabled = true
    }

    private fun validateInfo(): Boolean {
//        var isEmailValid = false
        var isNameValid = false
        var isPassValid = false

        var isPhoneValid = false

//        emailLT.error = null
        passLT.error = null
        nameLT.error = null
        phoneLT.error = null

        fun isMailReg(): Boolean {
            val pattern = Pattern.compile(".+@.+\\.[a-z]+")
            val matcher = pattern.matcher(email.text.toString())
            return matcher.matches()
        }


//        if (email.text.isNullOrEmpty()) {
//            emailLT.error = "Email can't be empty."
//            isEmailValid = false
//        } else if (isMailReg()) {
//            emailLT.error = null
//            isEmailValid = true
//
//        } else {
//            emailLT.error = "Invalid Email"
//            isEmailValid = false
//        }

        if(pass.text.isNullOrEmpty()){
            passLT.error = "Email can't be empty."
            isPassValid = false
        }else if(pass.text.toString().length < 8 ){
            passLT.error = "Password must be at-least 8-digits."
            isPassValid = false
        }else{
            passLT.error = null
            isPassValid = true
        }

        if (name.text.isNullOrEmpty()) {
            nameLT.error = "Required"
            isNameValid = false

        } else if (name.text.toString().length < 4) {
            nameLT.error = "Name Should be at least 4 characters long."
            isNameValid = false

        } else {
            nameLT.error = null
            isNameValid = true
        }

        if (phone.text.isNullOrEmpty()) {
            isPhoneValid = false
            phoneLT.error = "Required *"
        } else if (phone.text.toString().length != 10) {
            phoneLT.error = "Phone length 10 digits only"
            isPhoneValid
        } else {
            phoneLT.error = null
            isPhoneValid = true
        }


        return  isNameValid && isPhoneValid && isPassValid

    }
}