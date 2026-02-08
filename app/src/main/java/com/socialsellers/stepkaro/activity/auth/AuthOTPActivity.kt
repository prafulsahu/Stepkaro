package com.socialsellers.stepkaro.activity.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.chaos.view.PinView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.FirebaseException
//import com.google.firebase.FirebaseTooManyRequestsException
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
//import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
//import com.google.firebase.auth.PhoneAuthCredential
//import com.google.firebase.auth.PhoneAuthOptions
//import com.google.firebase.auth.PhoneAuthProvider
//import com.google.firebase.auth.ktx.auth
//import com.google.firebase.ktx.Firebase
import com.socialsellers.stepkaro.MainActivity
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.databinding.ActivityAuthOtpactivityBinding
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.toastError
import com.socialsellers.stepkaro.workers.AuthWorker
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class AuthOTPActivity : AppCompatActivity() {
    val TAG = "FIREBASE_AUTH"
    lateinit var bind: ActivityAuthOtpactivityBinding
    lateinit var loader: LinearProgressIndicator
    lateinit var sendOtpLayout: LinearLayout
    lateinit var verifyOtpLayout: LinearLayout
    lateinit var phoneET: TextInputEditText
    lateinit var phoneLT: TextInputLayout
    lateinit var storedVerificationId: String
    lateinit var resendToken: String
    lateinit var phoneNumber: String
    lateinit var otpView: PinView
//    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityAuthOtpactivityBinding.inflate(layoutInflater)
        setContentView(bind.root)

        loader = bind.loading
        sendOtpLayout = bind.sendOtpLayout
        verifyOtpLayout = bind.verifyOtpLayout
        phoneET = bind.phoneET
        phoneLT = bind.phoneLT
        otpView = bind.otpView
        Log.d(TAG, "onCreate: ${Temp.globalData}")

        /*Picasso.get()
            .load(Temp.brandInfo!!.data.attributes.homescreen_logo?.data?.attributes?.url.addImageBaseUrl())
            .into(bind.brandLogo)*/

        // Initialize Firebase Auth
//        auth = Firebase.auth

        sendOtpLayout.isVisible = true
        loader.isVisible = false
        verifyOtpLayout.isVisible = false

        bind.editNumberBtn.setOnClickListener {
            bind.sendOtpLayout.isVisible = true
            bind.verifyOtpLayout.isVisible = false
        }

        bind.sendOtpBtn.setOnClickListener {
            if (validatePhoneNumber()) {
                Log.d("okhttp AuthOTPActivity", "onCreate: ${Temp}")
                Log.d(
                    "okhttp AuthOTPActivity",
                    "onCreate: ${Temp.globalData?.data?.user_verification_method}"
                )/* if (Temp.globalData?.user_verification_method == null) {
                     sendOTPFirebase("+91${phoneET.text}")
                 } else if (Temp.globalData?.user_verification_method == `in`.socialsellers.prakashsarees.Constants.UserAuth.Firebase.value) {
                     sendOTPFirebase("+91${phoneET.text}")
                 } else {*/
                sendOtpMsg91(phone = "+91${phoneET.text}")
//                }
                phoneNumber = "+91${phoneET.text}"
                loader.isVisible = true
            }
        }

        bind.verifyOtpBtn.setOnClickListener {
            val isValid = validateOTP()
            if (isValid) {
                loader.isVisible = true
                bind.verifyOtpBtn.isEnabled = false
                val otp = otpView.text.toString()
                verifyOtpMsg91(otp = otp, phone = "+91${phoneET.text}")
            }
        }

    }

    private fun validatePhoneNumber() = if (phoneET.text.isNullOrEmpty()) {
        phoneLT.error = "Phone Number can not be blank."
        false
    } else if (phoneET.text.toString().length < 10) {
        phoneLT.error = "Phone Number needs to be of 10 Digits."
        false
    } else {
        phoneLT.error = ""
        true
    }

    private fun validateOTP() = if (otpView.text.isNullOrEmpty()) {
        MyUtils.toastWarning(this, "OTP can not be blank.")
        false
    } else if (otpView.text!!.length < 6) {
        MyUtils.toastInfo(this, "OTP needs to be of 6 Digits number.")
        false
    } else {
        true
    }

//    private fun verifyOTP(otp: String) {
//        //Logic to verify OTP
//        loader.isVisible = true
//        val credential = PhoneAuthProvider.getCredential(storedVerificationId!!, otp)
//
//        signInWithPhoneAuthCredential(credential)
//    }

    private fun sendOtpMsg91(phone: String) {
        lifecycleScope.launch {
            val result = AuthWorker(this@AuthOTPActivity).sendOTPMsg91(phone)
            runOnUiThread {
                loader.isVisible = false
                if (result) {
                    bind.sendOtpLayout.isVisible = false
                    bind.verifyOtpLayout.isVisible = true
                    bind.phoneNumber.text = getString(R.string._91, phoneET.text)
                } else {
                    toastError(this@AuthOTPActivity, "No User found with this phone number.")
                }
            }
        }
    }

    private fun verifyOtpMsg91(otp: String, phone: String) {
        lifecycleScope.launch {
            val result = AuthWorker(this@AuthOTPActivity).verifyOtpMsg91(phone, otp)
            runOnUiThread {
                loader.isVisible = false
                if (result) {
                    Temp._isLoginCompleted.value = true
                    startActivity(Intent(this@AuthOTPActivity, MainActivity::class.java))
                    finish()

                } else {
                    toastError(this@AuthOTPActivity, "Error while verifying OTP.")
                    bind.verifyOtpBtn.isEnabled = true
                }
            }
        }
    }

