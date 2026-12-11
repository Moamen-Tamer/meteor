package com.met.meteor.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val MOAMEN = "u-moamen"

object Mock {

    // Mock clock for the demo: Saturday 24 October 2026, 08:45 (Africa/Cairo).

    private val today: LocalDate get() = MockClock.date()

    // Shared mock values repeated across entries.
    private val createdAt = "2024-09-01T09:00:00"
    private val lastDelivered = LastDeliveredDto(
        title = "Lab 3 write-up",
        fileName = "lab3-writeup.pdf",
        submittedAt = "2026-10-19T21:14:00"
    )

    // Courses.

    private val allCourses: List<CourseDto> = listOf(
        CourseDto("c312", "CS 312", "Mobile Application Development", 3, false, groupNumber = 7),
        CourseDto("c311", "CS 311", "Computer Architecture", 3, false, groupNumber = 7),
        CourseDto("c313", "CS 313", "Operating Systems", 3, false, groupNumber = 7),
        CourseDto("c332", "CS 332", "Data Structures", 3, false, groupNumber = 7),
        CourseDto("c314", "CS 314", "Big Data Management", 3, true, groupNumber = 7),
        CourseDto("c315", "CS 315", "Software Engineering", 3, false, groupNumber = 7)
    )

    fun myCourses(): List<CourseDto> = allCourses

    // Users.

