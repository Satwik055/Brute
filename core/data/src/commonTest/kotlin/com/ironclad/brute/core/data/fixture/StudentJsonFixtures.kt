package com.ironclad.brute.core.data.fixture

object StudentJsonFixtures {

    val GET_ALL_STUDENTS_SUCCESS = """
        {
          "students": [
            {
              "id": 1,
              "student_name": "Rahul Kumar",
              "roll": "101"
            }
          ],
          "hasMore": false
        }
    """.trimIndent()

    val SEARCH_STUDENTS_SUCCESS = """
        [
          {
            "id": 1,
            "student_name": "Rahul Kumar",
            "roll": "101"
          }
        ]
    """.trimIndent()

    val GET_STUDENT_BY_ID_SUCCESS = """
        {
          "id": 1,
          "student_name": "Rahul Kumar",
          "roll": "101"
        }
    """.trimIndent()
}
