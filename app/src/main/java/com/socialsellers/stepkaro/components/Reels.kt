package com.socialsellers.stepkaro.components

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.media3.ui.PlayerView.SHOW_BUFFERING_ALWAYS
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerCallback
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.activity.ProductInfoActivity
import com.socialsellers.stepkaro.models.Reel
import com.socialsellers.stepkaro.models.stories.StoriesProduct
import com.socialsellers.stepkaro.utils.getScreenWidth
import com.socialsellers.stepkaro.utils.openURL
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelsScreen(reels: List<Reel>, fragment: FragmentActivity) {
    val pagerState = rememberPagerState(
        initialPage = 0
    ) {
        reels.size
    }

    var isMuted by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = pagerState) {
        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { page ->
            pagerState.animateScrollToPage(page)
        }
    }

    Box {
        VerticalPager(
            state = pagerState,
            horizontalAlignment = Alignment.CenterHorizontally,
            pageSpacing = 10.dp,
        ) { index ->
            val shouldPlay = remember(pagerState) {
                derivedStateOf {
                    (pagerState.currentPage == index)
                }
            }

            ReelPlayer(
                reel = reels[index],
                shouldPlay = shouldPlay.value,
                isMuted = isMuted,
                fragmentActivity = fragment,
                onToggleMute = { isMuted = !isMuted }
            )
        }


    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun rememberExoPlayerWithLifecycle(
    reelUrl: String, isBuffering: (Boolean) -> Unit = {}
): ExoPlayer {
    val context = LocalContext.current
    val exoPlayer = remember(reelUrl) {
        ExoPlayer.Builder(context).build().apply {
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            repeatMode = Player.REPEAT_MODE_ONE
            setHandleAudioBecomingNoisy(true)
            val defaultDataSource = DefaultHttpDataSource.Factory()
            val source = ProgressiveMediaSource.Factory(defaultDataSource)
                .createMediaSource(MediaItem.fromUri(reelUrl))
            setMediaSource(source)
            prepare()
        }
    }
    exoPlayer.addListener(object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            super.onPlaybackStateChanged(playbackState)
            if (playbackState == Player.STATE_BUFFERING) {
                isBuffering(true)
            } else {
                isBuffering(false)
            }
        }
    })

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val lifecycleObserver = getExoPlayerLifecycleObserver(exoPlayer)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.release()
        }
    }
    return exoPlayer
}