//    private fun sendOTPFirebase(phone_number: String) {
//
//        val options =
//            PhoneAuthOptions.newBuilder(auth).setPhoneNumber(phone_number) // Phone number to verify
//                .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
//                .setActivity(this) // Activity (for callback binding)
//                .setCallbacks(callbacks) // OnVerificationStateChangedCallbacks
//                .build()
//        PhoneAuthProvider.verifyPhoneNumber(options)
//    }

//    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
//        auth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
//
//                loader.isVisible = false
//
//                if (task.isSuccessful) {
//                    // Sign in success, update UI with the signed-in user's information
//                    Log.d(TAG, "signInWithCredential:success")
//                    MyUtils.toastSuccess(this, "Verified Successfully")
//                    val user = task.result?.user
//                    loader.isVisible = true
//                    user!!.getIdToken(true).addOnCompleteListener { task ->
//                            if (task.isSuccessful) {
//                                val idToken: String = task.result.token.toString()
//                                // Send token to your backend via HTTPS
//                                lifecycleScope.launch {
//
//                                    val res = AuthWorker(this@AuthOTPActivity).verifyOTP(
//                                        phoneNumber, idToken
//                                    )
//                                    loader.isVisible = false
//
//                                    if (res) {
//                                        runOnUiThread {
//                                            Temp._isLoginCompleted.value = true
//                                            startActivity(
//                                                Intent(
//                                                    this@AuthOTPActivity, MainActivity::class.java
//                                                )
//                                            )
//                                            finish()
//                                        }
//                                    } else {
//                                        toastError(this@AuthOTPActivity, "Error Occurred.")
//                                    }
//
//                                }
//
//                            } else toastError(this, "Failed to get User token.")
//                        }
//                } else {
//
//                    // Sign in failed, display a message and update the UI
//                    Log.w(TAG, "signInWithCredential:failure", task.exception)
//                    if (task.exception is FirebaseAuthInvalidCredentialsException) {
//                        // The verification code entered was invalid
//                        MyUtils.toastWarning(this, "The verification code entered was invalid")
//                    }
//                    // Update UI
//                }
//            }
//    }

//    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
//
//        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
//            // This callback will be invoked in two situations:
//            // 1 - Instant verification. In some cases the phone number can be instantly
//            //     verified without needing to send or enter a verification code.
//            // 2 - Auto-retrieval. On some devices Google Play services can automatically
//            //     detect the incoming verification SMS and perform verification without
//            //     user action.
//            Log.d(TAG, "onVerificationCompleted:$credential")
//
//            signInWithPhoneAuthCredential(credential)
//            MyUtils.toastSuccess(this@AuthOTPActivity, "Verification Successful.")
//            loader.isVisible = false
//        }
//
//        override fun onVerificationFailed(e: FirebaseException) {
//            // This callback is invoked in an invalid request for verification is made,
//            // for instance if the the phone number format is not valid.
//            Log.w(TAG, "onVerificationFailed", e)
//
//            when (e) {
//                is FirebaseAuthInvalidCredentialsException -> {
//                    // Invalid request
//                    MyUtils.toastWarning(this@AuthOTPActivity, "Invalid Request")
//                }
//
//                is FirebaseTooManyRequestsException -> {
//                    // The SMS quota for the project has been exceeded
//                    MyUtils.toastWarning(
//                        this@AuthOTPActivity, "Too many Request SMS Quota Depleted."
//                    )
//                }
//
//                is FirebaseAuthMissingActivityForRecaptchaException -> {
//                    // reCAPTCHA verification attempted with null Activity
//                    MyUtils.toastWarning(this@AuthOTPActivity, "reCAPTCHA Failed")
//                }
//            }
//            loader.isVisible = false
//            // Show a message and update the UI
//        }
//
//        override fun onCodeSent(
//            verificationId: String,
//            token: PhoneAuthProvider.ForceResendingToken,
//        ) {
//            // The SMS verification code has been sent to the provided phone number, we
//            // now need to ask the user to enter the code and then construct a credential
//            // by combining the code with a verification ID.
//            Log.d(TAG, "onCodeSent:$verificationId")
//            Log.d(TAG, "onCodeSent:resendToken $token")
//
//            MyUtils.toastSuccess(this@AuthOTPActivity, "OTP Sent Successfully")
//            // Save verification ID and resending token so we can use them later
//            storedVerificationId = verificationId
//            resendToken = token.toString()
//
//            bind.sendOtpLayout.isVisible = false
//            bind.verifyOtpLayout.isVisible = true
//
//            bind.phoneNumber.text = "+91 ${phoneET.text}"
//
//            loader.isVisible = false
//        }
//    }
}