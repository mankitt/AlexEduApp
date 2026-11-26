package com.example.alexeduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.alexeduapp.database.AppDao

class AppViewModelFactory(private val dao: AppDao) : ViewModelProvider.Factory {
   override fun <T : ViewModel> create(modelClass: Class<T>): T {
       require(modelClass == AppViewModel::class.java) { "Unsupported ViewModel: ${modelClass.name}" }
       @Suppress("UNCHECKED_CAST")
       return AppViewModel(dao) as T
   }
}
