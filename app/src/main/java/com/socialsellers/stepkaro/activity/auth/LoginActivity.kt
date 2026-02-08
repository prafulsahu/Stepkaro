package com.socialsellers.stepkaro.activity.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.socialsellers.stepkaro.activity.HomeActivity
import com.socialsellers.stepkaro.databinding.ActivityLoginBinding
import com.socialsellers.stepkaro.workers.AuthWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.regex.Pattern

class LoginActivity : AppCompatActivity() {

    lateinit var bind: ActivityLoginBinding
    private lateinit var email: TextInputEditText
    private lateinit var pass: TextInputEditText

    private lateinit var emailLT: TextInputLayout
    private lateinit var passLT: TextInputLayout

    private lateinit var submit: Button
    private lateinit var loading: LinearProgressIndicator
    private lateinit var back: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        bind = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(bind.root)

        email = bind.emailET
        pass = bind.passwordET

        emailLT = bind.emailLT
        passLT = bind.passwordLT

        back = bind.backBtn

        submit = bind.submitBtn

        loading = bind.loading
        loading.isVisible = false

        back.setOnClickListener { finish() }

        submit.setOnClickListener {
            val isValid = validateInfo()
            if (isValid) {
                loadingStart()
                lifecycleScope.launch(Dispatchers.IO) {
                    var res = false
                    try {
                        res = AuthWorker(this@LoginActivity).login(
                            email = email.text.toString().lowercase(),
                            password = pass.text.toString()
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    if (res) {
                        runOnUiThread {
                            startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                            finish()
                        }
                    }

                    runOnUiThread {
                        loadingStop()
                    }
                }
            }
        }

    }

    private fun loadingStart() {
        loading.isVisible = true
        submit.isEnabled = false
        emailLT.isEnabled = false
        passLT.isEnabled = false
    }

    private fun loadingStop() {
        loading.isVisible = false
        submit.isEnabled = true
        emailLT.isEnabled = true
        passLT.isEnabled = true
    }

    private fun validateInfo(): Boolean {
        var isEmailValid = false
        var isPassValid = false

        emailLT.error = null
        passLT.error = null

        fun isMailReg(): Boolean {
            val pattern = Pattern.compile(".+@.+\\.[a-z]+")
            val matcher = pattern.matcher(email.text.toString())
            return matcher.matches()
        }


        if (email.text.isNullOrEmpty()) {
            emailLT.error = "Email can't be empty."
            isEmailValid = false
        } else if (isMailReg()) {
            emailLT.error = null
            isEmailValid = true
        } else {
            emailLT.error = "Invalid Email"
            isEmailValid = false
        }

        if (pass.text.isNullOrEmpty()) {
            passLT.error = "Password can't be empty."
            isPassValid = false
        } else if (pass.text.toString().length < 8) {
            passLT.error = "Password Should be at least 8 characters long."
            isPassValid = false
        } else {
            passLT.error = null
            isPassValid = true
        }
        return isEmailValid && isPassValid
    }
}