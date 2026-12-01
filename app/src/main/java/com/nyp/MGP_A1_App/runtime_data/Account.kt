package com.nyp.mgp_a1_app.runtime_data

import org.json.JSONObject
import java.time.LocalDateTime

data class Account(
    val id: Int = -1,
    val username: String = "",
    val email: String = "",
    val password: String = ""
) {

    companion object {
        fun fromJSON(jsonObj: JSONObject): Account {
            return Account(
                id = jsonObj.getInt("id"),
                username = jsonObj.getString("username"),
                email = jsonObj.getString("email"),
                password = jsonObj.getString("password")
            )
        }
    }

    fun Valid(): Boolean {
        return id != -1;
    }
}

/* json
{
    "id": 0,
    "username": "qwerty",
    "email": "qwerty@email.com",
    "password": "qwerty123NYP"
}
*/