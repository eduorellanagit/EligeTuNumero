package com.eligetunumero.web.creditpurchase.infrastructure.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ComprarCreditosDto (

        @NotBlank @Size(max = 20)
        String planId

) {}
