package com.UBM.BMW.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record Watchlist(Long id, String name, String chassisCode, String modelName, String engineCode, Integer yearFrom, Integer yearTo, BigDecimal maxPrice, Integer maxMileage, List<String> optionsOfInterest, boolean active, OffsetDateTime createdAt)
{
}
