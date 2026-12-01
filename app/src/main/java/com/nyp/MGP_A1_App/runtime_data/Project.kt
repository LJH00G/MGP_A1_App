package com.nyp.mgp_a1_app.runtime_data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class Task(
    var taskName: String = "",
    var taskDescription: String = "",
    var startDate: LocalDateTime = LocalDateTime.now(),
    var endDate: LocalDateTime = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.now()),
    var tagFlags: UByte = 0u,
    var done: Boolean = false
) {




    // tags
    fun addTag(tag: ProjectTagAccess.TagData) {
        tagFlags = tagFlags or tag.flag
    }
    fun removeTag(tag: ProjectTagAccess.TagData) {
        tagFlags = tagFlags and tag.flag.inv()
    }
    fun hasTag(tag: ProjectTagAccess.TagData): Boolean {
        return (tagFlags and tag.flag) != 0u.toUByte()
    }
    fun getAllTags(fromProject: Project): List<ProjectTag> {

        val output_list: MutableList<ProjectTag> = mutableListOf()

        var remaining = tagFlags.toUInt()
        while (remaining != 0u) {

            val index = remaining.countTrailingZeroBits();

            output_list.add(ProjectTagAccess.getTag(index, fromProject))

            remaining = remaining and (1u shl index).inv()
        }

        return output_list
    }
}

data class ProjectColumn(
    var name: String = "",
    var taskList: MutableList<Task> = mutableListOf(),
    var order: Order = Order.CUSTOM
) {
    enum class Order() {
        ASCENDING,
        DESCENDING,
        CUSTOM
    }


}

data class Project(
    var name: String = "",
    var description: String = "",
    var versionID: UInt = 0u,
    val tagLabels: Array<String> = Array(ProjectTagAccess.TOTAL_TAGS) { "" },
    var columnList: MutableList<ProjectColumn> = mutableListOf(ProjectColumn("ToDo")),
    var done: Boolean = false,
    var pinned: Boolean = false
) {

}
