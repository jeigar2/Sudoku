package es.comepiedras.retosprogramacion.sudoku.util;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class SudoConverterTest {

    // Valor esperado resultante de convertir el ejemplo proporcionado
    private static final String EXPECTED_LINE = "005000360090004000800000000106300084000051027000000000902015700300000200000000000";

    @Test
    public void testConvertSudoTextToLine_validInput() {
        String sudoText = String.join("\n",
                "- - 5 | - - - | 3 6 -",
                "- 9 - | - - 4 | - - -",
                "8 - - | - - - | - - -",
                "------+-------+------",
                "1 - 6 | 3 - - | - 8 4",
                "- - - | - 5 1 | - 2 7",
                "- - - | - - - | - - -",
                "------+-------+------",
                "9 - 2 | - 1 5 | 7 - -",
                "3 - - | - - - | 2 - -",
                "- - - | - - - | - - -"
        );

        String line = SudoConverter.convertSudoTextToLine(sudoText);
        assertEquals(EXPECTED_LINE, line);
    }

    @Test
    public void testConvertLineToSudoText_roundTrip() {
        String sudoText = SudoConverter.convertLineToSudoText(EXPECTED_LINE);
        // Convertir de nuevo a línea y comprobar igualdad
        String round = SudoConverter.convertSudoTextToLine(sudoText);
        assertEquals(EXPECTED_LINE, round);
    }

    @Test
    public void testConvertSudoFile_and_convertLineToSudoFile() throws IOException {
        // Crear fichero temporal con el contenido formateado
        String formatted = SudoConverter.convertLineToSudoText(EXPECTED_LINE);
        Path tempFile = Files.createTempFile("test-sudo-", ".sudo");
        try {
            Files.writeString(tempFile, formatted);

            String readLine = SudoConverter.convertSudoFile(tempFile);
            assertEquals(EXPECTED_LINE, readLine);

            // Probar escritura desde línea a fichero
            Path outFile = Files.createTempFile("out-sudo-", ".sudo");
            SudoConverter.convertLineToSudoFile(outFile, EXPECTED_LINE);
            String outContent = Files.readString(outFile);
            assertEquals(formatted, outContent);

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    public void testConvertLineToSudoText_invalidLength() {
        String shortLine = "12345"; // muy corta
        assertThrows(IllegalArgumentException.class, () -> SudoConverter.convertLineToSudoText(shortLine));
    }
}

