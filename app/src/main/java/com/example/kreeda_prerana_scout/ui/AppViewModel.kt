package com.example.kreeda_prerana_scout.ui

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kreeda_prerana_scout.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.appDao()
    private val sharedPrefs = application.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    val allAthletes: Flow<List<Athlete>> = dao.getAllAthletes()

    init {
        createNotificationChannel()
    }

    fun isLoggedIn(): Boolean = sharedPrefs.getBoolean("is_logged_in", false)

    fun setLoggedIn(loggedIn: Boolean) {
        sharedPrefs.edit().putBoolean("is_logged_in", loggedIn).apply()
    }

    suspend fun registerUser(coachId: String, password: String, schoolName: String): Boolean {
        val existingUser = dao.getUserByCoachId(coachId)
        if (existingUser != null) return false
        
        dao.insertUser(User(coachId, password, schoolName))
        return true
    }

    suspend fun authenticate(coachId: String, password: String): Boolean {
        val user = dao.getUserByCoachId(coachId)
        return user != null && user.password == password
    }

    fun addAthlete(
        name: String,
        age: Int,
        gender: String,
        schoolName: String,
        sport: String,
        h: Double,
        w: Double,
        dob: String,
        address: String,
        qualification: String,
        photoUri: String? = null
    ) {
        viewModelScope.launch {
            dao.insertAthlete(
                Athlete(
                    name = name,
                    age = age,
                    gender = gender,
                    schoolName = schoolName,
                    primarySport = sport,
                    height = h,
                    weight = w,
                    dob = dob,
                    address = address,
                    qualification = qualification,
                    photoUri = photoUri
                )
            )
        }
    }

    fun updateAthlete(athlete: Athlete) {
        viewModelScope.launch {
            dao.updateAthlete(athlete)
        }
    }

    fun deleteAthlete(athlete: Athlete) {
        viewModelScope.launch {
            dao.deleteAthlete(athlete)
        }
    }

    fun addTrial(athleteId: Int, type: String, value: Double, unit: String) {
        viewModelScope.launch {
            dao.insertTrial(Trial(athleteId = athleteId, trialType = type, value = value, unit = unit))
            checkAndAwardBadges(athleteId, type, value)
        }
    }

    fun deleteTrial(trial: Trial) {
        viewModelScope.launch {
            dao.deleteTrial(trial)
        }
    }

    private suspend fun checkAndAwardBadges(athleteId: Int, type: String, value: Double) {
        val athlete = dao.getAthleteById(athleteId) ?: return
        var badgeName: String? = null

        when (type) {
            "Sprint 100m" -> {
                if (value < 12.0) badgeName = "District Level Ready"
                else if (value < 13.5) badgeName = "Speed Star"
            }
            "Long Jump" -> {
                if (value > 5.0) badgeName = "High Flyer"
                else if (value > 4.0) badgeName = "Jump Champion"
            }
            "High Jump" -> {
                if (value > 1.5) badgeName = "Sky Reacher"
                else if (value > 1.2) badgeName = "High Jumper"
            }
            "Running Distance" -> {
                if (value > 5000.0) badgeName = "Marathon Mindset"
                else if (value > 2000.0) badgeName = "Endurance King"
            }
            "Kabaddi Fitness" -> {
                if (value > 80.0) badgeName = "Raid Expert"
                else if (value > 60.0) badgeName = "Pro Fitness"
            }
        }

        badgeName?.let { name ->
            if (dao.getBadge(athleteId, name) == null) {
                dao.insertBadge(Badge(athleteId = athleteId, badgeName = name))
                sendNotification("Badge Earned!", "${athlete.name} awarded: $name")
            }
        }
    }

    fun getTrialsForAthlete(athleteId: Int): Flow<List<Trial>> = dao.getTrialsForAthlete(athleteId)
    fun getBadgesForAthlete(athleteId: Int): Flow<List<Badge>> = dao.getBadgesForAthlete(athleteId)
    fun getLeaderboard(type: String): Flow<List<LeaderboardEntry>> = dao.getLeaderboard(type)

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("scout_alerts", "Scout Alerts", NotificationManager.IMPORTANCE_DEFAULT)
            val manager = getApplication<Application>().getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun sendNotification(title: String, message: String) {
        val builder = NotificationCompat.Builder(getApplication(), "scout_alerts")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        
        val manager = getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    fun addBatchTrials(trials: List<Trial>) {
        viewModelScope.launch {
            trials.forEach { 
                dao.insertTrial(it)
                checkAndAwardBadges(it.athleteId, it.trialType, it.value)
            }
        }
    }
}
