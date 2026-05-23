package dev.rinha.service;

import dev.rinha.dto.ReferenceData;
import dev.rinha.loader.ReferenceLoader;

public class KnnSearch {

    private static final int DIMENSIONS = 14;

    private final byte[] vectors;
    private final boolean[] frauds;
    private final int total;

    public KnnSearch(ReferenceData data) {
        this.vectors = data.vectors();
        this.frauds = data.frauds();
        this.total = data.total();
    }

    public double fraudScore(float[] input) {
        byte[] inputVector = new byte[DIMENSIONS];

        for (int i = 0; i < DIMENSIONS; i++) {
            inputVector[i] = ReferenceLoader.quantize(input[i]);
        }

        int[] bestDist = {
                Integer.MAX_VALUE,
                Integer.MAX_VALUE,
                Integer.MAX_VALUE,
                Integer.MAX_VALUE,
                Integer.MAX_VALUE
        };

        boolean[] bestFraud = new boolean[5];

        for (int i = 0; i < total; i++) {
            int offset = i * DIMENSIONS;
            int dist = 0;

            for (int j = 0; j < DIMENSIONS; j++) {
                int diff = inputVector[j] - vectors[offset + j];
                dist += diff * diff;
            }

            for (int pos = 0; pos < 5; pos++) {
                if (dist < bestDist[pos]) {
                    for (int k = 4; k > pos; k--) {
                        bestDist[k] = bestDist[k - 1];
                        bestFraud[k] = bestFraud[k - 1];
                    }

                    bestDist[pos] = dist;
                    bestFraud[pos] = frauds[i];
                    break;
                }
            }
        }

        int fraudCount = 0;

        for (boolean fraud : bestFraud) {
            if (fraud) fraudCount++;
        }

        return fraudCount / 5.0;
    }
}