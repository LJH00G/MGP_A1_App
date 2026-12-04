package com.nyp.mgp_a1_app.runtime_data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object ProjectAPI {

    private const val ENDPOINT_PROJECT_1 = "https://b5pv7n.mockapi.dog/"
    /*{
        "id": 1,
        "name": "First Project!!!",
        "description": "My first project :D",
        "versionID": 3,
        "done": true,
        "lastEditDate": "2026-11-30T10:30:00",
        "pinned": false,
        "tagLabels": [
            "Work",
            "",
            "",
            "",
            "",
            "",
            "",
            ""
        ],
        "columnList": [
            {
                "name": "Work",
                "order": 2,
                "taskList": [
                    {
                        "name": "My First Task",
                        "description": "idk do smt",
                        "startDate": "2026-12-01T12:30:30",
                        "endDate": "2026-12-02T12:30:30",
                        "tagFlags": 1,
                        "done": true
                    },
                    {
                        "name": "My Second Task",
                        "description": "i still id smt smt smt",
                        "startDate": "2026-12-01T14:25:14",
                        "endDate": "2026-12-02T14:25:14",
                        "tagFlags": 2,
                        "done": false
                    }
                ]
            }
        ]
    }*/
    private const val ENDPOINT_PROJECT_2 = "https://b5pv7o.mockapi.dog/"
/*{
    "id": 2,
    "name": "Game Development",
    "description": "Development tasks for a small game project",
    "versionID": 5,
    "done": false,
    "lastEditDate": "2026-02-09T07:00:00",
    "pinned": true,
    "tagLabels": [
        "Gameplay",
        "Bug Fix",
        "",
        "Priority",
        "",
        "",
        "",
        ""
    ],
    "columnList": [
        {
            "name": "To Do",
            "order": 1,
            "taskList": [
                {
                    "name": "Implement Player Movement",
                    "description": "Create responsive player movement controls",
                    "startDate": "2026-03-05T09:00:00",
                    "endDate": "2026-03-10T09:00:00",
                    "tagFlags": 1,
                    "done": false
                }
            ]
        },
        {
            "name": "In Progress",
            "order": 0,
            "taskList": [
                {
                    "name": "Create Weapon System",
                    "description": "Implement modular weapon functionality",
                    "startDate": "2026-06-18T14:00:00",
                    "endDate": "2026-06-25T14:00:00",
                    "tagFlags": 16,
                    "done": false
                },
                {
                    "name": "Fix Collision Detection",
                    "description": "Resolve unexpected collision behavior",
                    "startDate": "2026-04-12T10:30:00",
                    "endDate": "2026-04-13T10:30:00",
                    "tagFlags": 2,
                    "done": true
                },
                {
                    "name": "Optimize Rendering",
                    "description": "Improve rendering performance",
                    "startDate": "2026-07-22T11:00:00",
                    "endDate": "2026-07-25T11:00:00",
                    "tagFlags": 128,
                    "done": true
                }
            ]
        },
        {
            "name": "Completed",
            "order": 2,
            "taskList": []
        }
    ]
}*/
    private const val ENDPOINT_PROJECT_3 = "https://b5pv7p.mockapi.dog/"
/*{
    "id": 3,
    "name": "Personal Wellness Plan",
    "description": "A plan for improving health and daily habits",
    "versionID": 35,
    "done": false,
    "lastEditDate": "2026-06-03T07:00:00",
    "pinned": false,
    "tagLabels": [
        "",
        "Exercise",
        "Nutrition",
        "Sleep",
        "Mindfulness",
        "Routine",
        "",
        ""
    ],
    "columnList": [
        {
            "name": "Planned",
            "order": 0,
            "taskList": [
                {
                    "name": "Establish Morning Routine",
                    "description": "Build consistent and productive morning habits",
                    "startDate": "2026-06-03T08:00:00",
                    "endDate": "2026-06-07T08:00:00",
                    "tagFlags": 34,
                    "done": false
                },
                {
                    "name": "Prepare Weekly Meal Plan",
                    "description": "Organize balanced meals for each week",
                    "startDate": "2026-07-14T09:00:00",
                    "endDate": "2026-07-15T09:00:00",
                    "tagFlags": 4,
                    "done": true
                },
                {
                    "name": "Start Daily Meditation",
                    "description": "Practice mindfulness for better mental clarity",
                    "startDate": "2026-08-21T07:30:00",
                    "endDate": "2026-08-28T07:30:00",
                    "tagFlags": 24,
                    "done": false
                },
                {
                    "name": "Improve Sleep Schedule",
                    "description": "Maintain a consistent sleeping schedule",
                    "startDate": "2026-10-05T22:00:00",
                    "endDate": "2026-10-08T22:00:00",
                    "tagFlags": 8,
                    "done": false
                },
                {
                    "name": "Track Water Intake",
                    "description": "Monitor daily water consumption",
                    "startDate": "2026-11-19T08:00:00",
                    "endDate": "2026-11-20T08:00:00",
                    "tagFlags": 2,
                    "done": false
                }
            ]
        },
        {
            "name": "In Progress",
            "order": 1,
            "taskList": [
                {
                    "name": "Begin Strength Training",
                    "description": "Develop strength through regular workouts",
                    "startDate": "2026-06-25T17:00:00",
                    "endDate": "2026-06-30T17:00:00",
                    "tagFlags": 2,
                    "done": true
                },
                {
                    "name": "Research Healthy Recipes",
                    "description": "Discover nutritious and affordable recipes",
                    "startDate": "2026-09-11T12:00:00",
                    "endDate": "2026-09-13T12:00:00",
                    "tagFlags": 20,
                    "done": false
                },
                {
                    "name": "Review Weekly Progress",
                    "description": "Evaluate habits and identify improvements",
                    "startDate": "2026-12-02T10:00:00",
                    "endDate": "2026-12-04T10:00:00",
                    "tagFlags": 48,
                    "done": true
                },
                {
                    "name": "Plan Outdoor Activities",
                    "description": "Schedule enjoyable outdoor exercise sessions",
                    "startDate": "2026-07-30T15:00:00",
                    "endDate": "2026-08-05T15:00:00",
                    "tagFlags": 0,
                    "done": false
                }
            ]
        }
    ]
}*/
    private const val ENDPOINT_PROJECT_VID_1 = "https://ajpvia.mockapi.dog"
    /*{
        "versionID": 3
    }*/
    private const val ENDPOINT_PROJECT_VID_2 = "https://ajpvib.mockapi.dog"
    /*{
        "versionID": 5
    }*/
    private const val ENDPOINT_PROJECT_VID_3 = "https://ajpvic.mockapi.dog"
    /*{
        "versionID": 35
    }*/
    private const val TIMEOUT_MS = 10_000


    suspend fun updateProject(
        projectJson: JSONObject
    ): GenericJSONAPI.SuccessResult = withContext(Dispatchers.IO) {
        GenericJSONAPI.UploadJSON_mock(
            "",
            TIMEOUT_MS,
            projectJson
        )
    }

    suspend fun getProject(
        projectID: UInt
    ): GenericJSONAPI.GenericResult<Project> = withContext(Dispatchers.IO) {

        val endpoint = getProject_mockEndpoints(projectID)

        if (endpoint == "") {
            return@withContext GenericJSONAPI.GenericResult(null, "no such project")
        }

        GenericJSONAPI.getDataFromJSON(
            endpoint,
            TIMEOUT_MS,
            Project::fromJSON
        )
    }

    suspend fun getProjectVersionID(
        projectID: UInt,
        currentVersionID: UInt
    ): GenericJSONAPI.GenericResult<UInt> = withContext(Dispatchers.IO) {

        val endpoint = getProjectVersionID_mockEndpoints(projectID)

        if (endpoint == "") {
            return@withContext GenericJSONAPI.GenericResult(null, "no such project")
        }

        GenericJSONAPI.getDataFromJSON(
            endpoint,
            TIMEOUT_MS,
            { jsonObj -> jsonObj.getInt("versionID").toUInt() }
        )
    }

    private fun getProject_mockEndpoints(projectID: UInt): String {
        return when (projectID) {
            1u -> ENDPOINT_PROJECT_1
            2u -> ENDPOINT_PROJECT_2
            3u -> ENDPOINT_PROJECT_3
            else -> ""
        }
    }
    private fun getProjectVersionID_mockEndpoints(projectID: UInt): String {
        return when (projectID) {
            1u -> ENDPOINT_PROJECT_VID_1
            2u -> ENDPOINT_PROJECT_VID_2
            3u -> ENDPOINT_PROJECT_VID_3
            else -> ""
        }
    }
}