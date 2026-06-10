package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leads")
data class Lead(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val location: String,
    val budget: String,
    val status: String, // e.g., "New Lead", "In Discussion", "Site Visit", "Booking Closed"
    val assignedEmployeeId: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "properties")
data class PropertyItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val developer: String, // DLF, Godrej, Sobha, etc.
    val location: String, // e.g. Gurgaon Sector 54, Noida Expressway
    val price: String, // e.g. "₹5.5 Cr"
    val sizeSqFt: Int,
    val bhk: String, // e.g. "3 BHK", "4 BHK Penthouse"
    val trendChange: String, // e.g., "+3.2% this quarter"
    val isFeatured: Boolean = false
)

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val department: String, // "Sales", "HR", "Finance", "Media"
    val currentLeadsCount: Int = 0,
    val closedDealsCount: Int = 0,
    val commissionsEarned: Long = 0, // In Rupees
    val attendanceStatus: String = "Present", // "Present", "On Leave", "Emergency Duty"
    val trainingProgressPercent: Int = 45 // Training progress
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val builderName: String,
    val projectOfInterest: String,
    val dateTimeStr: String,
    val status: String = "Pending" // "Pending", "Confirmed", "Completed", "Cancelled"
)

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val assignedEmployeeId: Int,
    val priority: String, // "High", "Medium", "Low"
    val isCompleted: Boolean = false,
    val dueDate: String
)

@Entity(tableName = "referrals")
data class ReferralReward(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val refereeName: String,
    val refereePhone: String,
    val refereeEmail: String,
    val status: String, // "Submitted", "Verification", "Mating Search", "Booking Confirmed", "Commission Disbursed"
    val expectedRewardRatePercent: Float = 1.0f,
    val rewardPayoutStatus: String = "Pending", // "Pending", "Transferred"
    val dateUpdatedStr: String
)

@Entity(tableName = "suggestions")
data class Suggestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val author: String, // Employee name or Anonymous
    val timestamp: Long = System.currentTimeMillis()
)
