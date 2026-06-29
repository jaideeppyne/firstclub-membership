package com.firstclub.membership.api.dto.response;

import com.firstclub.membership.domain.event.DomainEvent;

import java.time.Instant;

public record MembershipEventResponse(Instant occurredAt, String type, String summary) {

    public static MembershipEventResponse of(DomainEvent event) {
        return new MembershipEventResponse(event.occurredAt(), event.type(), event.summary());
    }
}
