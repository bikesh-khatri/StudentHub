package com.example.studenthub.view

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.studenthub.R
import com.example.studenthub.model.BookModel
import com.example.studenthub.repository.StudentRepoImpl
import com.google.firebase.database.FirebaseDatabase

class BookActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val editId = intent.getStringExtra("BOOK_ID")

        setContent {
            val context = LocalContext.current
            val primaryBlue = Color(0xFF0052CC)

            var name             by remember { mutableStateOf("") }
            var author           by remember { mutableStateOf("") }
            var description      by remember { mutableStateOf("") }
            var experience       by remember { mutableStateOf("Good") }
            var imageUri         by remember { mutableStateOf<Uri?>(null) }
            var existingImageUrl by remember { mutableStateOf("") }
            var isUploading      by remember { mutableStateOf(false) }
            var isLoaded         by remember { mutableStateOf(false) }
            var expExpanded      by remember { mutableStateOf(false) }

            val repo = remember { StudentRepoImpl() }
            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.GetContent()
            ) { uri -> imageUri = uri }

            val experienceOptions = listOf("Awful", "Bad", "Okay", "Good", "Recommended")

            // Load existing book when editing
            LaunchedEffect(editId) {
                if (editId != null && !isLoaded) {
                    FirebaseDatabase.getInstance()
                        .getReference("books")
                        .child(editId)
                        .get()
                        .addOnSuccessListener { snapshot ->
                            val book = snapshot.getValue(BookModel::class.java)
                            if (book != null) {
                                name             = book.bookName
                                author           = book.author
                                experience       = book.experience
                                description      = book.description
                                existingImageUrl = book.imageUri
                                isLoaded         = true
                            }
                        }
                }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                if (editId == null) "Add Book" else "Edit Book",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { finish() }) {
                                Icon(painterResource(R.drawable.baseline_arrow_back_24), "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = primaryBlue,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White
                        )
                    )
                }
            ) { padding ->
                Column(
                    Modifier
                        .padding(padding)
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState())
                ) {

                    // ── Image Picker Preview ────────────────────────────
                    Box(
                        Modifier
                            .size(160.dp)
                            .align(Alignment.CenterHorizontally)
                            .border(2.dp, primaryBlue, RoundedCornerShape(12.dp))
                            .clickable { launcher.launch("image/*") }
                    ) {
                        when {
                            // User just picked a new image from gallery
                            imageUri != null -> {
                                Image(
                                    painter = rememberAsyncImagePainter(imageUri),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            // Existing image is a Cloudinary URL
                            existingImageUrl.startsWith("http") -> {
                                AsyncImage(
                                    model = existingImageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            // Existing image is old Base64 format
                            existingImageUrl.isNotEmpty() -> {
                                val bitmap = remember(existingImageUrl) {
                                    try {
                                        val bytes = Base64.decode(existingImageUrl, Base64.DEFAULT)
                                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                    } catch (_: Exception) { null }
                                }
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            // No image yet
                            else -> {
                                Column(
                                    Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        painterResource(R.drawable.baseline_photo_camera_24),
                                        null,
                                        tint = primaryBlue
                                    )
                                    Text("Pick Cover Image", color = primaryBlue, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (isUploading) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(
                            "Uploading to Cloudinary...",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Book Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("Author") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Your Experience / Description") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    // ── Experience Dropdown ─────────────────────────────
                    ExposedDropdownMenuBox(
                        expanded = expExpanded,
                        onExpandedChange = { expExpanded = !expExpanded }
                    ) {
                        OutlinedTextField(
                            value = experience,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Book Experience") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expExpanded,
                            onDismissRequest = { expExpanded = false }
                        ) {
                            experienceOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = { experience = option; expExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // ── Save Button ─────────────────────────────────────
                    Button(
                        enabled = !isUploading,
                        onClick = {
                            if (name.isEmpty() || author.isEmpty()) {
                                Toast.makeText(context, "Name and Author required!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (imageUri == null && existingImageUrl.isEmpty()) {
                                Toast.makeText(context, "Please pick a cover image!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isUploading = true

                            if (imageUri != null) {
                                // Upload new image to Cloudinary
                                MediaManager.get()
                                    .upload(imageUri)
                                    .unsigned("s2miwqir")
                                    .callback(object : UploadCallback {
                                        override fun onStart(requestId: String) {}

                                        override fun onProgress(
                                            requestId: String,
                                            bytes: Long,
                                            totalBytes: Long
                                        ) {}

                                        override fun onSuccess(
                                            requestId: String,
                                            resultData: Map<*, *>
                                        ) {
                                            val cloudUrl = resultData["secure_url"] as String
                                            repo.addBook(
                                                BookModel(
                                                    id          = editId ?: "",
                                                    bookName    = name,
                                                    author      = author,
                                                    description = description,
                                                    experience  = experience,
                                                    imageUri    = cloudUrl
                                                )
                                            ) { _, _ ->
                                                isUploading = false
                                                finish()
                                            }
                                        }

                                        override fun onError(
                                            requestId: String,
                                            error: ErrorInfo
                                        ) {
                                            isUploading = false
                                            Toast.makeText(
                                                context,
                                                "Upload failed: ${error.description}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        override fun onReschedule(
                                            requestId: String,
                                            error: ErrorInfo
                                        ) {}
                                    })
                                    .dispatch()
                            } else {
                                // No new image — keep existing URL or Base64
                                repo.addBook(
                                    BookModel(
                                        id          = editId ?: "",
                                        bookName    = name,
                                        author      = author,
                                        description = description,
                                        experience  = experience,
                                        imageUri    = existingImageUrl
                                    )
                                ) { _, _ ->
                                    isUploading = false
                                    finish()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            if (isUploading) "Uploading..." else "Save Book",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}