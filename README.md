# Kreeda-Prerana Scout (Grassroots Sports Talent Tracker)

**Kreeda-Prerana Scout** is a digital talent discovery platform designed to identify "Diamonds in the Rough" in rural schools. It acts as a "Digital Scout" for physical education teachers and coaches, allowing them to record, track, and analyze the physical performance of young athletes over time.

## 1. The Problem Statement
Talented young athletes in rural areas often go unnoticed due to the lack of a structured, historical record of their physical milestones. Without data trails for metrics like sprint times or jump heights, scouts cannot identify high-potential students who could compete at state or national levels.

## 2. The Vision
The app provides a structured way to create digital performance trails. By logging standard athletic tests, the app generates a **"Talent Curve,"** enabling coaches to spot athletes with the potential to feed into national academies like those supported by **Khelo India**.

## 3. Key Features

### 🏅 Athlete Profiles
- **Comprehensive Profiles**: Store name, age, gender, school name, and primary sport.
- **Detailed Metrics**: Record physical attributes like height and weight.
- **Photo Support**: Attach athlete photos for easy identification.
- **CRUD Operations**: Full ability to Add, Edit, and Delete athlete profiles.

### ⏱️ High-Precision Trial Logger
- **Chronometer**: A high-accuracy stopwatch tracking time down to **two decimal places** (e.g., 10.45s).
- **Multiple Test Types**: Supports Sprint (100m), Long Jump, High Jump, Running Distance, and Kabaddi Fitness.
- **Instant Saving**: Save records directly to the athlete's history.

### 📊 Talent Curve & Analytics
- **Visual Progress**: A graphical representation of an athlete's performance history.
- **Trend Analysis**: Easily interpret if an athlete is improving, plateuing, or ready for the next level.

### 🏆 Milestone Badges
- **Automated Awarding**: The system automatically awards badges based on preset performance benchmarks.
- **Examples**:
  - *District Level Ready*: Awarded for sub-12s 100m sprint.
  - *High Flyer*: Awarded for Long Jump > 5m.
- **Notifications**: Coaches receive in-app notifications when a student earns a new milestone.

### 📈 Leaderboard
- **Internal Rankings**: A school-wide ranking system for each athletic category.
- **Healthy Competition**: Encourages students to improve their standings against peers.

### 📝 Batch Entry
- **Efficiency**: Designed for PE teachers to log scores for an entire class (up to 30+ students) on a single screen, saving time during mass testing.

## 4. Technical Implementation

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Modern, declarative UI)
- **Database**: Room Persistence Library (SQLite)
  - Uses **Foreign Keys** with **Cascading Deletes** for data integrity.
- **Architecture**: MVVM (Model-View-ViewModel) for clean separation of concerns.
- **Asynchronous Processing**: Kotlin Coroutines & Flow for smooth database operations.
- **Image Loading**: Coil for optimized photo handling.

## 5. User Flow
1. **Coach Registration/Login**: Secure access for teachers.
2. **Dashboard**: Overview of scouting tools (Athlete Profiles, Trial Logger, Batch Entry, Leaderboard).
3. **Register Athlete**: Create a profile with personal and sports details.
4. **Log Trials**: Use the timer or manual entry to record performance.
5. **View Profile**: Analyze the "Talent Curve" and check for earned "Milestone Badges."
6. **Check Leaderboard**: Identify the top performers in the school.

## 6. Success Criteria Checklist
- [x] **Precision**: Timer accurate to two decimal places.
- [x] **Scalability**: Batch entry supports large student rosters.
- [x] **Integrity**: Cascading deletes ensure no orphaned data.
- [x] **Usability**: Talent Curve graph is clear and easy to interpret.
- [x] **Discovery**: Automated benchmarks identify rural talent early.

## 7. Impact Goals
- **Khelo India Support**: Feeding rural talent into national sports pipelines.
- **Physical Literacy**: Promoting a culture of fitness and data-backed record-keeping.
- **Equal Opportunity**: Providing every child, regardless of location, with a digital record of their athletic potential.
