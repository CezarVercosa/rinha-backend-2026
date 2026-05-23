package dev.rinha.loader;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonToken;
import dev.rinha.dto.ReferenceData;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

public class ReferenceLoader {

    private static final int DIMENSIONS = 14;
    private static final int EXPECTED_TOTAL = 3_000_000;

    public static ReferenceData loadFromResource(String resourceName) {
        InputStream stream = ReferenceLoader.class
                .getClassLoader()
                .getResourceAsStream(resourceName);

        if (stream == null) {
            throw new IllegalStateException("Resource não encontrado: " + resourceName);
        }

        return load(stream);
    }

    public static ReferenceData load(InputStream inputStream) {
        byte[] vectors = new byte[EXPECTED_TOTAL * DIMENSIONS];
        boolean[] frauds = new boolean[EXPECTED_TOTAL];

        int count = 0;

        try (
                BufferedInputStream buffered = new BufferedInputStream(inputStream);
                GZIPInputStream gzip = new GZIPInputStream(buffered);
                var parser = new JsonFactory().createParser(gzip)
        ) {
            if (parser.nextToken() != JsonToken.START_ARRAY) {
                throw new IllegalStateException("references.json.gz precisa começar com array JSON");
            }

            while (parser.nextToken() == JsonToken.START_OBJECT) {
                int offset = count * DIMENSIONS;

                while (parser.nextToken() != JsonToken.END_OBJECT) {
                    String fieldName = parser.currentName();
                    parser.nextToken();

                    if ("vector".equals(fieldName)) {
                        for (int i = 0; i < DIMENSIONS; i++) {
                            parser.nextToken();
                            float value = parser.getFloatValue();
                            vectors[offset + i] = quantize(value);
                        }

                        parser.nextToken();

                    } else if ("label".equals(fieldName)) {
                        frauds[count] = "fraud".equals(parser.getText());

                    } else {
                        parser.skipChildren();
                    }
                }

                count++;
            }

            System.out.println("Loaded vectors: " + count);

            return new ReferenceData(vectors, frauds, count);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar references.json.gz", e);
        }
    }

    public static byte quantize(float value) {
        if (value < -1f) value = -1f;
        if (value > 1f) value = 1f;

        return (byte) Math.round(value * 127f);
    }
}