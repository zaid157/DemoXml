package dev.zaidaziz.demoxml.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.zaidaziz.demoxml.BaseKoinInstrumentedTest
import dev.zaidaziz.demoxml.database.PostDao
import dev.zaidaziz.demoxml.model.Post
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.test.inject
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Integration test for PostDao.
 * Tests actual database operations with real SQLite database.
 */
@RunWith(AndroidJUnit4::class)
class PostDaoIntegrationTest : BaseKoinInstrumentedTest() {

    private val postDao: PostDao by inject()

    @After
    override fun tearDown() {
        // Clean up database after each test
        postDao.deleteAllPosts()
        super.tearDown()
    }

    @Test
    fun testInsertAndRetrievePosts() = runBlocking {
        // Given
        val posts = listOf(
            Post(id = 1, userId = 1, title = "Test Post 1", body = "Body 1"),
            Post(id = 2, userId = 1, title = "Test Post 2", body = "Body 2"),
            Post(id = 3, userId = 2, title = "Test Post 3", body = "Body 3")
        )

        // When
        postDao.insertPosts(posts)
        val retrievedPosts = postDao.getAllPosts()

        // Then
        assertEquals(3, retrievedPosts.size)
        assertEquals("Test Post 1", retrievedPosts.find { it.id == 1 }?.title)
        assertEquals("Test Post 2", retrievedPosts.find { it.id == 2 }?.title)
        assertEquals("Test Post 3", retrievedPosts.find { it.id == 3 }?.title)
    }

    @Test
    fun testInsertPostsClearsExistingData() = runBlocking {
        // Given - Insert initial posts
        val initialPosts = listOf(
            Post(id = 1, userId = 1, title = "Initial Post 1", body = "Body 1"),
            Post(id = 2, userId = 1, title = "Initial Post 2", body = "Body 2")
        )
        postDao.insertPosts(initialPosts)

        // When - Insert new posts (should clear old ones)
        val newPosts = listOf(
            Post(id = 10, userId = 5, title = "New Post 10", body = "Body 10")
        )
        postDao.insertPosts(newPosts)

        // Then - Should only have new post
        val retrievedPosts = postDao.getAllPosts()
        assertEquals(1, retrievedPosts.size)
        assertEquals("New Post 10", retrievedPosts[0].title)
        assertEquals(10, retrievedPosts[0].id)
    }

    @Test
    fun testGetAllPostsReturnsEmptyListWhenNoPosts() = runBlocking {
        // Given - Empty database
        postDao.deleteAllPosts()

        // When
        val posts = postDao.getAllPosts()

        // Then
        assertTrue(posts.isEmpty())
    }

    @Test
    fun testDeleteAllPosts() = runBlocking {
        // Given - Database with posts
        val posts = listOf(
            Post(id = 1, userId = 1, title = "Post 1", body = "Body 1"),
            Post(id = 2, userId = 1, title = "Post 2", body = "Body 2")
        )
        postDao.insertPosts(posts)

        val postsBefore = postDao.getAllPosts()
        assertEquals(2, postsBefore.size)

        // When
        postDao.deleteAllPosts()

        // Then
        val postsAfter = postDao.getAllPosts()
        assertTrue(postsAfter.isEmpty())
    }

    @Test
    fun testInsertLargeNumberOfPosts() = runBlocking {
        // Given - Large number of posts
        val posts = (1..100).map { id ->
            Post(id = id, userId = id % 10, title = "Post $id", body = "Body $id")
        }

        // When
        postDao.insertPosts(posts)
        val retrievedPosts = postDao.getAllPosts()

        // Then
        assertEquals(100, retrievedPosts.size)
    }
}
