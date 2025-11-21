package com.csmayur.carrental.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val passwordHash: String = "", // bcrypt hash
    val role: String = "user" // "user" or "owner"
)