package com.ijsolutions.Bus_Pass_Service.service

import com.ijsolutions.Bus_Pass_Service.domain.Pass
import com.ijsolutions.Bus_Pass_Service.model.CustomerResponse
import com.ijsolutions.Bus_Pass_Service.model.PassRequest
import com.ijsolutions.Bus_Pass_Service.model.PassResponse
import com.ijsolutions.Bus_Pass_Service.repository.PassRepository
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
        CustomerResponse customerResponse = customerHttpService.getByCustomerId(passRequest.customerId).getBody()
        log.info 'customerResponse={}', customerResponse
        PassResponse passResponse

        if(customerResponse.customerId) {
            Pass pass = new Pass()
            pass.customerId = customerResponse.customerId
            Instant now = Instant.now()
            pass.renewalDate = Date.from(now)
            pass.expireDate = Date.from(now.plus(PASS_VALIDITY_DAYS, ChronoUnit.DAYS))
            pass.status = 'ACTIVE'
            pass.passUid = UUID.randomUUID()
            Pass savedPass = passRepository.save(pass)
            passResponse = convertToResp(savedPass)
        }
        passResponse
    }

    private PassResponse convertToResp(Pass pass) {
        PassResponse passResponse = new PassResponse()
        BeanUtils.copyProperties(pass, passResponse, 'metaClass')
        passResponse
    }
}
