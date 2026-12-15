package com.UBM.BMW.domain;

import java.math.BigDecimal;

public record ListingSummary(Long id, String source, String sourceURL, String title, Integer modelYear, String chassisCode, String model, String engineCode, BigDecimal askingPrice, Integer mileage, String status, String vin)
{
}
