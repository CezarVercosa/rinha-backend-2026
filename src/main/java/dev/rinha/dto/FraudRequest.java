package dev.rinha.dto;

import java.util.List;

public record FraudRequest(
        String id,
        Transaction transaction,
        Customer customer,
        Merchant merchant,
        Terminal terminal,
        LastTransaction last_transaction
) {
    public record Transaction(
            float amount,
            int installments,
            String requested_at
    ) {}

    public record Customer(
            float avg_amount,
            int tx_count_24h,
            List<String> known_merchants
    ) {}

    public record Merchant(
            String id,
            String mcc,
            float avg_amount
    ) {}

    public record Terminal(
            boolean is_online,
            boolean card_present,
            float km_from_home
    ) {}

    public record LastTransaction(
            float minutes_since,
            float km_from_current
    ) {}
}