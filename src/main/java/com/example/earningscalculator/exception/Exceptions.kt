package com.example.earningscalculator.exception

import com.example.earningscalculator.DTO.BaseMessage
import com.example.earningscalculator.enum.ErrorCodes
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.util.*

@ControllerAdvice
class GlobalExceptionHandler(
    private val errorMessageSource: ResourceBundleMessageSource,
) {
    @ExceptionHandler(ApplicationException::class)
    fun handleApplicationException(exception: ApplicationException): ResponseEntity<BaseMessage> {
        return ResponseEntity.badRequest().body(exception.getErrorMessage(errorMessageSource))
    }

    @ExceptionHandler(Throwable::class)
    fun handleOtherExceptions(exception: Throwable): ResponseEntity<BaseMessage> {
        exception.printStackTrace()
        return ResponseEntity.badRequest().body(
            BaseMessage(
                100, "Iltimos support bilan bog'laning"
            )
        )
    }
}

sealed class ApplicationException(message: String? = null) : RuntimeException(message) {
    abstract fun errorCode(): ErrorCodes
    protected open fun getErrorMessageArguments(): Array<Any>? = null
    fun getErrorMessage(errorMessageSource: ResourceBundleMessageSource): BaseMessage {
        return BaseMessage(
            errorCode().code, errorMessageSource.getMessage(
                errorCode().toString(), getErrorMessageArguments(), Locale(LocaleContextHolder.getLocale().language)
            )
        )
    }
}

class OrganizationNotFoundException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.ORGANIZATION_NOT_FOUND
}

class EmployeeWithThisPinflAlreadyExistsException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.EMPLOYEE_WITH_THIS_PINFL_ALREADY_EXISTS
}

class EmployeeNotFoundException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.EMPLOYEE_NOT_FOUND
}

class RegionNotFoundException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.REGION_NOT_FOUND
}

class CalculationTableNotFoundException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.CALCULATION_TABLE_NOT_FOUND
}

class NotValidFirstNameException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_FIRST_NAME
}

class NotValidLastNameException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_LAST_NAME
}

class NotValidPinflException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_PINFL
}

class NotValidHireDateException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_HIRE_DATE
}

class NotValidOrganizationIdException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_ORGANIZATION_ID
}

class NotValidNameException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_NAME
}

class NotValidRegionIdException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_REGION_ID
}

class NotValidParentIdException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_PARENT_ID
}

class NotValidAmountException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_AMOUNT
}

class NotValidRateException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_RATE
}

class NotValidDateException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_DATE
}

class NotValidCalculationTypeException : ApplicationException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.NOT_VALID_CALCULATION_TYPE
}