    private val profiles: MutableMap<String, ProfileDto> = mutableMapOf(
        MOAMEN to ProfileDto(
            id = MOAMEN,
            email = "241100@met.edu.eg",
            studentId = "241100",
            fullName = "Mo'men Tamer",
            bio = "Third-year computer science student.",
            level = 3,
            levelLabel = "Level 3",
            githubUrl = "https://github.com/Moamen-Tamer",
            linkedinUrl = "https://www.linkedin.com/in/mo-men-tamer-2005mt/",
            featuredProjectName = "Social Api",
            featuredGithubProject = "https://github.com/Moamen-Tamer/social-api",
            showGpa = false,
            showMidterms = false,
            gpa = 3.60,
            currentStreak = 10,
            longestStreak = 21,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-ahmed" to ProfileDto(
            id = "u-ahmed",
            email = "241117@met.edu.eg",
            studentId = "241117",
            fullName = "Ahmed Tamer",
            bio = "Backend engineer in training. Distributed systems, coffee, and long walks.",
            level = 3,
            levelLabel = "Level 3",
            githubUrl = "https://github.com/ahmed-tamer",
            showGpa = true,
            showMidterms = true,
            gpa = 3.84,
            currentStreak = 34,
            longestStreak = 41,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-mariam" to ProfileDto(
            id = "u-mariam",
            email = "241204@met.edu.eg",
            studentId = "241204",
            fullName = "Mariam Adel",
            bio = "Mobile developer. I care about accessible interfaces and good typography.",
            level = 3,
            levelLabel = "Level 3",
            showGpa = true,
            showMidterms = false,
            gpa = 3.72,
            currentStreak = 28,
            longestStreak = 33,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-youssef" to ProfileDto(
            id = "u-youssef",
            email = "241088@met.edu.eg",
            studentId = "241088",
            fullName = "Youssef Hassan",
            bio = "Computer architecture enthusiast. Currently building a tiny RISC-V core.",
            level = 3,
            levelLabel = "Level 3",
            showGpa = true,
            showMidterms = true,
            gpa = 3.65,
            currentStreak = 25,
            longestStreak = 30,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-nour" to ProfileDto(
            id = "u-nour",
            email = "241230@met.edu.eg",
            studentId = "241230",
            fullName = "Nour El-Sayed",
            bio = "Designer and front-end developer. I like interfaces that stay out of the way.",
            level = 3,
            levelLabel = "Level 3",
            showGpa = false,
            showMidterms = false,
            gpa = 3.58,
            currentStreak = 22,
            longestStreak = 27,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-omar" to ProfileDto(
            id = "u-omar",
            email = "241155@met.edu.eg",
            studentId = "241155",
            fullName = "Omar Khaled",
            bio = "Second-year student exploring databases and data pipelines.",
            level = 2,
            levelLabel = "Level 2",
            showGpa = true,
            showMidterms = true,
            gpa = 3.49,
            currentStreak = 19,
            longestStreak = 24,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-habiba" to ProfileDto(
            id = "u-habiba",
            email = "241302@met.edu.eg",
            studentId = "241302",
            fullName = "Habiba Mostafa",
            bio = "Interested in computer vision and embedded devices.",
            level = 2,
            levelLabel = "Level 2",
            showGpa = true,
            showMidterms = false,
            gpa = 3.41,
            currentStreak = 17,
            longestStreak = 22,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-ziad" to ProfileDto(
            id = "u-ziad",
            email = "241176@met.edu.eg",
            studentId = "241176",
            fullName = "Ziad Ibrahim",
            bio = "Learning compilers one weekend at a time.",
            level = 2,
            levelLabel = "Level 2",
            showGpa = false,
            showMidterms = false,
            gpa = 3.33,
            currentStreak = 15,
            longestStreak = 19,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-farida" to ProfileDto(
            id = "u-farida",
            email = "241260@met.edu.eg",
            studentId = "241260",
            fullName = "Farida Samir",
            bio = "First-year student. New here, already hooked on problem solving.",
            level = 1,
            levelLabel = "Level 1",
            showGpa = true,
            showMidterms = true,
            gpa = 3.28,
            currentStreak = 13,
            longestStreak = 13,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-kareem" to ProfileDto(
            id = "u-kareem",
            email = "241199@met.edu.eg",
            studentId = "241199",
            fullName = "Kareem Nabil",
            bio = "First-year student and part-time robotics volunteer.",
            level = 1,
            levelLabel = "Level 1",
            showGpa = true,
            showMidterms = false,
            gpa = 3.21,
            currentStreak = 12,
            longestStreak = 16,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-salma" to ProfileDto(
            id = "u-salma",
            email = "241281@met.edu.eg",
            studentId = "241281",
            fullName = "Salma Ayman",
            bio = "Final-year student. Graduation project: a study planner that adapts to streaks.",
            level = 4,
            levelLabel = "Level 4",
            showGpa = false,
            showMidterms = false,
            gpa = 3.66,
            currentStreak = 30,
            longestStreak = 36,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        ),
        "u-ali" to ProfileDto(
            id = "u-ali",
            email = "241140@met.edu.eg",
            studentId = "241140",
            fullName = "Ali Mahmoud",
            bio = "Final-year student focused on cloud infrastructure.",
            level = 4,
            levelLabel = "Level 4",
            showGpa = true,
            showMidterms = true,
            gpa = 3.55,
            currentStreak = 11,
            longestStreak = 18,
            lastTaskDelivered = lastDelivered,
            createdAt = createdAt,
        )
    )

    // Sessions.

