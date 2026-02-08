package com.socialsellers.stepkaro.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.socialsellers.stepkaro.databinding.ActivityYoutubPlayerBinding
import com.socialsellers.stepkaro.utils.extractVideoId
import com.socialsellers.stepkaro.utils.toastError
import io.reactivex.rxjava3.annotations.NonNull

class YoutubVideoPlay : AppCompatActivity() {
    private lateinit var bind: ActivityYoutubPlayerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bind = ActivityYoutubPlayerBinding.inflate(layoutInflater)
        setContentView(bind.root)

        bind.backBtn.setOnClickListener { finish() }

        lifecycle.addObserver(bind.youTubePlayerView)
        val youtubUrl = intent.getStringExtra("yid")
        if (youtubUrl.isNullOrEmpty()) {
            toastError("Something wet wrong")
            return
        }
        val yid = extractVideoId(youtubUrl)
        Log.d("Youtube Id", "onCreate: $yid")
        bind.youTubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(@NonNull youTubePlayer: YouTubePlayer) {
                youTubePlayer.loadVideo(yid.toString(), 0f)
            }

            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                super.onError(youTubePlayer, error)
                when (error.ordinal) {
                    PlayerConstants.PlayerError.VIDEO_NOT_PLAYABLE_IN_EMBEDDED_PLAYER.ordinal -> {
                        val link = "https://www.youtube.com/watch?v=$yid"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                        intent.putExtra("force_fullscreen", true)
                        intent.putExtra("finish_on_ended", true)
                        startActivity(intent)
                    }

                    else -> toastError("Unable to play video. Contact the owner")
                }
                finish()
            }
        })

    }
}