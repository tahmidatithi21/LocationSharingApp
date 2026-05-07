package com.example.job3locatitonapp.ViewModel

import com.example.job3locatitonapp.AppUsers
import com.example.job3locatitonapp.Repo.UserRepository
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel


class FriendListViewModel(private val repo: UserRepository)
    : ViewModel() {
    private val _userList = MutableLiveData<List<AppUsers>>()
    val userList: LiveData<List<AppUsers>> get() = _userList
    fun fetchUsers(){
        repo.getAllUsers { list ->
            _userList.postValue(list)
        }
    }

    fun logOut() {
        TODO("Not yet implemented")
    }
    //logout

}