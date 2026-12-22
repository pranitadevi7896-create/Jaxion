package com.example

import android.app.Application
import com.example.data.JaxionDatabase
import com.example.data.JaxionRepository
import com.example.data.OwnerAuthManager

class JaxionApplication : Application() {
    val database: JaxionDatabase by lazy { JaxionDatabase.getInstance(this) }
    val repository: JaxionRepository by lazy { JaxionRepository(database.jaxionDao()) }
    val ownerAuthManager: OwnerAuthManager by lazy { OwnerAuthManager(this) }
}
