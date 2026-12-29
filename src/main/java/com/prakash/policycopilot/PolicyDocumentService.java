package com.prakash.policycopilot;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class PolicyDocumentService {

    public record PolicySection(String heading, String content) {
    }

    private final List<PolicySection> sections = new ArrayList<>();

    @PostConstruct
    void loadPolicyDocument() throws IOException {
        ClassPathResource resource = new ClassPathResource("policy/travel-expense-policy.md");
        try (InputStream in = resource.getInputStream()) {
            String markdown = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String block : markdown.split("(?m)^##\\s+")) {
                String trimmed = block.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("# ")) {
                    continue;
                }
                int newline = trimmed.indexOf('\n');
                if (newline > 0) {
                    String heading = trimmed.substring(0, newline).trim();
                    String content = trimmed.substring(newline + 1).trim();
                    sections.add(new PolicySection(heading, content));
                }
            }
        }
    }

    public List<PolicySection> getAllSections() {
        return List.copyOf(sections);
    }

    public List<PolicySection> search(String query) {
        if (query == null || query.isBlank()) {
            return getAllSections();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return sections.stream()
                .filter(s -> s.heading().toLowerCase(Locale.ROOT).contains(needle)
                        || s.content().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }
}
