package com.firstclub.membership.domain.vo;

import com.firstclub.membership.common.exception.ValidationException;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable half-open time interval {@code [start, end)}. Used to model a membership's active
 * period and the rolling activity window for tier evaluation. The {@code end} instant is the
 * expiry boundary: an instant exactly equal to {@code end} is considered expired.
 */
public final class DateRange {

    private final Instant start;
    private final Instant end;

    private DateRange(Instant start, Instant end) {
        this.start = start;
        this.end = end;
    }

    public static DateRange of(Instant start, Instant end) {
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");
        if (!end.isAfter(start)) {
            throw new ValidationException("DateRange end (" + end + ") must be after start (" + start + ")");
        }
        return new DateRange(start, end);
    }

    /** {@code true} if {@code instant} falls within {@code [start, end)}. */
    public boolean contains(Instant instant) {
        return !instant.isBefore(start) && instant.isBefore(end);
    }

    /** {@code true} once {@code now} has reached or passed the end boundary. */
    public boolean isExpiredAt(Instant now) {
        return !now.isBefore(end);
    }

    public long lengthInDays() {
        return Duration.between(start, end).toDays();
    }

    public Instant getStart() {
        return start;
    }

    public Instant getEnd() {
        return end;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DateRange)) {
            return false;
        }
        DateRange that = (DateRange) o;
        return start.equals(that.start) && end.equals(that.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return "[" + start + " .. " + end + ")";
    }
}