fun getExoPlayerLifecycleObserver(exoPlayer: ExoPlayer): LifecycleEventObserver {
    return LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> exoPlayer.playWhenReady = true
            Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> exoPlayer.playWhenReady = false
            Lifecycle.Event.ON_DESTROY -> exoPlayer.release()
            else -> Unit
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ReelPlayer(
    reel: Reel, shouldPlay: Boolean, isMuted: Boolean, fragmentActivity: FragmentActivity,  onToggleMute: () -> Unit
) {
    val context = LocalContext.current
    var showLoading by remember {
        mutableStateOf(
            false
        )
    }
//    val exoPlayer = rememberExoPlayerWithLifecycle(reel.reelUrl) {
//        showLoading = it
//    }
//    val playerView = rememberPlayerView(exoPlayer)

    val youtubeVideoId = extractYouTubeVideoId(reel.reelUrl)
    var likeIconVisibility by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (youtubeVideoId != null) {

            // ✅ YOUTUBE SHORTS PLAYER
            YouTubeReelPlayer(
                videoId = youtubeVideoId,
                shouldPlay = shouldPlay,
                isMuted = isMuted
            )

        } else {

            // ✅ EXOPLAYER (Your existing logic)
            val exoPlayer = rememberExoPlayerWithLifecycle(reel.reelUrl) {
                showLoading = it
            }
            val playerView = rememberPlayerView(exoPlayer)

            AndroidView(
                factory = { playerView },
                modifier = Modifier.fillMaxSize(),
                update = {
                    exoPlayer.playWhenReady = shouldPlay
                    exoPlayer.volume = if (!shouldPlay || isMuted) 0f else 1f
                }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Column {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), shape = CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (isMuted) R.drawable.volume_mute else R.drawable.volume
                        ),
                        contentDescription = "Toggle Volume",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.size(20.dp))
                IconButton(
                    onClick = {
                        val appContext = context.applicationContext

                        // Show a toast to indicate the download has started
                        Toast.makeText(appContext, "Please wait, video is downloading...", Toast.LENGTH_SHORT).show()

                        // Get the DownloadManager system service
                        val downloadManager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        val uri = Uri.parse(reel.reelUrl)

                        // Create the download request
                        val request = DownloadManager.Request(uri)
                        val destinationFile = File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "reel_video.mp4")
                        request.setDestinationUri(Uri.fromFile(destinationFile))

                        // Enqueue the download
                        val downloadId = downloadManager.enqueue(request)

                        // Register a broadcast receiver to listen for download completion
                        val receiver = object : BroadcastReceiver() {
                            @androidx.annotation.OptIn(UnstableApi::class)
                            override fun onReceive(context: Context?, intent: Intent?) {
                                try {
                                    val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)

                                    if (id == downloadId) {
                                        val downloadedFile = File(appContext.getExternalFilesDir(
                                            Environment.DIRECTORY_DOWNLOADS), "reel_video.mp4")
                                        if (downloadedFile.exists()) {
                                            val videoUri = FileProvider.getUriForFile(appContext, "com.socialsellers.abhidropship.fileprovider", downloadedFile)

                                            val intent = Intent(Intent.ACTION_SEND)
                                            intent.type = "video/mp4"
                                            intent.putExtra(Intent.EXTRA_STREAM, videoUri)
                                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

                                            val activityContext = fragmentActivity

                                            activityContext.startActivity(Intent.createChooser(intent, "Share Video"))
                                        } else {
                                            Toast.makeText(appContext, "Video download failed", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Log.e("DownloadReceiver", "Download ID mismatch!")
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    Toast.makeText(context, "An error occurred during download", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }

                        // Register the receiver
                        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
                        appContext.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)

                        // Unregister the receiver when the activity is destroyed
                        fragmentActivity.lifecycle.addObserver(object : DefaultLifecycleObserver {
                            override fun onDestroy(owner: LifecycleOwner) {
                                try {
                                    appContext.unregisterReceiver(receiver)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        })
                    },
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), shape = CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        painterResource(id = R.drawable.svg_share), // Use your download icon
                        contentDescription = "Download and Share",
                        tint = Color.White,
                        modifier = Modifier.padding(10.dp),
                    )
                }
                Spacer(modifier = Modifier.size(20.dp))
                IconButton(
                    onClick = {
                        fragmentActivity.openURL(reel.reelUrl)
                    }, modifier = Modifier
                        .background(
//                            Color.Gray.copy(alpha = 0.7f), shape = CircleShape
                            Color.Black.copy(alpha = 0.3f), shape = CircleShape
                        )
                        .size(40.dp)
                ) {
                    Icon(
                        painterResource(id = R.drawable.svg_download),
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .padding(bottom = 16.dp, start = 16.dp)
                .fillMaxWidth()
                .align(Alignment.BottomStart), contentAlignment = Alignment.BottomStart
        ) {
            AnimatedProductCard(reel.products, fragmentActivity)
        }

        if (showLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        }


    }

}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun rememberPlayerView(exoPlayer: ExoPlayer): PlayerView {
    val context = LocalContext.current
    return remember {
        PlayerView(context).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            player = exoPlayer
            setShowBuffering(SHOW_BUFFERING_ALWAYS)
        }
    }.also { playerView ->
        DisposableEffect(key1 = true) {
            onDispose {
                playerView.player = null
            }
        }
    }
}

@Composable
fun YouTubeReelPlayer(
    videoId: String,
    shouldPlay: Boolean,
    isMuted: Boolean
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            YouTubePlayerView(context).apply {
                lifecycleOwner.lifecycle.addObserver(this)

                enableAutomaticInitialization = false
                initialize(object : AbstractYouTubePlayerListener() {

                    override fun onReady(player: YouTubePlayer) {

                        // Load or cue based on pager state
//                        if (shouldPlay) {
//                            player.loadVideo(videoId, 0f)
//                        } else {
//                            player.cueVideo(videoId, 0f)
//                        }

                        // ALWAYS cue first for Shorts
                        player.cueVideo(videoId, 0f)

                        // Mute if required (ONLY SAFE WAY)
                        if (isMuted) {
                            player.mute()
                        } else {
                            player.unMute()
                        }
                    }
                })

//                addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
//
//
//                })
            }
        },
        update = { view ->
            view.getYouTubePlayerWhenReady(
                object : YouTubePlayerCallback {
                    override fun onYouTubePlayer(youTubePlayer: YouTubePlayer) {

                        if (shouldPlay) {
                            youTubePlayer.play()
                        } else {
                            youTubePlayer.pause()
                        }

                        if (isMuted) {
                            youTubePlayer.mute()
                        } else {
                            youTubePlayer.unMute()
                        }
                    }
                }
            )
        }
    )
}




@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ColumnScope.RowReelsProductCard(storiesProduct: StoriesProduct, fragment: FragmentActivity) {
    Card(
        Modifier
            .fillMaxWidth(0.8f)
            .align(Alignment.Start)
            .padding(end = 16.dp)
            .clickable {
                fragment.startActivity(
                    Intent(
                        fragment, ProductInfoActivity::class.java
                    ).putExtra("pid", storiesProduct.id.toString())
                )
            }, shape = RoundedCornerShape(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            GlideImage(
                model = storiesProduct.thumbnail.url,
                contentDescription = storiesProduct.name,
                modifier = Modifier
                    .padding(0.dp)
                    .size(110.dp, 110.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.FillHeight,
                loading = placeholder(R.drawable.circular_loading)
            )
            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(
                    textAlign = TextAlign.Start,
                    text = storiesProduct.name,
                    maxLines = 2,
                    style = TextStyle.Default.copy(
                        fontSize = 14.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.W600
                    )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "₹" + storiesProduct.variants[0].price,
                        style = TextStyle.Default.copy(
                            lineHeight = 18.sp, fontWeight = FontWeight.W500, fontSize = 12.sp
                        )
                    )
                    Divider(
                        modifier = Modifier
                            .size(20.dp, 10.dp)
                            .padding(horizontal = 10.dp),
                        thickness = 1.dp,
                        color = Color.Black
                    )
                    Text(

                        text = "₹" + storiesProduct.variants[0].strike_price,
                        style = TextStyle.Default.copy(
                            textDecoration = TextDecoration.LineThrough,
                            color = Color.Black.copy(alpha = 0.5f),
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.W500,
                            fontSize = 12.sp
                        )
                    )
                }

            }
        }
    }
}


