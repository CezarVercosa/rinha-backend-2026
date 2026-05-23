package dev.rinha.service;

import dev.rinha.dto.FraudRequest;
import dev.rinha.dto.FraudResponse;

public class FraudService {

    private final KnnSearch knnSearch;
    private final Vectorizer vectorizer;

    public FraudService(KnnSearch knnSearch, Vectorizer vectorizer) {
        this.knnSearch = knnSearch;
        this.vectorizer = vectorizer;
    }

    public FraudResponse calculate(FraudRequest request) {
        float[] vector = vectorizer.toVector(request);

        double score = knnSearch.fraudScore(vector);

        return new FraudResponse(score < 0.6, score);
    }
}