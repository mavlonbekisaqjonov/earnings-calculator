package com.example.earningscalculator.entity

import com.example.earningscalculator.enum.CallculationType
import jakarta.persistence.*
import org.hibernate.annotations.ColumnDefault
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDate
import java.util.*

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
class BaseEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
    @CreatedDate @Temporal(TemporalType.TIMESTAMP) @Column(name = "created_date") var createdDate: Date? = null,
    @LastModifiedDate @Temporal(TemporalType.TIMESTAMP) @Column(name = "modified_date") var modifiedDate: Date? = null,
    @Column(nullable = false) @ColumnDefault(value = "false") var deleted: Boolean = false,
)

@Entity
@Table(name = "employee")
class Employee(
    @Column(nullable = false, name = "last_name") var firstName: String,
    @Column(nullable = false, name = "first_name") var lastName: String,
    @Column(nullable = false, unique = true) var pinfl: String,
    @Column(nullable = false, name = "hire_date") var hireDate: LocalDate,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(
        nullable = false, name = "organization_id"
    ) var organization: Organization
) : BaseEntity()

@Entity
@Table(name = "organization")
class Organization(
    @Column(nullable = false) var name: String,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "region_id") var region: Region,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "parent") var parent: Organization? = null
) : BaseEntity()

@Entity
@Table(name = "region")
class Region(
    @Column(nullable = false) var name: String
) : BaseEntity()

@Entity
@Table(name = "calculation_table")
class CalculationTable(
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "employee_id") var employee: Employee,
    @Column(nullable = false) var amount: Double,
    @Column(nullable = false) var rate: Double,
    @Column(nullable = false) var date: LocalDate,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "organization_id") var organization: Organization,
    @Column(
        nullable = false, name = "calculation_type"
    ) @Enumerated(EnumType.STRING) var calculationType: CallculationType
) : BaseEntity()