    private val studentSessions: List<SessionDto> = listOf(
        SessionDto(
            id = "s1", courseId = "c312", courseCode = "CS 312", courseName = "Mobile Application Development",
            sessionType = "lecture", dayOfWeek = 0, startTime = "09:00:00", endTime = "10:10:00",
            location = "Hall G", staffId = "u-kazim", staffName = "Dr. Mohamed Kazim"
        ),
        SessionDto(
            id = "s2", courseId = "c311", courseCode = "CS 311", courseName = "Computer Architecture",
            sessionType = "lecture", dayOfWeek = 0, startTime = "10:10:00", endTime = "11:20:00",
            location = "Hall E", staffId = "u-abeer", staffName = "Dr. Abeer Heikal"
        ),
        SessionDto(
            id = "s3", courseId = "c312", courseCode = "CS 312", courseName = "Mobile Application Development",
            sessionType = "class", dayOfWeek = 1, startTime = "13:40:00", endTime = "15:10:00",
            location = "Hall G", staffId = "u-nada", staffName = "Eng. Nada Elsayed", groupNumbers = listOf(7)
        ),
        SessionDto(
            id = "s4", courseId = "c313", courseCode = "CS 313", courseName = "Operating Systems",
            sessionType = "lecture", dayOfWeek = 3, startTime = "09:00:00", endTime = "10:10:00",
            location = "Hall C", staffId = "u-hany", staffName = "Dr. Hany Khalifa"
        ),
        SessionDto(
            id = "s5", courseId = "c311", courseCode = "CS 311", courseName = "Computer Architecture",
            sessionType = "class", dayOfWeek = 3, startTime = "11:20:00", endTime = "12:50:00",
            location = "Lab 2", staffId = "u-nada", staffName = "Eng. Nada Elsayed", groupNumbers = listOf(7)
        ),
        SessionDto(
            id = "s6", courseId = "c313", courseCode = "CS 313", courseName = "Operating Systems",
            sessionType = "class", dayOfWeek = 4, startTime = "10:10:00", endTime = "11:40:00",
            location = "Lab 3", staffId = "u-nada", staffName = "Eng. Nada Elsayed", groupNumbers = listOf(7)
        ),
        SessionDto(
            id = "s7", courseId = "c311", courseCode = "CS 311", courseName = "Computer Architecture",
            sessionType = "lecture", dayOfWeek = 5, startTime = "09:00:00", endTime = "10:10:00",
            location = "Hall E", staffId = "u-abeer", staffName = "Dr. Abeer Heikal"
        ),
        SessionDto(
            id = "s8", courseId = "c315", courseCode = "CS 315", courseName = "Software Engineering",
            sessionType = "lecture", dayOfWeek = 5, startTime = "11:20:00", endTime = "12:50:00",
            location = "Hall B", staffId = "u-kazim", staffName = "Dr. Mohamed Kazim"
        )
    )

    // Badges.

    private val badges: MutableMap<String, MutableList<BadgeDto>> = mutableMapOf(
        MOAMEN to mutableListOf(
            BadgeDto(
                id = "b1", studentId = MOAMEN, courseId = "c313",
                grantedAt = "2026-05-17T10:00:00",
                title = "Best student", sessionType = "lecture", courseCode = "CS 313", courseName = "Operating Systems",
                grantedByName = "Dr. Hany Khalifa"
            ),
            BadgeDto(
                id = "b2", studentId = MOAMEN, courseId = "c312",
                grantedAt = "2026-05-10T10:00:00",
                title = "Best student", sessionType = "lecture", courseCode = "CS 312", courseName = "Mobile Application Development",
                grantedByName = "Dr. Mohamed Kazim"
            ),
            BadgeDto(
                id = "b3", studentId = MOAMEN, courseId = "c311",
                grantedAt = "2026-04-26T10:00:00",
                title = "Best student", sessionType = "lecture", courseCode = "CS 311", courseName = "Computer Architecture",
                grantedByName = "Dr. Abeer Heikal"
            ),
            BadgeDto(
                id = "b4", studentId = MOAMEN, courseId = "c313",
                grantedAt = "2026-04-19T10:00:00",
                title = "Best student", sessionType = "class", courseCode = "CS 313", courseName = "Operating Systems",
                grantedByName = "Eng. Nada Elsayed"
            ),
            BadgeDto(
                id = "b5", studentId = MOAMEN, courseId = "c312",
                grantedAt = "2026-03-22T10:00:00",
                title = "Best student", sessionType = "class", courseCode = "CS 312", courseName = "Mobile Application Development",
                grantedByName = "Eng. Nada Elsayed"
            ),
            BadgeDto(
                id = "b6", studentId = MOAMEN, courseId = "c311",
                grantedAt = "2026-03-15T10:00:00",
                title = "Best student", sessionType = "class", courseCode = "CS 311", courseName = "Computer Architecture",
                grantedByName = "Eng. Nada Elsayed"
            )
        ),
        "u-ahmed" to mutableListOf(
            BadgeDto(
                id = "b-a1", studentId = "u-ahmed", courseId = "c312",
                grantedAt = "2026-05-12T10:00:00",
                title = "Best student", sessionType = "lecture", courseCode = "CS 312", courseName = "Mobile Application Development",
                grantedByName = "Dr. Mohamed Kazim"
            ),
            BadgeDto(
                id = "b-a2", studentId = "u-ahmed", courseId = "c313",
                grantedAt = "2026-04-28T10:00:00",
                title = "Best student", sessionType = "lecture", courseCode = "CS 313", courseName = "Operating Systems",
                grantedByName = "Dr. Hany Khalifa"
            )
        ),
        "u-mariam" to mutableListOf(
            BadgeDto(
                id = "b-m1", studentId = "u-mariam", courseId = "c312",
                grantedAt = "2026-05-03T10:00:00",
                title = "Best student", sessionType = "class", courseCode = "CS 312", courseName = "Mobile Application Development",
                grantedByName = "Eng. Nada Elsayed"
            )
        )
    )

