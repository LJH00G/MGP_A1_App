package com.nyp.mgp_a1_app.utility

import org.json.JSONArray
import org.json.JSONObject

// json array to other collections
inline fun <reified T> JSONArray.getArray(crossinline parser: (Any?) -> T): Array<T> {
    return Array(length()) { i ->
        parser(get(i))
    }
}

inline fun <T> JSONArray.getMutableList(crossinline parser: (Any?) -> T): MutableList<T> {
    return MutableList(length()) { i ->
        parser(get(i))
    }
}

inline fun <T> JSONArray.getList(crossinline parser: (Any?) -> T): List<T> {
    return List(length()) { i ->
        parser(get(i))
    }
}


// collections to json array
inline fun <T> Array<T>.toJSON(crossinline parser: (T) -> JSONObject): JSONArray {
    return JSONArray().apply {
        forEach {
            put(parser(it))
        }
    }
}

inline fun <T> List<T>.toJSON(crossinline parser: (T) -> JSONObject): JSONArray {
    return JSONArray().apply {
        forEach {
            put(parser(it))
        }
    }
}
