package com.example.firebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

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
    var courseList by remember { mutableStateOf(listOf<Course>()) }

    // --- State cho các TextField ---
    var courseName by remember { mutableStateOf(TextFieldValue("")) }
    var courseDuration by remember { mutableStateOf(TextFieldValue("")) }
    var courseDescription by remember { mutableStateOf(TextFieldValue("")) }
    var imageUrl by remember { mutableStateOf(TextFieldValue("")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Danh sách khóa học",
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

        TextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Nhập URL ảnh") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        // --- Nút thêm khóa học ---
        Button(
            onClick = {
                if (courseName.text.isNotBlank() &&
                    courseDuration.text.isNotBlank() &&
                    courseDescription.text.isNotBlank() &&
                    imageUrl.text.isNotBlank()
                ) {
                    val newCourse = Course(
                        courseID = (courseList.size + 1).toString(),
                        courseName = courseName.text,
                        courseDuration = courseDuration.text,
                        courseDescription = courseDescription.text,
                        imageUrl = imageUrl.text
                    )
                    courseList = courseList + newCourse

                    // Reset form
                    courseName = TextFieldValue("")
                    courseDuration = TextFieldValue("")
                    courseDescription = TextFieldValue("")
                    imageUrl = TextFieldValue("")
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Thêm khóa học (URL)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Danh sách khóa học ---
        LazyColumn {
            items(courseList) { course ->
                CourseItem(course)
            }
        }
    }
}

@Composable
fun CourseItem(course: Course) {
    Card(
        modifier = Modifier
            .padding(vertical = 6.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(course.imageUrl),
                contentDescription = course.courseName,
                modifier = Modifier
                    .size(80.dp)
                    .padding(end = 8.dp),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.courseName ?: "",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Thời lượng: ${course.courseDuration ?: ""}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Mô tả: ${course.courseDescription ?: ""}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
