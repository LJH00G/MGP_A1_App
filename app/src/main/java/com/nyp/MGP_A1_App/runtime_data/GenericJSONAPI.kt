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

    interface I_Result {
        val errorMessage: String
    }

    data class GenericResult<T> (
        val value: T? = null,
        override val errorMessage: String = ""
    ): I_Result
    data class SuccessResult (
        val success: Boolean,
        override val errorMessage: String = ""
    ): I_Result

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

        println("getDataFromJSON() | start\n" +
                "trying to get JSON from endpoint \"$endpoint\"\n" +
                "timeout in $timeoutMS ms")

        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }

            println("received buffer, now parsing JSON")
            val value = parser(JSONObject(body))

            println("parse finished, now validating result (if any)")
            if (validator(value))
                return@withContext GenericResult(value)
            GenericResult(errorMessage = validateErrorMessage)

        } catch (e: JSONException) {
            println(e.message)
            GenericResult(errorMessage = "application error occurred, please update the app")
        } catch (e: SocketTimeoutException) {
            println(e.message)
            GenericResult(errorMessage = "connection timeout, please try again later")
        } catch (e: SSLException) {
            println(e.message)
            GenericResult(errorMessage = "cannot connect to server, please try again later")
        } catch (e: IOException) {
            println(e.message)
            GenericResult(errorMessage = "network error occurred please try again later")
        } catch (e: Exception) {
            println(e.message)
            GenericResult(errorMessage = "unknown error occurred, please try again later")
        } finally {
            println("getDataFromJSON() | end\n")
            connection.disconnect()
        }
    }

    suspend fun UploadJSON_mock(
        endpoint: String,
        timeoutMS: Int,
        jsonObj: JSONObject
    ): SuccessResult = withContext(Dispatchers.IO) {
        SuccessResult(true)
    }

}