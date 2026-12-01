package com.nyp.mgp_a1_app.runtime_data

import com.nyp.mgp_a1_app.utility.getArray
import com.nyp.mgp_a1_app.utility.getMutableList
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class Task(
    var name: String = "",
    var description: String = "",
    var startDate: LocalDateTime = LocalDateTime.now(),
    var endDate: LocalDateTime = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.now()),
    var tagFlags: UByte = 0u,
    var done: Boolean = false
) {

    companion object {
        fun fromJSON(jsonObj: JSONObject): Task {
            return Task(
                name = jsonObj.getString("name"),
                description = jsonObj.getString("description"),
                startDate = LocalDateTime.parse(jsonObj.getString("startDate")),
                endDate = LocalDateTime.parse(jsonObj.getString("endDate")),
                tagFlags = jsonObj.getInt("tagFlags").toUByte(),
                done = jsonObj.getBoolean("done")
            )
        }
    }



    // tags
    fun addTag(tag: ProjectTag.TagData) {
        tagFlags = tagFlags or tag.flag
    }
    fun removeTag(tag: ProjectTag.TagData) {
        tagFlags = tagFlags and tag.flag.inv()
    }
    fun hasTag(tag: ProjectTag.TagData): Boolean {
        return (tagFlags and tag.flag) != 0u.toUByte()
    }
    fun getAllTags(fromProject: Project): List<ProjectTag> {

        val output_list: MutableList<ProjectTag> = mutableListOf()

        var remainingFlags = tagFlags.toUInt()
        while (remainingFlags != 0u) {

            val index = remainingFlags.countTrailingZeroBits();

            output_list.add(ProjectTag.getTag(index, fromProject))

            remainingFlags = remainingFlags and (1u shl index).inv()
        }

        return output_list
    }

}

/* json
{
    "name": 0,
    "description": "qwerty",
    "startDate": "2026-12-01T12:30:30",
    "endDate": "2026-12-02T12:30:30",
    "tagFlags": 1,
    "done": false
}
*/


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


    companion object {
        fun fromJSON(jsonObj: JSONObject): ProjectColumn {
            return ProjectColumn(
                name = jsonObj.getString("name"),
                taskList = jsonObj.getJSONArray("taskList").getMutableList { any ->
                    if (any is JSONObject) Task.fromJSON(any) else Task()
                },
                order = Order.entries[jsonObj.getInt("order")],
            )
        }
    }

}

/* json
{
    "name": "Default Column",
    "taskList": [
        { see Task }
    ],
    "order": 2
}
*/


data class Project(
    var name: String = "",
    var description: String = "",
    var versionID: UInt = 0u,
    val tagLabels: Array<String> = Array(ProjectTag.TOTAL_TAGS) { "" },
    var columnList: MutableList<ProjectColumn> = mutableListOf(ProjectColumn("ToDo")),
    var done: Boolean = false,
    var pinned: Boolean = false
) {

    companion object {
        fun fromJSON(jsonObj: JSONObject): Project {
            return Project(
                name = jsonObj.getString("name"),
                description = jsonObj.getString("description"),
                versionID = jsonObj.getInt("versionID").toUInt(),
                tagLabels = jsonObj.getJSONArray("tagLabels").getArray { any ->
                    any as? String ?: ""
                },
                columnList = jsonObj.getJSONArray("columnList").getMutableList { any ->
                    if (any is JSONObject) ProjectColumn.fromJSON(any) else ProjectColumn()
                },
                done = jsonObj.getBoolean("done"),
                pinned = jsonObj.getBoolean("pinned")
            )
        }
    }
}

/* json
{
    "name": "Default Project",
    "description": "Default Description",
    "versionID": 0,
    "tagLabels": [
        "red",
        "orange",
        "yellow",
        "green",
        "teal",
        "cyan",
        "blue",
        "magenta"
    ],
    "columnList": [
        { see ProjectColumn }
    ],
    "done": false,
    "pinned": false
}
*/