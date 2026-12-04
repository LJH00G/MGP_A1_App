package com.nyp.mgp_a1_app.utility

fun <T> MutableList<T>.move(indexMoveFrom: Int, indexMoveTo: Int) {
    val element = this[indexMoveFrom]
    this.removeAt(indexMoveFrom)
    this.add(indexMoveTo, element)
}
fun <T> MutableList<T>.move(element: T, indexMoveTo: Int) {
    this.remove(element)
    this.add(indexMoveTo, element)
}