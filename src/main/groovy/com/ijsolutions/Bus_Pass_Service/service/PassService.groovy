package com.ijsolutions.Bus_Pass_Service.service

import com.ijsolutions.Bus_Pass_Service.domain.Pass
import com.ijsolutions.Bus_Pass_Service.exception.NotFoundException
import com.ijsolutions.Bus_Pass_Service.model.CustomerResponse
import com.ijsolutions.Bus_Pass_Service.model.PassRequest
import com.ijsolutions.Bus_Pass_Service.model.PassResponse
import com.ijsolutions.Bus_Pass_Service.repository.PassRepository
import feign.FeignException
import groovy.util.logging.Slf4j
import org.springframework.beans.BeanUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

import java.time.Instant
import java.time.temporal.ChronoUnit

@Service
@Slf4j
class PassService {

    static final int PASS_VALIDITY_DAYS = 30

    @Autowired
    PassRepository passRepository

    @Autowired
    CustomerHttpService customerHttpService

    PassResponse createPass(PassRequest passRequest) {
        log.info 'createPass'
        CustomerResponse customerResponse = findCustomer(passRequest.customerId)
        log.info 'customerId={}', customerResponse.customerId

        Instant now = Instant.now()
        Pass pass = new Pass()
        pass.customerId = customerResponse.customerId
        pass.renewalDate = Date.from(now)
        pass.expireDate = Date.from(now.plus(PASS_VALIDITY_DAYS, ChronoUnit.DAYS))
        pass.status = 'ACTIVE'
        pass.passUid = UUID.randomUUID()
        convertToResp(passRepository.save(pass))
    }

    private CustomerResponse findCustomer(Long customerId) {
        try {
            customerHttpService.getByCustomerId(customerId).body
        } catch (FeignException.NotFound ignored) {
            throw new NotFoundException("customerId ${customerId} not found")
        }
    }

    private PassResponse convertToResp(Pass pass) {
        PassResponse passResponse = new PassResponse()
        BeanUtils.copyProperties(pass, passResponse, 'metaClass')
        passResponse
    }
}
