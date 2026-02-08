package com.socialsellers.stepkaro.activity.profile

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.socialsellers.stepkaro.R
import com.socialsellers.stepkaro.adapters.BankDetailsAdapter
import com.socialsellers.stepkaro.databinding.ActivityBankDetailsBinding
import com.socialsellers.stepkaro.databinding.DialogBankDetailsBinding
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetails
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.utils.MyUtils.clearItemDecorations
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.isAllEmpty
import com.socialsellers.stepkaro.utils.MyUtils.show
import com.socialsellers.stepkaro.utils.MyVMFactory
import com.socialsellers.stepkaro.utils.toastError
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BankDetailsActivity : AppCompatActivity() {
    lateinit var binding: ActivityBankDetailsBinding
    val viewModel: BankDetailsVM by lazy {
        ViewModelProvider(viewModelStore, MyVMFactory(application))[BankDetailsVM::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBankDetailsBinding.inflate(LayoutInflater.from(this))
        supportActionBar?.hide()
        setContentView(binding.root)
        viewModel.fetchBankDetailsList()
        binding.backbtn.setOnClickListener { finish() }
        binding.addNewBankDetailsBtn.setOnClickListener { showAddBankAccountDialog() }
        binding.swiper.setOnRefreshListener {
            binding.swiper.isRefreshing = true
            getData()
        }
        binding.swiper.isRefreshing = true
        getData()
    }

    private fun getData() {
        lifecycleScope.launch {
            viewModel.bankDetailsData.collectLatest { value ->
                Log.d("okhttp BankDetailsActivity", "getData: ${value}")
                setData(value)
            }
            Log.d("okhttp BankDetailsActivity", "getData: befopre")
            viewModel.fetchBankDetailsList()
            Log.d("okhttp BankDetailsActivity", "getData: after")
        }
    }

    private fun setData(list: List<BankDetails>) {
        if (list.isNullOrEmpty()) {
            binding.noBankDetailsTv.show()
            binding.bankDetailsRv.hide()
        } else binding.bankDetailsRv.apply {
            binding.noBankDetailsTv.hide()
            show()
            layoutManager = LinearLayoutManager(this@BankDetailsActivity)
            adapter = BankDetailsAdapter(
                context = this@BankDetailsActivity as Context,
                list = list,
                onEditClick = ::showEditBankAccountDialog,
                onDeleteClick = ::deleteBankDetails
            )
            clearItemDecorations()
            addItemDecoration(object : ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    super.getItemOffsets(outRect, view, parent, state)
                    val position = parent.getChildAdapterPosition(view)
                    if (position == 0) {
                        outRect.top = 20
                    }
                }
            })
        }
        lifecycleScope.launch {
            delay(1000)
            binding.swiper.isRefreshing = false
        }
    }

    private fun deleteBankDetails(bankDetails: BankDetails) {
        MyUtils.showDialog(
            context = this,
            title = "Delete Bank details",
            message = "Are you sure you want to delete this bank details?",
            positiveButtonAction = { viewModel.deleteBankDetails(bankDetails) },
            R.drawable.ic_bank,
            showCancelButton = true,
            positiveButtonText = "Delete"
        )
    }

    private fun showAddBankAccountDialog() {
        val builder = AlertDialog.Builder(this)
        val inflater = LayoutInflater.from(this)
        val binding = DialogBankDetailsBinding.inflate(inflater)
        builder.setView(binding.root)
        val dialog = builder.create()
        binding.buttonSubmit.setOnClickListener {
            binding.editTextBankName.error = null
            binding.editTextIFSC.error = null
            binding.editTextAccountNumber.error = null
            var bankName: String? = binding.editTextBankName.text.toString().trim()
            var accountNumber: String? = binding.editTextAccountNumber.text.toString().trim()
            var ifsc: String? = binding.editTextIFSC.text.toString().trim()
            var upiId: String? = binding.editTextUPI.text.toString().trim()

            // Perform validation if needed
            if (((bankName?.isNotEmpty() == true) && (accountNumber?.isNotEmpty() == true) && (ifsc?.isNotEmpty() == true)) || (upiId?.isNotEmpty() == true)) {
                if (bankName.isNullOrEmpty()) bankName = null
                if (accountNumber.isNullOrEmpty()) accountNumber = null
                if (ifsc.isNullOrEmpty()) ifsc = null
                if (upiId.isNullOrEmpty()) upiId = null
                viewModel.addBankDetails(bankName, accountNumber, ifsc, upiId, dialog)
            } else {
                toastError("Enter Details")
                var requested = false
                if (bankName.isNullOrEmpty()) {
                    binding.editTextBankName.error = "Bank Name Required"
                    requested = true
                    binding.editTextBankName.requestFocus()
                }
                if (accountNumber.isNullOrEmpty()) {
                    binding.editTextAccountNumber.error = "Account Number Required"
                    if (!requested) binding.editTextAccountNumber.requestFocus()
                    requested = true
                }
                if (ifsc.isNullOrEmpty()) {
                    binding.editTextIFSC.error = "IFSC Code Required"
                    if (!requested) binding.editTextIFSC.requestFocus()
                    requested = true
                }
                if (upiId.isNullOrEmpty()) {
                    binding.editTextIFSC.error = "UPI Required"
                    if (!requested) binding.editTextIFSC.requestFocus()
                    requested = true
                }
            }
        }
        binding.backBtn.setOnClickListener { dialog.hide() }
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        fun checkTextFields() {
            val upiIsEmpty = binding.editTextUPI.text.toString().trim().isEmpty()

            binding.textInputLayoutUPI.isEnabled = isAllEmpty(
                binding.editTextBankName, binding.editTextAccountNumber, binding.editTextIFSC
            )
            binding.textInputLayoutBankName.isEnabled = upiIsEmpty
            binding.textInputLayoutAccountNumber.isEnabled = upiIsEmpty
            binding.textInputLayoutIFSC.isEnabled = upiIsEmpty
        }
        object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                checkTextFields()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        }.apply {
            binding.editTextBankName.addTextChangedListener(this)
            binding.editTextAccountNumber.addTextChangedListener(this)
            binding.editTextIFSC.addTextChangedListener(this)
            binding.editTextUPI.addTextChangedListener(this)
        }
        dialog.show()
    }

    private fun showEditBankAccountDialog(bankDetails: BankDetails) {
        if (bankDetails.id == null) {
            toastError("Something went wrong")
            return
        }
        val builder = AlertDialog.Builder(this)
        val inflater = LayoutInflater.from(this)
        val binding = DialogBankDetailsBinding.inflate(inflater)
        builder.setView(binding.root)
        val dialog = builder.create()
        binding.buttonSubmit.setOnClickListener {
            binding.editTextBankName.error = null
            binding.editTextIFSC.error = null
            binding.editTextAccountNumber.error = null
            var bankName: String? = binding.editTextBankName.text.toString().trim()
            var accountNumber: String? = binding.editTextAccountNumber.text.toString().trim()
            var ifsc: String? = binding.editTextIFSC.text.toString().trim()
            var upiId: String? = binding.editTextUPI.text.toString().trim()
            if (((bankName?.isNotEmpty() == true) && (accountNumber?.isNotEmpty() == true) && (ifsc?.isNotEmpty() == true)) || (upiId?.isNotEmpty() == true)) {
                if (bankName.isNullOrEmpty()) bankName = null
                if (accountNumber.isNullOrEmpty()) accountNumber = null
                if (ifsc.isNullOrEmpty()) ifsc = null
                if (upiId.isNullOrEmpty()) upiId = null
                viewModel
                    .updateBankDetails(bankName, accountNumber, ifsc, upiId, dialog, bankDetails.id)
            } else {
                toastError("Enter Details")
                var requested = false
                if (bankName.isNullOrEmpty()) {
                    binding.editTextBankName.error = "Bank Name Required"
                    requested = true
                    binding.editTextBankName.requestFocus()
                }
                if (accountNumber.isNullOrEmpty()) {
                    binding.editTextAccountNumber.error = "Account Number Required"
                    if (!requested) binding.editTextAccountNumber.requestFocus()
                    requested = true
                }
                if (ifsc.isNullOrEmpty()) {
                    binding.editTextIFSC.error = "IFSC Code Required"
                    if (!requested) binding.editTextIFSC.requestFocus()
                    requested = true
                }
                if (upiId.isNullOrEmpty()) {
                    binding.editTextIFSC.error = "UPI Required"
                    if (!requested) binding.editTextIFSC.requestFocus()
                    requested = true
                }
            }
        }
        binding.editTextBankName.setText(bankDetails.bank_name)
        binding.editTextAccountNumber.setText(bankDetails.account_number)
        binding.editTextIFSC.setText(bankDetails.ifsc_code)
        binding.editTextUPI.setText(bankDetails.upi_id)
        binding.backBtn.setOnClickListener { dialog.hide() }
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        fun checkTextFields() {
            val upi = binding.editTextUPI.text.toString().trim()

            binding.textInputLayoutUPI.isEnabled = isAllEmpty(
                binding.editTextBankName, binding.editTextAccountNumber, binding.editTextIFSC
            )
            binding.textInputLayoutBankName.isEnabled = upi.isEmpty()
            binding.textInputLayoutAccountNumber.isEnabled = upi.isEmpty()
            binding.textInputLayoutIFSC.isEnabled = upi.isEmpty()
        }
        object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                checkTextFields()
            }

            override fun afterTextChanged(s: Editable?) {

            }
        }.apply {
            binding.editTextBankName.addTextChangedListener(this)
            binding.editTextAccountNumber.addTextChangedListener(this)
            binding.editTextIFSC.addTextChangedListener(this)
            binding.editTextUPI.addTextChangedListener(this)
        }
        checkTextFields()
        dialog.show()
    }
}