    // Achievements.

    private val achievements: Map<String, List<AchievementDto>> = mapOf(
        MOAMEN to listOf(
            AchievementDto(
                id = "a1", studentId = MOAMEN,
                title = "7 days in a row", awardedOn = "2026-10-05"
            ),
            AchievementDto(
                id = "a2", studentId = MOAMEN,
                title = "Full marks", courseId = "c332", awardedOn = "2026-10-19",
                courseCode = "CS 332", courseName = "Data Structures"
            ),
            AchievementDto(
                id = "a3", studentId = MOAMEN,
                title = "Full marks", courseId = "c313", awardedOn = "2026-10-19",
                courseCode = "CS 313", courseName = "Operating Systems"
            )
        ),
        "u-ahmed" to listOf(
            AchievementDto(
                id = "a-a1", studentId = "u-ahmed",
                title = "30 days in a row", awardedOn = "2026-10-02"
            )
        )
    )

    // Tasks.

    private val allTasks: MutableList<TaskDto> = mutableListOf(
        TaskDto(
            id = "t1", courseId = "c312", courseCode = "CS 312", courseName = "Mobile Application Development",
            professorName = "Dr. Mohamed Kazim",
            title = "Retrofit API client",
            description = "Build a small Retrofit client for the METeor API: a typed service " +
                "interface, an auth interceptor that refreshes the token once on 401, and a " +
                "single ApiError for every failure. Submit the project as a PDF or DOCX.",
            deadline = "2026-10-23T23:59:00",
            attachment = AttachmentDto("f-brief", "brief.pdf", "application/pdf", 245_760),
            createdAt = "2026-10-16T10:00:00",
            status = "pending",
        ),
        TaskDto(
            id = "t2", courseId = "c311", courseCode = "CS 311", courseName = "Computer Architecture",
            professorName = "Dr. Abeer Heikal",
            title = "Cache simulator",
            description = "Implement a direct-mapped cache simulator with configurable block " +
                "and cache sizes. Report hit rate, miss rate and average access time for the " +
                "three traces on the course page.",
            deadline = "2026-10-26T23:59:00",
            createdAt = "2026-10-18T09:30:00",
            status = "pending"
        ),
        TaskDto(
            id = "t3", courseId = "c313", courseCode = "CS 313", courseName = "Operating Systems",
            professorName = "Dr. Hany Khalifa",
            title = "Scheduling report",
            description = "Compare FIFO, LRU and Round Robin on the supplied workload. " +
                "Include the waiting-time and turnaround-time tables and a short conclusion.",
            deadline = "2026-10-29T23:59:00",
            createdAt = "2026-10-20T12:00:00",
            status = "pending"
        ),
        TaskDto(
            id = "t4", courseId = "c311", courseCode = "CS 311", courseName = "Computer Architecture",
            professorName = "Dr. Abeer Heikal",
            title = "Lab 3 write-up",
            description = "Write up the pipelining lab: hazard table, forwarding paths and " +
                "the measured speed-up for each benchmark.",
            deadline = "2026-10-20T23:59:00",
            createdAt = "2026-10-10T08:00:00",
            status = "submitted",
            submission = SubmissionDto(
                id = "sub-t4", taskId = "t4", fileId = "f-t4", fileName = "lab3-writeup.pdf",
                mimeType = "application/pdf", sizeBytes = 184_320,
                submittedAt = "2026-10-19T21:14:00",
            )
        ),
        TaskDto(
            id = "t5", courseId = "c314", courseCode = "CS 314", courseName = "Big Data Management",
            professorName = "Dr. Hany Khalifa",
            title = "Big Data Management brief",
            description = "Read the new task file for Big Data Management. Pick one dataset " +
                "from the list and prepare a one-page plan for the analysis.",
            deadline = "2026-11-02T23:59:00",
            createdAt = "2026-10-24T08:10:00",
            status = "pending",
            attachment = AttachmentDto("f-bigdata", "big-data-brief.pdf", "application/pdf", 327_680)
        ),
        TaskDto(
            id = "t6", courseId = "c315", courseCode = "CS 315", courseName = "Software Engineering",
            professorName = "Dr. Mohamed Kazim",
            title = "Project proposal",
            description = "Draft a one-page proposal for your software engineering project: " +
                "problem, users, scope and the first milestone. Bring it to Thursday's lecture.",
            deadline = "2026-10-30T23:59:00",
            createdAt = "2026-10-22T14:00:00",
            status = "pending",
        )
    )

