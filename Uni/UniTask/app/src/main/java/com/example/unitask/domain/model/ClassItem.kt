package com.example.unitask.domain.model

import com.google.firebase.firestore.DocumentId

data class ClassItem(
    @DocumentId val id: String = "",
    val day: String = "Monday",
    val time: String = "",
    val title: String = "",
    val room: String = ""
)
