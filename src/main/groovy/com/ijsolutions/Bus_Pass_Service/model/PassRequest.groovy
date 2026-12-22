package com.ijsolutions.Bus_Pass_Service.model

import groovy.transform.EqualsAndHashCode
import groovy.transform.ToString
import jakarta.validation.constraints.NotNull

@EqualsAndHashCode
@ToString
class PassRequest {
    @NotNull
    Long customerId

}