    // Files.

    private val files: MutableMap<String, ByteArray> = mutableMapOf(
        "f-brief" to placeholderFile("METeor CS 312 brief"),
        "f-bigdata" to placeholderFile("METeor CS 314 brief"),
        "f-t4" to placeholderFile("Lab 3 write-up")
    )

    // Notifications.

    private val allNotifications: MutableList<NotificationDto> = mutableListOf(
        NotificationDto(
            id = "n1", userId = MOAMEN,
            title = "CS 312 starts in 15 minutes.",
            body = "Mobile Application Development · Hall G",
            isRead = false,
            createdAt = "2026-10-24T08:45:00"
        ),
        NotificationDto(
            id = "n2", userId = MOAMEN,
            title = "New task file for Big Data Management.",
            body = "A new brief is available for CS 314.",
            payload = mapOf("task_id" to "t5"),
            isRead = false,
            createdAt = "2026-10-24T08:10:00"
        ),
        NotificationDto(
            id = "n3", userId = MOAMEN,
            title = "Badge awarded.",
            body = "Best student · CS 313 Operating Systems.",
            isRead = true,
            createdAt = "2026-10-22T14:20:00"
        ),
        NotificationDto(
            id = "n4", userId = MOAMEN,
            title = "Achievement unlocked.",
            body = "Full marks · CS 313 Operating Systems.",
            isRead = true,
            createdAt = "2026-10-19T11:00:00"
        ),
        NotificationDto(
            id = "n5", userId = MOAMEN,
            title = "Welcome to METeor",
            body = "Small steps. Stellar streaks.",
            isRead = true,
            createdAt = "2026-10-01T09:00:00"
        )
    )

    // Avatars.

    private val avatars: MutableMap<String, ByteArray> = mutableMapOf()

    // Session and appearance state.

    private var activeUserId: String? = null

    private var prefs: SharedPreferences? = null

    private val _signedIn = MutableStateFlow(false)
    val signedIn: StateFlow<Boolean> = _signedIn

    private val _appearance = MutableStateFlow("system")
    val appearance: StateFlow<String> = _appearance

    val userId: String? get() = activeUserId

    fun init(context: Context) {
        if (prefs != null) return

        val preferences = context.applicationContext.getSharedPreferences(
            "meteor_prefs",
            Context.MODE_PRIVATE
        )

        prefs = preferences

        val stored = preferences.getString("appearance", null)

        if (stored == "light" || stored == "dark" || stored == "system") {
            _appearance.value = stored
        }
    }

    fun login() {
        activeUserId = MOAMEN
        _signedIn.value = true
    }

    fun logout() {
        activeUserId = null
        _signedIn.value = false
    }

    fun setAppearance(value: String) {
        if (value != "light" && value != "dark" && value != "system") return

        prefs?.edit { putString("appearance", value) }
        _appearance.value = value
    }

