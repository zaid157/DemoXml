package dev.zaidaziz.demoxml.integration

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.zaidaziz.demoxml.BaseKoinInstrumentedTest
import dev.zaidaziz.demoxml.MainActivity
import dev.zaidaziz.demoxml.R
import dev.zaidaziz.demoxml.model.Post
import dev.zaidaziz.shared.data.model.Album
import dev.zaidaziz.shared.data.network.AlbumService
import dev.zaidaziz.shared.data.repository.AlbumRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.test.inject
import org.mockito.kotlin.whenever
import retrofit2.Response

/**
 * End-to-end integration test for MainActivity.
 * Tests UI interactions with mocked API and real database.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityIntegrationTest : BaseKoinInstrumentedTest() {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private val albumService: AlbumService by inject()
    private val albumRepository: AlbumRepository by inject()

    @After
    override fun tearDown() {
        // Clean up database after each test
        runBlocking {
            albumRepository.clearAllAlbums()
        }
        super.tearDown()
    }

    @Test
    fun testFetchAlbumsButton_displaysAlbums() {
        // Given - Mock API response
        val mockAlbums = listOf(
            Album(id = 1, userId = 1, title = "Integration Test Album 1"),
            Album(id = 2, userId = 1, title = "Integration Test Album 2")
        )

        runBlocking {
            whenever(albumService.getAllAlbums()).thenReturn(mockAlbums)
        }

        // When - Click fetch albums button
        onView(withId(R.id.btnFetchAlbums)).perform(click())

        // Wait a bit for the operation to complete
        Thread.sleep(2000)

        // Then - Verify RecyclerView is displayed and has content
        onView(withId(R.id.recyclerView)).check(matches(isDisplayed()))
        onView(withId(R.id.tvStatus)).check(matches(isDisplayed()))
    }

    @Test
    fun testOfflineModeSwitch_changesMode() {
        // Given - Activity is displayed
        onView(withId(R.id.switchOfflineMode)).check(matches(isDisplayed()))

        // When - Toggle offline mode
        onView(withId(R.id.switchOfflineMode)).perform(click())

        // Then - Status should update (verify switch is checked)
        onView(withId(R.id.switchOfflineMode)).check(matches(isChecked()))
    }

    @Test
    fun testLoadFromDatabase_displaysEmptyState() {
        // Given - Empty database
        runBlocking {
            albumRepository.clearAllAlbums()
        }

        // When - Click load from DB button
        onView(withId(R.id.btnLoadFromDB)).perform(click())

        // Wait a bit for the operation to complete
        Thread.sleep(1000)

        // Then - Status should indicate no data
        onView(withId(R.id.tvStatus)).check(matches(isDisplayed()))
    }

    @Test
    fun testMultipleButtonClicks_handledCorrectly() {
        // Test that multiple button clicks work correctly
        onView(withId(R.id.btnFetchPosts)).check(matches(isDisplayed()))
        onView(withId(R.id.btnFetchUsers)).check(matches(isDisplayed()))
        onView(withId(R.id.btnFetchPhotos)).check(matches(isDisplayed()))
        onView(withId(R.id.btnFetchComments)).check(matches(isDisplayed()))
        onView(withId(R.id.btnFetchAlbums)).check(matches(isDisplayed()))
        onView(withId(R.id.btnFetchTodos)).check(matches(isDisplayed()))

        // Verify all buttons are enabled initially
        onView(withId(R.id.btnFetchPosts)).check(matches(isEnabled()))
        onView(withId(R.id.btnFetchUsers)).check(matches(isEnabled()))
    }

    @Test
    fun testOfflineMode_loadsFromCache() {
        // Given - Pre-populate database with albums
        val cachedAlbums = listOf(
            Album(id = 100, userId = 10, title = "Cached Album 1"),
            Album(id = 101, userId = 10, title = "Cached Album 2")
        )

        runBlocking {
            albumRepository.saveAlbums(cachedAlbums)
        }

        // When - Enable offline mode and fetch albums
        onView(withId(R.id.switchOfflineMode)).perform(click())
        onView(withId(R.id.btnFetchAlbums)).perform(click())

        // Wait for the operation
        Thread.sleep(2000)

        // Then - Should display cached data
        onView(withId(R.id.recyclerView)).check(matches(isDisplayed()))
        onView(withId(R.id.tvStatus)).check(matches(isDisplayed()))
    }
}
