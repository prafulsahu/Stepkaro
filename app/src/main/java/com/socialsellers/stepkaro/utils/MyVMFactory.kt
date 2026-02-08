package com.socialsellers.stepkaro.utils

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MyVMFactory(private val application: Application) :
    ViewModelProvider.AndroidViewModelFactory(application) {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (AndroidViewModel::class.java.isAssignableFrom(modelClass)) {
            try {
                val constructor = modelClass.getConstructor(Application::class.java)
                return constructor.newInstance(application)
            } catch (e: NoSuchMethodException) {
                throw RuntimeException("Missing ViewModel constructor for AndroidViewModel. Please make sure your ViewModel has a constructor that accepts an Application.", e)
            }
        } else {
            try {
                return modelClass.newInstance()
            } catch (e: InstantiationException) {
                throw RuntimeException("Cannot create an instance of $modelClass", e)
            } catch (e: IllegalAccessException) {
                throw RuntimeException("Cannot create an instance of $modelClass", e)
            }
        }
    }
}