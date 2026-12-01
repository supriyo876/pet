package com.example.pet_lovers

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class FeedActivity : AppCompatActivity () {
    lateinit var iId: String
    lateinit var iEmail: String
    lateinit var iUsername: String

    val allPosts = ArrayList<Post>()
    val posts = ArrayList<Post>()
    lateinit var adapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)

        iId = intent.getStringExtra("Id").toString()
        iEmail = intent.getStringExtra("Email").toString()
        iUsername = intent.getStringExtra("Username").toString()

        val profile = findViewById<TextView>(R.id.profile)
        val user = findViewById<TextView>(R.id.user)
        val email = findViewById<TextView>(R.id.email)

        profile.text = iUsername.first().uppercase()
        user.text = iUsername
        email.text = iEmail

        val recycler = findViewById<RecyclerView>(R.id.recycler)

        adapter = PostAdapter(posts)

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        loadPosts()

        val search = findViewById<SearchView>(R.id.search)

        search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {

                val searchText = newText?.lowercase() ?: ""

                posts.clear()

                for (post in allPosts) {
                    if (post.username.lowercase().contains(searchText) ||
                        post.caption.lowercase().contains(searchText)) {

                        posts.add(post)
                    }
                }

                adapter.notifyDataSetChanged()

                return true
            }
        })
    }

    private fun loadPosts() {

        FirebaseDatabase.getInstance()
            .getReference("posts")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    allPosts.clear()

                    for (data in snapshot.children) {
                        val post = data.getValue(Post::class.java)

                        if (post != null) {
                            allPosts.add(0, post)
                        }
                    }

                    posts.clear()
                    posts.addAll(allPosts)
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@FeedActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            })
    }

    fun startDrawer(view: View) {
        val drawer = findViewById<DrawerLayout>(R.id.drawerLayout)
        drawer.openDrawer(GravityCompat.START)
    }

    fun startCreatePost(view: View) {

        val intent = Intent(this@FeedActivity, CreatePostActivity::class.java)
        intent.putExtra("Id", iId)
        intent.putExtra("Email", iEmail)
        intent.putExtra("Username", iUsername)

        startActivity(intent)
    }
    fun startMyPosts(view: View) {
        val intent = Intent(this@FeedActivity, MyPosts::class.java)
        intent.putExtra("Id", iId)
        intent.putExtra("Email", iEmail)
        intent.putExtra("Username", iUsername)

        startActivity(intent)
    }
    fun startResetPassword(view: View) {

        val intent = Intent(this@FeedActivity, ResetPasswordActivity::class.java)
        intent.putExtra("Id", iId)
        intent.putExtra("Email", iEmail)

        startActivity(intent)
    }
    fun startLogin(view: View) {
        startActivity(Intent(this, LoginActivity::class.java))
    }
}