package dev.rinha;

import dev.rinha.controller.FraudController;
import dev.rinha.dto.ReferenceData;
import dev.rinha.loader.ReferenceLoader;
import dev.rinha.service.FraudService;
import dev.rinha.service.KnnSearch;
import dev.rinha.service.Vectorizer;
import io.javalin.Javalin;

import java.util.Map;

public class Main {

    public static void main(String[] args) {
        ReferenceData references = ReferenceLoader.loadFromResource("references.json.gz");

        Map<String, Float> mccRisk = Map.of(
                "5411", 0.2f,
                "7995", 0.9f
        );

        Vectorizer vectorizer = new Vectorizer(mccRisk);
        KnnSearch knnSearch = new KnnSearch(references);
        FraudService fraudService = new FraudService(knnSearch, vectorizer);

        Javalin app = Javalin.create();

        FraudController.register(app, fraudService);

        String portEnv = System.getenv().getOrDefault("SERVER_PORT", "8080");
        int port = Integer.parseInt(portEnv);

        app.start(port);
    }
}