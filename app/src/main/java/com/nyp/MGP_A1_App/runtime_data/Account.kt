package com.nyp.mgp_a1_app.runtime_data

import org.json.JSONObject
import java.time.LocalDateTime

data class Account(
    val id: UInt = 0u,
    val username: String = "",
    val email: String = "",
    val password: String = ""
) {

    companion object {

        const val INVALID_ID = 0u

        fun fromJSON(jsonObj: JSONObject): Account {
            return Account(
                id = jsonObj.getInt("id").toUInt(),
                username = jsonObj.getString("username"),
                email = jsonObj.getString("email"),
                password = jsonObj.getString("password")
            )
        }
    }

    fun toJSON(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("username", username)
            put("email", email)
            put("password", password)
        }
    }

    fun Valid(): Boolean {
        return id != INVALID_ID;
    }
}

/*{
    "id": 1,
    "username": "qwerty",
    "email": "qwerty@email.com",
    "password": "qwerty123NYP"
}*/