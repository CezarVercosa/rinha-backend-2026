package dev.rinha.service;

import dev.rinha.dto.FraudRequest;

import java.time.DayOfWeek;
import java.time.OffsetDateTime;
import java.util.Map;

public class Vectorizer {

    private static final float MAX_AMOUNT = 10_000f;
    private static final float MAX_INSTALLMENTS = 12f;
    private static final float AMOUNT_VS_AVG_RATIO = 10f;
    private static final float MAX_MINUTES = 1440f;
    private static final float MAX_KM = 1000f;
    private static final float MAX_TX_COUNT_24H = 20f;
    private static final float MAX_MERCHANT_AVG_AMOUNT = 10_000f;

    private final Map<String, Float> mccRisk;

    public Vectorizer(Map<String, Float> mccRisk) {
        this.mccRisk = mccRisk;
    }

    public float[] toVector(FraudRequest request) {
        float[] vector = new float[14];

        var transaction = request.transaction();
        var customer = request.customer();
        var merchant = request.merchant();
        var terminal = request.terminal();
        var last = request.last_transaction();

        OffsetDateTime requestedAt = OffsetDateTime.parse(transaction.requested_at());

        vector[0] = clamp(transaction.amount() / MAX_AMOUNT);
        vector[1] = clamp(transaction.installments() / MAX_INSTALLMENTS);

        vector[2] = customer.avg_amount() <= 0
                ? 1f
                : clamp((transaction.amount() / customer.avg_amount()) / AMOUNT_VS_AVG_RATIO);

        vector[3] = requestedAt.getHour() / 23f;
        vector[4] = dayOfWeek(requestedAt.getDayOfWeek()) / 6f;

        if (last == null) {
            vector[5] = -1f;
            vector[6] = -1f;
        } else {
            vector[5] = clamp(last.minutes_since() / MAX_MINUTES);
            vector[6] = clamp(last.km_from_current() / MAX_KM);
        }

        vector[7] = clamp(terminal.km_from_home() / MAX_KM);
        vector[8] = clamp(customer.tx_count_24h() / MAX_TX_COUNT_24H);
        vector[9] = terminal.is_online() ? 1f : 0f;
        vector[10] = terminal.card_present() ? 1f : 0f;
        vector[11] = customer.known_merchants().contains(merchant.id()) ? 0f : 1f;
        vector[12] = mccRisk.getOrDefault(merchant.mcc(), 0.5f);
        vector[13] = clamp(merchant.avg_amount() / MAX_MERCHANT_AVG_AMOUNT);

        return vector;
    }

    private static float clamp(float value) {
        if (value < 0f) return 0f;
        if (value > 1f) return 1f;
        return value;
    }

    private static int dayOfWeek(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> 0;
            case TUESDAY -> 1;
            case WEDNESDAY -> 2;
            case THURSDAY -> 3;
            case FRIDAY -> 4;
            case SATURDAY -> 5;
            case SUNDAY -> 6;
        };
    }
}