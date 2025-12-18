package com.example.studenthub.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.studenthub.model.UserModel
import com.example.studenthub.repository.UserRepo
import com.google.firebase.auth.FirebaseAuth

class UserViewModel(private val repo: UserRepo) : ViewModel() {

    private val _user = MutableLiveData<UserModel?>()
    val user: MutableLiveData<UserModel?> get() = _user

    private val _allUsers = MutableLiveData<List<UserModel>?>()
    val allUsers: MutableLiveData<List<UserModel>?> get() = _allUsers

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        repo.login(email, password, callback)
    }

    fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        repo.register(email, password, callback)
    }

    fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        repo.addUserToDatabase(userId, model, callback)
    }

    fun forgetPassword(email: String, callback: (Boolean, String?) -> Unit) {
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
            .addOnSuccessListener {
                callback(true, "Reset email sent")
            }
            .addOnFailureListener { exception ->
                callback(false, exception.message)
            }
    }
    fun deleteAccount(userId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAccount(userId, callback)
    }

    fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        repo.editProfile(userId, model, callback)
    }

    fun getUserById(userId: String) {
        repo.getUserById(userId) { success, _, user ->
            if (success) {
                _user.postValue(user)
            }
        }
    }

    fun getAllUser() {
        repo.getAllUser { success, _, users ->
            if (success) {
                _allUsers.postValue(users)
            }
        }
    }
}
