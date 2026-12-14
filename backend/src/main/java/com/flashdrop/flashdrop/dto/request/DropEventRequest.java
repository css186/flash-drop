package com.flashdrop.flashdrop.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DropEventRequest {

    @NotNull
    private String name;

    @NotNull
    private Long commodityId;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal originalPrice;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal dropPrice;

    @NotNull
    @Min(0)
    @Max(1)
    private Integer status;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;

    @NotNull
    @Min(1)
    private Integer totalStock;

}
