package com.UBM.BMW.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Listing(Long id, String source, String sourceURL, Long vehicleId, String title, Integer modelYear, String modelText, String location, BigDecimal askingPrice, Integer mileage, String status, String notes, OffsetDateTime firstSeenAt, OffsetDateTime lastSeenAt)
{
}
