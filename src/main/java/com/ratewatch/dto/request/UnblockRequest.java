package com.ratewatch.dto.request;

import com.ratewatch.domain.enums.ClientType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UnblockRequest(
    @NotBlank String clientKey,
    @NotNull  ClientType clientType
) {}
