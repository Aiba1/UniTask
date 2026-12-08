package com.example.unitask.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class ClassDto(
    @DocumentId val id: String = "",
    val day: String = "Monday",
    val time: String = "",
    val title: String = "",
    val room: String = ""
)
