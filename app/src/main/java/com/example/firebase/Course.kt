package com.example.firebase

import com.google.firebase.firestore.Exclude

data class Course(
    var courseID: String? = "",
    var courseName: String? = "",
    var courseDuration: String? = "",
    var courseDescription: String? = "",
    var imageUrl: String? = ""
)