    // Reads.

    private fun currentUserId(): String = activeUserId ?: MOAMEN

    fun me(): ProfileDto = profiles[currentUserId()] ?: profiles.getValue(MOAMEN)

    private fun saveProfile(profile: ProfileDto) {
        profiles[profile.id] = profile
    }

    fun updateMe(body: UpdateProfileRequest): ProfileDto {
        val current = me()
        val updated = current.copy(
            email = body.email ?: current.email,
            fullName = body.fullName ?: current.fullName,
            bio = body.bio ?: current.bio,
            githubUrl = body.githubUrl ?: current.githubUrl,
            linkedinUrl = body.linkedinUrl ?: current.linkedinUrl,
            featuredGithubProject = body.featuredGithubProject ?: current.featuredGithubProject,
            featuredProjectName = body.featuredProjectName ?: current.featuredProjectName,
            showGpa = body.showGpa ?: current.showGpa,
            showMidterms = body.showMidterms ?: current.showMidterms
        )
        saveProfile(updated)
        return updated
    }

    fun uploadPhoto(bytes: ByteArray): ProfileDto {
        if (bytes.isEmpty()) return me()
        avatars[currentUserId()] = bytes
        return me()
    }

    fun avatar(id: String): ByteArray = avatars[id] ?: ByteArray(0)

    private fun withStatus(s: SessionDto): SessionDto {
        if (s.dayOfWeek != Formats.dayOfWeekNumber(today)) return s
        val now = MockClock.time()
        val start = LocalTime.parse(s.startTime)
        val end = LocalTime.parse(s.endTime)
        return when {
            !now.isBefore(end) -> s.copy(status = "done", startsInSeconds = null)
            !now.isBefore(start) -> s.copy(status = "ongoing", startsInSeconds = null)
            else -> s.copy(
                status = "upcoming",
                startsInSeconds = Duration.between(now, start).seconds.coerceAtLeast(0)
            )
        }
    }

    fun timetable(): List<SessionDto> = studentSessions.map(::withStatus)

    fun home(): HomeDto {
        val todaySessions = studentSessions
            .filter { it.dayOfWeek == Formats.dayOfWeekNumber(today) }
            .map(::withStatus)
            .sortedBy { it.startTime }
        val next = todaySessions.firstOrNull { it.status == "ongoing" }
            ?: todaySessions.firstOrNull { it.status == "upcoming" }

        return HomeDto(
            date = today.toString(),
            dayOfWeek = Formats.dayOfWeekNumber(today),
            time = MockClock.time().toString(),
            restDay = todaySessions.isEmpty(),
            nextSession = next,
            todaySessions = todaySessions,
            previousDays = attendance(today.minusDays(11).toString(), today.minusDays(1).toString())
                .takeLast(7),
            streak = StreakDto(
                studentId = "241017",
                currentStreak = 10,
                longestStreak = 21,
                pauseUsedWeek = "2026-10-17"
            )
        )
    }

    fun attendance(from: String? = null, to: String? = null): List<AttendanceDayDto> {
        val yesterday = today.minusDays(1)
        val parsedEnd = to?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: yesterday
        val end = if (parsedEnd.isAfter(yesterday)) yesterday else parsedEnd
        val start = from?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: end.minusDays(29)
        if (start.isAfter(end)) return emptyList()

        val result = mutableListOf<AttendanceDayDto>()
        var date = start
        while (!date.isAfter(end)) {
            val dow = Formats.dayOfWeekNumber(date)
            val slots = studentSessions.filter { it.dayOfWeek == dow }.sortedBy { it.startTime }
            if (slots.isNotEmpty()) {
                val pauseDay = date.toString() == "2026-10-21"
                val missed = if (pauseDay) 1 else 0
                result += AttendanceDayDto(
                    date = date.toString(),
                    status = if (missed > 0) "absent" else "attended",
                    attendedCount = slots.size - missed,
                    missedCount = missed
                )
            }
            date = date.plusDays(1)
        }
        return result
    }

