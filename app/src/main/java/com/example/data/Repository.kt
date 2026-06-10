package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class KingsmenRepository(private val dao: KingsmenDao) {

    // Leads Flow and CRUD
    val allLeads: Flow<List<Lead>> = dao.getAllLeadsFlow()

    suspend fun insertLead(lead: Lead) = dao.insertLead(lead)
    suspend fun updateLead(lead: Lead) = dao.updateLead(lead)
    suspend fun deleteLead(lead: Lead) = dao.deleteLead(lead)
    suspend fun deleteLeadById(id: Int) = dao.deleteLeadById(id)

    // Properties Flow and CRUD
    val allProperties: Flow<List<PropertyItem>> = dao.getAllPropertiesFlow()

    suspend fun insertProperty(property: PropertyItem) = dao.insertProperty(property)
    suspend fun updateProperty(property: PropertyItem) = dao.updateProperty(property)
    suspend fun deletePropertyById(id: Int) = dao.deletePropertyById(id)

    // Employees Flow and CRUD
    val allEmployees: Flow<List<Employee>> = dao.getAllEmployeesFlow()

    suspend fun insertEmployee(employee: Employee) = dao.insertEmployee(employee)
    suspend fun updateEmployee(employee: Employee) = dao.updateEmployee(employee)
    suspend fun deleteEmployee(employee: Employee) = dao.deleteEmployee(employee)

    // Appointments Flow and CRUD
    val allAppointments: Flow<List<Appointment>> = dao.getAllAppointmentsFlow()

    suspend fun insertAppointment(appointment: Appointment) = dao.insertAppointment(appointment)
    suspend fun updateAppointment(appointment: Appointment) = dao.updateAppointment(appointment)
    suspend fun deleteAppointment(appointment: Appointment) = dao.deleteAppointment(appointment)

    // Tasks Flow and CRUD
    val allTasks: Flow<List<TaskItem>> = dao.getAllTasksFlow()

    suspend fun insertTask(task: TaskItem) = dao.insertTask(task)
    suspend fun updateTask(task: TaskItem) = dao.updateTask(task)
    suspend fun deleteTask(task: TaskItem) = dao.deleteTask(task)

    // Referrals Flow and CRUD
    val allReferrals: Flow<List<ReferralReward>> = dao.getAllReferralsFlow()

    suspend fun insertReferral(referral: ReferralReward) = dao.insertReferral(referral)
    suspend fun updateReferral(referral: ReferralReward) = dao.updateReferral(referral)
    suspend fun deleteReferral(referral: ReferralReward) = dao.deleteReferral(referral)

    // Suggestions Flow and CRUD
    val allSuggestions: Flow<List<Suggestion>> = dao.getAllSuggestionsFlow()

    suspend fun insertSuggestion(suggestion: Suggestion) = dao.insertSuggestion(suggestion)
    suspend fun deleteSuggestion(suggestion: Suggestion) = dao.deleteSuggestion(suggestion)
}
