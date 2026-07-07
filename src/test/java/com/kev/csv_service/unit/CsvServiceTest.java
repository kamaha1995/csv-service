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

        // Standard CSV-Datei für Tests
        String csvContent = "alpha,beta,gamma\nviolet,finden,noon\ntomate,sechs,grass\nwolf,soft,drive";
        Files.write(tempCsvFile, csvContent.getBytes());

        csvService = new CsvService();
        Resource testResource = new FileSystemResource(tempCsvFile.toFile());
        csvService.setCsvResource(testResource);
    }

    @Test
    void testReadCsvShouldReturnColumnBasedStructure() throws IOException {
        // Act
        final Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).containsKeys("alpha", "beta", "gamma");
        assertThat(result.get("alpha")).containsExactly("violet", "tomate", "wolf");
        assertThat(result.get("beta")).containsExactly("finden", "sechs", "soft");
        assertThat(result.get("gamma")).containsExactly("noon", "grass", "drive");
    }

    @Test
    void testReadCsvFileShouldReturnCsvResponseWithAllColumns() throws IOException {
        // Act
        Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).isNotEmpty();

        assertThat(result.get("alpha"))
                .containsExactly("violet", "tomate", "wolf")
                .hasSize(3);

        assertThat(result.get("beta"))
                .containsExactly("finden", "sechs", "soft");

        assertThat(result.get("gamma"))
                .containsExactly("noon", "grass", "drive");

        assertThat(csvService.getDetectedDelimiter()).isEqualTo(',');
    }

    @Test
    void testReadSingleColumnShouldReturnOnlyOneColumn() throws IOException {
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
        // Arrange
        Resource nonExistingResource = new FileSystemResource("/file/notexists.csv");
        csvService.setCsvResource(nonExistingResource);

        // Act & Assert
        assertThatThrownBy(() -> csvService.readCsvFile())
                .isInstanceOf(CsvNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void testDetectSemicolonDelimiter() throws IOException {
        // CSV-Datei mit „;“ als Trennzeichen
        String csvWithSemicolon = "alpha;beta;gamma\nviolet;finden;noon";
        Files.write(tempCsvFile, csvWithSemicolon.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        final Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).isNotNull();
        assertThat(csvService.getDetectedDelimiter()).isEqualTo(';');
        assertThat(result.get("alpha")).containsExactly("violet");
    }

    @Test
    void testDetectTabDelimiter() throws IOException {
        // CSV-Datei mit Tab als Trennzeichen
        String csvWithTab = "alpha\tbeta\tgamma\nviolet\tfinden\tnoon\ntomate\tsechs\tgrass";
        Files.write(tempCsvFile, csvWithTab.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).isNotNull();
        assertThat(csvService.getDetectedDelimiter()).isEqualTo('\t');
        assertThat(result.get("alpha")).containsExactly("violet", "tomate");
    }

    @Test
    void testDetectPipeDelimiter() throws IOException {
        // CSV-Datei mit | als Trennzeichen
        String csvWithPipe = "alpha|beta|gamma\nviolet|finden|noon\ntomate|sechs|grass";
        Files.write(tempCsvFile, csvWithPipe.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).isNotNull();
        assertThat(csvService.getDetectedDelimiter()).isEqualTo('|');
        assertThat(result.get("alpha")).containsExactly("violet", "tomate");
    }

    @Test
    void testDetectDelimiterShouldChooseMostFrequent() throws IOException {
        // CSV-Datei mit gemischten Trennzeichen
        // ; erscheint 2x, , erscheint 1x → ; sollte gewählt werden
        String csvMixed = "alpha;beta,gamma;delta\nviolet;finden,noon;test";
        Files.write(tempCsvFile, csvMixed.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        csvService.readCsvFile();

        // Assert
        assertThat(csvService.getDetectedDelimiter()).isEqualTo(';');
    }

    @Test
    void testDetectDelimiterWithMixedDelimitersAndTieShouldPreferSemicolon() throws IOException {
        // ; und , erscheinen gleich oft → ; sollte bevorzugt werden
        String csvMixed = "alpha;beta,gamma\nviolet;finden,noon";
        Files.write(tempCsvFile, csvMixed.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        csvService.readCsvFile();

        // Assert
        assertThat(csvService.getDetectedDelimiter()).isEqualTo(';');
    }

    @Test
    void testDetectDelimiterWithOnlyCommaShouldReturnComma() throws IOException {
        String csvWithComma = "alpha,beta,gamma\nviolet,finden,noon";
        Files.write(tempCsvFile, csvWithComma.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        csvService.readCsvFile();

        // Assert
        assertThat(csvService.getDetectedDelimiter()).isEqualTo(',');
    }

    @Test
    void testReadCsvFileEmptyFileShouldThrowCsvParsingException() throws IOException {
        // Arrange
        Files.write(tempCsvFile, new byte[0]);
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act & Assert
        assertThatThrownBy(() -> csvService.readCsvFile())
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void testReadCsvFileFileWithOnlyHeadersShouldReturnEmptyValues() throws IOException {
        // Arrange - CSV mit nur Kopfzeile
        String csvWithOnlyHeaders = "alpha,beta,gamma";
        Files.write(tempCsvFile, csvWithOnlyHeaders.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result).containsKeys("alpha", "beta", "gamma");
        assertThat(result.get("alpha")).isEmpty();
        assertThat(result.get("beta")).isEmpty();
        assertThat(result.get("gamma")).isEmpty();
    }

    @Test
    void testReadCsvFileWithMixedEmptyValues() throws IOException {
        // Arrange - CSV mit leeren Werten
        String csvWithEmpty = "alpha,beta,gamma\nviolet,,noon\ntomate,sechs,";
        Files.write(tempCsvFile, csvWithEmpty.getBytes());
        csvService.setCsvResource(new FileSystemResource(tempCsvFile.toFile()));

        // Act
        Map<String, List<String>> result = csvService.readCsvFile();

        // Assert
        assertThat(result.get("alpha")).containsExactly("violet", "tomate");
        assertThat(result.get("beta")).containsExactly("", "sechs");
        assertThat(result.get("gamma")).containsExactly("noon", "");
    }
}