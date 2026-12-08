package com.example.unitask

import com.example.unitask.di.appModule
import org.junit.Test
import org.koin.test.KoinTest
import org.koin.test.verify.verify

class AppModuleTest : KoinTest {

    @Test
    fun checkKoinModules() {
        appModule.verify()
    }
}
