package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GlamBookDatabase
import com.example.data.local.LookEntity
import com.example.data.model.LookCategory
import com.example.data.model.LookSource
import com.example.data.preferences.StudioPreferences
import com.example.data.repository.LookRepository
import com.example.data.storage.PhotoStorageManager
import com.example.data.sync.FolderSyncManager
import com.example.ui.GlamBookApp
import com.example.ui.GlamBookViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: GlamBookDatabase
    private lateinit var repository: LookRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, GlamBookDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val photoStorageManager = PhotoStorageManager(context)
        val folderSyncManager = FolderSyncManager(
            context = context,
            lookDao = database.lookDao(),
            photoStorageManager = photoStorageManager,
        )
        repository = LookRepository(
            lookDao = database.lookDao(),
            studioPreferences = StudioPreferences(context),
            photoStorageManager = photoStorageManager,
            folderSyncManager = folderSyncManager,
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `app name and bengali strings resolve cleanly`() {
        assertEquals("GlamBook", context.getString(R.string.app_name))

        val bnConfig = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("bn"))
        }
        val bnContext = context.createConfigurationContext(bnConfig)
        assertEquals("বউ সাজ", bnContext.getString(R.string.category_bridal))
    }

    @Test
    fun `room dao stores updates and deletes bridal looks`() = runBlocking {
        val dao = database.lookDao()
        val id = dao.insertLook(
            LookEntity(
                title = "Classic Red Bridal",
                categoryKey = LookCategory.BRIDAL.storageKey,
                notes = "Gold zardozi drape",
                localFilePath = "/tmp/bridal_1.jpg",
                sourceType = LookSource.CAMERA.storageKey,
            ),
        )

        var looks = dao.observeAllLooks().first()
        assertEquals(1, looks.size)
        assertEquals("Classic Red Bridal", looks.first().title)

        dao.setFavorite(id, true)
        dao.setClientLiked(id, true)
        looks = dao.observeAllLooks().first()
        assertTrue(looks.first().isFavorite)
        assertTrue(looks.first().isClientLiked)

        dao.deleteLookById(id)
        assertTrue(dao.observeAllLooks().first().isEmpty())
    }

    @Test
    fun `photo storage commits captured temp file and produces share uri`() = runBlocking {
        val storage = PhotoStorageManager(context)
        val tempFile = File(context.cacheDir, "test_capture.jpg").apply {
            writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte()))
        }
        val savedPath = storage.commitCapturedPhoto(tempFile)
        assertNotNull(savedPath)
        assertTrue(File(savedPath!!).exists())

        val shareUri = storage.createShareableUri(savedPath)
        assertNotNull(shareUri)

        storage.deleteLookFile(savedPath)
        assertTrue(!File(savedPath).exists())
    }

    @Test
    fun `glambook ui renders empty state and switches to client showcase`() {
        val viewModel = GlamBookViewModel(repository)

        composeTestRule.setContent {
            GlamBookApp(viewModel = viewModel)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("capture_look_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_client_showcase_button").assertIsDisplayed()

        // Open capture category chooser dialog
        composeTestRule.onNodeWithTag("capture_look_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pick_category_bridal").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").performClick()
        composeTestRule.waitForIdle()

        // Switch to Client Showcase mode and exit cleanly
        composeTestRule.onNodeWithTag("open_client_showcase_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("exit_showcase_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("exit_showcase_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("capture_look_button").assertIsDisplayed()
    }
}
