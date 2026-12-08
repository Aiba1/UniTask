package com.example.unitask.domain.model

import com.google.firebase.firestore.DocumentId

data class TaskItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val time: String = "",
    var isCompleted: Boolean = false
)
