package com.example.earningscalculator.DTO

import com.example.earningscalculator.enum.CallculationType
import com.example.earningscalculator.exception.*
import java.time.LocalDate

data class BaseMessage(val code: Int? = null, val message: String? = null) {
    companion object {
        var OK = BaseMessage(0, "OK")
    }
}

data class EmployeeCreateRequest(
    val firstName: String, val lastName: String, val pinfl: String, val hireDate: LocalDate, val OrganizationId: Long
) {
    fun validate() {
        if (firstName.length !in 3..50) throw NotValidFirstNameException()
        if (lastName.length !in 3..50) throw NotValidLastNameException()
        if (!pinfl.matches(Regex("\\d{14}"))) throw NotValidPinflException()
        if (hireDate.isAfter(LocalDate.now())) throw NotValidHireDateException()
        if (OrganizationId <= 0) throw NotValidOrganizationIdException()
    }
}

data class EmployeeUpdateRequest(
    val firstName: String?,
    val lastName: String?,
    val pinfl: String?,
    val hireDate: LocalDate?,
    val OrganizationId: Long?
) {
    fun validate() {
        firstName?.let { if (it.length !in 3..50) throw NotValidFirstNameException() }
        lastName?.let { if (it.length !in 3..50) throw NotValidLastNameException() }
        pinfl?.let { if (!it.matches(Regex("\\d{14}"))) throw NotValidPinflException() }
        hireDate?.let { if (it.isAfter(LocalDate.now())) throw NotValidHireDateException() }
        OrganizationId?.let { if (it <= 0) throw NotValidOrganizationIdException() }
    }
}

data class EmployeeResponse(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val pinfl: String,
    val hireDate: LocalDate,
    val organizationId: Long,
    val organizationName: String
)

data class OrganizationCreateRequest(
    val name: String, val regionId: Long, val parentId: Long?
) {
    fun validate() {
        if (name.isBlank() || name.length !in 2..100) throw NotValidNameException()
        if (regionId <= 0) throw NotValidRegionIdException()
        parentId?.let { if (it <= 0) throw NotValidParentIdException() }
    }
}

data class OrganizationUpdateRequest(
    val name: String?, val regionId: Long?, val parentId: Long?
) {
    fun validate() {
        name?.let { if (it.isBlank() || it.length !in 2..100) throw NotValidNameException() }
        regionId?.let { if (it <= 0) throw NotValidRegionIdException() }
        parentId?.let { if (it <= 0) throw NotValidParentIdException() }
    }
}

data class OrganizationResponse(
    val id: Long,
    val name: String,
    val regionId: Long,
    val regionName: String,
    val parentId: Long?,
    val parentName: String?
)

data class RegionCreateRequest(val name: String) {
    fun validate() {
        if (name.isBlank() || name.length !in 2..100) throw NotValidNameException()
    }
}

data class RegionUpdateRequest(val name: String?) {
    fun validate() {
        name?.let { if (it.isBlank() || it.length !in 2..100) throw NotValidNameException() }
    }
}

data class RegionResponse(
    val id: Long, val name: String
)

data class CalculationTableCreateRequest(
    val employeeId: Long,
    val amount: Double,
    val rate: Double,
    val date: LocalDate,
    val organizationId: Long,
    val calculationType: CallculationType
) {
    fun validate() {
        if (employeeId <= 0) throw NotValidOrganizationIdException()
        if (amount < 0) throw NotValidAmountException()
        if (rate < 0) throw NotValidRateException()
        if (date.isAfter(LocalDate.now())) throw NotValidDateException()
        if (organizationId <= 0) throw NotValidOrganizationIdException()
    }
}

data class CalculationTableUpdateRequest(
    val employeeId: Long?,
    val amount: Double?,
    val rate: Double?,
    val date: LocalDate?,
    val organizationId: Long?,
    val calculationType: CallculationType?
) {
    fun validate() {
        employeeId?.let { if (it <= 0) throw NotValidOrganizationIdException() }
        amount?.let { if (it < 0) throw NotValidAmountException() }
        rate?.let { if (it < 0) throw NotValidRateException() }
        date?.let { if (it.isAfter(LocalDate.now())) throw NotValidDateException() }
        organizationId?.let { if (it <= 0) throw NotValidOrganizationIdException() }
        calculationType ?: throw NotValidCalculationTypeException()
    }
}

data class CalculationTableResponse(
    val id: Long,
    val employeeId: Long,
    val employeeName: String,
    val amount: Double,
    val rate: Double,
    val date: LocalDate,
    val organizationId: Long,
    val organizationName: String,
    val calculationType: CallculationType
)

data class OvertimeEmployeeResponse(
    val pinfl: String, val totalAmount: Double, val totalRate: Double
)

data class PinflByRegionResponse(
    val pinfl: String,
    val regionId: Long,
    val regionName: String,
    val organizationCount: Int,
    val totalMonthlySalary: Double
)

data class OrganizationEmployeeResponse(
    val employeeId: Long,
    val firstName: String,
    val lastName: String,
    val pinfl: String,
    val hireDate: LocalDate,
    val organizationId: Long,
    val organizationName: String,
    val averageMonthlySalary: Double
)

data class SalaryVacationEmployeeResponse(
    val employeeId: Long,
    val firstName: String,
    val lastName: String,
    val pinfl: String,
    val totalSalary: Double,
    val totalVacation: Double
)