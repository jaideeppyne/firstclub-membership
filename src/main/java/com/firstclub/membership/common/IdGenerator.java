package com.firstclub.membership.common;

/** Abstraction for minting unique identifiers, so the strategy (sequence, UUID, ...) can vary. */
public interface IdGenerator {
    String nextId(String prefix);
}
