package com.socialsellers.stepkaro.frags

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.socialsellers.stepkaro.activity.globals.CategoryAllVM
import com.socialsellers.stepkaro.adapters.category.CategoryAllAdapter
import com.socialsellers.stepkaro.databinding.FragmentCategoryAllBinding
import com.socialsellers.stepkaro.models.category.list.Category
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.textChanges
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CategoryAllFragment : Fragment() {

    private var _binding: FragmentCategoryAllBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CategoryAllVM by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryAllBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backbtn.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
        binding.searchET.isEnabled = false

        binding.searchET.textChanges()
            .debounce(300)
            .onEach { viewModel.searchCategory(it.toString().trim()) }
            .launchIn(lifecycleScope)

        lifecycleScope.launchWhenStarted {
            viewModel.categoryList.collect {
                if (it == null) {
                    binding.loading.isVisible = true
                    viewModel.getCategories()
                } else {
                    setData(it.data)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.searchList.collect {
                if (it.isNullOrEmpty()) setData(emptyList())
                else setData(it)
            }
        }
    }

    private suspend fun setData(categoryList: List<Category>) {
        binding.searchET.isEnabled = true
        binding.txtNoCategories.hide()
        binding.categoryAllRV.adapter = CategoryAllAdapter(categoryList, requireContext())
        delay(1000)
        binding.loading.isVisible = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
