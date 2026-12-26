package com.kyc.gateway.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(value = PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CustomerPaymentData {

    private Long bill;
    private Long folio;
    private String channel;
    private Double amount;
    private String method;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String card;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String reference;
    private String status;
    private String date;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String office;
}
