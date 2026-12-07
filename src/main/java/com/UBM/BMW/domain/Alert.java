package com.UBM.BMW.domain;


import java.time.OffsetDateTime;

public record Alert(Long id, Long watchlistId, Long listingId, String rule, String status, String detail, OffsetDateTime createdAt, OffsetDateTime sentAt)
{
}
