package com.nyp.mgp_a1_app.utility

import org.json.JSONArray

inline fun <reified T> JSONArray.getArray(crossinline parser: (Any?) -> T): Array<T> {
    return Array(length()) { i ->
        parser(get(i))
    }
}
inline fun <reified T> JSONArray.getNullableArray(crossinline parser: (Any?) -> T?): Array<T?> {
    return Array(length()) { i ->
        parser(get(i))
    }
}

inline fun <T> JSONArray.getMutableList(crossinline parser: (Any?) -> T): MutableList<T> {
    return MutableList(length()) { i ->
        parser(get(i))
    }
}
inline fun <T> JSONArray.getNullableMutableList(crossinline parser: (Any?) -> T?): MutableList<T?> {
    return MutableList(length()) { i ->
        parser(get(i))
    }
}

inline fun <T> JSONArray.getList(crossinline parser: (Any?) -> T): List<T> {
    return List(length()) { i ->
        parser(get(i))
    }
}
inline fun <T> JSONArray.getNullableList(crossinline parser: (Any?) -> T?): List<T?> {
    return List(length()) { i ->
        parser(get(i))
    }
}
