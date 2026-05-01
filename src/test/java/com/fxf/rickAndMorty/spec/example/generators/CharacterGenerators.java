package com.fxf.rickAndMorty.spec.example.generators;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.providers.ArbitraryProvider;
import net.jqwik.api.providers.TypeUsage;
import net.jqwik.engine.providers.RegisteredArbitraryProviders;

import java.util.List;
import java.util.Set;

/**
 * Custom jqwik generators for Rick and Morty API testing.
 * Provides generators for Character IDs and Status values.
 */
public class CharacterGenerators {

    private static final List<String> VALID_STATUSES = List.of("Alive", "Dead", "unknown");

    /**
     * Generates positive character IDs (1 to 10000).
     * Rick and Morty API uses positive integers for character IDs.
     */
    public static Arbitrary<Integer> characterIds() {
        return Arbitraries.integers().between(1, 10000);
    }

    /**
     * Generates valid character status values.
     * Based on Rick and Morty API: "Alive", "Dead", "unknown"
     */
    public static Arbitrary<String> characterStatuses() {
        return Arbitraries.of(VALID_STATUSES);
    }

    /**
     * Generates invalid status values for negative testing.
     * Includes empty strings, null-like values, and unexpected statuses.
     */
    public static Arbitrary<String> invalidStatuses() {
        return Arbitraries.of("Deceased", "Alive-ish", "", " ", "UNKNOWN", "dead", "alive");
    }

    /**
     * Generates edge case IDs including boundary values.
     */
    public static Arbitrary<Integer> edgeCaseIds() {
        return Arbitraries.of(1, 2, 9999, 10000, Integer.MAX_VALUE);
    }

    /**
     * Generates negative IDs for validation testing.
     */
    public static Arbitrary<Integer> negativeIds() {
        return Arbitraries.integers().lessOrEqual(0);
    }
}
