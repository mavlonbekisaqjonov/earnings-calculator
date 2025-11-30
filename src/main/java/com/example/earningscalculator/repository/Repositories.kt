package com.example.earningscalculator.repository

import com.example.earningscalculator.DTO.OrganizationEmployeeResponse
import com.example.earningscalculator.DTO.OvertimeEmployeeResponse
import com.example.earningscalculator.DTO.PinflByRegionResponse
import com.example.earningscalculator.DTO.SalaryVacationEmployeeResponse
import com.example.earningscalculator.entity.*
import jakarta.persistence.EntityManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.support.JpaEntityInformation
import org.springframework.data.jpa.repository.support.SimpleJpaRepository
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.data.repository.findByIdOrNull
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@NoRepositoryBean
interface BaseRepository<T : BaseEntity> : JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    fun findByIdAndDeletedFalse(id: Long): T?
    fun trash(id: Long): T?
    fun trashList(ids: List<Long>): List<T?>
    fun findAllNotDeleted(): List<T>
    fun findAllNotDeleted(pageable: Pageable): Page<T>
}

class BaseRepositoryImpl<T : BaseEntity>(
    entityInformation: JpaEntityInformation<T, Long>, entityManager: EntityManager
) : SimpleJpaRepository<T, Long>(entityInformation, entityManager), BaseRepository<T> {

    val isNotDeletedSpecification = Specification<T> { root, _, cb ->
        cb.equal(root.get<Boolean>("deleted"), false)
    }

    override fun findByIdAndDeletedFalse(id: Long) = findByIdOrNull(id)?.run {
        if (deleted) null else this
    }

    @Transactional
    override fun trash(id: Long): T? = findByIdOrNull(id)?.run {
        deleted = true
        save(this)
    }

    override fun findAllNotDeleted(): List<T> = findAll(isNotDeletedSpecification)
    override fun findAllNotDeleted(pageable: Pageable): Page<T> = findAll(isNotDeletedSpecification, pageable)
    override fun trashList(ids: List<Long>): List<T?> = ids.map { trash(it) }
}

interface EmployeeRepository : BaseRepository<Employee> {
    fun existsEmployeesByPinfl(pinfl: String): Boolean

    @Query(
        """
        select u from Employee u
        where u.id != :id and u.pinfl = :pinfl
    """
    )
    fun checkPinflExistsForAnotherEmployee(id: Long, pinfl: String): Employee?
}

interface OrganizationRepository : BaseRepository<Organization> {
    @Query("select o from Organization o where o.parent.id = :parentId and o.deleted = false")
    fun findByParentId(parentId: Long): List<Organization>
}

interface RegionRepository : BaseRepository<Region>

interface CalculationTableRepository : BaseRepository<CalculationTable> {

    @Query(
        """
        select new com.example.earningscalculator.DTO.OvertimeEmployeeResponse(
            e.pinfl,
            sum(ct.amount),
            sum(ct.rate)
        )
        from CalculationTable ct
        join ct.employee e
        where ct.date between :startDate and :endDate
        and ct.deleted = false
        and e.deleted = false
        group by e.pinfl
        having sum(ct.rate) < sum(ct.amount)
    """
    )
    fun findOvertimeEmployees(startDate: LocalDate, endDate: LocalDate): List<OvertimeEmployeeResponse>

    @Query(
        """
        select new com.example.earningscalculator.DTO.PinflByRegionResponse(
            e.pinfl,
            r.id,
            r.name,
            cast(count(distinct o.id) as int),
            sum(ct.amount)
        )
        from CalculationTable ct
        join ct.employee e
        join ct.organization o
        join o.region r
        where ct.date between :startDate and :endDate
        and ct.deleted = false
        and e.deleted = false
        and o.deleted = false
        and r.deleted = false
        group by e.pinfl, r.id, r.name
    """
    )
    fun findPinflByRegion(startDate: LocalDate, endDate: LocalDate): List<PinflByRegionResponse>

    @Query(
        """
        select new com.example.earningscalculator.DTO.OrganizationEmployeeResponse(
            e.id,
            e.firstName,
            e.lastName,
            e.pinfl,
            e.hireDate,
            o.id,
            o.name,
            avg(ct.amount)
        )
        from CalculationTable ct
        join ct.employee e
        join ct.organization o
        where ct.date between :startDate and :endDate
        and ct.deleted = false
        and e.deleted = false
        and o.deleted = false
        and o.id in :organizationIds
        group by e.id, e.firstName, e.lastName, e.pinfl, e.hireDate, o.id, o.name
    """
    )
    fun findOrganizationEmployees(
        startDate: LocalDate, endDate: LocalDate, organizationIds: List<Long>
    ): List<OrganizationEmployeeResponse>

    @Query(
        """
        select new com.example.earningscalculator.DTO.SalaryVacationEmployeeResponse(
            e.id,
            e.firstName,
            e.lastName,
            e.pinfl,
            sum(case when ct.calculationType = 'SALARY' then ct.amount else 0 end),
            sum(case when ct.calculationType = 'VACATION' then ct.amount else 0 end)
        )
        from CalculationTable ct
        join ct.employee e
        where ct.date between :startDate and :endDate
        and ct.deleted = false
        and e.deleted = false
        and ct.calculationType in ('SALARY', 'VACATION')
        group by e.id, e.firstName, e.lastName, e.pinfl
        having sum(case when ct.calculationType = 'SALARY' then 1 else 0 end) > 0
        and sum(case when ct.calculationType = 'VACATION' then 1 else 0 end) > 0
    """
    )
    fun findSalaryVacationEmployees(startDate: LocalDate, endDate: LocalDate): List<SalaryVacationEmployeeResponse>
}