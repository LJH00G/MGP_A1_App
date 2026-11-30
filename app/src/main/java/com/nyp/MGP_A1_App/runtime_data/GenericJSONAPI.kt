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

object GenericJSONAPI {

    data class GenericResult<T>(
        val value: T? = null,
        val errorMessage: String = ""
    )

    /**
     * connects to network and switch to IO thread to retrieve json from [endpoint]
     *
     * json retrieved will be passed to [parser] to construct type [T], constructed [T] will be
     * passed to [validator], which is a user defined predicate that can filter out the result if
     * it is not desired, error message can be customised through [validateErrorMessage]
     *
     * finally, it will return [GenericResult], which contains members nullable
     * [GenericResult.value] and [GenericResult.errorMessage], nullable [GenericResult.value]
     * indicate if the network succeed, if not, you can print out [GenericResult.errorMessage] to
     * the user
     */
    suspend fun <T> getDataFromJSON(
        endpoint: String,
        timeoutMS: Int,
        parser: (JSONObject) -> T,
        validator: (T) -> Boolean = {true},
        validateErrorMessage: String = "validate error"
    ): GenericResult<T> = withContext(Dispatchers.IO) {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMS
            readTimeout = timeoutMS
        }

        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val value = parser(JSONObject(body))

            if (validator(value))
                return@withContext GenericResult(value)
            GenericResult(errorMessage = validateErrorMessage)

        } catch (e: JSONException) {
            GenericResult(errorMessage = "application error occurred, please update the app")
        } catch (e: SocketTimeoutException) {
            GenericResult(errorMessage = "connection timeout, please try again later")
        } catch (e: SSLException) {
            GenericResult(errorMessage = "cannot connect to server, please try again later")
        } catch (e: IOException) {
            GenericResult(errorMessage = "network error occurred please try again later")
        } catch (e: Exception) {
            GenericResult(errorMessage = "unknown error occurred, please try again later")
        } finally {
            connection.disconnect()
        }
    }
}