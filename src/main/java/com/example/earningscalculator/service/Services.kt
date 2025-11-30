package com.example.earningscalculator.service

import com.example.earningscalculator.DTO.*
import com.example.earningscalculator.entity.CalculationTable
import com.example.earningscalculator.entity.Employee
import com.example.earningscalculator.entity.Organization
import com.example.earningscalculator.entity.Region
import com.example.earningscalculator.exception.*
import com.example.earningscalculator.repository.CalculationTableRepository
import com.example.earningscalculator.repository.EmployeeRepository
import com.example.earningscalculator.repository.OrganizationRepository
import com.example.earningscalculator.repository.RegionRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Service
class EmployeeService(
    private val employeeRepository: EmployeeRepository, private val organizationRepository: OrganizationRepository
) {

    @Transactional
    fun create(request: EmployeeCreateRequest) {
        request
        request.run {
            validate()
            val organization =
                organizationRepository.findByIdAndDeletedFalse(OrganizationId) ?: throw OrganizationNotFoundException()
            if (employeeRepository.existsEmployeesByPinfl(pinfl)) {
                throw EmployeeWithThisPinflAlreadyExistsException()
            } else {
                employeeRepository.save(
                    Employee(
                        firstName = firstName,
                        lastName = lastName,
                        pinfl = pinfl,
                        hireDate = hireDate,
                        organization = organization
                    )
                )
            }
        }
    }

    @Transactional
    fun update(employeeId: Long, request: EmployeeUpdateRequest) {
        request.run {
            validate()
            val employee = employeeRepository.findByIdAndDeletedFalse(employeeId) ?: throw EmployeeNotFoundException()

            firstName?.let { employee.firstName = it }
            lastName?.let { employee.lastName = it }

            pinfl?.let {
                employeeRepository.checkPinflExistsForAnotherEmployee(employeeId, it)?.let {
                    throw EmployeeWithThisPinflAlreadyExistsException()
                } ?: run {
                    employee.pinfl = it
                }
            }

            hireDate?.let { employee.hireDate = it }

            OrganizationId?.let {
                employee.organization =
                    organizationRepository.findByIdAndDeletedFalse(it) ?: throw OrganizationNotFoundException()
            }

            employeeRepository.save(employee)
        }
    }

    fun getOne(id: Long): EmployeeResponse {
        val employee = employeeRepository.findByIdAndDeletedFalse(id) ?: throw EmployeeNotFoundException()
        return employee.run {
            EmployeeResponse(
                id = id!!,
                firstName = firstName,
                lastName = lastName,
                pinfl = pinfl,
                hireDate = hireDate,
                organizationId = organization.id!!,
                organizationName = organization.name
            )
        }
    }

    fun getAll(pageable: Pageable): Page<EmployeeResponse> {
        return employeeRepository.findAllNotDeleted(pageable).map { employee ->
            employee.run {
                EmployeeResponse(
                    id = id!!,
                    firstName = firstName,
                    lastName = lastName,
                    pinfl = pinfl,
                    hireDate = hireDate,
                    organizationId = organization.id!!,
                    organizationName = organization.name
                )
            }
        }
    }

    @Transactional
    fun delete(id: Long) {
        employeeRepository.trash(id) ?: throw EmployeeNotFoundException()
    }
}

@Service
class OrganizationService(
    private val organizationRepository: OrganizationRepository, private val regionRepository: RegionRepository
) {

    @Transactional
    fun create(request: OrganizationCreateRequest) {
        request.run {
            validate()
            val region = regionRepository.findByIdAndDeletedFalse(regionId) ?: throw RegionNotFoundException()
            val parent = parentId?.let {
                organizationRepository.findByIdAndDeletedFalse(it) ?: throw OrganizationNotFoundException()
            }

            organizationRepository.save(
                Organization(
                    name = name, region = region, parent = parent
                )
            )
        }
    }

    @Transactional
    fun update(id: Long, request: OrganizationUpdateRequest) {
        request.run {
            validate()
            val organization =
                organizationRepository.findByIdAndDeletedFalse(id) ?: throw OrganizationNotFoundException()

            name?.let { organization.name = it }

            regionId?.let {
                organization.region = regionRepository.findByIdAndDeletedFalse(it) ?: throw RegionNotFoundException()
            }

            parentId?.let {
                organization.parent =
                    organizationRepository.findByIdAndDeletedFalse(it) ?: throw OrganizationNotFoundException()
            }

            organizationRepository.save(organization)
        }
    }

    fun getOne(id: Long): OrganizationResponse {
        val organization = organizationRepository.findByIdAndDeletedFalse(id) ?: throw OrganizationNotFoundException()
        return organization.run {
            OrganizationResponse(
                id = id!!,
                name = name,
                regionId = region.id!!,
                regionName = region.name,
                parentId = parent?.id,
                parentName = parent?.name
            )
        }
    }

    fun getAll(pageable: Pageable): Page<OrganizationResponse> {
        return organizationRepository.findAllNotDeleted(pageable).map { organization ->
            organization.run {
                OrganizationResponse(
                    id = id!!,
                    name = name,
                    regionId = region.id!!,
                    regionName = region.name,
                    parentId = parent?.id,
                    parentName = parent?.name
                )
            }
        }
    }

    @Transactional
    fun delete(id: Long) {
        organizationRepository.trash(id) ?: throw OrganizationNotFoundException()
    }
}

