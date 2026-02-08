package com.socialsellers.stepkaro.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialsellers.stepkaro.databinding.ItemBankDetailsBinding
import com.socialsellers.stepkaro.models.user.bankdetails.BankDetails
import com.socialsellers.stepkaro.utils.MyUtils.hide
import com.socialsellers.stepkaro.utils.MyUtils.show

class BankDetailsAdapter(
    val context: Context,
    val list: List<BankDetails>,
    val onEditClick: (BankDetails) -> Unit,
    val onDeleteClick: (BankDetails) -> Unit
) :
    RecyclerView.Adapter<BankDetailsAdapter.BankDetailsViewHolder>() {
    inner class BankDetailsViewHolder(val itemBankDetailsBinding: ItemBankDetailsBinding) :
        RecyclerView.ViewHolder(itemBankDetailsBinding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BankDetailsViewHolder {
        val itemBankDetailsBinding =
            ItemBankDetailsBinding.inflate(LayoutInflater.from(context), parent, false)
        return BankDetailsViewHolder(itemBankDetailsBinding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: BankDetailsViewHolder, position: Int) {
        val binding = holder.itemBankDetailsBinding
        val bankDetails = list[position]
        binding.editDetails.setOnClickListener {
            onEditClick.invoke(bankDetails)
        }
        binding.deleteDetails.setOnClickListener {
            onDeleteClick.invoke(bankDetails)
        }
        if (bankDetails.upi_id.isNullOrEmpty()) {
            binding.bankDetailsLayout.show()
            binding.upiIdValue.hide()
            bankDetails.bank_name
                ?.let {
                    binding.bankNameValue.show()
                    binding.initial.show()
                    binding.bankNameValue.text = bankDetails.bank_name
                    binding.initial.text = getBankOneLetterInitial(bankDetails.bank_name)
                } ?: run {
                binding.bankNameValue.hide()
                binding.initial.hide()
            }
            binding.accountNumberValue.text = bankDetails.account_number
            binding.ifscValue.text = bankDetails.ifsc_code
        } else {
            // Show UPI ID
            binding.bankDetailsLayout.hide()
            binding.upiIdValue.show()
            binding.upiIdValue.text = bankDetails.upi_id
            binding.initial.text = bankDetails.upi_id[0].toString().uppercase()
        }
    }

    private fun getBankOneLetterInitial(bankName: String): String {
        val words = bankName.split(" ")
        // Iterate through the words, skipping "bank" and "of".
        for (word in words) {
            if (word.equals("bank", ignoreCase = true) || word.equals("of", ignoreCase = true)) {
                continue
            }
            return word.first().uppercase()
        }
        return "B"
    }
}
