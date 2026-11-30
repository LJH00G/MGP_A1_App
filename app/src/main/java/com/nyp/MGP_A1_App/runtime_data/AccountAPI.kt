package com.nyp.mgp_a1_app.runtime_data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import javax.net.ssl.SSLException

object AccountAPI {

    private const val ENDPOINT = "https://azjhac.mockapi.dog"
    private const val TIMEOUT_MS = 10_000

    /* json
    {
        "id": 0,
        "username": "qwerty",
        "email": "qwerty@email.com",
        "password": "qwerty123NYP"
    }
    */

    /**
     * connects to network
     */
    suspend fun login(username: String, password: String): GenericJSONAPI.GenericResult<Account> {
        return GenericJSONAPI.getDataFromJSON(
            ENDPOINT,
            TIMEOUT_MS,
            ::parser,
            { account -> (account.username == username && account.password == password) },
            "username or password is incorrect, please try again"
        )
    }

    private fun parser(json: JSONObject): Account {
        return Account(
            id = json.getInt("id"),
            username = json.getString("username"),
            email = json.getString("email"),
            password = json.getString("password")
        )
    }
}