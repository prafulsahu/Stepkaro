package com.socialsellers.stepkaro.frags

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewModelScope
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.components.ReelsScreen
import com.socialsellers.stepkaro.databinding.FragmentReelsBinding
import com.socialsellers.stepkaro.models.Reel
import com.socialsellers.stepkaro.utils.DataStore
import kotlinx.coroutines.launch


class ReelsFragment : Fragment() {

    private lateinit var bind: FragmentReelsBinding
    private val vm by viewModels<ReelsVM>()

    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        bind = FragmentReelsBinding.inflate(layoutInflater)
        vm.viewModelScope.launch {
            if (vm.reels.value == null) {
                vm.getReels(DataStore(requireContext()).getUserToken())
            }
        }




        return ComposeView(requireContext()).apply {
            setContent {
                val stories = vm.reels.collectAsState()
                val systemUiController = rememberSystemUiController()
                val useDarkIcons = false // false = white icons
                val statusBarColor = colorResource(id = R.color.client_color)
                SideEffect {
                    systemUiController.setStatusBarColor(
                        color = statusBarColor,
                        darkIcons = useDarkIcons
                    )
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(statusBarColor)
                            .statusBarsPadding() // adds safe padding under status bar
                    ) {
                        Text(
                            text = "Stories",
                            modifier = Modifier
                                .padding(12.dp)
                                .align(Alignment.Center),
                            style = TextStyle.Default.copy(
                                fontSize = 18.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    if (stories.value == null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CircularProgressIndicator(modifier=Modifier.align(Alignment.Center))
                        }
                    } else {
                        ReelsScreen(reels = stories.value!!.data.map {
                            Reel(
                                reelUrl = it.video.url,
                                products = it.products,
                            )
                        }, requireActivity()
                        )
                    }
                }
            }
        }
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Prevent drawing under system bars
        WindowCompat.setDecorFitsSystemWindows(requireActivity().window, true)

        // Set solid background for status bar
        requireActivity().window.statusBarColor = ContextCompat.getColor(requireContext(), R.color.client_color)

        // Set white icons
        WindowInsetsControllerCompat(requireActivity().window, view)
            .isAppearanceLightStatusBars = false
    }


}