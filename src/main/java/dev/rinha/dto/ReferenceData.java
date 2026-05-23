package dev.rinha.dto;

public record ReferenceData(
        byte[] vectors,
        boolean[] frauds,
        int total
) {}