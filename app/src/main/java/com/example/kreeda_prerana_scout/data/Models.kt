package com.example.kreeda_prerana_scout.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val coachId: String,
    val password: String,
    val schoolName: String
)

@Entity(
    tableName = "athletes"
)
data class Athlete(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val gender: String,
    val schoolName: String,
    val primarySport: String,
    val height: Double, // in cm
    val weight: Double, // in kg
    val dob: String? = null,
    val address: String? = null,
    val qualification: String? = null,
    val photoUri: String? = null
)

@Entity(
    tableName = "trials",
    foreignKeys = [
        ForeignKey(
            entity = Athlete::class,
            parentColumns = ["id"],
            childColumns = ["athleteId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Trial(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val athleteId: Int,
    val trialType: String,
    val value: Double,
    val unit: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "badges",
    foreignKeys = [
        ForeignKey(
            entity = Athlete::class,
            parentColumns = ["id"],
            childColumns = ["athleteId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Badge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val athleteId: Int,
    val badgeName: String,
    val dateEarned: Long = System.currentTimeMillis()
)