    private val moamenGrades: List<GradeDto> = listOf(
        GradeDto(
            id = "g-u-moamen-0", studentId = MOAMEN, courseId = "c312",
            score = 18.0, maxScore = 20.0, letter = "A",
            createdAt = "2026-10-19T09:00:00",
            courseCode = "CS 312", courseName = "Mobile Application Development"
        ),
        GradeDto(
            id = "g-u-moamen-1", studentId = MOAMEN, courseId = "c311",
            score = 17.0, maxScore = 20.0, letter = "A-",
            createdAt = "2026-10-19T09:00:00",
            courseCode = "CS 311", courseName = "Computer Architecture"
        ),
        GradeDto(
            id = "g-u-moamen-2", studentId = MOAMEN, courseId = "c313",
            score = 19.0, maxScore = 20.0, letter = "A",
            createdAt = "2026-10-19T09:00:00",
            courseCode = "CS 313", courseName = "Operating Systems"
        ),
        GradeDto(
            id = "g-u-moamen-3", studentId = MOAMEN, courseId = "c332",
            score = 16.0, maxScore = 20.0, letter = "A-",
            createdAt = "2026-10-19T09:00:00",
            courseCode = "CS 332", courseName = "Data Structures"
        ),
        GradeDto(
            id = "g-u-moamen-4", studentId = MOAMEN, courseId = "c314",
            score = 18.0, maxScore = 20.0, letter = "A",
            createdAt = "2026-10-19T09:00:00",
            courseCode = "CS 314", courseName = "Big Data Management"
        ),
        GradeDto(
            id = "g-u-moamen-5", studentId = MOAMEN, courseId = "c315",
            score = 17.0, maxScore = 20.0, letter = "A-",
            createdAt = "2026-10-19T09:00:00",
            courseCode = "CS 315", courseName = "Software Engineering"
        )
    )

    private val grades: Map<String, List<GradeDto>> = mapOf(
        MOAMEN to moamenGrades,
        "u-ahmed" to moamenGrades,
        "u-mariam" to moamenGrades,
        "u-youssef" to moamenGrades,
        "u-nour" to moamenGrades,
        "u-omar" to moamenGrades,
        "u-habiba" to moamenGrades,
        "u-ziad" to moamenGrades,
        "u-farida" to moamenGrades,
        "u-kareem" to moamenGrades,
        "u-salma" to moamenGrades,
        "u-ali" to moamenGrades
    )

    fun studentProfile(studentId: String): ProfileDto {
        val p = profiles[studentId] ?: profiles.getValue(MOAMEN)
        val isStudent = p.studentId != null
        return p.copy(
            gpa = if (isStudent && p.showGpa) p.gpa else null,
            midtermGrades = if (isStudent && p.showMidterms) grades[studentId] else null
        )
    }

    private fun leaderboard(level: Int?, byGpa: Boolean, limit: Int): List<LeaderboardEntryDto> {
        var rows = profiles.values.filter { it.studentId != null }
        if (level != null) rows = rows.filter { it.level == level }
        if (byGpa) rows = rows.filter { it.showGpa && it.gpa != null }
        rows = if (byGpa) {
            rows.sortedWith(compareByDescending<ProfileDto> { it.gpa }.thenBy { it.fullName })
        } else {
            rows.sortedWith(compareByDescending<ProfileDto> { it.currentStreak ?: 0 }.thenBy { it.fullName })
        }
        return rows.take(limit).mapIndexed { index, p ->
            LeaderboardEntryDto(
                rank = index + 1,
                id = p.id,
                studentId = p.studentId,
                fullName = p.fullName,
                level = p.level,
                levelLabel = p.levelLabel,
                gpa = if (p.showGpa) p.gpa else null,
                currentStreak = p.currentStreak ?: 0,
                longestStreak = p.longestStreak ?: 0
            )
        }
    }

    fun streakLeaderboard(level: Int? = null, limit: Int = 50): List<LeaderboardEntryDto> =
        leaderboard(level = level, byGpa = false, limit = limit)

    fun gpaLeaderboard(level: Int? = null, limit: Int = 50): List<LeaderboardEntryDto> =
        leaderboard(level = level, byGpa = true, limit = limit)

