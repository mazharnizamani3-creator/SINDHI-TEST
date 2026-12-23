package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY id ASC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Query("SELECT * FROM questions WHERE subjectId = :subjectId ORDER BY id ASC")
    suspend fun getQuestionsBySubject(subjectId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE categoryId = :categoryId ORDER BY id ASC")
    suspend fun getQuestionsByCategory(categoryId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE isPastPaper = 1 ORDER BY pastPaperYear DESC, id ASC")
    suspend fun getPastPaperQuestions(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY id ASC")
    fun observeBookmarkedQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY id ASC")
    suspend fun getBookmarkedQuestions(): List<QuestionEntity>

    @Query("SELECT * FROM questions ORDER BY id ASC")
    suspend fun getAllQuestionsOnce(): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    @Query("SELECT COALESCE(MAX(id), 0) FROM questions")
    suspend fun getMaxQuestionId(): Int

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :questionId")
    suspend fun setBookmarked(questionId: Int, bookmarked: Boolean)
}

@Dao
interface LectureDao {
    @Query("SELECT * FROM lectures ORDER BY id ASC")
    fun observeAllLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures ORDER BY id ASC")
    suspend fun getAllLecturesOnce(): List<LectureEntity>

    @Query("SELECT COUNT(*) FROM lectures")
    suspend fun getLectureCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLectures(lectures: List<LectureEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecture(lecture: LectureEntity): Long

    @Query("UPDATE lectures SET isWatched = :watched WHERE id = :lectureId")
    suspend fun setWatched(lectureId: Int, watched: Boolean)

    @Query("DELETE FROM lectures WHERE id = :lectureId")
    suspend fun deleteLecture(lectureId: Int)
}

@Dao
interface TestAttemptDao {
    @Query("SELECT * FROM test_attempts ORDER BY timestamp DESC")
    fun observeAllAttempts(): Flow<List<TestAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: TestAttemptEntity): Long

    @Query("DELETE FROM test_attempts")
    suspend fun clearAllAttempts()
}

@Dao
interface UserDao {
    @Query("SELECT * FROM local_users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Int): Flow<LocalUserEntity?>

    @Query("SELECT * FROM local_users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): LocalUserEntity?

    @Query("SELECT * FROM local_users WHERE LOWER(phoneOrEmail) = LOWER(:identifier) LIMIT 1")
    suspend fun findByIdentifier(identifier: String): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: LocalUserEntity): Long

    @Query("UPDATE local_users SET passwordHash = :newHash, salt = :newSalt WHERE id = :userId")
    suspend fun updatePassword(userId: Int, newHash: String, newSalt: String)
}
