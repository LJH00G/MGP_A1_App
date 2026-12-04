package com.nyp.mgp_a1_app.runtime_data

import com.nyp.mgp_a1_app.state.ProjectSyncState
import com.nyp.mgp_a1_app.utility.getArray
import com.nyp.mgp_a1_app.utility.getMutableList
import com.nyp.mgp_a1_app.utility.toJSON
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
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

    fun toJSON(): JSONObject {
        return JSONObject().apply {
            put("name", name)
            put("description", description)
            put("startDate", startDate)
            put("endDate", endDate)
            put("tagFlags", tagFlags)
            put("done", done)
        }
    }



    // tags
    fun addTag(tag: TaskTag.TagData) {
        tagFlags = tagFlags or tag.flag
    }
    fun removeTag(tag: TaskTag.TagData) {
        tagFlags = tagFlags and tag.flag.inv()
    }
    fun hasTag(tag: TaskTag.TagData): Boolean {
        return (tagFlags and tag.flag) != 0u.toUByte()
    }
    fun getAllTags(fromProject: Project): List<TaskTag> {

        val output_list: MutableList<TaskTag> = mutableListOf()

        var remainingFlags = tagFlags.toUInt()
        while (remainingFlags != 0u) {

            val index = remainingFlags.countTrailingZeroBits();

            output_list.add(TaskTag.getTag(index, fromProject))

            remainingFlags = remainingFlags and (1u shl index).inv()
        }

        return output_list
    }

}

/*{
    "name": "Default Task",
    "description": "Default Description",
    "startDate": "2026-12-01T12:30:30",
    "endDate": "2026-12-02T12:30:30",
    "tagFlags": 1,
    "done": false
}*/


data class ProjectColumn(
    var name: String = "",
    var order: Order = Order.CUSTOM,
    val taskList: MutableList<Task> = mutableListOf()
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
                order = Order.entries[jsonObj.getInt("order")],
                taskList = jsonObj.getJSONArray("taskList").getMutableList { any ->
                    if (any is JSONObject) Task.fromJSON(any) else Task()
                }
            )
        }
    }

    fun toJSON(): JSONObject {
        return JSONObject().apply {
            put("name", name)
            put("order", order.ordinal)
            put("taskList", taskList.toJSON { task ->
                task.toJSON()
            })
        }
    }

    fun copy(): ProjectColumn {
        return ProjectColumn(
            name,
            order,
            MutableList(taskList.size) {
                taskList[it].copy()
            }
        )
    }

}

/*{
    "name": "Default Column",
    "order": 2,
    "taskList": [
        { see Task }
    ]
}*/


/**
 * @property versionID
 * if == [INVALID_VERSION_ID], this project is deleted
 */
data class Project(
    val id: UInt = 0u,
    var name: String = "",
    var description: String = "",
    val versionID: UInt = 0u,
    var done: Boolean = false,
    var lastEditDate: LocalDateTime = LocalDateTime.now(),
    var pinned: Boolean = false,
    val tagLabels: Array<String> = Array(TaskTag.TOTAL_TAGS) { "" },
    val columnList: MutableList<ProjectColumn> = mutableListOf(ProjectColumn("ToDo"))
) {
    val syncState = MutableStateFlow(ProjectSyncState.UNSYNCED)

    companion object {

        const val INVALID_ID = 0u
        const val INVALID_VERSION_ID = 0u

        fun fromJSON(jsonObj: JSONObject): Project {
            return Project(
                id = jsonObj.getInt("id").toUInt(),
                name = jsonObj.getString("name"),
                description = jsonObj.getString("description"),
                versionID = jsonObj.getInt("versionID").toUInt(),
                done = jsonObj.getBoolean("done"),
                lastEditDate = LocalDateTime.parse(jsonObj.getString("lastEditDate")),
                pinned = jsonObj.getBoolean("pinned"),
                tagLabels = jsonObj.getJSONArray("tagLabels").getArray { any ->
                    any as? String ?: ""
                },
                columnList = jsonObj.getJSONArray("columnList").getMutableList { any ->
                    if (any is JSONObject) ProjectColumn.fromJSON(any) else ProjectColumn()
                }
            )
        }
    }

    fun toJSON(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("name", name)
            put("description", description)
            put("versionID", versionID)
            put("done", done)
            put("lastEditDate", lastEditDate)
            put("pinned", pinned)
            put("tagLabels", JSONArray(tagLabels))
            put("columnList", columnList.toJSON { column ->
                column.toJSON()
            })
        }
    }

    fun valid(): Boolean {
        return id != INVALID_ID && versionID != INVALID_VERSION_ID
    }

    fun copy(newVersionID: UInt? = null): Project {
        return Project(
            id,
            name,
            description,
            if (newVersionID == null) versionID
            else if (newVersionID != 0u) newVersionID
            else 1u,
            done,
            lastEditDate,
            pinned,
            tagLabels.copyOf(),
            MutableList(columnList.size) {
                columnList[it].copy()
            }
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Project

        if (done != other.done) return false
        if (pinned != other.pinned) return false
        if (id != other.id) return false
        if (name != other.name) return false
        if (description != other.description) return false
        if (versionID != other.versionID) return false
        if (lastEditDate != other.lastEditDate) return false
        if (!tagLabels.contentEquals(other.tagLabels)) return false
        if (columnList != other.columnList) return false

        return true
    }

    override fun hashCode(): Int {
        var result = done.hashCode()
        result = 31 * result + pinned.hashCode()
        result = 31 * result + id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + versionID.hashCode()
        result = 31 * result + lastEditDate.hashCode()
        result = 31 * result + tagLabels.contentHashCode()
        result = 31 * result + columnList.hashCode()
        return result
    }

}

/*{
    "id": 1,
    "name": "Default Project",
    "description": "Default Description",
    "versionID": 1,
    "done": false,
    "lastEditDate": "2026-12-01T12:30:30"
    "pinned": false,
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
    ]
}*/


data class TaskRelation(
    val task: Task,
    val column: ProjectColumn,
    val project: Project
)

