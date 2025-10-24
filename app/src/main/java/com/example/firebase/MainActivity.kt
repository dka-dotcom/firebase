package com.example.firebase

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CourseScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseScreen() {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val storage = remember { FirebaseStorage.getInstance() }

    // --- State cho các TextField ---
    var courseName by remember { mutableStateOf(TextFieldValue("")) }
    var courseDuration by remember { mutableStateOf(TextFieldValue("")) }
    var courseDescription by remember { mutableStateOf(TextFieldValue("")) }
    var imageUrlText by remember { mutableStateOf(TextFieldValue("")) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        pickedImageUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Thêm khóa học",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- Nhập thông tin khóa học ---
        TextField(
            value = courseName,
            onValueChange = { courseName = it },
            label = { Text("Tên khóa học") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = courseDuration,
            onValueChange = { courseDuration = it },
            label = { Text("Thời lượng khóa học") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = courseDescription,
            onValueChange = { courseDescription = it },
            label = { Text("Mô tả khóa học") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Ảnh: chọn từ thiết bị HOẶC nhập URL trực tiếp
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { pickImageLauncher.launch("image/*") }) {
                Text("Chọn ảnh")
            }
            Spacer(modifier = Modifier.width(12.dp))
            TextField(
                value = imageUrlText,
                onValueChange = { imageUrlText = it },
                label = { Text("Hoặc nhập URL ảnh") },
                modifier = Modifier.weight(1f)
            )
        }

        if (pickedImageUri != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Image(
                painter = rememberAsyncImagePainter(pickedImageUri),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Nút thêm khóa học (ghi vào Firestore) ---
        Button(
            enabled = !isUploading,
            onClick = {
                if (courseName.text.isBlank() ||
                    courseDuration.text.isBlank() ||
                    courseDescription.text.isBlank()
                ) {
                    Toast.makeText(context, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                // Ưu tiên dùng ảnh được chọn và upload. Nếu không có, dùng URL đã nhập (nếu có)
                val doCreate: (String?) -> Unit = { finalImageUrl ->
                    val docRef = db.collection("Courses").document()
                    val newCourse = Course(
                        courseID = docRef.id,
                        courseName = courseName.text,
                        courseDuration = courseDuration.text,
                        courseDescription = courseDescription.text,
                        imageUrl = finalImageUrl ?: ""
                    )
                    docRef.set(newCourse)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Đã thêm khóa học", Toast.LENGTH_SHORT).show()
                            // Reset form
                            courseName = TextFieldValue("")
                            courseDuration = TextFieldValue("")
                            courseDescription = TextFieldValue("")
                            imageUrlText = TextFieldValue("")
                            pickedImageUri = null
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Lỗi thêm dữ liệu", Toast.LENGTH_SHORT).show()
                        }
                        .addOnCompleteListener { isUploading = false }
                }

                if (pickedImageUri != null) {
                    isUploading = true
                    val fileName = "course_${System.currentTimeMillis()}.jpg"
                    val storageRef = storage.reference.child("course_images/$fileName")
                    storageRef.putFile(pickedImageUri!!)
                        .addOnSuccessListener {
                            storageRef.downloadUrl
                                .addOnSuccessListener { uri -> doCreate(uri.toString()) }
                                .addOnFailureListener {
                                    Toast.makeText(context, "Lỗi lấy URL ảnh", Toast.LENGTH_SHORT).show()
                                    doCreate(null)
                                }
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Tải ảnh thất bại", Toast.LENGTH_SHORT).show()
                            doCreate(null)
                        }
                } else {
                    // Không chọn ảnh: dùng URL nhập tay (nếu có)
                    val typedUrl = imageUrlText.text.takeIf { it.isNotBlank() }
                    doCreate(typedUrl)
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(if (isUploading) "Đang tải..." else "Thêm khóa học")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Điều hướng sang màn hình danh sách từ Firestore
        OutlinedButton(onClick = {
            context.startActivity(Intent(context, CourseDetailsActivity::class.java))
        }) {
            Text("Xem danh sách từ Firestore")
        }
    }
}
