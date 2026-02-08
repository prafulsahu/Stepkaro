package com.socialsellers.stepkaro.adapters

import android.content.Intent
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.ProductInfoActivity

class ReelsAdapterNew(
    private val videoList: List<String>,
    private val onPlayerReady: (Int, YouTubePlayerView) -> Unit // Callback to handle active players
) : RecyclerView.Adapter<ReelsAdapterNew.ReelViewHolder>() {

    inner class ReelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val youTubePlayerView: YouTubePlayerView = itemView.findViewById(R.id.youtubePlayerView)
        private val showProductButton: ImageButton = itemView.findViewById(R.id.showProductButton)


        fun bind() {
            val position = bindingAdapterPosition.takeIf { it != RecyclerView.NO_POSITION } ?: return
            val videoId = videoList[position]

            // YouTube Player setup
            youTubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YouTubePlayer) {
                    if (position == 0 || position == 1) {
                        youTubePlayer.loadVideo(videoId, 0f)
                    } else {
                        youTubePlayer.cueVideo(videoId, 0f)
                    }
                }
            })

            onPlayerReady(position, youTubePlayerView)

            // Show Popup when button is clicked
            showProductButton.setOnClickListener {
                showProductPopup(showProductButton)
            }
        }

        private fun showProductPopup(anchorView: View) {
            val inflater = LayoutInflater.from(anchorView.context)
            val popupView = inflater.inflate(R.layout.reel_product_popup, null)

            val fixedWidth = (290 * anchorView.context.resources.displayMetrics.density).toInt()

            // Create PopupWindow with fixed width
            val popupWindow = PopupWindow(
                popupView,
                fixedWidth,
                WindowManager.LayoutParams.WRAP_CONTENT,
                true
            )

            // Hide the button when popup is shown
            anchorView.visibility = View.INVISIBLE

            // Bind views inside popup
            val productImageView: ImageView = popupView.findViewById(R.id.productImageView)
            val productTitle: TextView = popupView.findViewById(R.id.productTitle)
            val productPrice: TextView = popupView.findViewById(R.id.productPrice)
            val closePopupButton: ImageView = popupView.findViewById(R.id.closePopupButton)

            // Example Product ID (You can fetch dynamically if needed)
            val productId = "4"

            // Set product details
            productTitle.text = "Slim Fit Womens Tops"
            productPrice.text = "₹${4500}"

            Glide.with(anchorView.context)
                .load("https://via.placeholder.com/150") // Replace with actual image URL
                .placeholder(R.drawable.img_sample_category_cover)
                .into(productImageView)

            // Close popup button
            closePopupButton.setOnClickListener {
                popupWindow.dismiss()
            }

            // Restore button visibility when popup is dismissed
            popupWindow.setOnDismissListener {
                anchorView.visibility = View.VISIBLE
            }

            // **Handle Click on Entire Popup to Open ProductActivity**
            popupView.setOnClickListener {
                val intent = Intent(anchorView.context, ProductInfoActivity::class.java)
                intent.putExtra("pid", productId) // Pass Product ID
                anchorView.context.startActivity(intent)
                popupWindow.dismiss() // Close popup after navigating
            }

            // Get location of the button on screen
            val location = IntArray(2)
            anchorView.getLocationOnScreen(location)
            val buttonX = location[0]
            val buttonY = location[1]

            // Get button dimensions
            val buttonWidth = anchorView.width
            val buttonHeight = anchorView.height

            // Get screen width & height
            val displayMetrics = anchorView.context.resources.displayMetrics
            val screenWidth = displayMetrics.widthPixels
            val screenHeight = displayMetrics.heightPixels

            // Show popup exactly over the button
            popupWindow.showAtLocation(
                anchorView,
                Gravity.NO_GRAVITY,
                buttonX,
                buttonY
            )

            // Delay adjustment to ensure correct height calculation
            popupView.post {
                val popupWidth = popupView.width
                val popupHeight = popupView.height

                // Ensure popup stays within screen bounds
                var newX = buttonX
                if (newX + popupWidth > screenWidth) {
                    newX = screenWidth - popupWidth - 10
                }

                var newY = buttonY - (popupHeight - buttonHeight) / 2  // Center over the button
                if (newY + popupHeight > screenHeight) {
                    newY = screenHeight - popupHeight - 20
                } else if (newY < 0) {
                    newY = 20
                }

                // Update popup position
                popupWindow.update(newX, newY, popupWidth, popupHeight)
            }
        }


    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReelViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reel, parent, false)
        return ReelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReelViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int = videoList.size
}
