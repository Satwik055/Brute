package com.ironclad.brute.fixture

import com.ironclad.brute.data.students.domain.model.Student

object StudentFixtures {

    val students = listOf(
        Student(
            id = 1,
            studentName = "Aarav Sharma",
            roll = "101"
        ),
        Student(
            id = 2,
            studentName = "Rahul Kumar",
            roll = "102"
        ),
        Student(
            id = 3,
            studentName = "Priya Singh",
            roll = "103"
        ),
        Student(
            id = 4,
            studentName = "Aditya Verma",
            roll = "104"
        )
    )

    val manyStudents = students + listOf(
        Student(id = 5, studentName = "Ananya Gupta", roll = "105"),
        Student(id = 6, studentName = "Rohan Mehta", roll = "106"),
        Student(id = 7, studentName = "Sneha Patel", roll = "107"),
        Student(id = 8, studentName = "Vikram Nair", roll = "108"),
        Student(id = 9, studentName = "Kavya Iyer", roll = "109"),
        Student(id = 10, studentName = "Arjun Reddy", roll = "110"),
        Student(id = 11, studentName = "Meera Joshi", roll = "111"),
        Student(id = 12, studentName = "Siddharth Rao", roll = "112"),
        Student(id = 13, studentName = "Neha Kulkarni", roll = "113"),
        Student(id = 14, studentName = "Karan Malhotra", roll = "114"),
        Student(id = 15, studentName = "Divya Deshmukh", roll = "115"),
        Student(id = 16, studentName = "Nikhil Bansal", roll = "116"),
        Student(id = 17, studentName = "Pooja Choudhary", roll = "117"),
        Student(id = 18, studentName = "Varun Saxena", roll = "118"),
        Student(id = 19, studentName = "Ishita Agarwal", roll = "119"),
        Student(id = 20, studentName = "Manish Tiwari", roll = "120"),
        Student(id = 21, studentName = "Riya Chatterjee", roll = "121"),
        Student(id = 22, studentName = "Abhishek Mishra", roll = "122"),
        Student(id = 23, studentName = "Tanvi Bhatia", roll = "123"),
        Student(id = 24, studentName = "Harshvardhan Kapoor", roll = "124")
    )
}
