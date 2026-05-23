package dev.rinha.controller;

import dev.rinha.dto.FraudRequest;
import dev.rinha.service.FraudService;
import io.javalin.Javalin;

public class FraudController {

    public static void register(Javalin app, FraudService fraudService) {
        app.get("/ready", ctx -> ctx.status(200).result("OK"));

        app.post("/fraud-score", ctx -> {
            FraudRequest request = ctx.bodyAsClass(FraudRequest.class);
            ctx.json(fraudService.calculate(request));
        });
    }
}