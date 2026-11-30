package com.nyp.mgp_a1_app.runtime_data

data class Account(
    val id: Int = -1,
    val username: String = "",
    val email: String = "",
    val password: String = ""
) {
    fun Valid(): Boolean {
        return id != -1;
    }
}