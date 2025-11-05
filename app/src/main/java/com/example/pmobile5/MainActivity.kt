package com.example.pmobile5

import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.Toast
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import com.example.pmobile5.databinding.ActivityMainBinding
import com.example.pmobile5.databinding.DialogBinding

class MainActivity : AppCompatActivity() {

    private lateinit var tlAdapter: AdapterTl
    private lateinit var hlAdapter: AdapterHl
    private lateinit var tlList: MutableList<ItemTl>
    private lateinit var binding: ActivityMainBinding
    private var imagePreview: android.widget.ImageView? = null
    private var selectedImageUri: Uri? = null

    // Launcher untuk memilih gambar dari galeri perangkat
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            imagePreview?.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Data Awal untuk Timeline (Postingan)
        tlList = mutableListOf(
            ItemTl("Omaopa", R.drawable.omaopa_pp, R.drawable.omaopa_post, "Sesi Foto Terbaru"),
            ItemTl("sashfire", R.drawable.sashfire_pp, R.drawable.sashfire_post, "Pemandangan Alam"),
            ItemTl("jco_donuts", R.drawable.jco_pp, R.drawable.jco_post, "Promo Terbaru J.CO"),
            ItemTl("fajaralfian95", R.drawable.fajar_pp, R.drawable.fajar_post, "Pertandingan Hari Ini")
        )

        // Data Awal untuk Highlight (Status)
        val hlList = listOf(
            ItemHl("Omaopa", R.drawable.omaopa_pp),
            ItemHl("sashfire", R.drawable.sashfire_pp),
            ItemHl("jco_donuts", R.drawable.jco_pp),
            ItemHl("fajaralfian95", R.drawable.fajar_pp),
            ItemHl("florist_bunga1", R.drawable.bunga1),
            ItemHl("florist_bunga2", R.drawable.bunga2),
            ItemHl("florist_bunga3", R.drawable.bunga3),
            ItemHl("Univ. A. Dahlan", R.drawable.uad_pp)
        )

        tlAdapter = AdapterTl(tlList,
            onEdit = { post -> showEditDialog(post) },
            onDelete = { post ->
                val index = tlList.indexOf(post)
                if (index != -1) {
                    tlList.removeAt(index)
                    tlAdapter.notifyItemRemoved(index)
                    Toast.makeText(this, "Hapus ${post.username}", Toast.LENGTH_SHORT).show()
                }
            }
        )

        hlAdapter = AdapterHl(hlList)

        binding.apply {
            // Setup RecyclerView Timeline (Scroll Vertikal)
            recyclerViewTl.adapter = tlAdapter
            recyclerViewTl.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.VERTICAL, false)

            // Setup RecyclerView Highlight (Scroll Horizontal)
            recyclerViewHl.adapter = hlAdapter
            recyclerViewHl.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)

            btnAddPost.setOnClickListener { showAddDialog() }
        }
    }

    private fun showAddDialog() {
        val addBinding = DialogBinding.inflate(LayoutInflater.from(this))
        imagePreview = addBinding.imagePreview
        selectedImageUri = null

        val dialog = AlertDialog.Builder(this)
            .setTitle("Tambah Post Baru")
            .setView(addBinding.root)
            .create()

        addBinding.apply {
            // Menggunakan warna transparan sebagai placeholder (gambar kosong)
            imagePreview.setImageResource(android.R.color.transparent)

            btnSelectImage.setOnClickListener {
                galleryLauncher.launch("image/*") // Membuka galeri
            }
            btnSavePost.setOnClickListener {
                val username = inputUsername.text.toString().trim()
                val caption = inputCaption.text.toString().trim()

                // Cek apakah ada gambar yang dipilih dari galeri
                if (username.isNotEmpty() && caption.isNotEmpty()) {
                    val newPost = ItemTl(
                        username = username,
                        profileImage = R.drawable.omaopa_pp, // Default PP
                        postImage = R.drawable.omaopa_post, // Default Post Image (Hanya terpakai jika URI null)
                        caption = caption,
                        postImageUri = selectedImageUri // URI dari galeri
                    )
                    tlList.add(0, newPost) // Ditambahkan di index 0 (Paling Atas)
                    tlAdapter.notifyItemInserted(0)
                    binding.recyclerViewTl.scrollToPosition(0)
                    dialog.dismiss()
                } else {
                    Toast.makeText(this@MainActivity, "Isi semua kolom terlebih dahulu!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun showEditDialog(post: ItemTl) {
        val editBinding = DialogBinding.inflate(LayoutInflater.from(this))
        imagePreview = editBinding.imagePreview
        editBinding.inputUsername.setText(post.username)
        editBinding.inputCaption.setText(post.caption)

        if (post.postImageUri != null) {
            imagePreview?.setImageURI(post.postImageUri)
        } else {
            imagePreview?.setImageResource(post.postImage)
        }

        selectedImageUri = null

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Post")
            .setView(editBinding.root)
            .create()

        editBinding.apply {
            btnSelectImage.setOnClickListener {
                galleryLauncher.launch("image/*")
            }
            btnSavePost.setOnClickListener {
                val newUsername = inputUsername.text.toString().trim()
                val newCaption = inputCaption.text.toString().trim()

                if (newUsername.isNotEmpty() && newCaption.isNotEmpty()) {
                    val index = tlList.indexOf(post)
                    if (index != -1) {
                        tlList[index] = post.copy(
                            username = newUsername,
                            caption = newCaption,
                            postImageUri = selectedImageUri ?: post.postImageUri
                        )
                        tlAdapter.notifyItemChanged(index)
                        dialog.dismiss()
                        Toast.makeText(this@MainActivity, "Post diperbarui", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Isi semua kolom terlebih dahulu!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }
}