package com.example.myapplication.mock

data class Place(val name: String, val area: String, val distance: String, val fresh: Boolean)

val campus = listOf(
    Place("Central Library", "North gate", "120 m", true),
    Place("Campus Canteen", "Student centre", "250 m", false),
    Place("Arts Auditorium", "East lawn", "430 m", true),
    Place("Sports Centre", "West court", "650 m", false)
)

val shots = listOf("Main entrance", "Inside path", "Counter or restroom entrance")
val hints = listOf(
    "Show the path from the street to the main door, including steps or a ramp.",
    "Show the space between tables or shelves. Wait until the path is clear.",
    "Show the service counter or only the outside of a closed restroom door. Never photograph inside."
)
data class Question(val text: String, val answers: List<String>)
val questions = listOf(
    Question("Can you reach the main door without steps?", listOf("Yes, the path is level", "Yes, by ramp or lift", "No, steps are required")),
    Question("How does the main door open?", listOf("Automatic", "Push or pull", "Sliding", "Open entrance", "Revolving")),
    Question("How loud is it right now?", listOf("Quiet", "Conversation is easy", "Hard to hear someone nearby")),
    Question("What did you see near the restroom?", listOf("Accessible restroom sign", "Restroom without an access sign", "No public restroom"))
)

