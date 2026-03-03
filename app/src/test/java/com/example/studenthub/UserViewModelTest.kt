package com.example.studenthub

import com.example.studenthub.model.UserModel
import com.example.studenthub.repository.UserRepo
import com.example.studenthub.viewModel.UserViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class UserViewModelTest {

    // ── Test Case 1: Login Success ────────────────────────────────────────
    @Test
    fun login_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Login success")
            null
        }.`when`(repo).login(eq("anil@gmail.com"), eq("Hello@123"), any())

        var successResult = false
        var messageResult = ""
        viewModel.login("anil@gmail.com", "Hello@123") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Login success", messageResult)
        verify(repo).login(eq("anil@gmail.com"), eq("Hello@123"), any())
    }

    // ── Test Case 2: Login Failure ────────────────────────────────────────
    @Test
    fun login_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Invalid credentials")
            null
        }.`when`(repo).login(eq("anil@gmail.com"), eq("wrongpass"), any())

        var successResult = true
        var messageResult = ""
        viewModel.login("anil@gmail.com", "wrongpass") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Invalid credentials", messageResult)
        verify(repo).login(eq("anil@gmail.com"), eq("wrongpass"), any())
    }

    // ── Test Case 3: Register Success ─────────────────────────────────────
    @Test
    fun register_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(true, "Registration success", "user_abc123")
            null
        }.`when`(repo).register(eq("newuser@gmail.com"), eq("Hello@123"), any())

        var successResult = false
        var messageResult = ""
        var uidResult = ""
        viewModel.register("newuser@gmail.com", "Hello@123") { success, msg, uid ->
            successResult = success
            messageResult = msg
            uidResult = uid
        }

        assertTrue(successResult)
        assertEquals("Registration success", messageResult)
        assertEquals("user_abc123", uidResult)
        verify(repo).register(eq("newuser@gmail.com"), eq("Hello@123"), any())
    }

    // ── Test Case 4: Register Failure (email already used) ────────────────
    @Test
    fun register_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(false, "Email already in use", "")
            null
        }.`when`(repo).register(eq("anil@gmail.com"), eq("Hello@123"), any())

        var successResult = true
        var messageResult = ""
        viewModel.register("anil@gmail.com", "Hello@123") { success, msg, _ ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Email already in use", messageResult)
        verify(repo).register(eq("anil@gmail.com"), eq("Hello@123"), any())
    }

    // ── Test Case 5: Add User To Database Success ──────────────────────────
    @Test
    fun addUserToDatabase_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        val user = UserModel(
            id = "user_abc123",
            firstName = "Anil",
            lastName = "KC",
            gender = "Male",
            dob = "01/01/2000",
            email = "anil@gmail.com"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "User saved")
            null
        }.`when`(repo).addUserToDatabase(eq("user_abc123"), eq(user), any())

        var successResult = false
        var messageResult = ""
        viewModel.addUserToDatabase("user_abc123", user) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("User saved", messageResult)
        verify(repo).addUserToDatabase(eq("user_abc123"), eq(user), any())
    }

    // ── Test Case 6: Add User To Database Failure ──────────────────────────
    @Test
    fun addUserToDatabase_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        val user = UserModel(id = "user_abc123", email = "anil@gmail.com")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Failed to save user")
            null
        }.`when`(repo).addUserToDatabase(eq("user_abc123"), eq(user), any())

        var successResult = true
        viewModel.addUserToDatabase("user_abc123", user) { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
        verify(repo).addUserToDatabase(eq("user_abc123"), eq(user), any())
    }

    // ── Test Case 7: Edit Profile Success ─────────────────────────────────
    @Test
    fun editProfile_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        val updatedUser = UserModel(
            id = "user_abc123",
            firstName = "Anil",
            lastName = "KC",
            gender = "Male",
            dob = "01/01/2000",
            email = "anil@gmail.com",
            profileImageUrl = ""
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Profile updated")
            null
        }.`when`(repo).editProfile(eq("user_abc123"), eq(updatedUser), any())

        var successResult = false
        var messageResult = ""
        viewModel.editProfile("user_abc123", updatedUser) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Profile updated", messageResult)
        verify(repo).editProfile(eq("user_abc123"), eq(updatedUser), any())
    }

    // ── Test Case 8: Edit Profile Failure ─────────────────────────────────
    @Test
    fun editProfile_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        val updatedUser = UserModel(id = "user_abc123")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Update failed")
            null
        }.`when`(repo).editProfile(eq("user_abc123"), eq(updatedUser), any())

        var successResult = true
        var messageResult = ""
        viewModel.editProfile("user_abc123", updatedUser) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Update failed", messageResult)
        verify(repo).editProfile(eq("user_abc123"), eq(updatedUser), any())
    }

    // ── Test Case 9: Delete Account Success ───────────────────────────────
    @Test
    fun deleteAccount_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Account deleted")
            null
        }.`when`(repo).deleteAccount(eq("user_abc123"), any())

        var successResult = false
        var messageResult = ""
        viewModel.deleteAccount("user_abc123") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Account deleted", messageResult)
        verify(repo).deleteAccount(eq("user_abc123"), any())
    }

    // ── Test Case 10: Delete Account Failure ──────────────────────────────
    @Test
    fun deleteAccount_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Deletion failed")
            null
        }.`when`(repo).deleteAccount(eq("user_abc123"), any())

        var successResult = true
        viewModel.deleteAccount("user_abc123") { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
        verify(repo).deleteAccount(eq("user_abc123"), any())
    }
}