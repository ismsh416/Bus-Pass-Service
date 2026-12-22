package com.ijsolutions.Bus_Pass_Service.service

import com.ijsolutions.Bus_Pass_Service.domain.Pass
import com.ijsolutions.Bus_Pass_Service.exception.NotFoundException
import com.ijsolutions.Bus_Pass_Service.model.CustomerResponse
import com.ijsolutions.Bus_Pass_Service.model.PassRequest
import com.ijsolutions.Bus_Pass_Service.repository.PassRepository
import feign.FeignException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.ResponseEntity

import java.time.Duration

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.mockito.ArgumentMatchers.any
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.never
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

class PassServiceTests {

    PassRepository passRepository
    CustomerHttpService customerHttpService
    PassService service

    @BeforeEach
    void setUp() {
        passRepository = mock(PassRepository)
        customerHttpService = mock(CustomerHttpService)
        service = new PassService(passRepository: passRepository, customerHttpService: customerHttpService)
        when(passRepository.save(any(Pass))).thenAnswer { it.getArgument(0) }
    }

    @Test
    void createPassLooksUpCustomerById() {
        when(customerHttpService.getByCustomerId(7L)).thenReturn(ResponseEntity.ok(new CustomerResponse(customerId: 7L)))

        def response = service.createPass(new PassRequest(customerId: 7L))

        assertEquals(7L, response.customerId)
        assertEquals('ACTIVE', response.status)
    }

    @Test
    void createPassExpiresAfterThirtyDays() {
        when(customerHttpService.getByCustomerId(7L)).thenReturn(ResponseEntity.ok(new CustomerResponse(customerId: 7L)))

        def response = service.createPass(new PassRequest(customerId: 7L))

        assertEquals(Duration.ofDays(30), Duration.between(response.renewalDate.toInstant(), response.expireDate.toInstant()))
    }

    @Test
    void createPassThrowsWhenCustomerIsMissing() {
        when(customerHttpService.getByCustomerId(99L)).thenThrow(mock(FeignException.NotFound))

        def ex = assertThrows(NotFoundException) { service.createPass(new PassRequest(customerId: 99L)) }

        assertEquals('customerId 99 not found', ex.message)
        verify(passRepository, never()).save(any(Pass))
    }
}
