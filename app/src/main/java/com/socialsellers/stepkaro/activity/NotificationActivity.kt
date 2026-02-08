package com.socialsellers.stepkaro.activity

import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.socialsellers.stepkaro.adapters.NotificationAdapter
import com.socialsellers.stepkaro.databinding.ActivityNotificationBinding
import com.socialsellers.stepkaro.models.user.notification.NotificationItem
import com.socialsellers.stepkaro.utils.DataStore
import kotlinx.coroutines.flow.collectLatest

class NotificationActivity : AppCompatActivity() {

    lateinit var bind: ActivityNotificationBinding
    lateinit var viewModel: NotificationVM

    lateinit var loading: LinearProgressIndicator
    lateinit var emptyLayout: LinearLayout
    lateinit var rv: RecyclerView

    lateinit var token: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        bind = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(bind.root)

        bind.backbtn.setOnClickListener { finish() }

        loading = bind.loading
        emptyLayout = bind.emptyLayout
        rv = bind.notificationRv

        loading.isVisible = false
        emptyLayout.isVisible = false

        viewModel = ViewModelProvider(this)[NotificationVM::class.java]

        token = DataStore(this).getUserToken()

        lifecycleScope.launchWhenStarted {
            loading.isVisible = true
            viewModel.getUserInfo(token)
            viewModel.userNotifications.collectLatest {
                if (it.isNullOrEmpty()) {
                    emptyLayout.isVisible = true
                    rv.isVisible = false
                    loading.isVisible = false
                } else {
                    emptyLayout.isVisible = false
                    rv.isVisible = true
                    setData(it)
                }
            }
        }

    }

    private fun setData(notificationItems: List<NotificationItem>) {

        if (notificationItems.isNullOrEmpty()) {
            rv.isVisible = false
            emptyLayout.isVisible = true

        } else {
            rv.isVisible = true
            emptyLayout.isVisible = false
            rv.adapter = NotificationAdapter(notificationItems)
        }

    }
}