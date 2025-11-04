package dev.zaidaziz.demoxml

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dev.zaidaziz.demoxml.adapter.PhotoAdapter
import dev.zaidaziz.demoxml.adapter.PostAdapter
import dev.zaidaziz.demoxml.adapter.UserAdapter
import dev.zaidaziz.demoxml.api.RetrofitClient
import dev.zaidaziz.demoxml.database.PhotoDao
import dev.zaidaziz.demoxml.database.PostDao
import dev.zaidaziz.demoxml.database.UserDao
import dev.zaidaziz.demoxml.model.Photo
import dev.zaidaziz.demoxml.model.Post
import dev.zaidaziz.demoxml.model.User
import dev.zaidaziz.shared.platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var btnFetchPosts: Button
    private lateinit var btnFetchUsers: Button
    private lateinit var btnFetchPhotos: Button
    private lateinit var btnLoadFromDB: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView

    private lateinit var postDao: PostDao
    private lateinit var userDao: UserDao
    private lateinit var photoDao: PhotoDao

    private var postAdapter: PostAdapter? = null
    private var userAdapter: UserAdapter? = null
    private var photoAdapter: PhotoAdapter? = null

    private enum class DataType {
        POSTS, USERS, PHOTOS
    }

    private var currentDataType: DataType = DataType.POSTS

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        initDatabase()
        setupRecyclerView()
        setupClickListeners()
    }

    private fun initViews() {
        btnFetchPosts = findViewById(R.id.btnFetchPosts)
        btnFetchUsers = findViewById(R.id.btnFetchUsers)
        btnFetchPhotos = findViewById(R.id.btnFetchPhotos)
        btnLoadFromDB = findViewById(R.id.btnLoadFromDB)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
    }

    private fun initDatabase() {
        postDao = PostDao(this)
        userDao = UserDao(this)
        photoDao = PhotoDao(this)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        postAdapter = PostAdapter(emptyList())
        recyclerView.adapter = postAdapter
    }

    private fun setupClickListeners() {
        btnFetchPosts.setOnClickListener {
            currentDataType = DataType.POSTS
            fetchPosts()
        }

        btnFetchUsers.setOnClickListener {
            currentDataType = DataType.USERS
            fetchUsers()
        }

        btnFetchPhotos.setOnClickListener {
            currentDataType = DataType.PHOTOS
            fetchPhotos()
        }

        btnLoadFromDB.setOnClickListener {
            loadFromDatabase()
        }
    }

    private fun fetchPosts() {
        lifecycleScope.launch {
            try {
                showLoading(true)
                tvStatus.text = "Fetching posts from API..."

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getPosts()
                }

                if (response.isSuccessful && response.body() != null) {
                    val posts = response.body()!!

                    // Save to database
                    withContext(Dispatchers.IO) {
                        postDao.insertPosts(posts)
                    }

                    // Display in RecyclerView
                    displayPosts(posts)
                    tvStatus.text = "Fetched ${posts.size} posts successfully!"
                } else {
                    tvStatus.text = "Failed to fetch posts"
                    Toast.makeText(this@MainActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                tvStatus.text = "Error: ${e.message}"
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun fetchUsers() {
        lifecycleScope.launch {
            try {
                showLoading(true)
                tvStatus.text = "Fetching users from API..."

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getUsers()
                }

                if (response.isSuccessful && response.body() != null) {
                    val users = response.body()!!

                    // Save to database
                    withContext(Dispatchers.IO) {
                        userDao.insertUsers(users)
                    }

                    // Display in RecyclerView
                    displayUsers(users)
                    tvStatus.text = "Fetched ${users.size} users successfully!"
                } else {
                    tvStatus.text = "Failed to fetch users"
                    Toast.makeText(this@MainActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                tvStatus.text = "Error: ${e.message}"
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun fetchPhotos() {
        lifecycleScope.launch {
            try {
                showLoading(true)
                tvStatus.text = "Fetching photos from API..."

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getPhotos()
                }

                if (response.isSuccessful && response.body() != null) {
                    val photos = response.body()!!

                    // Save to database (limited to 100 items)
                    withContext(Dispatchers.IO) {
                        photoDao.insertPhotos(photos)
                    }

                    // Display in RecyclerView
                    displayPhotos(photos.take(100))
                    tvStatus.text = "Fetched ${photos.take(100).size} photos successfully!"
                } else {
                    tvStatus.text = "Failed to fetch photos"
                    Toast.makeText(this@MainActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                tvStatus.text = "Error: ${e.message}"
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun loadFromDatabase() {
        lifecycleScope.launch {
            try {
                showLoading(true)
                tvStatus.text = "Loading from database..."

                when (currentDataType) {
                    DataType.POSTS -> {
                        val posts = withContext(Dispatchers.IO) {
                            postDao.getAllPosts()
                        }
                        if (posts.isNotEmpty()) {
                            displayPosts(posts)
                            tvStatus.text = "Loaded ${posts.size} posts from database"
                        } else {
                            tvStatus.text = "No posts in database. Fetch from API first."
                        }
                    }
                    DataType.USERS -> {
                        val users = withContext(Dispatchers.IO) {
                            userDao.getAllUsers()
                        }
                        if (users.isNotEmpty()) {
                            displayUsers(users)
                            tvStatus.text = "Loaded ${users.size} users from database"
                        } else {
                            tvStatus.text = "No users in database. Fetch from API first."
                        }
                    }
                    DataType.PHOTOS -> {
                        val photos = withContext(Dispatchers.IO) {
                            photoDao.getAllPhotos()
                        }
                        if (photos.isNotEmpty()) {
                            displayPhotos(photos)
                            tvStatus.text = "Loaded ${photos.size} photos from database"
                        } else {
                            tvStatus.text = "No photos in database. Fetch from API first."
                        }
                    }
                }
            } catch (e: Exception) {
                tvStatus.text = "Error: ${e.message}"
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun displayPosts(posts: List<Post>) {
        if (postAdapter == null) {
            postAdapter = PostAdapter(posts)
            recyclerView.adapter = postAdapter
        } else {
            postAdapter?.updateData(posts)
        }
    }

    private fun displayUsers(users: List<User>) {
        if (userAdapter == null) {
            userAdapter = UserAdapter(users)
        }
        userAdapter?.updateData(users)
        recyclerView.adapter = userAdapter
    }

    private fun displayPhotos(photos: List<Photo>) {
        if (photoAdapter == null) {
            photoAdapter = PhotoAdapter(photos)
        }
        photoAdapter?.updateData(photos)
        recyclerView.adapter = photoAdapter
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnFetchPosts.isEnabled = !show
        btnFetchUsers.isEnabled = !show
        btnFetchPhotos.isEnabled = !show
        btnLoadFromDB.isEnabled = !show
    }
}