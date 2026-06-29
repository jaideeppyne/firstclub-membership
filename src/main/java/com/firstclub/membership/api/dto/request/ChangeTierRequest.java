package com.firstclub.membership.api.dto.request;

import com.firstclub.membership.domain.enums.TierLevel;
import jakarta.validation.constraints.NotNull;

/** Request body to upgrade or downgrade to a target tier. */
public record ChangeTierRequest(@NotNull TierLevel tier) {
}
