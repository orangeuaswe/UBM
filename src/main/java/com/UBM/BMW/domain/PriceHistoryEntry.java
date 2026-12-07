package com.UBM.BMW.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PriceHistoryEntry(Long id, Long listingId, BigDecimal price, OffsetDateTime observedAt) {
}
