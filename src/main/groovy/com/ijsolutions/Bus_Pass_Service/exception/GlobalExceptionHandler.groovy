package com.ijsolutions.Bus_Pass_Service.exception

import feign.FeignException
import groovy.util.logging.Slf4j
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@Slf4j
@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException)
    ResponseEntity<Map> handleNotFound(NotFoundException ex, HttpServletRequest request) {
        buildResponse(HttpStatus.NOT_FOUND, ex.message, request)
    }

    @ExceptionHandler(FeignException)
    ResponseEntity<Map> handleCustomerServiceError(FeignException ex, HttpServletRequest request) {
        log.error('Customer-Service call failed', ex)
        buildResponse(HttpStatus.BAD_GATEWAY, 'Customer-Service is unavailable', request)
    }

    private static ResponseEntity<Map> buildResponse(HttpStatus status, String message, HttpServletRequest request) {
        Map<String, Object> errorBody = [
                timestamp: new Date(),
                status   : status.value(),
                error    : status.reasonPhrase,
                message  : message,
                path     : request.requestURI
        ]
        new ResponseEntity<Map>(errorBody, status)
    }
}
