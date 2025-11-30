package com.example.earningscalculator.controller

import com.example.earningscalculator.DTO.*
import com.example.earningscalculator.service.*
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/employee")
class EmployeeController(private val employeeService: EmployeeService) {

    @PostMapping
    fun create(@RequestBody request: EmployeeCreateRequest) = employeeService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody request: EmployeeUpdateRequest) =
        employeeService.update(id, request)

    @GetMapping("/{id}")
    fun getOne(@PathVariable id: Long) = employeeService.getOne(id)

    @GetMapping
    fun getAll(pageable: Pageable) = employeeService.getAll(pageable)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) = employeeService.delete(id)
}

@RestController
@RequestMapping("/organization")
class OrganizationController(private val organizationService: OrganizationService) {

    @PostMapping
    fun create(@RequestBody request: OrganizationCreateRequest) =
        organizationService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody request: OrganizationUpdateRequest) =
        organizationService.update(id, request)

    @GetMapping("/{id}")
    fun getOne(@PathVariable id: Long) = organizationService.getOne(id)

    @GetMapping
    fun getAll(pageable: Pageable) = organizationService.getAll(pageable)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) = organizationService.delete(id)
}

@RestController
@RequestMapping("/region")
class RegionController(private val regionService: RegionService) {

    @PostMapping
    fun create(@RequestBody request: RegionCreateRequest) = regionService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody request: RegionUpdateRequest) =
        regionService.update(id, request)

    @GetMapping("/{id}")
    fun getOne(@PathVariable id: Long) = regionService.getOne(id)

    @GetMapping
    fun getAll(pageable: Pageable) = regionService.getAll(pageable)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) = regionService.delete(id)
}

@RestController
@RequestMapping("/calculation")
class CalculationTableController(private val calculationTableService: CalculationTableService) {

    @PostMapping
    fun create(@RequestBody request: CalculationTableCreateRequest) =
        calculationTableService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody request: CalculationTableUpdateRequest) =
        calculationTableService.update(id, request)

    @GetMapping("/{id}")
    fun getOne(@PathVariable id: Long) = calculationTableService.getOne(id)

    @GetMapping
    fun getAll(pageable: Pageable) = calculationTableService.getAll(pageable)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) = calculationTableService.delete(id)
}

@RestController
@RequestMapping("/calculate")
class ReportController(private val calculationService: CalculationService) {

    @GetMapping("/overtime")
    fun getOvertimeEmployees(@RequestParam month: String) = calculationService.getOvertimeEmployees(month)

    @GetMapping("/pinfl-by-region")
    fun getPinflByRegion(@RequestParam month: String) = calculationService.getPinflByRegion(month)

    @GetMapping("/organization-employees")
    fun getOrganizationEmployees(@RequestParam month: String, @RequestParam organizationId: Long) =
        calculationService.getOrganizationEmployees(month, organizationId)

    @GetMapping("/salary-vacation")
    fun getSalaryVacationEmployees(@RequestParam month: String) = calculationService.getSalaryVacationEmployees(month)
}