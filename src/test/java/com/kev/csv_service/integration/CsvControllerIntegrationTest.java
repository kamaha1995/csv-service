package com.kev.csv_service.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.ResourceUtils;

@SpringBootTest
@AutoConfigureMockMvc // MockMvc automatisch konfigurieren
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CsvControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Value("${app.primary-input.path}")
    private String csvPath;

    private Path csvFilePath;

    @BeforeAll
    void setup() throws Exception {
        // Den Pfad in einen Path umwandeln
        // csvFilePath = Paths.get(csvPath);
        csvFilePath = Paths.get(ResourceUtils.getURL(csvPath).toURI());
        // Den übergeordneten Ordner erstellen, falls er noch nicht existiert
        Path parentDir = csvFilePath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }

        // Die CSV-Datei schreiben
        String csvContent = "alpha,beta,gamma\nviolet,finden,noon\ntomate,sechs,grass\nwolf,soft,drive";
        Files.write(csvFilePath, csvContent.getBytes());

        System.out.println("CSV-Datei erstellt: " + csvFilePath.toAbsolutePath());
        System.out.println("Die Datei ist vorhanden: " + Files.exists(csvFilePath));
    }

    @AfterAll
    void cleanup() throws IOException {
        // Nach den Tests aufräumen
        if (csvFilePath != null && Files.exists(csvFilePath)) {
            Files.delete(csvFilePath);
        }
    }

    @Test
    void testGetAllColumnsShouldReturnJson() throws Exception {
        // MockMvc simuliert eine HTTP-Anfrage
        mockMvc.perform(get("/api/csv"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alpha").isArray())
                .andExpect(jsonPath("$.alpha[0]").value("violet"))
                .andExpect(jsonPath("$.alpha[1]").value("tomate"))
                .andExpect(jsonPath("$.alpha[2]").value("wolf"))
                .andExpect(jsonPath("$.beta[0]").value("finden"))
                .andExpect(jsonPath("$.gamma[0]").value("noon"));
    }

    @Test
    void testGetSingleColumnShouldReturnOnlyThatColumn() throws Exception {
        mockMvc.perform(get("/api/csv/alpha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alpha").isArray())
                .andExpect(jsonPath("$.alpha[0]").value("violet"))
                .andExpect(jsonPath("$.beta").doesNotExist());
    }

    @Test
    void testGetSingleColumnNotFoundShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/csv/lambda"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Column not found: lambda"));
    }

    @Test
    void testGetSingleColumnColumnNotFoundShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/csv/lambda"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Column not found: lambda"))
                .andExpect(jsonPath("$.path").value("lambda"));
    }
}
