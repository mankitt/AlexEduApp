package com.example.alexeduapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alexeduapp.database.AppDao
import com.example.alexeduapp.database.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AppViewModel(private val dao: AppDao) : ViewModel() {

   val users: Flow<List<User>> = dao.getAllUsers()

   fun addUser(username: String) {
       viewModelScope.launch {
           val user = User(username = username)
           dao.insert(user)
       }
   }

   fun clearUsers() {
       viewModelScope.launch {
           dao.deleteAll()
       }
   }
}
