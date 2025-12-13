package es.comepiedras.retosprogramacion.sudoku.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Utilidad para convertir ficheros/formato "sudo" a una única línea de 81 caracteres
 * donde '-' se reemplaza por '0' y se eliminan separadores como '|' y líneas tipo
 * "------+-------+------".
 */
public final class SudoConverter {

    private SudoConverter() {}

    /**
     * Convierte el contenido textual de un fichero .sudo a una cadena de 81 caracteres.
     *
     * Reglas aplicadas:
     * - Se ignoran líneas vacías.
     * - Se descartan líneas compuestas únicamente por caracteres "-()+| " (se usan
     *   para separar visualmente el tablero).
     * - Se eliminan espacios y caracteres '|' de las líneas de datos.
     * - Se reemplazan '-' por '0'.
     * - Se concatena el resto de líneas en una sola cadena.
     *
     * @param text contenido completo del fichero
     * @return cadena resultante (normalmente 81 caracteres)
     * @throws IllegalArgumentException si la salida no tiene 81 caracteres
     */
    public static String convertSudoTextToLine(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder(81);

        String[] lines = text.split("\r?\n");
        for (String raw : lines) {
            if (raw == null) continue;
            String line = raw.trim();
            if (line.isEmpty()) continue;

            // Si la línea está compuesta solo por caracteres de separador, la ignoramos
            // Si contiene '+' es claramente una línea separadora (p. ej. "------+-------+------")
            if (line.contains("+")) continue;
            // Si NO tiene espacios y está compuesta solo por '-' y '|' también la consideramos separadora
            if (!line.contains(" ") && line.matches("^[-|]+$")) continue;

            // Eliminar pipes y espacios interiores
            String cleaned = line.replace("|", "").replaceAll("\\s+", "");
            // Reemplazar '-' por '0'
            cleaned = cleaned.replace('-', '0');

            sb.append(cleaned);
        }

        String result = sb.toString();
        // Validación básica: normalmente debe tener 81 caracteres
        if (result.length() != 81) {
            throw new IllegalArgumentException("Salida convertida no tiene 81 caracteres (tiene " + result.length() + "): '" + result + "'");
        }
        return result;
    }

    /**
     * Lee un fichero .sudo y devuelve la representación en una sola línea.
     *
     * @param path ruta del fichero .sudo
     * @return cadena de 81 caracteres con '0' en las celdas vacías
     * @throws IOException si falla la lectura
     * @throws IllegalArgumentException si la salida resultante no tiene 81 caracteres
     */
    public static String convertSudoFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        StringBuilder text = new StringBuilder(lines.size() * 10);
        for (String l : lines) {
            text.append(l).append('\n');
        }
        return convertSudoTextToLine(text.toString());
    }

    /**
     * Convierte una cadena de 81 dígitos (0-9) a un texto con formato .sudo.
     * - '0' se transforma a '-'
     * - Se insertan espacios entre números y barra vertical '|' separando bloques 3x3
     * - Se insertan líneas separadoras tipo "------+-------+------" entre bloques de filas
     *
     * @param line cadena de 81 caracteres (solo dígitos)
     * @return texto formateado con saltos de línea listo para guardar en un fichero .sudo
     */
    public static String convertLineToSudoText(String line) {
        if (line == null) throw new IllegalArgumentException("Linea nula");
        String s = line.replaceAll("\\s+", "");
        if (s.length() != 81) throw new IllegalArgumentException("La linea debe tener exactamente 81 caracteres");

        StringBuilder out = new StringBuilder(200);
        for (int r = 0; r < 9; r++) {
            // filas
            for (int c = 0; c < 9; c++) {
                char ch = s.charAt(r * 9 + c);
                if (!Character.isDigit(ch)) throw new IllegalArgumentException("Caracter no válido en la línea: " + ch);
                char display = (ch == '0') ? '-' : ch;
                out.append(display);
                if (c != 8) {
                    // espacio entre celdas
                    out.append(' ');
                }
                // barra separadora después de la 3ª y 6ª columna
                if (c == 2 || c == 5) out.append("| ");
            }
            out.append(System.lineSeparator());
            // línea separadora de bloques de filas
            if (r == 2 || r == 5) {
                out.append("------+-------+------");
                out.append(System.lineSeparator());
            }
        }
        return out.toString();
    }

    /**
     * Escribe en fichero la representación .sudo generada desde la línea de 81 caracteres.
     *
     * @param path ruta destino
     * @param line cadena de 81 caracteres
     * @throws IOException si falla la escritura
     */
    public static void convertLineToSudoFile(Path path, String line) throws IOException {
        String text = convertLineToSudoText(line);
        Files.writeString(path, text);
    }
}
