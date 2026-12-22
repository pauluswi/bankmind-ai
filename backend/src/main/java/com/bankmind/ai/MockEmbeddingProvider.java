package com.bankmind.ai;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MockEmbeddingProvider implements EmbeddingProvider {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");
    private final int dimensions;

    public MockEmbeddingProvider(int dimensions) {
        if (dimensions < 32) {
            throw new IllegalArgumentException("Mock embedding dimensions must be at least 32.");
        }
        this.dimensions = dimensions;
    }

    @Override
    public float[] generateEmbedding(String text) {
        float[] vector = new float[dimensions];
        Matcher matcher = WORD.matcher(text.toLowerCase(Locale.ROOT));
        int tokenCount = 0;
        while (matcher.find()) {
            String token = matcher.group();
            int hash = token.hashCode();
            int index = Math.floorMod(hash, dimensions);
            float sign = (hash & 0x80000000) == 0 ? 1f : -1f;
            vector[index] += sign;
            tokenCount++;
        }
        if (tokenCount == 0) {
            return vector;
        }

        double norm = 0;
        for (float value : vector) {
            norm += value * value;
        }
        norm = Math.sqrt(norm);
        for (int index = 0; index < vector.length; index++) {
            vector[index] /= (float) norm;
        }
        return vector;
    }

    @Override
    public int getDimensions() {
        return dimensions;
    }

    @Override
    public String getProviderName() {
        return "MOCK_HASHING";
    }
}
