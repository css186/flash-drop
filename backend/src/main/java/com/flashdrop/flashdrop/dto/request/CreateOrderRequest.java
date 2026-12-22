package com.flashdrop.flashdrop.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderRequest {

    @NotNull
    Long userId;

    @NotNull
    Long eventId;

    @NotNull
    @Min(1)
    @Max(100)
    Integer quantity;

}
