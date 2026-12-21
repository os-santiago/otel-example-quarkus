package br.com.arquivolivre.otelquarkus;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class DockerfilePinTest {

    private static final String BUILD_FROM =
            "FROM maven:3.9.16-eclipse-temurin-26-alpine"
                    + "@sha256:4c85d516dd8c7e50d49a403d604e565e0dbb09a790186fe3245725d313ae7cb9"
                    + " AS build";

    private static List<String> lines() throws Exception {
        return Files.readAllLines(Path.of("Dockerfile"));
    }

    @Test
    void buildStagePinnedByDigestWithComment() throws Exception {
        List<String> l = lines();
        int i = l.indexOf(BUILD_FROM);
        assertTrue(i > 0);
        String c = l.get(i - 1);
        assertTrue(c.startsWith("#"));
        assertTrue(c.contains("3.9.x"));
        assertTrue(c.contains("3.10"));
        assertTrue(c.contains("prefix filter"));
        assertTrue(c.contains("repository.jboss.org"));
    }

    @Test
    void noFloatingTagAndRuntimeUnchanged() throws Exception {
        List<String> l = lines();
        assertFalse(String.join("\n", l).contains("maven:3-eclipse-temurin-26-alpine"));
        assertTrue(l.contains("FROM eclipse-temurin:25-jre-alpine AS runtime"));
    }
}
