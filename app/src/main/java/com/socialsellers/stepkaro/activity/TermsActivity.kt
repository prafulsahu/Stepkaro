package com.socialsellers.stepkaro.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.socialsellers.stepkaro.databinding.ActivityTermsBinding

class TermsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTermsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTermsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val termsHtml = intent.getStringExtra("TERMS_TEXT") ?: "<p>No Terms & Conditions available.</p>"

        binding.webView.settings.javaScriptEnabled = true
        binding.webView.loadData(termsHtml, "text/html", "UTF-8")

        binding.backbtn.setOnClickListener {
            finish()
        }
    }
}
