package com.socialsellers.stepkaro.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.databinding.ReelsCardBinding

class ReelsAdapter(val data: List<String>) : RecyclerView.Adapter<ReelsAdapter.RViewHolder>() {

    inner class RViewHolder(val bind: ReelsCardBinding) : RecyclerView.ViewHolder(bind.root) {
        private val playerView: PlayerView = bind.playerView
        private val player: ExoPlayer = ExoPlayer.Builder(bind.root.context).build()

        fun bind(videoUrl: String) {
            playerView.player = player
            val mediaItem = MediaItem.fromUri(videoUrl)
            player.setMediaItem(mediaItem)
            player.repeatMode = Player.REPEAT_MODE_ALL
            player.prepare()
            player.playWhenReady = true
        }

        fun releasePlayer() {
            player.release()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RViewHolder {
        val bind = ReelsCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RViewHolder(bind)
    }

    override fun onBindViewHolder(holder: RViewHolder, position: Int) {
        holder.bind(data[position])
    }

    override fun onViewRecycled(holder: RViewHolder) {
        holder.releasePlayer()
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int {
        return data.size
    }
}