package dev.rinha.dto;

public record FraudResponse(
        boolean approved,
        double fraud_score
) {}