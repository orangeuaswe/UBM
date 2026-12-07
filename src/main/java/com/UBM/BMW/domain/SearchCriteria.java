package com.UBM.BMW.domain;

import java.math.BigDecimal;
import java.util.List;

public record SearchCriteria(String chassis, Integer yearFrom, Integer yearTo, String engine, String model, BigDecimal minPrice, BigDecimal maxPrice, Integer maxMileage, List<String> options, String status, int limit, int offset)
{
    public SearchCriteria
    {
        options = options == null ? List.of() : List.copyOf(options);
        status = status == null ? "ACTIVE" : status;
        limit = limit <= 0 ? 50 : Math.min(limit, 200);
        offset = Math.max(offset,0);
    }
}