@Service
class RegionService(
    private val regionRepository: RegionRepository
) {

    @Transactional
    fun create(request: RegionCreateRequest) {
        request.run {
            validate()
            regionRepository.save(Region(name = name))
        }
    }

    @Transactional
    fun update(id: Long, request: RegionUpdateRequest) {
        request.run {
            validate()
            val region = regionRepository.findByIdAndDeletedFalse(id) ?: throw RegionNotFoundException()
            name?.let { region.name = it }
            regionRepository.save(region)
        }
    }

    fun getOne(id: Long): RegionResponse {
        val region = regionRepository.findByIdAndDeletedFalse(id) ?: throw RegionNotFoundException()
        return region.run {
            RegionResponse(
                id = id!!, name = name
            )
        }
    }

    fun getAll(pageable: Pageable): Page<RegionResponse> {
        return regionRepository.findAllNotDeleted(pageable).map { region ->
            region.run {
                RegionResponse(
                    id = id!!, name = name
                )
            }
        }
    }

    @Transactional
    fun delete(id: Long) {
        regionRepository.trash(id) ?: throw RegionNotFoundException()
    }
}

@Service
class CalculationTableService(
    private val calculationTableRepository: CalculationTableRepository,
    private val employeeRepository: EmployeeRepository,
    private val organizationRepository: OrganizationRepository
) {

    @Transactional
    fun create(request: CalculationTableCreateRequest) {
        request.run {
            validate()
            val employee = employeeRepository.findByIdAndDeletedFalse(employeeId) ?: throw EmployeeNotFoundException()
            val organization =
                organizationRepository.findByIdAndDeletedFalse(organizationId) ?: throw OrganizationNotFoundException()

            calculationTableRepository.save(
                CalculationTable(
                    employee = employee,
                    amount = amount,
                    rate = rate,
                    date = date,
                    organization = organization,
                    calculationType = calculationType
                )
            )
        }
    }

    @Transactional
    fun update(id: Long, request: CalculationTableUpdateRequest) {
        request.run {
            validate()
            val calculation =
                calculationTableRepository.findByIdAndDeletedFalse(id) ?: throw CalculationTableNotFoundException()

            employeeId?.let {
                calculation.employee =
                    employeeRepository.findByIdAndDeletedFalse(it) ?: throw EmployeeNotFoundException()
            }

            amount?.let { calculation.amount = it }
            rate?.let { calculation.rate = it }
            date?.let { calculation.date = it }

            organizationId?.let {
                calculation.organization =
                    organizationRepository.findByIdAndDeletedFalse(it) ?: throw OrganizationNotFoundException()
            }

            calculationType?.let { calculation.calculationType = it }

            calculationTableRepository.save(calculation)
        }
    }

    fun getOne(id: Long): CalculationTableResponse {
        val calculation =
            calculationTableRepository.findByIdAndDeletedFalse(id) ?: throw CalculationTableNotFoundException()
        return calculation.run {
            CalculationTableResponse(
                id = id!!,
                employeeId = employee.id!!,
                employeeName = "${employee.firstName} ${employee.lastName}",
                amount = amount,
                rate = rate,
                date = date,
                organizationId = organization.id!!,
                organizationName = organization.name,
                calculationType = calculationType
            )
        }
    }

    fun getAll(pageable: Pageable): Page<CalculationTableResponse> {
        return calculationTableRepository.findAllNotDeleted(pageable).map { calculation ->
            calculation.run {
                CalculationTableResponse(
                    id = id!!,
                    employeeId = employee.id!!,
                    employeeName = "${employee.firstName} ${employee.lastName}",
                    amount = amount,
                    rate = rate,
                    date = date,
                    organizationId = organization.id!!,
                    organizationName = organization.name,
                    calculationType = calculationType
                )
            }
        }
    }

    @Transactional
    fun delete(id: Long) {
        calculationTableRepository.trash(id) ?: throw CalculationTableNotFoundException()
    }
}

@Service
class CalculationService(
    private val calculationTableRepository: CalculationTableRepository,
    private val organizationRepository: OrganizationRepository
) {

    fun getOvertimeEmployees(month: String): List<OvertimeEmployeeResponse> {
        val yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy.MM"))
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()

        return calculationTableRepository.findOvertimeEmployees(startDate, endDate)
    }

    fun getPinflByRegion(month: String): List<PinflByRegionResponse> {
        val yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy.MM"))
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()

        return calculationTableRepository.findPinflByRegion(startDate, endDate)
    }

    fun getOrganizationEmployees(month: String, organizationId: Long): List<OrganizationEmployeeResponse> {
        val yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy.MM"))
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()
        val organization =
            organizationRepository.findByIdAndDeletedFalse(organizationId) ?: throw OrganizationNotFoundException()
        val organizationIds = mutableListOf<Long>()
        val stack = mutableListOf(organizationId)

        while (stack.isNotEmpty()) {
            val currentId = stack.removeAt(stack.lastIndex)
            val children = organizationRepository.findByParentId(currentId)
            for (child in children) {
                child.id?.let {
                    organizationIds.add(it)
                    stack.add(it)
                }
            }
        }

        organizationIds.add(organizationId)
        return calculationTableRepository.findOrganizationEmployees(startDate, endDate, organizationIds)
    }

    fun getSalaryVacationEmployees(month: String): List<SalaryVacationEmployeeResponse> {
        val yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy.MM"))
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()

        return calculationTableRepository.findSalaryVacationEmployees(startDate, endDate)
    }
}