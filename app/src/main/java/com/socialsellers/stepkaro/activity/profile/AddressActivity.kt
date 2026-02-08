package com.socialsellers.stepkaro.activity.profile

import android.R
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.socialsellers.stepkaro.Temp
import com.socialsellers.stepkaro.adapters.address.AddressListingAdapter
import com.socialsellers.stepkaro.databinding.ActivityAddressBinding
import com.socialsellers.stepkaro.databinding.FragmentAddAddressBinding
import com.socialsellers.stepkaro.models.address.get.AddressItem
import com.socialsellers.stepkaro.models.address.post.AddressAddReq
import com.socialsellers.stepkaro.models.address.put.AddressDTO
import com.socialsellers.stepkaro.models.pincode.PostOffice
import com.socialsellers.stepkaro.utils.DataStore
import com.socialsellers.stepkaro.utils.MyUtils
import com.socialsellers.stepkaro.workers.AddressWorker
import com.socialsellers.stepkaro.workers.PostalPinCode
import kotlinx.coroutines.launch

class AddressActivity : AppCompatActivity() {

    lateinit var bind: ActivityAddressBinding
    private lateinit var addressRv: RecyclerView
    lateinit var viewModel: AddressVM
    private var areaList: MutableList<String> = mutableListOf()

    private lateinit var areaSpinner: Spinner
    private lateinit var nameET: TextInputEditText
    private lateinit var mobileET: TextInputEditText
//    private lateinit var emailET: TextInputEditText
    private lateinit var houseNoET: TextInputEditText
    private lateinit var addressLine1ET: TextInputEditText
    private lateinit var addressLine2ET: TextInputEditText
    private lateinit var pincodeET: TextInputEditText
    private lateinit var cityET: TextView
    private lateinit var stateET: TextView

    private lateinit var nameETL: TextInputLayout
    private lateinit var gstETL: TextInputLayout
    private lateinit var transportNameET: TextInputEditText
    private lateinit var bookingET: TextInputEditText
    private lateinit var transportNameETL: TextInputLayout
    private lateinit var bookingETL: TextInputLayout
    private lateinit var mobileETL: TextInputLayout
    private lateinit var emailETL: TextInputLayout
    private lateinit var houseNoETL: TextInputLayout
    private lateinit var addressLine1ETL: TextInputLayout
    private lateinit var addressLine2ETL: TextInputLayout
    private lateinit var pincodeETL: TextInputLayout

    private lateinit var token: String
    private lateinit var adapter: AddressListingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        bind = ActivityAddressBinding.inflate(layoutInflater)
        setContentView(bind.root)

        viewModel = ViewModelProvider(this)[AddressVM::class.java]
        token = DataStore(this).getUserToken()
        addressRv = bind.addressRv
        bind.backbtn.setOnClickListener { finish() }

        lifecycleScope.launch {
            getData()
        }

        lifecycleScope.launchWhenStarted {
            viewModel.addressData.collect {
                bind.txtNoAddress.visibility= View.VISIBLE
                if (it != null && !it.data.isNullOrEmpty()) {
                    adapter = AddressListingAdapter(
                        data = it,
                        context = this@AddressActivity,
                        deleteAction = ::deleteAddress,
                        ::editAddress
                    )
                    addressRv.adapter = adapter
                    bind.txtNoAddress.visibility= View.GONE
                }
            }
        }

        bind.addressSwiper.setOnRefreshListener {
            lifecycleScope.launch {
                getData()
            }
        }

