package com.kev.csv_service.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import com.kev.csv_service.exception.ColumnNotFoundException;
import com.kev.csv_service.exception.CsvNotFoundException;
import com.kev.csv_service.exception.CsvParsingException;
import com.kev.csv_service.service.CsvService;

@SpringBootTest
class CsvServiceTest {
    private CsvService csvService;
    private Path tempCsvFile;

    @BeforeEach
    void setUp() throws IOException {
        tempCsvFile = Files.createTempFile("test", ".csv");

        // CSV-Datei für testen
        String csvContent = "alpha,beta,gamma\nviolet,finden,noon\ntomate,sechs,grass\nwolf,soft,drive";
        Files.write(tempCsvFile, csvContent.getBytes());

        csvService = new CsvService();
        // Den Pfad über Reflexion oder einen Setter einfügen
        Resource testResource = new FileSystemResource(tempCsvFile.toFile());
        csvService.setCsvResource(testResource);
    }

    @Test
    void testReadCsvShouldReturnColumnBasedStructure() throws Exception {
        // Act
        final Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).containsKeys("alpha", "beta", "gamma");
        assertThat(result.get("alpha")).containsExactly("violet", "tomate", "wolf");
        assertThat(result.get("beta")).containsExactly("finden", "sechs", "soft");
        assertThat(result.get("gamma")).containsExactly("noon", "grass", "drive");
    }

    @Test
    void testReadCsvFileShouldReturnCsvResponseWithAllColumns() throws Exception {
        // Act
        Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).isNotEmpty();

        // Assert alpha
        assertThat(result.get("alpha"))
                .containsExactly("violet", "tomate", "wolf")
                .hasSize(3);

        // Assert beta
        assertThat(result.get("beta"))
                .containsExactly("finden", "sechs", "soft");

        // Assert gamma
        assertThat(result.get("gamma"))
                .containsExactly("noon", "grass", "drive");

        // Assert delimiter
        assertThat(csvService.getDetectedDelimiter()).isEqualTo(',');
    }

    @Test
    void testReadSingleColumnShouldReturnOnlyOneColumn() throws Exception {
        // Act
        Map<String, List<String>> response = csvService.readSingleColumn("alpha");

        // Assert
        assertThat(response).containsOnlyKeys("alpha");
        assertThat(response.get("alpha")).containsExactly("violet", "tomate", "wolf");
    }

    @Test
    void testReadSingleColumnColumnNotFoundShouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> csvService.readSingleColumn("lambda"))
                .isInstanceOf(ColumnNotFoundException.class)
                .hasMessageContaining("Column not found");
    }

    @Test
    void testReadCsvFileNotFoundShouldThrowException() {
        Resource nonExistingResource = new FileSystemResource("/file/notexists.csv");
        csvService.setCsvResource(nonExistingResource);

        // Act & Assert
        assertThatThrownBy(() -> csvService.readCsvFile())
                .isInstanceOf(CsvNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void testDetectSemicolonDelimiter() throws Exception {
        // Eine CSV-Datei mit „;“ als Trennzeichen erstellenO
        String csvWithSemicolon = "alpha;beta;gamma\nviolet;finden;noon";
        Files.write(tempCsvFile, csvWithSemicolon.getBytes());

        final Map<String, List<String>> result = csvService.readCsvFile();
        assertThat(result).isNotNull();
        assertThat(csvService.getDetectedDelimiter()).isEqualTo(';');
    }

    @Test
    void testReadCsvFileWithTabDelimiter() throws Exception {
        String csvWithTab = "alpha\tbeta\tgamma\nviolet\tfinden\tnoon\ntomate\tsechs\tgrass";
        Files.write(tempCsvFile, csvWithTab.getBytes());

        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).isNotNull();
        assertThat(String.valueOf(csvService.getDetectedDelimiter())).isEqualTo("\t");
    }

    @Test
    void testReadCsvFileEmptyFileShouldThrowCsvParsingException() throws IOException {
        Files.write(tempCsvFile, new byte[0]);
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act & Assert
        assertThatThrownBy(() -> csvService.readCsvFile())
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("empty");
    }
}