    fun searchStudents(q: String, limit: Int = 20): List<StudentSummaryDto> {
        val needle = q.trim()
        if (needle.isEmpty()) return emptyList()
        return profiles.values
            .filter { it.studentId != null }
            .filter {
                it.fullName.contains(needle, ignoreCase = true) ||
                    it.studentId.equals(needle, ignoreCase = true)
            }
            .sortedBy { it.fullName }
            .take(limit)
            .map { p ->
                StudentSummaryDto(
                    id = p.id,
                    studentId = p.studentId,
                    fullName = p.fullName,
                    level = p.level,
                    levelLabel = p.levelLabel,
                    gpa = if (p.showGpa) p.gpa else null,
                    currentStreak = p.currentStreak ?: 0,
                    longestStreak = p.longestStreak ?: 0
                )
            }
    }

    // Tasks.

    fun tasks(): List<TaskDto> = allTasks.toList()

    fun submitTask(taskId: String, fileName: String, bytes: ByteArray): SubmissionDto {
        val index = allTasks.indexOfFirst { it.id == taskId }
        val submission = SubmissionDto(
            id = "sub-${System.currentTimeMillis()}",
            taskId = taskId,
            fileId = "f-${System.currentTimeMillis()}",
            fileName = fileName,
            mimeType = mimeFor(fileName),
            sizeBytes = bytes.size.toLong(),
            submittedAt = MockClock.iso()
        )
        files[submission.fileId] = bytes
        if (index >= 0) {
            allTasks[index] = allTasks[index].copy(
                submission = submission,
                status = "submitted"
            )
        }
        return submission
    }

    fun downloadFile(id: String, fileId: String): ByteArray {
        files[fileId]?.let { return it }
        // Any attachment without stored bytes still opens as a readable PDF.
        val name = allTasks.firstOrNull { it.id == id }?.attachment?.fileName
            ?: allTasks.firstOrNull { it.id == id }?.title
            ?: "METeor document"
        return placeholderFile(name)
    }

    fun studentBadges(id: String): List<BadgeDto> = badges[id].orEmpty()

    fun studentAchievements(id: String): List<AchievementDto> = achievements[id].orEmpty()

    fun midtermGrades(): List<GradeDto> = grades[currentUserId()].orEmpty()

    // Notifications.

    fun notifications(): List<NotificationDto> =
        allNotifications.filter { it.userId == currentUserId() }

    fun unreadCount(): Int =
        allNotifications.count { it.userId == currentUserId() && !it.isRead }

    fun markNotificationRead(id: String) {
        val index = allNotifications.indexOfFirst { it.id == id }
        if (index >= 0) allNotifications[index] = allNotifications[index].copy(isRead = true)
    }
}

internal fun mimeFor(fileName: String): String = when (fileName.substringAfterLast('.', "").lowercase()) {
    "pdf" -> "application/pdf"
    "doc" -> "application/msword"
    "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    "ppt", "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    "xls", "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    "png" -> "image/png"
    "jpg", "jpeg" -> "image/jpeg"
    "txt" -> "text/plain"
    else -> "application/octet-stream"
}

/** A tiny, valid-enough PDF so "Open attachment" has real bytes to write. */
internal fun placeholderFile(title: String): ByteArray {
    val safe = title.replace("(", "").replace(")", "")
    val body = """
        %PDF-1.4
        1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj
        2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj
        3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]/Contents 4 0 R/Resources<</Font<</F1 5 0 R>>>>>>endobj
        4 0 obj<</Length 68>>stream
        BT /F1 18 Tf 72 760 Td ($safe) Tj ET
        endstream
        endobj
        5 0 obj<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>endobj
        xref
        0 6
        0000000000 65535 f
        0000000010 00000 n
        0000000079 00000 n
        0000000173 00000 n
        0000000285 00000 n
        0000000385 00000 n
        trailer<</Root 1 0 R/Size 6>>
        %%EOF
    """.trimIndent()
    return body.toByteArray()
}
