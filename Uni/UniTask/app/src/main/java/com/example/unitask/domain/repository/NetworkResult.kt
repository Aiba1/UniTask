package com.example.unitask.domain.repository

import com.example.unitask.domain.error.AppError

sealed class NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>()
    data class Error(val error: AppError) : NetworkResult<Nothing>()
}
