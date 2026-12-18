package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.GlamBookDatabase
import com.example.data.preferences.StudioPreferences
import com.example.data.repository.LookRepository
import com.example.data.storage.PhotoStorageManager
import com.example.data.sync.FolderSyncManager
import com.example.ui.GlamBookApp
import com.example.ui.GlamBookViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = GlamBookDatabase.getInstance(applicationContext)
        val lookDao = database.lookDao()
        val preferences = StudioPreferences(applicationContext)
        val photoStorageManager = PhotoStorageManager(applicationContext)
        val folderSyncManager = FolderSyncManager(
            context = applicationContext,
            lookDao = lookDao,
            photoStorageManager = photoStorageManager,
        )
        val repository = LookRepository(
            lookDao = lookDao,
            studioPreferences = preferences,
            photoStorageManager = photoStorageManager,
            folderSyncManager = folderSyncManager,
        )
        val viewModel = ViewModelProvider(
            this,
            GlamBookViewModel.provideFactory(repository),
        )[GlamBookViewModel::class.java]

        setContent {
            GlamBookApp(viewModel = viewModel)
        }
    }
}
