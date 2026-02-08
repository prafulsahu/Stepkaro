package com.socialsellers.stepkaro.activity.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.socialsellers.stepkaro.databinding.ActivityAppInfoBinding
import io.noties.markwon.Markwon


class AppInfoActivity : AppCompatActivity() {

    lateinit var bind: ActivityAppInfoBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivityAppInfoBinding.inflate(layoutInflater)
        setContentView(bind.root)


        val markwon = Markwon.builder(applicationContext).build()

        val markdownContent = """
            # Title
            **Bold Text** *Italic Text*
            [Clickable Link](https://example.com)
            """

        markwon.setMarkdown(bind.contentRichMarkDown, markdownContent);


    }
}