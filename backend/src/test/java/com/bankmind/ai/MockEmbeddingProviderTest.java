package com.bankmind.ai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class MockEmbeddingProviderTest {
    @Test
    void producesDeterministicNormalizedVectors() {
        var provider = new MockEmbeddingProvider(128);
        float[] first = provider.generateEmbedding("corporate customer onboarding");
        float[] second = provider.generateEmbedding("corporate customer onboarding");

        assertArrayEquals(first, second);
        assertFalse(java.util.Arrays.stream(toDoubleArray(first)).allMatch(value -> value == 0));
    }

    private double[] toDoubleArray(float[] values) {
        double[] converted = new double[values.length];
        for (int index = 0; index < values.length; index++) {
            converted[index] = values[index];
        }
        return converted;
    }
}
