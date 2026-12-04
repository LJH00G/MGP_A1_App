package com.nyp.mgp_a1_app.runtime_data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object ProjectAPI {

    private const val ENDPOINT_PROJECT_1 = "https://fxds1a.mockapi.dog/"
    /*{
    "id": 1,
    "name": "Website Redesign",
    "description": "Revamp the company website with a fresh look",
    "versionID": 12,
    "done": false,
    "lastEditDate": "2026-12-03T16:45:00",
    "pinned": true,
    "tagLabels": ["Design", "Frontend", "Backend", "Content", "QA", "", "", ""],
    "columnList": [
      {
        "name": "Backlog",
        "order": 0,
        "taskList": [
          {
            "name": "Plan Content Migration",
            "description": "Map old pages to the new site structure",
            "startDate": "2026-12-14T09:00:00",
            "endDate": "2026-12-18T17:00:00",
            "tagFlags": 8,
            "done": false
          },
          {
            "name": "Set Up Analytics",
            "description": "Integrate tracking for page views and conversions",
            "startDate": "2026-12-21T10:00:00",
            "endDate": "2026-12-23T10:00:00",
            "tagFlags": 4,
            "done": false
          }
        ]
      },
      {
        "name": "In Progress",
        "order": 1,
        "taskList": [
          {
            "name": "Build Navigation Component",
            "description": "Responsive header and mobile menu",
            "startDate": "2026-11-30T09:00:00",
            "endDate": "2026-12-07T18:00:00",
            "tagFlags": 2,
            "done": false
          },
          {
            "name": "Finalize Homepage Mockups",
            "description": "Get sign-off on the final homepage layout",
            "startDate": "2026-11-10T09:00:00",
            "endDate": "2026-11-20T18:00:00",
            "tagFlags": 1,
            "done": false
          }
        ]
      },
      {
        "name": "Done",
        "order": 2,
        "taskList": [
          {
            "name": "Gather Brand Assets",
            "description": "Collect logos, fonts and brand guidelines",
            "startDate": "2026-10-20T09:00:00",
            "endDate": "2026-10-22T17:00:00",
            "tagFlags": 9,
            "done": true
          },
          {
            "name": "Audit Existing Site",
            "description": "List broken links and outdated pages",
            "startDate": "2026-10-26T09:00:00",
            "endDate": "2026-10-30T17:00:00",
            "tagFlags": 16,
            "done": true
          }
        ]
      }
    ]
    }*/
    private const val ENDPOINT_PROJECT_2 = "https://fxds1b.mockapi.dog/"
    /*{
    "id": 2,
    "name": "Final Exam Study Plan",
    "description": "Structured revision schedule for the semester finals",
    "versionID": 8,
    "done": false,
    "lastEditDate": "2026-12-02T21:10:00",
    "pinned": false,
    "tagLabels": ["Math", "Programming", "Revision", "Exams", "", "", "", ""],
    "columnList": [
      {
        "name": "To Study",
        "order": 0,
        "taskList": [
          {
            "name": "Practice Past Year Papers",
            "description": "Attempt papers under timed conditions",
            "startDate": "2026-12-08T14:00:00",
            "endDate": "2026-12-12T18:00:00",
            "tagFlags": 12,
            "done": false
          },
          {
            "name": "Prepare Final Exam Timetable",
            "description": "Consolidate all exam dates and venues",
            "startDate": "2026-12-15T09:00:00",
            "endDate": "2026-12-16T09:00:00",
            "tagFlags": 8,
            "done": false
          },
          {
            "name": "Revise Linear Algebra",
            "description": "Go through matrices, vectors and eigenvalues",
            "startDate": "2026-11-15T19:00:00",
            "endDate": "2026-11-25T21:00:00",
            "tagFlags": 5,
            "done": false
          }
        ]
      },
      {
        "name": "Studying",
        "order": 1,
        "taskList": [
          {
            "name": "Complete C++ Assignment",
            "description": "Finish the memory management exercises",
            "startDate": "2026-12-01T09:00:00",
            "endDate": "2026-12-06T23:59:00",
            "tagFlags": 2,
            "done": false
          }
        ]
      },
      {
        "name": "Mastered",
        "order": 2,
        "taskList": [
          {
            "name": "Finish Data Structures Notes",
            "description": "Summarize trees, graphs and hash tables",
            "startDate": "2026-11-02T10:00:00",
            "endDate": "2026-11-09T10:00:00",
            "tagFlags": 6,
            "done": true
          }
        ]
      }
    ]
    }*/
    private const val ENDPOINT_PROJECT_3 = "https://fxds1c.mockapi.dog/"
    /*{
    "id": 3,
    "name": "Birthday Party Planning",
    "description": "Organize a surprise party for a friend",
    "versionID": 6,
    "done": true,
    "lastEditDate": "2026-11-23T11:20:00",
    "pinned": false,
    "tagLabels": ["Venue", "Food", "Guests", "Decor", "Budget", "", "", ""],
    "columnList": [
      {
        "name": "Planning",
        "order": 0,
        "taskList": [
          {
            "name": "Book Venue",
            "description": "Reserve a function room for the evening",
            "startDate": "2026-10-25T10:00:00",
            "endDate": "2026-10-28T18:00:00",
            "tagFlags": 17,
            "done": true
          },
          {
            "name": "Send Invitations",
            "description": "Invite friends and confirm attendance",
            "startDate": "2026-10-30T09:00:00",
            "endDate": "2026-11-05T21:00:00",
            "tagFlags": 4,
            "done": true
          }
        ]
      },
      {
        "name": "Done",
        "order": 1,
        "taskList": [
          {
            "name": "Order Cake",
            "description": "Custom chocolate cake with candles",
            "startDate": "2026-11-10T12:00:00",
            "endDate": "2026-11-18T12:00:00",
            "tagFlags": 2,
            "done": true
          },
          {
            "name": "Buy Decorations",
            "description": "Balloons, banners and streamers",
            "startDate": "2026-11-15T15:00:00",
            "endDate": "2026-11-20T15:00:00",
            "tagFlags": 8,
            "done": true
          }
        ]
      }
    ]
    }*/
    private const val ENDPOINT_PROJECT_4 = "https://fxds1d.mockapi.dog/"
    /*{
    "id": 4,
    "name": "Mobile App Launch",
    "description": "Prepare and ship v1.0 of the mobile app",
    "versionID": 21,
    "done": false,
    "lastEditDate": "2026-12-03T18:30:00",
    "pinned": true,
    "tagLabels": ["Development", "Marketing", "Legal", "Release", "Bug Fix", "", "", ""],
    "columnList": [
      {
        "name": "Backlog",
        "order": 0,
        "taskList": [
          {
            "name": "Submit to App Store",
            "description": "Prepare the build and complete store listing",
            "startDate": "2026-12-18T09:00:00",
            "endDate": "2026-12-20T17:00:00",
            "tagFlags": 8,
            "done": false
          },
          {
            "name": "Plan Launch Campaign",
            "description": "Social media posts and announcement email",
            "startDate": "2026-12-10T10:00:00",
            "endDate": "2026-12-17T17:00:00",
            "tagFlags": 2,
            "done": false
          }
        ]
      },
      {
        "name": "Active",
        "order": 1,
        "taskList": [
          {
            "name": "Fix Login Crash",
            "description": "App crashes when logging in on older devices",
            "startDate": "2026-12-02T09:00:00",
            "endDate": "2026-12-05T17:00:00",
            "tagFlags": 17,
            "done": false
          },
          {
            "name": "Implement Push Notifications",
            "description": "Add notification support for reminders",
            "startDate": "2026-11-25T09:00:00",
            "endDate": "2026-12-03T17:00:00",
            "tagFlags": 1,
            "done": false
          },
          {
            "name": "Write Privacy Policy",
            "description": "Draft and review with legal advisor",
            "startDate": "2026-11-05T09:00:00",
            "endDate": "2026-11-12T17:00:00",
            "tagFlags": 4,
            "done": false
          }
        ]
      },
      {
        "name": "Shipped",
        "order": 2,
        "taskList": [
          {
            "name": "Design Store Screenshots",
            "description": "Create promotional screenshots for the store page",
            "startDate": "2026-11-18T10:00:00",
            "endDate": "2026-11-24T17:00:00",
            "tagFlags": 2,
            "done": true
          }
        ]
      }
    ]
  }*/
    private const val ENDPOINT_PROJECT_5 = "https://fxds1e.mockapi.dog/"
    /*{
    "id": 5,
    "name": "Home Renovation",
    "description": "Update the apartment over the next few weeks",
    "versionID": 9,
    "done": false,
    "lastEditDate": "2026-12-03T09:15:00",
    "pinned": false,
    "tagLabels": ["Kitchen", "Bathroom", "Electrical", "Painting", "Budget", "", "", ""],
    "columnList": [
      {
        "name": "To Do",
        "order": 0,
        "taskList": [
          {
            "name": "Replace Kitchen Tiles",
            "description": "Remove old tiles and lay new ones",
            "startDate": "2026-12-12T08:00:00",
            "endDate": "2026-12-16T18:00:00",
            "tagFlags": 1,
            "done": false
          },
          {
            "name": "Rewire Study Lights",
            "description": "Install new ceiling lights and switches",
            "startDate": "2026-12-28T09:00:00",
            "endDate": "2027-01-02T17:00:00",
            "tagFlags": 4,
            "done": false
          }
        ]
      },
      {
        "name": "Doing",
        "order": 1,
        "taskList": [
          {
            "name": "Repaint Living Room",
            "description": "Two coats of off-white paint",
            "startDate": "2026-12-03T09:00:00",
            "endDate": "2026-12-08T18:00:00",
            "tagFlags": 8,
            "done": false
          },
          {
            "name": "Fix Bathroom Leak",
            "description": "Repair the leaking pipe under the sink",
            "startDate": "2026-11-20T10:00:00",
            "endDate": "2026-11-22T17:00:00",
            "tagFlags": 2,
            "done": false
          }
        ]
      },
      {
        "name": "Done",
        "order": 2,
        "taskList": [
          {
            "name": "Get Contractor Quotes",
            "description": "Compare at least three quotes",
            "startDate": "2026-10-12T10:00:00",
            "endDate": "2026-10-19T17:00:00",
            "tagFlags": 16,
            "done": true
          }
        ]
      }
    ]
  }*/
    private const val ENDPOINT_PROJECT_6 = "https://fxds1f.mockapi.dog/"
    /*{
    "id": 6,
    "name": "Short Film Production",
    "description": "Produce a 10-minute short film for a festival",
    "versionID": 17,
    "done": false,
    "lastEditDate": "2026-12-02T23:40:00",
    "pinned": true,
    "tagLabels": ["Script", "Filming", "Editing", "Sound", "Festival", "", "", ""],
    "columnList": [
      {
        "name": "Pre-production",
        "order": 0,
        "taskList": [
          {
            "name": "Finish Script Draft",
            "description": "Complete the final draft of the screenplay",
            "startDate": "2026-10-01T09:00:00",
            "endDate": "2026-10-15T18:00:00",
            "tagFlags": 1,
            "done": true
          },
          {
            "name": "Scout Filming Locations",
            "description": "Visit and shortlist three locations",
            "startDate": "2026-10-20T10:00:00",
            "endDate": "2026-10-27T17:00:00",
            "tagFlags": 2,
            "done": true
          }
        ]
      },
      {
        "name": "Production",
        "order": 1,
        "taskList": [
          {
            "name": "Shoot Opening Scene",
            "description": "Film the opening sequence at the harbor",
            "startDate": "2026-11-28T08:00:00",
            "endDate": "2026-11-30T20:00:00",
            "tagFlags": 2,
            "done": false
          }
        ]
      },
      {
        "name": "Post-production",
        "order": 2,
        "taskList": [
          {
            "name": "Edit Rough Cut",
            "description": "Assemble footage into a first rough cut",
            "startDate": "2026-12-02T10:00:00",
            "endDate": "2026-12-09T18:00:00",
            "tagFlags": 4,
            "done": false
          },
          {
            "name": "Compose Soundtrack",
            "description": "Create the original score and sound effects",
            "startDate": "2026-12-11T10:00:00",
            "endDate": "2026-12-20T18:00:00",
            "tagFlags": 8,
            "done": false
          },
          {
            "name": "Submit to Film Festival",
            "description": "Prepare the submission package and entry form",
            "startDate": "2027-01-05T09:00:00",
            "endDate": "2027-01-10T17:00:00",
            "tagFlags": 16,
            "done": false
          }
        ]
      }
    ]
  }*/
    private const val ENDPOINT_PROJECT_7 = "https://fxds1g.mockapi.dog/"
    /*{
    "id": 7,
    "name": "Team Hackathon",
    "description": "48-hour hackathon with the dev club",
    "versionID": 4,
    "done": false,
    "lastEditDate": "2026-12-03T20:05:00",
    "pinned": false,
    "tagLabels": ["Ideation", "Coding", "Pitch", "Logistics", "", "", "", ""],
    "columnList": [
      {
        "name": "Ideas",
        "order": 0,
        "taskList": [
          {
            "name": "Brainstorm Project Ideas",
            "description": "Pick one idea to build",
            "startDate": "2026-11-16T18:00:00",
            "endDate": "2026-11-17T20:00:00",
            "tagFlags": 1,
            "done": true
          },
          {
            "name": "Register Team",
            "description": "Submit team names and member details",
            "startDate": "2026-11-18T09:00:00",
            "endDate": "2026-11-19T17:00:00",
            "tagFlags": 8,
            "done": false
          }
        ]
      },
      {
        "name": "Building",
        "order": 1,
        "taskList": [
          {
            "name": "Build Prototype",
            "description": "Get a playable demo working end to end",
            "startDate": "2026-12-01T09:00:00",
            "endDate": "2026-12-10T18:00:00",
            "tagFlags": 2,
            "done": false
          }
        ]
      },
      {
        "name": "Shipped",
        "order": 2,
        "taskList": [
          {
            "name": "Prepare Pitch Deck",
            "description": "Slides covering the problem, solution and demo",
            "startDate": "2026-12-09T09:00:00",
            "endDate": "2026-12-11T18:00:00",
            "tagFlags": 4,
            "done": false
          },
          {
            "name": "Practice Demo Run",
            "description": "Rehearse the 5-minute presentation",
            "startDate": "2026-12-12T14:00:00",
            "endDate": "2026-12-13T16:00:00",
            "tagFlags": 6,
            "done": false
          }
        ]
      }
    ]
  }*/
    private const val ENDPOINT_PROJECT_8 = "https://fxds1h.mockapi.dog/"
    /*{
    "id": 8,
    "name": "Learn Japanese",
    "description": "Prepare for the JLPT N5 exam",
    "versionID": 15,
    "done": false,
    "lastEditDate": "2026-12-01T08:30:00",
    "pinned": false,
    "tagLabels": ["Vocabulary", "Grammar", "Listening", "Speaking", "Exam", "", "", ""],
    "columnList": [
      {
        "name": "Backlog",
        "order": 0,
        "taskList": [
          {
            "name": "Speaking Practice with Partner",
            "description": "Weekly conversation sessions",
            "startDate": "2026-12-06T19:00:00",
            "endDate": "2026-12-27T21:00:00",
            "tagFlags": 8,
            "done": false
          },
          {
            "name": "Book JLPT Mock Test",
            "description": "Register for a practice exam session",
            "startDate": "2026-12-20T09:00:00",
            "endDate": "2026-12-22T17:00:00",
            "tagFlags": 16,
            "done": false
          }
        ]
      },
      {
        "name": "In Progress",
        "order": 1,
        "taskList": [
          {
            "name": "Practice Listening Daily",
            "description": "Listen to 20 minutes of audio each day",
            "startDate": "2026-12-01T07:00:00",
            "endDate": "2026-12-14T22:00:00",
            "tagFlags": 4,
            "done": false
          },
          {
            "name": "Study N5 Grammar",
            "description": "Complete all N5 grammar chapters",
            "startDate": "2026-11-01T08:00:00",
            "endDate": "2026-11-30T22:00:00",
            "tagFlags": 2,
            "done": false
          }
        ]
      },
      {
        "name": "Done",
        "order": 2,
        "taskList": [
          {
            "name": "Learn Hiragana",
            "description": "Memorize all hiragana characters",
            "startDate": "2026-09-01T08:00:00",
            "endDate": "2026-09-14T22:00:00",
            "tagFlags": 1,
            "done": true
          },
          {
            "name": "Master Katakana",
            "description": "Memorize all katakana characters",
            "startDate": "2026-09-15T08:00:00",
            "endDate": "2026-09-30T22:00:00",
            "tagFlags": 1,
            "done": true
          }
        ]
      }
    ]
  }*/
    private const val ENDPOINT_PROJECT_9 = "https://fxds1i.mockapi.dog/"
    /*{
    "id": 9,
    "name": "Charity Drive",
    "description": "Year-end community fundraising drive",
    "versionID": 10,
    "done": false,
    "lastEditDate": "2026-12-03T13:50:00",
    "pinned": true,
    "tagLabels": ["Fundraising", "Volunteers", "Publicity", "Logistics", "", "", "", ""],
    "columnList": [
      {
        "name": "Planning",
        "order": 0,
        "taskList": [
          {
            "name": "Recruit Volunteers",
            "description": "Find at least 15 volunteers for the event",
            "startDate": "2026-11-09T10:00:00",
            "endDate": "2026-11-20T18:00:00",
            "tagFlags": 2,
            "done": false
          },
          {
            "name": "Design Posters",
            "description": "Create posters for notice boards and social media",
            "startDate": "2026-11-12T10:00:00",
            "endDate": "2026-11-16T18:00:00",
            "tagFlags": 4,
            "done": true
          }
        ]
      },
      {
        "name": "Execution",
        "order": 1,
        "taskList": [
          {
            "name": "Collect Donation Boxes",
            "description": "Pick up boxes from partner shops",
            "startDate": "2026-12-03T09:00:00",
            "endDate": "2026-12-06T17:00:00",
            "tagFlags": 8,
            "done": false
          },
          {
            "name": "Host Charity Bake Sale",
            "description": "Sell baked goods at the community center",
            "startDate": "2026-12-13T10:00:00",
            "endDate": "2026-12-13T16:00:00",
            "tagFlags": 1,
            "done": false
          },
          {
            "name": "Tally Funds Raised",
            "description": "Count and record all donations",
            "startDate": "2026-12-18T09:00:00",
            "endDate": "2026-12-19T17:00:00",
            "tagFlags": 1,
            "done": false
          }
        ]
      }
    ]
  }*/
    private const val ENDPOINT_PROJECT_10 = "https://fxds1j.mockapi.dog/"
    /*{
    "id": 10,
    "name": "Personal Finance Tracker",
    "description": "Get finances organized before the new year",
    "versionID": 7,
    "done": false,
    "lastEditDate": "2026-12-02T19:25:00",
    "pinned": false,
    "tagLabels": ["Savings", "Bills", "Investing", "Taxes", "", "", "", ""],
    "columnList": [
      {
        "name": "This Month",
        "order": 0,
        "taskList": [
          {
            "name": "Review Monthly Budget",
            "description": "Compare spending against budget categories",
            "startDate": "2026-12-01T19:00:00",
            "endDate": "2026-12-05T21:00:00",
            "tagFlags": 3,
            "done": false
          },
          {
            "name": "Renew Insurance Policy",
            "description": "Compare renewal quotes and pay premium",
            "startDate": "2026-11-20T09:00:00",
            "endDate": "2026-11-30T17:00:00",
            "tagFlags": 2,
            "done": false
          }
        ]
      },
      {
        "name": "Later",
        "order": 1,
        "taskList": [
          {
            "name": "Compare Investment Options",
            "description": "Research index funds and ETFs",
            "startDate": "2027-01-04T09:00:00",
            "endDate": "2027-01-15T17:00:00",
            "tagFlags": 4,
            "done": false
          },
          {
            "name": "Prepare Tax Documents",
            "description": "Gather receipts and income statements",
            "startDate": "2027-01-20T09:00:00",
            "endDate": "2027-01-31T17:00:00",
            "tagFlags": 8,
            "done": false
          }
        ]
      },
      {
        "name": "Done",
        "order": 2,
        "taskList": [
          {
            "name": "Set Up Savings Goal",
            "description": "Open a savings account and set a monthly target",
            "startDate": "2026-10-10T10:00:00",
            "endDate": "2026-10-12T17:00:00",
            "tagFlags": 1,
            "done": true
          }
        ]
      }
    ]
  }*/
    private const val ENDPOINT_PROJECT_VID_1 = "https://fxds1k.mockapi.dog/"
    /*{
        "versionID": 12
    }*/
    private const val ENDPOINT_PROJECT_VID_2 = "https://fxds1l.mockapi.dog/"
    /*{
        "versionID": 8
    }*/
    private const val ENDPOINT_PROJECT_VID_3 = "https://fxds1m.mockapi.dog/"
    /*{
        "versionID": 6
    }*/
    private const val ENDPOINT_PROJECT_VID_4 = "https://fxds1n.mockapi.dog/"
    /*{
        "versionID": 21
    }*/
    private const val ENDPOINT_PROJECT_VID_5 = "https://fxds1o.mockapi.dog/"
    /*{
        "versionID": 9
    }*/
    private const val ENDPOINT_PROJECT_VID_6 = "https://fxds1p.mockapi.dog/"
    /*{
        "versionID": 17
    }*/
    private const val ENDPOINT_PROJECT_VID_7 = "https://fxds1q.mockapi.dog/"
    /*{
        "versionID": 4
    }*/
    private const val ENDPOINT_PROJECT_VID_8 = "https://fxds1r.mockapi.dog/"
    /*{
        "versionID": 15
    }*/
    private const val ENDPOINT_PROJECT_VID_9 = "https://fxds1s.mockapi.dog/"
    /*{
        "versionID": 10
    }*/
    private const val ENDPOINT_PROJECT_VID_10 = "https://fxds1t.mockapi.dog/"
    /*{
        "versionID": 7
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
            4u -> ENDPOINT_PROJECT_4
            5u -> ENDPOINT_PROJECT_5
            6u -> ENDPOINT_PROJECT_6
            7u -> ENDPOINT_PROJECT_7
            8u -> ENDPOINT_PROJECT_8
            9u -> ENDPOINT_PROJECT_9
            10u -> ENDPOINT_PROJECT_10
            else -> ""
        }
    }
    private fun getProjectVersionID_mockEndpoints(projectID: UInt): String {
        return when (projectID) {
            1u -> ENDPOINT_PROJECT_VID_1
            2u -> ENDPOINT_PROJECT_VID_2
            3u -> ENDPOINT_PROJECT_VID_3
            4u -> ENDPOINT_PROJECT_VID_4
            5u -> ENDPOINT_PROJECT_VID_5
            6u -> ENDPOINT_PROJECT_VID_6
            7u -> ENDPOINT_PROJECT_VID_7
            8u -> ENDPOINT_PROJECT_VID_8
            9u -> ENDPOINT_PROJECT_VID_9
            10u -> ENDPOINT_PROJECT_VID_10
            else -> ""
        }
    }
}