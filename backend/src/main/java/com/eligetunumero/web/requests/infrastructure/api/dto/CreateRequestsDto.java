package com.eligetunumero.web.requests.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.RequestsType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRequestsDto(

        @NotNull
        RequestsType requestsType,

        @NotBlank
        @Size(min = 10, max = 1000)
        String description

) {}
