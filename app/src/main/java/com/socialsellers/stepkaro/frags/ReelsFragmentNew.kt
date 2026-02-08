package com.socialsellers.stepkaro.frags

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager2.widget.ViewPager2
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.ReelsAdapterNew

class ReelsFragmentNew : Fragment() {

    private lateinit var viewPager2: ViewPager2
    private val activePlayers = mutableMapOf<Int, YouTubePlayerView>() // Track active players

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_reels, container, false)
        viewPager2 = view.findViewById(R.id.viewPager2)

        setupViewPager()

        return view
    }

    private fun setupViewPager() {
        val videoList = listOf("zroPpksHsfA","waG6QhMFDBA","KHNaDYKz8Kc","1UNzJ-319t4","7FS73U3v-cw","luX6-lUgyqk") // Replace with actual video IDs
        val adapter = ReelsAdapterNew(videoList) { position, youTubePlayerView ->
            activePlayers[position] = youTubePlayerView // Track the current player
        }

        viewPager2.adapter = adapter
        viewPager2.orientation = ViewPager2.ORIENTATION_VERTICAL

        viewPager2.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                activePlayers.forEach { (index, playerView) ->
                    if (index == position) {
                        playerView.getYouTubePlayerWhenReady(object : YouTubePlayerCallback {
                            override fun onYouTubePlayer(youTubePlayer: YouTubePlayer) {
                                youTubePlayer.play()
                            }
                        })
                    } else {
                        playerView.getYouTubePlayerWhenReady(object : YouTubePlayerCallback {
                            override fun onYouTubePlayer(youTubePlayer: YouTubePlayer) {
                                youTubePlayer.pause()
                            }
                        })
                    }
                }
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        activePlayers.values.forEach { it.release() } // Release all players
        activePlayers.clear()
    }
}
