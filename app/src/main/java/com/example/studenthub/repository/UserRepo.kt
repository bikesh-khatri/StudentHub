package com.example.studenthub.repository

import com.example.studenthub.model.UserModel

interface UserRepo {

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    )
//register
    fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    )
// Add user to database
    fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    )
//forget password
    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    )
//delete account
    fun deleteAccount(
        userId: String,
        callback: (Boolean, String) -> Unit
    )
// edit profile
    fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    )
//get user by id
    fun getUserById(
        userId: String,
        callback: (Boolean, String, UserModel?) -> Unit
    )
    //get user

    fun getAllUser(
        callback: (Boolean, String, List<UserModel>?) -> Unit
    )
}
