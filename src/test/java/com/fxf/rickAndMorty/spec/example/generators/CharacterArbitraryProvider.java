package com.fxf.rickAndMorty.spec.example.generators;

import net.jqwik.api.Arbitrary;
import net.jqwik.api.providers.ArbitraryProvider;
import net.jqwik.api.providers.TypeUsage;

import java.util.Arrays;
import java.util.Set;

/**
 * jqwik ArbitraryProvider for Character domain objects.
 * Registers custom generators for use in property-based tests.
 */
public class CharacterArbitraryProvider implements ArbitraryProvider {

    @Override
    public boolean canProvideFor(TypeUsage targetType) {
        return targetType.isOfType(Integer.class) || targetType.isOfType(String.class);
    }

    @Override
    public Set<Arbitrary<?>> provideFor(TypeUsage targetType, SubtypeProvider subtypeProvider) {
        if (targetType.isOfType(Integer.class)) {
            return Set.of(
                CharacterGenerators.characterIds(),
                CharacterGenerators.edgeCaseIds(),
                CharacterGenerators.negativeIds()
            );
        } else if (targetType.isOfType(String.class)) {
            return Set.of(
                CharacterGenerators.characterStatuses(),
                CharacterGenerators.invalidStatuses()
            );
        }
        return Set.of();
    }

    @Override
    public int priority() {
        return 10; // Higher than default priority
    }
}
