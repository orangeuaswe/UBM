package com.UBM.BMW.domain;

import java.time.OffsetDateTime;

public record Recall(Long id, Long vehicleId, String campaignNumber, String component, String summary, String remedyStatus, OffsetDateTime fetchedAt)
{
}
