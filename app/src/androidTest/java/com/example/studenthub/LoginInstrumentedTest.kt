package com.example.studenthub

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.studenthub.model.UserModel
import com.example.studenthub.repository.UserRepo
import com.example.studenthub.view.DashboardActivity
import com.example.studenthub.view.LoginActivity
import com.example.studenthub.view.RegistrationActivity
import com.example.studenthub.viewModel.UserViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginInstrumentedTest {

    private var loginShouldSucceed = true

    private val fakeRepo = object : UserRepo {
        override fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
            if (loginShouldSucceed) callback(true, "Login successful")
            else callback(false, "Invalid credentials")
        }
        override fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {}
        override fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
        override fun deleteAccount(userId: String, callback: (Boolean, String) -> Unit) {}
        override fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {}
        override fun getUserById(userId: String, callback: (Boolean, String, UserModel?) -> Unit) {}
        override fun getAllUser(callback: (Boolean, String, List<UserModel>?) -> Unit) {}
        override fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {}
    }

    @get:Rule
    val composeRule = createAndroidComposeRule<LoginActivity>()

    @Before
    fun setup() {
        Intents.init()
        // ★ mutableStateOf in LoginActivity means this swap triggers recomposition
        composeRule.activity.runOnUiThread {
            composeRule.activity.viewModel = UserViewModel(fakeRepo)
        }
        composeRule.waitForIdle()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    // Test 1: Valid login navigates to Dashboard
    @Test
    fun loginToDashboard_success() {
        loginShouldSucceed = true
        composeRule.onNodeWithTag("emailField").performTextInput("anil@gmail.com")
        composeRule.onNodeWithTag("passwordField").performTextInput("Hello@123")
        composeRule.onNodeWithTag("LoginButton").performClick()
        composeRule.waitForIdle()
        intended(hasComponent(DashboardActivity::class.java.name))
    }

    // Test 2: Navigate to Registration screen
    @Test
    fun navigateToRegistration() {
        composeRule.onNodeWithTag("goToRegister").performClick()
        composeRule.waitForIdle()
        intended(hasComponent(RegistrationActivity::class.java.name))
    }

    // Test 3: Email field accepts input
    @Test
    fun emailField_acceptsInput() {
        composeRule.onNodeWithTag("emailField").performTextInput("test@gmail.com")
        composeRule.onNodeWithTag("emailField").assertIsDisplayed()
    }

    // Test 4: Password field accepts input
    @Test
    fun passwordField_acceptsInput() {
        composeRule.onNodeWithTag("passwordField").performTextInput("Hello@123")
        composeRule.onNodeWithTag("passwordField").assertIsDisplayed()
    }

    // Test 5: Login button is visible
    @Test
    fun loginButton_isVisible() {
        composeRule.onNodeWithTag("LoginButton").assertIsDisplayed()
    }

    // Test 6: Wrong credentials stays on login
    @Test
    fun loginWithWrongCredentials_staysOnLogin() {
        loginShouldSucceed = false
        composeRule.onNodeWithTag("emailField").performTextInput("wrong@gmail.com")
        composeRule.onNodeWithTag("passwordField").performTextInput("wrongpass")
        composeRule.onNodeWithTag("LoginButton").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("LoginButton").assertIsDisplayed()
    }

    // Test 7: Empty email stays on login
    @Test
    fun loginWithEmptyEmail_staysOnLogin() {
        composeRule.onNodeWithTag("passwordField").performTextInput("Hello@123")
        composeRule.onNodeWithTag("LoginButton").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("LoginButton").assertIsDisplayed()
    }

    // Test 8: Empty password stays on login
    @Test
    fun loginWithEmptyPassword_staysOnLogin() {
        composeRule.onNodeWithTag("emailField").performTextInput("anil@gmail.com")
        composeRule.onNodeWithTag("LoginButton").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("LoginButton").assertIsDisplayed()
    }

    // Test 9: StudentHub title is visible
    @Test
    fun studentHubTitle_isVisible() {
        composeRule.onNodeWithText("StudentHub").assertIsDisplayed()
    }

    // Test 10: Sign Up link is visible
    @Test
    fun signUpLink_isVisible() {
        composeRule.onNodeWithTag("goToRegister").assertIsDisplayed()
    }
}