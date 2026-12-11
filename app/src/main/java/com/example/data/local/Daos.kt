package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentProfileDao {
    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    @Query("DELETE FROM student_profile")
    suspend fun clearAll()
}

@Dao
interface TopicProgressDao {
    @Query("SELECT * FROM topic_progress ORDER BY lastStudiedAt DESC")
    fun observeAllProgress(): Flow<List<TopicProgressEntity>>

    @Query("SELECT * FROM topic_progress WHERE topicId = :topicId LIMIT 1")
    suspend fun getProgress(topicId: String): TopicProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: TopicProgressEntity)

    @Query("DELETE FROM topic_progress")
    suspend fun clearAll()
}

@Dao
interface TutorDao {
    @Query("SELECT * FROM tutor_sessions ORDER BY updatedAt DESC")
    fun observeSessions(): Flow<List<TutorSessionEntity>>

    @Query("SELECT * FROM tutor_sessions WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getSession(sessionId: String): TutorSessionEntity?

    @Query("SELECT * FROM tutor_sessions WHERE topicId = :topicId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestSessionForTopic(topicId: String): TutorSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: TutorSessionEntity)

    @Query("SELECT * FROM tutor_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    fun observeMessages(sessionId: String): Flow<List<TutorMessageEntity>>

    @Query("SELECT * FROM tutor_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    suspend fun getMessagesOnce(sessionId: String): List<TutorMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: TutorMessageEntity): Long

    @Query("DELETE FROM tutor_messages")
    suspend fun clearMessages()

    @Query("DELETE FROM tutor_sessions")
    suspend fun clearSessions()
}

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistake_records ORDER BY resolved ASC, occurrenceCount DESC, lastSeenAt DESC")
    fun observeAllMistakes(): Flow<List<MistakeRecordEntity>>

    @Query("SELECT * FROM mistake_records WHERE topicId = :topicId AND conceptTag = :conceptTag LIMIT 1")
    suspend fun findByTopicAndConcept(topicId: String, conceptTag: String): MistakeRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(mistake: MistakeRecordEntity)

    @Query("UPDATE mistake_records SET resolved = :resolved WHERE id = :id")
    suspend fun setResolved(id: Long, resolved: Boolean)

    @Query("DELETE FROM mistake_records")
    suspend fun clearAll()
}

@Dao
interface RevisionDao {
    @Query("SELECT * FROM revision_items ORDER BY nextReviewAt ASC, priorityScore DESC")
    fun observeAllRevisions(): Flow<List<RevisionItemEntity>>

    @Query("SELECT * FROM revision_items WHERE topicId = :topicId LIMIT 1")
    suspend fun getRevisionItem(topicId: String): RevisionItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRevision(item: RevisionItemEntity)

    @Query("DELETE FROM revision_items")
    suspend fun clearAll()
}

@Dao
interface PracticeAttemptDao {
    @Query("SELECT * FROM practice_attempts ORDER BY timestamp DESC")
    fun observeAllAttempts(): Flow<List<PracticeAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: PracticeAttemptEntity)

    @Query("DELETE FROM practice_attempts")
    suspend fun clearAll()
}
