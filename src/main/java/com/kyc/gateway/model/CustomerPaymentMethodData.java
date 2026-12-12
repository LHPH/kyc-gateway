package com.kyc.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(value = PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CustomerPaymentMethodData {

    private Long id;
    private Integer methodId;
    private String account;
    private Boolean directDebit;
    private Boolean authorize;
    private Boolean active;
}
