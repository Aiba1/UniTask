package com.example.unitask

import com.example.unitask.data.error.mapErrors
import com.example.unitask.data.error.toAppError
import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class ErrorMappingTest {

    @Test
    fun timeoutIsNotReportedAsMissingNetwork() {
        assertEquals(AppError.TIMEOUT, SocketTimeoutException().toAppError())
        assertEquals(AppError.NO_NETWORK, IOException().toAppError())
        assertEquals(AppError.UNKNOWN, IllegalStateException().toAppError())
    }

    @Test
    fun mapErrorsWrapsFailuresButNotCancellation() {
        val wrapped = assertThrows(AppException::class.java) { mapErrors { throw IOException() } }
        assertEquals(AppError.NO_NETWORK, wrapped.error)
        assertThrows(CancellationException::class.java) { mapErrors { throw CancellationException() } }
    }
}
