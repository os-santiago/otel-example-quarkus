package br.com.arquivolivre.otelquarkus;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DockerfileTest {

    private static final String BUILD_FROM =
            "FROM maven:3.9.16-eclipse-temurin-26-alpine@sha256:"
                    + "4c85d516dd8c7e50d49a403d604e565e0dbb09a790186fe3245725d313ae7cb9 AS build";

    private List<String> lines;

    @BeforeEach
    void setUp() throws IOException {
        lines = Files.readAllLines(Paths.get("Dockerfile"), StandardCharsets.UTF_8);
    }

    @Test
    void buildStageIsPinnedToMaven39ByDigest() {
        assertThat(lines).contains(BUILD_FROM);
    }

    @Test
    void floatingMavenTagIsNotReferenced() {
        assertThat(String.join("\n", lines)).doesNotContain("maven:3-eclipse-temurin-26-alpine");
    }

    @Test
    void runtimeStageIsUnchanged() {
        assertThat(lines).contains("FROM eclipse-temurin:25-jre-alpine AS runtime");
    }

    @Test
    void commentAboveBuildStageExplainsThePin() {
        int index = lines.indexOf(BUILD_FROM);
        assertThat(index).isGreaterThan(0);
        String comment = lines.get(index - 1);
        assertThat(comment).startsWith("#");
        assertThat(comment).contains("3.9.x", "3.10", "prefix filter", "repository.jboss.org");
    }
}
