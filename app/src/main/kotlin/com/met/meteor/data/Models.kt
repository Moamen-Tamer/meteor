package com.met.meteor.data

data class AttachmentDto(
    val fileId: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long
)

data class SessionDto(
    val id: String,
    val courseId: String,
    val courseCode: String,
    val courseName: String,
    val sessionType: String,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val location: String? = null,
    val groupNumbers: List<Int>? = null,
    val staffId: String? = null,
    val staffName: String? = null,
    val status: String? = null,
    val startsInSeconds: Long? = null
)

data class AttendanceDayDto(
    val date: String,
    val status: String,
    val attendedCount: Int,
    val missedCount: Int
)

data class StreakDto(
    val studentId: String? = null,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val pauseUsedWeek: String? = null
)

data class HomeDto(
    val date: String,
    val dayOfWeek: Int,
    val time: String,
    val restDay: Boolean,
    val nextSession: SessionDto? = null,
    val todaySessions: List<SessionDto> = emptyList(),
    val previousDays: List<AttendanceDayDto> = emptyList(),
    val streak: StreakDto? = null
)

data class CourseDto(
    val id: String,
    val code: String,
    val name: String,
    val level: Int,
    val isElective: Boolean,
    val groupNumber: Int? = null
)

data class StudentSummaryDto(
    val id: String,
    val studentId: String? = null,
    val fullName: String,
    val level: Int? = null,
    val levelLabel: String? = null,
    val gpa: Double? = null,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0
)

data class LastDeliveredDto(
    val title: String,
    val fileName: String,
    val submittedAt: String
)

data class ProfileDto(
    val id: String,
    val email: String? = null,
    val studentId: String? = null,
    val fullName: String,
    val bio: String? = null,
    val level: Int? = null,
    val levelLabel: String? = null,
    val githubUrl: String? = null,
    val linkedinUrl: String? = null,
    val featuredGithubProject: String? = null,
    val featuredProjectName: String? = null,
    val showGpa: Boolean = false,
    val showMidterms: Boolean = false,
    val gpa: Double? = null,
    val currentStreak: Int? = null,
    val longestStreak: Int? = null,
    val lastTaskDelivered: LastDeliveredDto? = null,
    val midtermGrades: List<GradeDto>? = null,
    val createdAt: String? = null
)

data class UpdateProfileRequest(
    val email: String? = null,
    val fullName: String? = null,
    val bio: String? = null,
    val githubUrl: String? = null,
    val linkedinUrl: String? = null,
    val featuredGithubProject: String? = null,
    val featuredProjectName: String? = null,
    val showGpa: Boolean? = null,
    val showMidterms: Boolean? = null
)

data class GradeDto(
    val id: String,
    val studentId: String? = null,
    val courseId: String? = null,
    val score: Double,
    val maxScore: Double,
    val letter: String? = null,
    val createdAt: String? = null,
    val courseCode: String? = null,
    val courseName: String? = null
)

data class SubmissionDto(
    val id: String,
    val taskId: String? = null,
    val fileId: String,
    val fileName: String,
    val mimeType: String? = null,
    val sizeBytes: Long? = null,
    val submittedAt: String
)

data class TaskDto(
    val id: String,
    val courseId: String,
    val courseCode: String,
    val courseName: String,
    val professorName: String? = null,
    val title: String,
    val description: String? = null,
    val deadline: String,
    val attachment: AttachmentDto? = null,
    val createdAt: String? = null,
    val status: String? = null,
    val submission: SubmissionDto? = null
)

data class BadgeDto(
    val id: String,
    val studentId: String? = null,
    val courseId: String? = null,
    val grantedAt: String,
    val removedAt: String? = null,
    val title: String,
    val sessionType: String? = null,
    val courseCode: String? = null,
    val courseName: String? = null,
    val grantedByName: String? = null
)

data class AchievementDto(
    val id: String,
    val studentId: String? = null,
    val title: String,
    val courseId: String? = null,
    val awardedOn: String,
    val createdAt: String? = null,
    val courseCode: String? = null,
    val courseName: String? = null
)

data class NotificationDto(
    val id: String,
    val userId: String? = null,
    val title: String,
    val body: String? = null,
    val payload: Map<String, String>? = null,
    val isRead: Boolean,
    val createdAt: String
)

data class LeaderboardEntryDto(
    val rank: Int,
    val id: String,
    val studentId: String? = null,
    val fullName: String,
    val level: Int? = null,
    val levelLabel: String? = null,
    val gpa: Double? = null,
    val currentStreak: Int,
    val longestStreak: Int
)
