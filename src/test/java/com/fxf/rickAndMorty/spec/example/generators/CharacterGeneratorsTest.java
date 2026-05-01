package com.fxf.rickAndMorty.spec.example.generators;

import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Example;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for CharacterGenerators to ensure they produce valid values.
 */
class CharacterGeneratorsTest {

    @Property
    void characterIdsShouldBePositive(@ForAll("characterIds") int id) {
        assertThat(id).isPositive();
        assertThat(id).isBetween(1, 10000);
    }

    @Property
    void characterStatusesShouldBeValid(@ForAll("characterStatuses") String status) {
        assertThat(status).isIn("Alive", "Dead", "unknown");
    }

    @Property
    void invalidStatusesShouldNotBeValid(@ForAll("invalidStatuses") String status) {
        assertThat(status).isNotIn("Alive", "Dead", "unknown");
    }

    @Property
    void edgeCaseIdsShouldBeBoundaryValues(@ForAll("edgeCaseIds") int id) {
        assertThat(id).isIn(1, 2, 9999, 10000, Integer.MAX_VALUE);
    }

    @Property
    void negativeIdsShouldBeNonPositive(@ForAll("negativeIds") int id) {
        assertThat(id).isLessThanOrEqualTo(0);
    }

    @Example
    void characterIdsGeneratorShouldExist() {
        // Verify the generator can be accessed
        var generator = CharacterGenerators.characterIds();
        assertThat(generator).isNotNull();
    }

    @Example
    void characterStatusesGeneratorShouldExist() {
        // Verify the generator can be accessed
        var generator = CharacterGenerators.characterStatuses();
        assertThat(generator).isNotNull();
    }

    // Provide methods for named generators
    @Provide
    Arbitrary<Integer> characterIds() {
        return CharacterGenerators.characterIds();
    }

    @Provide
    Arbitrary<String> characterStatuses() {
        return CharacterGenerators.characterStatuses();
    }

    @Provide
    Arbitrary<String> invalidStatuses() {
        return CharacterGenerators.invalidStatuses();
    }

    @Provide
    Arbitrary<Integer> edgeCaseIds() {
        return CharacterGenerators.edgeCaseIds();
    }

    @Provide
    Arbitrary<Integer> negativeIds() {
        return CharacterGenerators.negativeIds();
    }
}
