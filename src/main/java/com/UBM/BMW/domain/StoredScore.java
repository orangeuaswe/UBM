package com.UBM.BMW.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record StoredScore(Long id, Long listingId, BigDecimal score, String breakdownJson, String flagsJson, OffsetDateTime computedAt)
{
}
