package com.example.kreeda_prerana_scout.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class LeaderboardEntry(
    val athleteName: String,
    val value: Double,
    val trialType: String,
    val unit: String
)

@Dao
interface AppDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE coachId = :coachId LIMIT 1")
    suspend fun getUserByCoachId(coachId: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAthlete(athlete: Athlete): Long

    @Update
    suspend fun updateAthlete(athlete: Athlete)

    @Delete
    suspend fun deleteAthlete(athlete: Athlete)

    @Query("SELECT * FROM athletes")
    fun getAllAthletes(): Flow<List<Athlete>>

    @Query("SELECT * FROM athletes WHERE id = :id")
    suspend fun getAthleteById(id: Int): Athlete?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrial(trial: Trial): Long

    @Delete
    suspend fun deleteTrial(trial: Trial)

    @Query("SELECT * FROM trials WHERE athleteId = :athleteId ORDER BY timestamp DESC")
    fun getTrialsForAthlete(athleteId: Int): Flow<List<Trial>>

    @Query("""
        SELECT a.name as athleteName, t.value, t.trialType, t.unit 
        FROM trials t 
        JOIN athletes a ON t.athleteId = a.id 
        WHERE t.trialType = :trialType 
        ORDER BY CASE WHEN t.unit = 's' THEN t.value END ASC, 
                 CASE WHEN t.unit = 'm' THEN t.value END DESC 
        LIMIT 10
    """)
    fun getLeaderboard(trialType: String): Flow<List<LeaderboardEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadge(badge: Badge)

    @Query("SELECT * FROM badges WHERE athleteId = :athleteId")
    fun getBadgesForAthlete(athleteId: Int): Flow<List<Badge>>

    @Query("SELECT * FROM badges WHERE athleteId = :athleteId AND badgeName = :badgeName LIMIT 1")
    suspend fun getBadge(athleteId: Int, badgeName: String): Badge?
}
