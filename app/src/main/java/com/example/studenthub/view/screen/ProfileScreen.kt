package com.example.studenthub.view.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.studenthub.R
import com.example.studenthub.model.UserModel
import com.example.studenthub.view.LoginActivity
import com.example.studenthub.viewModel.UserViewModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import android.content.Intent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(padding: PaddingValues, userViewModel: UserViewModel) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: ""
    val primaryBlue = Color(0xFF0052CC)
    val userData by userViewModel.user.observeAsState()

    var firstName           by remember { mutableStateOf("") }
    var lastName            by remember { mutableStateOf("") }
    var dob                 by remember { mutableStateOf("") }
    var email               by remember { mutableStateOf("") }
    var profileImageUrl     by remember { mutableStateOf("") }
    var isUploadingPhoto    by remember { mutableStateOf(false) }

    var showEditDialog            by remember { mutableStateOf(false) }
    var showChangePasswordDialog  by remember { mutableStateOf(false) }
    var showLogoutDialog          by remember { mutableStateOf(false) }
    var showDeleteAccountDialog   by remember { mutableStateOf(false) }

    LaunchedEffect(userId) { userViewModel.getUserById(userId) }

    LaunchedEffect(userData) {
        userData?.let {
            firstName       = it.firstName
            lastName        = it.lastName
            dob             = it.dob
            email           = it.email
            profileImageUrl = it.profileImageUrl
        }
    }

    // ── Image picker — uploads to Cloudinary ────────────────────────────
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { pickedUri ->
            isUploadingPhoto = true
            MediaManager.get()
                .upload(pickedUri)
                .unsigned("s2miwqir")  // your Cloudinary unsigned preset
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String) {}
                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val cloudUrl = resultData["secure_url"] as String
                        val updatedModel = UserModel(
                            id              = userId,
                            firstName       = firstName,
                            lastName        = lastName,
                            gender          = userData?.gender ?: "",
                            dob             = dob,
                            email           = email,
                            profileImageUrl = cloudUrl
                        )
                        userViewModel.editProfile(userId, updatedModel) { success, _ ->
                            isUploadingPhoto = false
                            if (success) {
                                profileImageUrl = cloudUrl
                                Toast.makeText(context, "Profile picture updated", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    override fun onError(requestId: String, error: ErrorInfo) {
                        isUploadingPhoto = false
                        Toast.makeText(context, "Upload failed: ${error.description}", Toast.LENGTH_SHORT).show()
                    }

                    override fun onReschedule(requestId: String, error: ErrorInfo) {}
                })
                .dispatch()
        }
    }

    // ── Edit Profile Dialog ──────────────────────────────────────────────
    if (showEditDialog) {
        EditProfileDialog(
            firstName  = firstName,
            lastName   = lastName,
            dob        = dob,
            primaryBlue = primaryBlue,
            onDismiss  = { showEditDialog = false },
            onSave     = { newFirst, newLast, newDob ->
                val updated = UserModel(
                    id              = userId,
                    firstName       = newFirst,
                    lastName        = newLast,
                    gender          = userData?.gender ?: "",
                    dob             = newDob,
                    email           = email,
                    profileImageUrl = profileImageUrl
                )
                userViewModel.editProfile(userId, updated) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (success) {
                        firstName = newFirst
                        lastName  = newLast
                        dob       = newDob
                        showEditDialog = false
                        userViewModel.getUserById(userId)
                    }
                }
            }
        )
    }

    // ── Change Password Dialog ───────────────────────────────────────────
    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            primaryBlue = primaryBlue,
            onDismiss   = { showChangePasswordDialog = false },
            onSave      = { oldPass, newPass ->
                val credential = EmailAuthProvider.getCredential(currentUser?.email ?: "", oldPass)
                currentUser?.reauthenticate(credential)?.addOnCompleteListener { reauth ->
                    if (reauth.isSuccessful) {
                        currentUser.updatePassword(newPass).addOnCompleteListener { update ->
                            if (update.isSuccessful) {
                                Toast.makeText(context, "Password changed!", Toast.LENGTH_SHORT).show()
                                showChangePasswordDialog = false
                            } else {
                                Toast.makeText(context, update.exception?.message ?: "Failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Old password is incorrect", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    // ── Logout Dialog ────────────────────────────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text  = { Text("Are you sure you want to logout?") },
            confirmButton = {
                Button(
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        context.startActivity(
                            Intent(context, LoginActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Logout", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    // ── Delete Account Dialog ────────────────────────────────────────────
    if (showDeleteAccountDialog) {
        var deletePassword        by remember { mutableStateOf("") }
        var deletePasswordVisible by remember { mutableStateOf(false) }
        var deleteError           by remember { mutableStateOf("") }
        var isDeleting            by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteAccountDialog = false },
            title = { Text("Delete Account", fontWeight = FontWeight.Bold, color = Color.Red) },
            text  = {
                Column {
                    Text(
                        "This will permanently delete your account and all your data. This cannot be undone.",
                        fontSize = 13.sp, color = Color.DarkGray
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value         = deletePassword,
                        onValueChange = { deletePassword = it; deleteError = "" },
                        label         = { Text("Enter your password") },
                        visualTransformation = if (deletePasswordVisible)
                            VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon  = {
                            IconButton(onClick = { deletePasswordVisible = !deletePasswordVisible }) {
                                Icon(
                                    painterResource(
                                        if (deletePasswordVisible) R.drawable.baseline_visibility_off_24
                                        else R.drawable.baseline_visibility_24
                                    ),
                                    null, tint = Color.Gray
                                )
                            }
                        },
                        modifier  = Modifier.fillMaxWidth(),
                        shape     = RoundedCornerShape(8.dp),
                        isError   = deleteError.isNotEmpty()
                    )
                    if (deleteError.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(deleteError, color = Color.Red, fontSize = 12.sp)
                    }
                    if (isDeleting) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDeleting,
                    onClick = {
                        if (deletePassword.isEmpty()) { deleteError = "Enter your password"; return@Button }
                        isDeleting = true
                        val credential = EmailAuthProvider.getCredential(currentUser?.email ?: "", deletePassword)
                        currentUser?.reauthenticate(credential)?.addOnCompleteListener { reauth ->
                            if (reauth.isSuccessful) {
                                FirebaseDatabase.getInstance().getReference("books")
                                    .get().addOnSuccessListener { snapshot ->
                                        snapshot.children.forEach { child ->
                                            if (child.child("userId").getValue(String::class.java) == userId)
                                                child.ref.removeValue()
                                        }
                                    }
                                FirebaseDatabase.getInstance().getReference("Students").child(userId).removeValue()
                                currentUser.delete().addOnCompleteListener { deleteTask ->
                                    if (deleteTask.isSuccessful) {
                                        Toast.makeText(context, "Account deleted successfully", Toast.LENGTH_SHORT).show()
                                        context.startActivity(
                                            Intent(context, LoginActivity::class.java).apply {
                                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            }
                                        )
                                    } else {
                                        isDeleting = false
                                        deleteError = deleteTask.exception?.message ?: "Deletion failed"
                                    }
                                }
                            } else {
                                isDeleting = false
                                deleteError = "Incorrect password"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Delete Account", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }, enabled = !isDeleting) { Text("Cancel") }
            }
        )
    }

    // ── Main UI ──────────────────────────────────────────────────────────
    Column(
        Modifier
            .padding(padding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF5F5F5))
    ) {
        // Blue header with avatar
        Box(
            Modifier
                .fillMaxWidth()
                .background(primaryBlue, RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box {
                    // ── Profile image: URL (Cloudinary) or Base64 or placeholder ──
                    when {
                        isUploadingPhoto -> {
                            Box(
                                Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, Color.White, CircleShape)
                                    .background(Color.White.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        profileImageUrl.startsWith("http") -> {
                            AsyncImage(
                                model              = profileImageUrl,
                                contentDescription = "Profile Picture",
                                modifier           = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, Color.White, CircleShape),
                                contentScale       = ContentScale.Crop
                            )
                        }
                        profileImageUrl.isNotEmpty() -> {
                            // Legacy Base64 image
                            val bitmap = remember(profileImageUrl) {
                                try {
                                    val bytes = Base64.decode(profileImageUrl, Base64.DEFAULT)
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                } catch (_: Exception) { null }
                            }
                            if (bitmap != null) {
                                Image(
                                    bitmap             = bitmap.asImageBitmap(),
                                    contentDescription = "Profile Picture",
                                    modifier           = Modifier
                                        .size(100.dp)
                                        .clip(CircleShape)
                                        .border(3.dp, Color.White, CircleShape),
                                    contentScale       = ContentScale.Crop
                                )
                            } else {
                                PlaceholderAvatar()
                            }
                        }
                        else -> PlaceholderAvatar()
                    }

                    // Camera button — disabled while uploading
                    if (!isUploadingPhoto) {
                        IconButton(
                            onClick   = { imagePickerLauncher.launch("image/*") },
                            modifier  = Modifier
                                .align(Alignment.BottomEnd)
                                .size(32.dp)
                                .background(Color.White, CircleShape)
                        ) {
                            Icon(
                                painterResource(R.drawable.baseline_photo_camera_24),
                                contentDescription = "Change photo",
                                tint               = primaryBlue,
                                modifier           = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("$firstName $lastName", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(email, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                if (isUploadingPhoto) {
                    Spacer(Modifier.height(6.dp))
                    Text("Uploading photo...", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Personal info card
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape  = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Personal Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = primaryBlue)
                Spacer(Modifier.height(12.dp))
                ProfileInfoRow(R.drawable.baseline_person_24, "First Name", firstName)
                Divider(Modifier.padding(vertical = 8.dp))
                ProfileInfoRow(R.drawable.baseline_person_24, "Last Name", lastName)
                Divider(Modifier.padding(vertical = 8.dp))
                ProfileInfoRow(R.drawable.baseline_email_24, "Email", email)
                Divider(Modifier.padding(vertical = 8.dp))
                ProfileInfoRow(R.drawable.baseline_calendar_today_24, "Date of Birth", dob)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Actions card
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape  = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(Modifier.padding(8.dp)) {
                ProfileActionRow(R.drawable.baseline_edit_24,   "Edit Profile",      primaryBlue) { showEditDialog = true }
                Divider(Modifier.padding(horizontal = 16.dp))
                ProfileActionRow(R.drawable.baseline_lock_24,   "Change Password",   primaryBlue) { showChangePasswordDialog = true }
                Divider(Modifier.padding(horizontal = 16.dp))
                ProfileActionRow(R.drawable.baseline_logout_24, "Logout",  Color.Red, Color.Red) { showLogoutDialog = true }
                Divider(Modifier.padding(horizontal = 16.dp))
                ProfileActionRow(R.drawable.baseline_delete_24, "Delete Account", Color.Red, Color.Red) { showDeleteAccountDialog = true }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ── Placeholder avatar when no image ─────────────────────────────────────────
@Composable
fun PlaceholderAvatar() {
    Image(
        painter            = painterResource(R.drawable.baseline_person_24),
        contentDescription = "Profile Picture",
        modifier           = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .border(3.dp, Color.White, CircleShape)
            .background(Color.White, CircleShape),
        contentScale       = ContentScale.Crop
    )
}

// ── Helper Composables ────────────────────────────────────────────────────────
@Composable
fun ProfileInfoRow(icon: Int, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, tint = Color.Gray, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value.ifEmpty { "—" }, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ProfileActionRow(
    icon: Int, label: String,
    iconTint: Color = Color.Gray, textColor: Color = Color.Black,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, fontSize = 15.sp, color = textColor, modifier = Modifier.weight(1f))
        Icon(painterResource(R.drawable.baseline_arrow_forward_ios_24), null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun EditProfileDialog(
    firstName: String, lastName: String, dob: String,
    primaryBlue: Color, onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var newFirst by remember { mutableStateOf(firstName) }
    var newLast  by remember { mutableStateOf(lastName) }
    var newDob   by remember { mutableStateOf(dob) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text  = {
            Column {
                OutlinedTextField(value = newFirst, onValueChange = { newFirst = it }, label = { Text("First Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = newLast,  onValueChange = { newLast  = it }, label = { Text("Last Name") },  modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = newDob,   onValueChange = { newDob   = it }, label = { Text("Date of Birth (dd/mm/yyyy)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp))
            }
        },
        confirmButton = {
            Button(onClick = { onSave(newFirst, newLast, newDob) }, colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ChangePasswordDialog(
    primaryBlue: Color, onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var oldPassword     by remember { mutableStateOf("") }
    var newPassword     by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var oldVisible      by remember { mutableStateOf(false) }
    var newVisible      by remember { mutableStateOf(false) }
    var error           by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Password", fontWeight = FontWeight.Bold) },
        text  = {
            Column {
                OutlinedTextField(
                    value = oldPassword, onValueChange = { oldPassword = it },
                    label = { Text("Current Password") },
                    visualTransformation = if (oldVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { oldVisible = !oldVisible }) {
                            Icon(painterResource(if (oldVisible) R.drawable.baseline_visibility_off_24 else R.drawable.baseline_visibility_24), null, tint = Color.Gray)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = newPassword, onValueChange = { newPassword = it },
                    label = { Text("New Password") },
                    visualTransformation = if (newVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { newVisible = !newVisible }) {
                            Icon(painterResource(if (newVisible) R.drawable.baseline_visibility_off_24 else R.drawable.baseline_visibility_24), null, tint = Color.Gray)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmPassword, onValueChange = { confirmPassword = it },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)
                )
                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = Color.Red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        oldPassword.isEmpty()          -> error = "Enter current password"
                        newPassword.length < 6         -> error = "Min 6 characters"
                        newPassword != confirmPassword -> error = "Passwords do not match"
                        else                           -> onSave(oldPassword, newPassword)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
            ) { Text("Change") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}