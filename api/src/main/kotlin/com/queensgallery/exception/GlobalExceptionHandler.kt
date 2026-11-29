package com.queensgallery.exception

import com.queensgallery.model.response.BaseResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

private val logger = KotlinLogging.logger {}

/** Every error is HTTP 200 with BaseResponse(responseCode, responseMessage). */
@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(UnauthorizedAccessException::class)
    fun handleUnauthorized(ex: UnauthorizedAccessException) =
        response("107", ex.message ?: "Access denied")

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: BadRequestException) =
        response("106", ex.message ?: "Bad request")

    /** A failed @Valid: the field messages. */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException) =
        response("106", ex.bindingResult.allErrors.joinToString(", ") { it.defaultMessage.orEmpty() })

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(ex: HttpMessageNotReadableException) =
        response("106", "The request body is missing or malformed.")

    @ExceptionHandler(UnableToLocateRecordException::class)
    fun handleNotFound(ex: UnableToLocateRecordException) =
        response("25", ex.message ?: "Unable to locate record")

    @ExceptionHandler(AccessNotAllowedException::class)
    fun handleAccessNotAllowed(ex: AccessNotAllowedException) =
        response("107", ex.message ?: "Access denied")

    @ExceptionHandler(InvalidOtpException::class, OtpExpiredException::class)
    fun handleOtp(ex: Exception) =
        response("112", ex.message ?: "Invalid or expired OTP")

    @ExceptionHandler(IncorrectPasswordException::class)
    fun handleIncorrectPassword(ex: IncorrectPasswordException) =
        response("86", ex.message ?: "Invalid credential")

    @ExceptionHandler(ApiErrorException::class)
    fun handleApiError(ex: ApiErrorException) =
        response("22", ex.message ?: "Something went wrong")

    @ExceptionHandler(NotSufficientFundsException::class)
    fun handleInsufficientFunds(ex: NotSufficientFundsException) =
        response("51", ex.message ?: "Not sufficient funds")

    @ExceptionHandler(DuplicateTransactionException::class)
    fun handleDuplicate(ex: DuplicateTransactionException) =
        response("26", ex.message ?: "Duplicate record")

    @ExceptionHandler(RecordAlreadyExistException::class)
    fun handleRecordExists(ex: RecordAlreadyExistException) =
        response("117", ex.message ?: "Record already exists")

    @ExceptionHandler(SuspectedMalfunction::class)
    fun handleMalfunction(ex: SuspectedMalfunction) =
        response("22", ex.message ?: "Something went wrong")

    @ExceptionHandler(UnrecognisedDeviceException::class)
    fun handleUnrecognisedDevice(ex: UnrecognisedDeviceException) =
        response("43", ex.message ?: "Unrecognised device detected.")

    @ExceptionHandler(RateLimitExceededException::class)
    fun handleRateLimit(ex: RateLimitExceededException) =
        response("429", ex.message ?: "Too many requests. Please try again later.")

    @ExceptionHandler(IdentityMismatchException::class)
    fun handleIdentityMismatch(ex: IdentityMismatchException) =
        response("118", ex.message ?: "Identity verification mismatch.")

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<BaseResponse> {
        logger.error(ex) { "Unhandled exception: ${ex.javaClass.simpleName}" }
        return response("22", "Something went wrong")
    }

    private fun response(code: String, message: String): ResponseEntity<BaseResponse> {
        logger.info { "[EXCEPTION_RESPONSE:::::][responseCode=$code, responseMessage=$message]" }
        return ResponseEntity
            .status(HttpStatus.OK)
            .contentType(MediaType.APPLICATION_JSON)
            .body(BaseResponse(responseCode = code, responseMessage = message))
    }
}
