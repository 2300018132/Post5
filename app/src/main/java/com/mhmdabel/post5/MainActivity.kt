package com.mhmdabel.post5

import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.mhmdabel.post5.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postDao: PostDao
    private lateinit var appExecutors: AppExecutor
    private lateinit var postAdapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        postDao = PostDatabase.getDatabase(applicationContext).postDao()

        setupAvatarRecycler()
        setupPostRecycler()

        observePosts()

        binding.fabAddPost.setOnClickListener {
            showPostFormDialog(null)
        }
    }
    private fun setupAvatarRecycler() {
        binding.rvAvatars.adapter = AvatarAdapter()
    }

    private fun setupPostRecycler() {
        postAdapter = PostAdapter(
            onMenuClick = { post ->
                showPopupMenu(post)
            }
        )
        binding.rvPosts.adapter = postAdapter
    }

    private fun observePosts() {
        postDao.getAllPosts().observe(this, Observer { posts ->
            postAdapter.submitList(posts)
        })
    }

    private fun showPopupMenu(post: Post) {
        val view = binding.rvPosts.findViewHolderForAdapterPosition(
            postAdapter.currentList.indexOf(post)
        )?.itemView?.findViewById<ImageView>(R.id.ivPostMenu) ?: return

        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.menu_post, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> {
                    showPostFormDialog(post)
                    true
                }
                R.id.menu_delete -> {
                    deletePost(post)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun showPostFormDialog(post: Post?) {
        val dialog = PostFormDialog(post) { savedPost ->
            appExecutors.diskIO.execute {
                if (post == null) {
                    postDao.insert(savedPost)
                } else {
                    postDao.update(savedPost)
                }
            }
            showCustomToast(if (post == null) "Post berhasil disimpan!" else "Post diperbarui!",
                R.drawable.ic_launcher_foreground
            )
        }
        dialog.show(supportFragmentManager, "PostFormDialog")
    }

    private fun deletePost(post: Post) {
        appExecutors.diskIO.execute {
            postDao.delete(post)
        }
        showCustomToast("Post berhasil dihapus!", R.drawable.ic_launcher_foreground)
    }
    private fun showCustomToast(message: String, iconResId: Int) {
        runOnUiThread {
            val inflater = layoutInflater
            val layout = inflater.inflate(R.layout.layout_custom_toast, findViewById(R.id.custom_toast_container))

            val tvMessage = layout.findViewById<TextView>(R.id.tvToastMessage)
            val ivIcon = layout.findViewById<ImageView>(R.id.ivToastIcon)

            tvMessage.text = message
            ivIcon.setImageResource(iconResId)

            Toast(applicationContext).apply {
                duration = Toast.LENGTH_LONG
                view = layout
                setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, 100)
                show()
            }
        }
    }
}