        bind.addNewAddressBtn.setOnClickListener {
            popAddAddress()
        }

    }

    private suspend fun getData() {
        val uid = DataStore(this).getUserData().id
        bind.addressSwiper.isRefreshing = true
        viewModel.getAddressList(token, uid!!)
        bind.addressSwiper.isRefreshing = false
    }

    private fun editAddress(item: AddressItem) {
        val dialog = BottomSheetDialog(this)
        val bindBS = FragmentAddAddressBinding.inflate(layoutInflater)
        val view = bindBS.root

        val pinLoad = bindBS.loadingPincode
        pinLoad.isVisible = false

        val addLoad = bindBS.loadingAddAddress
        addLoad.isVisible = false

        bindBS.closeBS.setOnClickListener {
            dialog.dismiss()
        }

        nameET = bindBS.addNameET
        mobileET = bindBS.addMobileET
        transportNameET = bindBS.transportET
        bookingET = bindBS.bookingStationET
//        emailET = bindBS.addEmailET
        houseNoET = bindBS.houseNoET
        addressLine1ET = bindBS.addLine1ET
        addressLine2ET = bindBS.addLine2ET
        pincodeET = bindBS.pincodeET
        cityET = bindBS.cityTXT
        stateET = bindBS.stateTXT

        nameETL = bindBS.addNameETL
        gstETL = bindBS.gstETL
        mobileETL = bindBS.addMobileETL
        transportNameETL = bindBS.transportETL
        bookingETL = bindBS.bookingStationETL
//        emailETL = bindBS.addEmailETL
        houseNoETL = bindBS.houseNoETL
        addressLine1ETL = bindBS.addLine1ETL
        addressLine2ETL = bindBS.addLine2ETL
        pincodeETL = bindBS.pincodeETL

        areaSpinner = bindBS.areaSpinner
        gstETL.visibility=View.GONE
        bindBS.layoutUploadDocument.visibility =View.GONE

        pincodeET.addTextChangedListener {
            if (!it.isNullOrEmpty()) {
                if (it.toString().length == 6) {
                    lifecycleScope.launch {
                        pinLoad.isVisible = true
                        val pinInfo = PostalPinCode().get(it.toString())
                        if (pinInfo != null) {
                            //Set State & City
                            stateET.setText(pinInfo[0].State)
                            cityET.setText(pinInfo[0].District)
                            pincodeETL.error = null
                            setAreaSpinner(pinInfo)
                            //Set Area Spinner
                        } else {
                            pincodeETL.error = "Invalid Pincode"
                        }
                        pinLoad.isVisible = false
                    }
                }
            }
        }

        bindBS.submitBtnAddAddress.text = "Update"

        bindBS.titleAdd.text = "Update Address"

        nameET.setText(item.name)
        mobileET.setText(item.phone)
//        emailET.setText(item.email)
        houseNoET.setText(item.houseNumber)
        addressLine1ET.setText(item.addressLine1)
        addressLine2ET.setText(item.addressLine2)
        pincodeET.setText(item.pincode)
        transportNameET.setText(item.transportName)
        bookingET.setText(item.bookingStation)

        bindBS.submitBtnAddAddress.setOnClickListener {
            val valRes = validateAddBox()
            if (valRes) {
                lifecycleScope.launch {
                    addLoad.isVisible = true
                    val result = startUpdatingAddress(item.id)
                    addLoad.isVisible = false
                    if (result) {
                        MyUtils.toastSuccess(this@AddressActivity, "Address Updated")
                        getData()
                        dialog.dismiss()
                    } else {
                        MyUtils.toastError(this@AddressActivity, "Failed to Update Address try again !!")
                    }
                }

            }
        }

        dialog.setCancelable(false)
        dialog.setContentView(view)
        dialog.show()
    }

    private fun deleteAddress(item: AddressItem, position: Int) {
        lifecycleScope.launch {
            bind.addressSwiper.isRefreshing = true
            val res = AddressWorker(token).delete(item.id)
            bind.addressSwiper.isRefreshing = false
            if (res) {
                MyUtils.toastSuccess(this@AddressActivity, "Address Deleted")
                adapter.data.data?.remove(item)
                adapter.notifyItemRemoved(position)
                if(adapter.data.data.isNullOrEmpty())
                    bind.txtNoAddress.visibility= View.VISIBLE
            } else {
                MyUtils.toastError(this@AddressActivity, "Failed to delete Address")
            }
        }
    }

    private fun popAddAddress() {
        val dialog = BottomSheetDialog(this)
        val bindBS = FragmentAddAddressBinding.inflate(layoutInflater)
        val view = bindBS.root

        val pinLoad = bindBS.loadingPincode
        pinLoad.isVisible = false

        val addLoad = bindBS.loadingAddAddress
        addLoad.isVisible = false

        bindBS.closeBS.setOnClickListener {
            dialog.dismiss()
        }

        nameET = bindBS.addNameET
        mobileET = bindBS.addMobileET
        transportNameET = bindBS.transportET
        bookingET = bindBS.bookingStationET
//        emailET = bindBS.addEmailET
        houseNoET = bindBS.houseNoET
        addressLine1ET = bindBS.addLine1ET
        addressLine2ET = bindBS.addLine2ET
        pincodeET = bindBS.pincodeET
        cityET = bindBS.cityTXT
        stateET = bindBS.stateTXT

        nameETL = bindBS.addNameETL
        gstETL = bindBS.gstETL
        mobileETL = bindBS.addMobileETL
        emailETL = bindBS.addEmailETL
        houseNoETL = bindBS.houseNoETL
        addressLine1ETL = bindBS.addLine1ETL
        addressLine2ETL = bindBS.addLine2ETL
        pincodeETL = bindBS.pincodeETL

        areaSpinner = bindBS.areaSpinner

        nameET.setText(Temp.userInfoGlobal?.name ?: "")
        var phone= Temp.userInfoGlobal?.phone ?: ""
        if(!phone.isNullOrEmpty())
            mobileET.setText(phone.replace("+91",""))
//        emailET.setText(Temp.userInfoGlobal?.email ?: "")

        gstETL.visibility = View.GONE
        bindBS.layoutUploadDocument.visibility = View.GONE

        pincodeET.addTextChangedListener {
            if (!it.isNullOrEmpty()) {
                if (it.toString().length == 6) {
                    lifecycleScope.launch {
                        pinLoad.isVisible = true
                        val pinInfo = PostalPinCode().get(it.toString())
                        if (pinInfo != null) {
                            //Set State & City
                            bindBS.pinInfo.text = "${pinInfo[0].District}, ${pinInfo[0].State}, ${pinInfo[0].Country}"
                            stateET.setText(pinInfo[0].State)
                            cityET.setText(pinInfo[0].District)
                            pincodeETL.error = null
                            setAreaSpinner(pinInfo)
                            //Set Area Spinner
                        } else {
                            pincodeETL.error = "Invalid Pincode"
                        }
                        pinLoad.isVisible = false
                    }
                }
            }
        }

        bindBS.submitBtnAddAddress.setOnClickListener {
            val valRes = validateAddBox()
            if (valRes) {
                lifecycleScope.launch {
                    addLoad.isVisible = true
                    val result = startAddingAddress()
                    addLoad.isVisible = false
                    if (result) {
                        MyUtils.toastSuccess(this@AddressActivity, "Address Added")
                        getData()
                        dialog.dismiss()
                    } else {
                        MyUtils.toastWarning(this@AddressActivity, "Failed to add address try again !!")
                    }
                }

            }
        }

        dialog.setCancelable(false)
        dialog.setContentView(view)
        dialog.show()


    }

    private suspend fun startAddingAddress(): Boolean {
        try {
            val addressReq = AddressAddReq(
                addressLine1 = addressLine1ET.text.toString(),
                addressLine2 = addressLine2ET.text.toString(),
                city = cityET.text.toString(),
                country = "INDIA",
                name = nameET.text.toString(),
                phone = mobileET.text.toString(),
//                email = emailET.text.toString(),
                area = areaList[areaSpinner.selectedItemPosition],
                pincode = pincodeET.text.toString(),
                state = stateET.text.toString(),
                transportName = transportNameET.text.toString().trim(),
                bookingStation = bookingET.text.toString().trim()
            )
            val token = DataStore(this).getUserToken()
            val resAddress = AddressWorker(token).addAddress(addressReq)
            return resAddress != null
        } catch (ex: Exception) {
            ex.printStackTrace()
            return false
        }

    }

    private suspend fun startUpdatingAddress(id: Int): Boolean {
        try {
            val addressDTO = AddressDTO(
                addressLine1 = addressLine1ET.text?.toString(),
                addressLine2 = addressLine2ET.text?.toString(),
                city = cityET.text?.toString(),
                houseNumber = houseNoET.text?.toString(),
                name = nameET.text?.toString(),
                phone = mobileET.text?.toString(),
//                email = emailET.text?.toString(),
                area = areaList[areaSpinner.selectedItemPosition],
                pincode = pincodeET.text?.toString(),
                state = stateET.text?.toString()
            )
            val token = DataStore(this).getUserToken()
            return AddressWorker(token).update(id, addressDTO)
        } catch (ex: Exception) {
            ex.printStackTrace()
            return false
        }

    }

    private fun lengthError(length: Int): String {
        return "It Should be at least $length characters long."
    }

    private fun validateAddBox(): Boolean {
        var isAllValid = true
        val reqMsg = "It's Required"

        //Name Validation
        if (nameET.text.isNullOrEmpty()) {
            nameETL.error = reqMsg
            isAllValid = false
        } else if (nameET.text.toString().length < 4) {
            nameETL.error = lengthError(4)
            isAllValid = false
        } else {
            nameETL.error = null
        }

        //Mobile Validation
        if (mobileET.text.isNullOrEmpty()) {
            mobileETL.error = reqMsg
            isAllValid = false
        } else if (mobileET.text.toString().length < 10) {
            mobileETL.error = "Phone Number needs to be of 10 Digits."
            isAllValid = false
        } else {
            mobileETL.error = null
        }

//        fun isMailReg(): Boolean {
//            val pattern = Pattern.compile(".+@.+\\.[a-z]+")
//            val matcher = pattern.matcher(emailET.text.toString())
//            return matcher.matches()
//        }

        //Email Validation
//        if (emailET.text.isNullOrEmpty()) {
//            emailETL.error = reqMsg
//            isAllValid = false
//        } else if (isMailReg()) {
//            emailETL.error = null
//        } else {
//            emailETL.error = "Invalid Email"
//            isAllValid = false
//        }

        //House No Validation
//        if (houseNoET.text.isNullOrEmpty()) {
//            houseNoETL.error = reqMsg
//            isAllValid = false
//        } else {
//            houseNoETL.error = null
//        }

        //Add Line 1 Validation
        if (addressLine1ET.text.isNullOrEmpty()) {
            addressLine1ETL.error = reqMsg
            isAllValid = false
        } else if (addressLine1ET.text.toString().length <= 6) {
            addressLine1ETL.error = lengthError(6)
            isAllValid = false
        } else {
            addressLine1ETL.error = null
        }

        //PINCODE Validation
        if (pincodeET.text.isNullOrEmpty()) {
            addressLine2ETL.error = reqMsg
            isAllValid = false
        } else if (pincodeET.text.toString().length != 6) {
            addressLine2ETL.error = lengthError(6)
            isAllValid = false
        } else {
            addressLine2ETL.error = null
        }

        return isAllValid
    }

    private fun setAreaSpinner(pinInfo: List<PostOffice>) {

        pinInfo.forEach {
            areaList.add(it.Name)
        }

        if (pinInfo.isNotEmpty()) {
            val areaAdapter =
                ArrayAdapter(this, R.layout.simple_dropdown_item_1line, areaList)
            areaSpinner.adapter = areaAdapter
        }


    }

}