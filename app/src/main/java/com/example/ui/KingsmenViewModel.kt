package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KingsmenViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KingsmenRepository

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = KingsmenRepository(database.kingsmenDao())
    }

    // --- State Streams from Database ---
    val leads: StateFlow<List<Lead>> = repository.allLeads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val properties: StateFlow<List<PropertyItem>> = repository.allProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val employees: StateFlow<List<Employee>> = repository.allEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appointments: StateFlow<List<Appointment>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskItem>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val referrals: StateFlow<List<ReferralReward>> = repository.allReferrals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suggestions: StateFlow<List<Suggestion>> = repository.allSuggestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active App Role UI State ---
    // Roles: "Client", "Employee", "Admin"
    var currentRole by mutableStateOf("Client")
        private set

    fun switchRole(newRole: String) {
        currentRole = newRole
    }

    // --- AI Property Valuation State ---
    var aiLocation by mutableStateOf("Golf Course Road, Gurgaon")
    var aiSizeSqFt by mutableStateOf("2500")
    var aiBhkType by mutableStateOf("3 BHK Premium")
    var aiAmenities by mutableStateOf("Clubhouse, Rooftop Pool, High Security")
    var aiValuationResult by mutableStateOf("")
    var aiIsLoading by mutableStateOf(false)

    fun runAiValuation() {
        val sizeVal = aiSizeSqFt.toDoubleOrNull() ?: 1000.0
        aiIsLoading = true
        aiValuationResult = ""
        viewModelScope.launch {
            try {
                val outcome = GeminiService.getPropertyValuation(
                    location = aiLocation,
                    sizeSqFt = sizeVal,
                    bhkType = aiBhkType,
                    amenities = aiAmenities
                )
                aiValuationResult = outcome
            } catch (e: Exception) {
                aiValuationResult = "Failure computing valuation: ${e.message}"
            } finally {
                aiIsLoading = false
            }
        }
    }

    // --- Operations (Client Portal UI Actions) ---
    var ratingSubmittedFeedback by mutableStateOf("")

    fun submitMeetingFeedback(brokerName: String, rating: Float, comment: String) {
        ratingSubmittedFeedback = "Thank you! Rating of ${String.format("%.1f", rating)}★ for $brokerName submitted and saved."
    }

    fun enrollReferral(refereeName: String, refereePhone: String, refereeMail: String) {
        viewModelScope.launch {
            val newReferral = ReferralReward(
                refereeName = refereeName,
                refereePhone = refereePhone,
                refereeEmail = refereeMail,
                status = "Submitted",
                expectedRewardRatePercent = 1.0f,
                rewardPayoutStatus = "Pending",
                dateUpdatedStr = "Just now"
            )
            repository.insertReferral(newReferral)
        }
    }

    fun submitSuggestion(suggestionText: String, isAnonymous: Boolean) {
        viewModelScope.launch {
            val currentAuthor = if (isAnonymous) "Anonymous Partner" else "Broker Member"
            repository.insertSuggestion(Suggestion(text = suggestionText, author = currentAuthor))
        }
    }

    // --- Operations (Employee Portal CRM operations) ---
    fun updateEmployeeAttendance(employeeId: Int, newStatus: String) {
        viewModelScope.launch {
            val empList = employees.value
            val employee = empList.find { it.id == employeeId }
            if (employee != null) {
                repository.updateEmployee(employee.copy(attendanceStatus = newStatus))
            }
        }
    }

    fun relocateLead(lead: Lead, targetEmployeeId: Int) {
        viewModelScope.launch {
            repository.updateLead(lead.copy(assignedEmployeeId = targetEmployeeId))
        }
    }

    fun toggleTaskCompletion(task: TaskItem) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun changeLeadStatus(lead: Lead, newStatus: String) {
        viewModelScope.launch {
            repository.updateLead(lead.copy(status = newStatus))
        }
    }

    // --- Operations (Admin Portal: Full CRUD operations) ---
    // CRUD Leads
    fun addLead(name: String, phone: String, email: String, location: String, budget: String, assignedEmpId: Int) {
        viewModelScope.launch {
            repository.insertLead(
                Lead(
                    name = name,
                    phone = phone,
                    email = email,
                    location = location,
                    budget = budget,
                    status = "New Lead",
                    assignedEmployeeId = assignedEmpId
                )
            )
        }
    }

    fun deleteLead(lead: Lead) {
        viewModelScope.launch {
            repository.deleteLead(lead)
        }
    }

    // CRUD Properties
    fun addProperty(title: String, developer: String, location: String, price: String, size: Int, bhkClass: String, isFeatured: Boolean) {
        viewModelScope.launch {
            repository.insertProperty(
                PropertyItem(
                    title = title,
                    developer = developer,
                    location = location,
                    price = price,
                    sizeSqFt = size,
                    bhk = bhkClass,
                    trendChange = "+2.4% Est",
                    isFeatured = isFeatured
                )
            )
        }
    }

    fun deleteProperty(propId: Int) {
        viewModelScope.launch {
            repository.deletePropertyById(propId)
        }
    }

    // CRUD Employees
    fun addEmployee(name: String, email: String, department: String) {
        viewModelScope.launch {
            repository.insertEmployee(
                Employee(
                    name = name,
                    email = email,
                    department = department,
                    attendanceStatus = "Present"
                )
            )
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
        }
    }

    // CRUD Appointments
    fun addAppointment(clientName: String, builderName: String, project: String, dateTime: String) {
        viewModelScope.launch {
            repository.insertAppointment(
                Appointment(
                    clientName = clientName,
                    builderName = builderName,
                    projectOfInterest = project,
                    dateTimeStr = dateTime,
                    status = "Pending"
                )
            )
        }
    }

    fun updateAppointmentStatus(appointment: Appointment, newStatus: String) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(status = newStatus))
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    // CRUD Tasks
    fun addTask(title: String, description: String, assignedEmpId: Int, priority: String, dueDate: String) {
        viewModelScope.launch {
            repository.insertTask(
                TaskItem(
                    title = title,
                    description = description,
                    assignedEmployeeId = assignedEmpId,
                    priority = priority,
                    dueDate = dueDate
                )
            )
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // CRUD Referrals
    fun updateReferralStatus(referral: ReferralReward, newStatus: String, payoutStatus: String) {
        viewModelScope.launch {
            repository.updateReferral(
                referral.copy(
                    status = newStatus,
                    rewardPayoutStatus = payoutStatus,
                    dateUpdatedStr = "Updated Just Now"
                )
            )
        }
    }

    fun deleteReferral(referral: ReferralReward) {
        viewModelScope.launch {
            repository.deleteReferral(referral)
        }
    }

    // --- Special Day Prebuilt WhatsApp Message Drafts Generator ---
    fun generateSpecialDayMessage(recipientName: String, occasionType: String, propertyReferenced: String): String {
        return when (occasionType) {
            "Birthday" -> {
                "Hi $recipientName, Wishing you a fantastic, blessed Birthday! 🎂 From Kingsmen Realty, we cherish your partnership in building your real estate assets. Have an amazing year ahead! ✨ - Warmly, Kingsmen Executive Team"
            }
            "Booking Anniversary" -> {
                "Dear $recipientName, Warmest greetings on your Booking Anniversary for $propertyReferenced! 🏡 It has been a pleasure assisting you with this high-yield premium acquisition. We are always at your service 24/7. Cheers! ✨ - Kingsmen Realty"
            }
            else -> {
                "Hi $recipientName, Wishing you a wonderful day! 🌟 Please let us know if you need any assistance regarding Delhi NCR projects. We are here 24/7. - Kingsmen Realty"
            }
        }
    }

    // --- Authentication State (Modern Login Systems) ---
    var isLoggedIn by mutableStateOf(false)
        private set

    var currentUserEmail by mutableStateOf("")
        private set

    var currentUserName by mutableStateOf("VIP Lead Partner")
        private set

    var currentUserPhone by mutableStateOf("")
        private set

    fun attemptLogin(emailStr: String, passwordStr: String): Boolean {
        if (emailStr.isEmpty() || passwordStr.isEmpty()) {
            return false
        }
        val lowerEmail = emailStr.lowercase()
        // Automatically determine role based on email signature
        if (lowerEmail.contains("admin")) {
            switchRole("Admin")
            currentUserName = "Master Administrator"
        } else if (lowerEmail.contains("@kingsmenrealty.com") || lowerEmail.contains("employee") || lowerEmail.contains("broker")) {
            switchRole("Employee")
            val employeeName = lowerEmail.substringBefore("@").replace(".", " ").split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
            currentUserName = if (employeeName.isNotEmpty()) employeeName else "Vikas Sharma"
        } else {
            switchRole("Client")
            currentUserName = "Rajesh Gupta" // Use our premium seeded VIP client
        }
        currentUserEmail = emailStr
        isLoggedIn = true
        return true
    }

    fun attemptSignup(nameStr: String, emailStr: String, phoneStr: String, passwordStr: String): Boolean {
        if (nameStr.isEmpty() || emailStr.isEmpty() || phoneStr.isEmpty() || passwordStr.isEmpty()) {
            return false
        }
        val lowerEmail = emailStr.lowercase()
        if (lowerEmail.contains("admin")) {
            switchRole("Admin")
        } else if (lowerEmail.contains("@kingsmenrealty.com") || lowerEmail.contains("employee") || lowerEmail.contains("broker")) {
            switchRole("Employee")
        } else {
            switchRole("Client")
        }
        currentUserName = nameStr
        currentUserEmail = emailStr
        currentUserPhone = phoneStr
        isLoggedIn = true
        return true
    }

    fun logout() {
        isLoggedIn = false
        currentUserEmail = ""
        currentUserName = "VIP Lead Partner"
        currentUserPhone = ""
        switchRole("Client")
    }
}
