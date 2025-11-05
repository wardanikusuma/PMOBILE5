package com.example.pmobile5

import android.net.Uri

data class ItemTl(
    val username: String,
    val profileImage: Int,
    val postImage: Int,
    val caption: String,
    val postImageUri: Uri? = null
)