@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun AnimatedProductCard(storiesProductsList: List<StoriesProduct>, fragment: FragmentActivity) {

    if (storiesProductsList.isEmpty()) {
        return  // 🚀 nothing to show, no crash
    }
    val expandedWidth = getScreenWidth(LocalContext.current)

    var showExpanded by remember { mutableStateOf(false) }

    var expanded by remember { mutableStateOf(false) }
    val cardWidth by animateDpAsState(targetValue = if (expanded) expandedWidth.dp else 160.dp)
    val cardHeight by animateDpAsState(targetValue = if (expanded) 200.dp else 70.dp)
    val elevation by animateDpAsState(targetValue = if (expanded) 8.dp else 2.dp)
    val cornerRadius by animateDpAsState(targetValue = if (expanded) 16.dp else 8.dp)
    val closeIconAlpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f, animationSpec = tween(durationMillis = 100)
    )
    val smallCardAlpha by animateFloatAsState(
        targetValue = if (expanded) 0f else 1f, animationSpec = tween(durationMillis = 300)
    )

    LaunchedEffect(expanded) {
        if (expanded) {
            showExpanded = true
        } else {
            delay(300)
            showExpanded = false
        }

    }


    Box(
        contentAlignment = Alignment.BottomStart,
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
            .clickable { expanded = !expanded },
    ) {

        if (!expanded) {
            Card(
                modifier = Modifier.clip(RoundedCornerShape(cornerRadius)),
                elevation = 0.dp,
                backgroundColor = Color.White.copy(alpha = 0.0f),
            ) {

                Box(
                    modifier = Modifier
                        .size(190.dp, 60.dp)
                        .background(Color.Black.copy(alpha = 0.3f))
                ) {
//                    Image(
//                        modifier = Modifier
//                            .size(800.dp,200.dp)
//                            .align(Alignment.Center)
//                            .alpha(0.3f)
//                            .blur(10.dp, BlurredEdgeTreatment.Unbounded),
//                        painter = painterResource(id = R.drawable.blurdrop),
//                        contentDescription = stringResource(id = R.string.no_desc),
//                        contentScale = ContentScale.Crop
//                    )
                }

                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.background(
                            color = Color.White.copy(alpha = 0.8f), shape = CircleShape
                        )
                    ) {
                        Image(
                            modifier = Modifier.padding(5.dp),
                            painter = painterResource(id = R.drawable.ic_shop_bag),
                            contentDescription = "",
                            colorFilter = ColorFilter.tint(Color(0xFF616262))
                        )
                    }
                    Column(Modifier.padding(start = 8.dp)) {
                        Text(
                            text = storiesProductsList[0].name,
                            maxLines = 1,
                            style = TextStyle.Default.copy(
                                fontSize = 12.sp,
                                color = Color.White,
                                lineHeight = 15.6.sp,
                                fontWeight = FontWeight.W600
                            )
                        )
                        Text(
                            text = "Tap to view", style = TextStyle.Default.copy(
                                fontSize = 10.sp,
                                color = Color.White,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.W500
                            )
                        )
                    }
                }


            }
        }

        if (showExpanded) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .alpha(closeIconAlpha)
                    .fillMaxWidth()
            ) {
                Box(
                    Modifier
                        .align(Alignment.End)
                        .padding(end = 20.dp)
                ) {
                    IconButton(
                        onClick = { expanded = !expanded }, modifier = Modifier
                            .background(
                                Color.Gray.copy(alpha = 0.7f), shape = CircleShape
                            )
                            .size(40.dp)
                            .alpha(closeIconAlpha)
                            .align(Alignment.CenterEnd)
                    ) {
                        Icon(
                            Icons.Default.Close, contentDescription = "Close", tint = Color.White,
                        )
                    }
                }
                val product = storiesProductsList.first()
                RowReelsProductCard(storiesProduct = product, fragment = fragment)
            }
        }

    }
}


fun extractYouTubeVideoId(url: String): String? {
    return when {
        url.contains("youtube.com/shorts/") ->
            url.substringAfter("shorts/").substringBefore("?")

        url.contains("youtube.com/watch?v=") ->
            url.substringAfter("v=").substringBefore("&")

        url.contains("youtu.be/") ->
            url.substringAfter("youtu.be/").substringBefore("?")

        else -> null
    }
}










