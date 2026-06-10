package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Lead::class,
        PropertyItem::class,
        Employee::class,
        Appointment::class,
        TaskItem::class,
        ReferralReward::class,
        Suggestion::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kingsmenDao(): KingsmenDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kingsmen_realty_db"
                )
                .addCallback(DatabasePrepCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabasePrepCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.kingsmenDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: KingsmenDao) {
            // Seed Properties
            dao.insertProperty(
                PropertyItem(
                    title = "The Camellias Luxury Residences",
                    developer = "DLF Limited",
                    location = "Golf Course Road, Sector 42, Gurgaon",
                    price = "₹52.0 Cr",
                    sizeSqFt = 9500,
                    bhk = "4 BHK Penthouse",
                    trendChange = "+12.4% YoY",
                    isFeatured = true
                )
            )
            dao.insertProperty(
                PropertyItem(
                    title = "Godrej Woods Sanctuary",
                    developer = "Godrej Properties",
                    location = "Noida Expressway, Sector 150, Noida",
                    price = "₹5.6 Cr",
                    sizeSqFt = 3200,
                    bhk = "3 BHK Ultra",
                    trendChange = "+8.1% YoY",
                    isFeatured = true
                )
            )
            dao.insertProperty(
                PropertyItem(
                    title = "Krisumi Waterfall Suites",
                    developer = "Krisumi Corporation",
                    location = "Sector 36A, Dwarka Expressway, Gurgaon",
                    price = "₹2.9 Cr",
                    sizeSqFt = 1800,
                    bhk = "2 BHK Executive",
                    trendChange = "+15.6% YoY",
                    isFeatured = false
                )
            )
            dao.insertProperty(
                PropertyItem(
                    title = "Sobha International City",
                    developer = "Sobha Limited",
                    location = "Sector 109, Dwarka Expressway, Gurgaon",
                    price = "₹12.5 Cr",
                    sizeSqFt = 4500,
                    bhk = "4 BHK Luxury Villa",
                    trendChange = "+6.3% YoY",
                    isFeatured = false
                )
            )
            dao.insertProperty(
                PropertyItem(
                    title = "Lutyens Regal Manor",
                    developer = "Kingsmen Elite Projects",
                    location = "Prithviraj Road, Chanakyapuri, New Delhi",
                    price = "₹145.0 Cr",
                    sizeSqFt = 14000,
                    bhk = "6 BHK Heritage Mansion",
                    trendChange = "+4.2% YoY",
                    isFeatured = true
                )
            )

            // Seed Employees (Brokers and Admins)
            dao.insertEmployee(
                Employee(
                    name = "Vikas Sharma",
                    email = "vikas@kingsmenrealty.com",
                    department = "Sales",
                    currentLeadsCount = 8,
                    closedDealsCount = 24,
                    commissionsEarned = 1450000, // INR 14.5L
                    attendanceStatus = "Present",
                    trainingProgressPercent = 90
                )
            )
            dao.insertEmployee(
                Employee(
                    name = "Riya Mehra",
                    email = "riya@kingsmenrealty.com",
                    department = "Sales",
                    currentLeadsCount = 12,
                    closedDealsCount = 18,
                    commissionsEarned = 1100000, // INR 11L
                    attendanceStatus = "Present",
                    trainingProgressPercent = 85
                )
            )
            dao.insertEmployee(
                Employee(
                    name = "Arjun Kapoor",
                    email = "arjun@kingsmenrealty.com",
                    department = "HR",
                    currentLeadsCount = 0,
                    closedDealsCount = 0,
                    commissionsEarned = 0,
                    attendanceStatus = "Present",
                    trainingProgressPercent = 100
                )
            )
            dao.insertEmployee(
                Employee(
                    name = "Sneha Iyer",
                    email = "sneha@kingsmenrealty.com",
                    department = "Finance",
                    currentLeadsCount = 0,
                    closedDealsCount = 0,
                    commissionsEarned = 0,
                    attendanceStatus = "On Leave",
                    trainingProgressPercent = 75
                )
            )
            dao.insertEmployee(
                Employee(
                    name = "Kabir Malhotra",
                    email = "kabir@kingsmenrealty.com",
                    department = "Media",
                    currentLeadsCount = 0,
                    closedDealsCount = 0,
                    commissionsEarned = 0,
                    attendanceStatus = "Present",
                    trainingProgressPercent = 60
                )
            )

            // Seed sample Leads
            dao.insertLead(
                Lead(
                    name = "Rajesh Gupta",
                    phone = "+91 9810234567",
                    email = "rgupta@guptasteels.in",
                    location = "DLF Camellias, Gurgaon",
                    budget = "₹50 Cr+",
                    status = "Site Visit Scheduled",
                    assignedEmployeeId = 1
                )
            )
            dao.insertLead(
                Lead(
                    name = "Manish Bhatia",
                    phone = "+91 9999120459",
                    email = "manish@techcapital.io",
                    location = "Godrej Woods, Noida",
                    budget = "₹5-6 Cr",
                    status = "In Discussion",
                    assignedEmployeeId = 2
                )
            )
            dao.insertLead(
                Lead(
                    name = "Anjali Dev",
                    phone = "+91 9560412356",
                    email = "dev.anjali@gmail.com",
                    location = "Waterfall Suites, Gurgaon",
                    budget = "₹3 Cr",
                    status = "Booking Closed",
                    assignedEmployeeId = 1
                )
            )

            // Seed Referral Loops
            dao.insertReferral(
                ReferralReward(
                    refereeName = "Devendra Mishra",
                    refereePhone = "+91 8800123490",
                    refereeEmail = "dmishra@finedge.com",
                    status = "Booking Confirmed",
                    expectedRewardRatePercent = 1.5f,
                    rewardPayoutStatus = "Pending",
                    dateUpdatedStr = "June 08, 2026"
                )
            )
            dao.insertReferral(
                ReferralReward(
                    refereeName = "Suneel Malhotra",
                    refereePhone = "+91 9811456172",
                    refereeEmail = "sm@malhotragroup.co",
                    status = "Verification",
                    expectedRewardRatePercent = 1.0f,
                    rewardPayoutStatus = "Pending",
                    dateUpdatedStr = "June 09, 2026"
                )
            )

            // Seed Pending Appointments
            dao.insertAppointment(
                Appointment(
                    clientName = "Rajesh Gupta",
                    builderName = "DLF Developers Ltd.",
                    projectOfInterest = "The Camellias, Ultra Luxury Tower D",
                    dateTimeStr = "Jun 12, 2026 - 4:00 PM",
                    status = "Confirmed"
                )
            )
            dao.insertAppointment(
                Appointment(
                    clientName = "Manish Bhatia",
                    builderName = "Godrej Properties",
                    projectOfInterest = "Godrej Woods Premium Show Flat",
                    dateTimeStr = "Jun 14, 2026 - 11:30 AM",
                    status = "Pending"
                )
            )

            // Seed Employee Tasks
            dao.insertTask(
                TaskItem(
                    title = "Confirm Builder Visit with DLF Executive",
                    description = "Follow up with Sanjay from DLF team to pre-clear Rajesh Gupta's Rolls Royce entry at the main gate.",
                    assignedEmployeeId = 1,
                    priority = "High",
                    isCompleted = false,
                    dueDate = "Today, 5:00 PM"
                )
            )
            dao.insertTask(
                TaskItem(
                    title = "Draft Custom WhatsApp Proposal",
                    description = "Generate proposal brochure for Godrej Woods, Noida 3 BHK unit and send draft.",
                    assignedEmployeeId = 2,
                    priority = "Medium",
                    isCompleted = false,
                    dueDate = "Tomorrow, 12:00 PM"
                )
            )
        }
    }
}
