package com.tripwarroom.ai.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.tripwarroom.ai.entity.TravelKnowledge;

@Service
public class TravelKnowledgeLoader {

    public List<TravelKnowledge> loadKnowledgeBase() {

        List<TravelKnowledge> knowledge = new ArrayList<>();

        ClassPathResource resource =
                new ClassPathResource("travel-data/destinations.txt");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        resource.getInputStream(),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }

                String[] values = line.split("\\|", 6);

                if (values.length != 6) {
                    continue;
                }

                boolean hasEmptyField = false;

                for (String value : values) {
                    if (value.isBlank()) {
                        hasEmptyField = true;
                        break;
                    }
                }

                if (hasEmptyField) {
                    continue;
                }

                knowledge.add(new TravelKnowledge(
                        values[0].trim(),
                        values[1].trim(),
                        values[2].trim(),
                        values[3].trim(),
                        values[4].trim(),
                        values[5].trim()
                ));
            }

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to load travel knowledge dataset",
                    exception
            );
        }

        return List.copyOf(knowledge);
    }
}
