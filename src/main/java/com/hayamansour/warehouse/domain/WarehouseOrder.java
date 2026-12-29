package com.hayamansour.warehouse.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record WarehouseOrder(
    @NotBlank String id,
    @Positive int processingMinutes,
    @PositiveOrZero int dueInMinutes,
    @Positive int priorityWeight
) {}
