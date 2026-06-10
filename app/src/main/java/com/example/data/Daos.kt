package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface KingsmenDao {

    // --- Leads ---
    @Query("SELECT * FROM leads ORDER BY timestamp DESC")
    fun getAllLeadsFlow(): Flow<List<Lead>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: Lead)

    @Update
    suspend fun updateLead(lead: Lead)

    @Delete
    suspend fun deleteLead(lead: Lead)

    @Query("DELETE FROM leads WHERE id = :leadId")
    suspend fun deleteLeadById(leadId: Int)

    // --- Properties ---
    @Query("SELECT * FROM properties ORDER BY id ASC")
    fun getAllPropertiesFlow(): Flow<List<PropertyItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: PropertyItem)

    @Update
    suspend fun updateProperty(property: PropertyItem)

    @Delete
    suspend fun deleteProperty(property: PropertyItem)

    @Query("DELETE FROM properties WHERE id = :propId")
    suspend fun deletePropertyById(propId: Int)

    // --- Employees ---
    @Query("SELECT * FROM employees ORDER BY closedDealsCount DESC, commissionsEarned DESC")
    fun getAllEmployeesFlow(): Flow<List<Employee>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee)

    @Update
    suspend fun updateEmployee(employee: Employee)

    @Delete
    suspend fun deleteEmployee(employee: Employee)

    // --- Appointments ---
    @Query("SELECT * FROM appointments ORDER BY id DESC")
    fun getAllAppointmentsFlow(): Flow<List<Appointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment)

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)

    // --- Tasks ---
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, priority DESC")
    fun getAllTasksFlow(): Flow<List<TaskItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskItem)

    @Update
    suspend fun updateTask(task: TaskItem)

    @Delete
    suspend fun deleteTask(task: TaskItem)

    // --- Referrals ---
    @Query("SELECT * FROM referrals ORDER BY id DESC")
    fun getAllReferralsFlow(): Flow<List<ReferralReward>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferral(referral: ReferralReward)

    @Update
    suspend fun updateReferral(referral: ReferralReward)

    @Delete
    suspend fun deleteReferral(referral: ReferralReward)

    // --- Suggestions ---
    @Query("SELECT * FROM suggestions ORDER BY timestamp DESC")
    fun getAllSuggestionsFlow(): Flow<List<Suggestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuggestion(suggestion: Suggestion)

    @Delete
    suspend fun deleteSuggestion(suggestion: Suggestion)
}
