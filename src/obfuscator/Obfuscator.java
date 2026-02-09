package obfuscator;   // se o NetBeans criou esse package

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Obfuscator {

    // Regex patterns for comments
    private static final String SINGLE_LINE_COMMENT = "//.*";
    private static final String MULTI_LINE_COMMENT =
            "/\\*[^*]*\\*+(?:[^/*][^*]*\\*+)*/";

    // Map to keep track of renamed variables
    private Map<String, String> variableMap = new HashMap<>();
    private int varCounter = 0;

    public void obfuscate(Path inputPath, Path outputPath) throws IOException {
        // Java 8 NÃO tem Files.readString
        String content = new String(Files.readAllBytes(inputPath), "UTF-8");

        // 1. Remove comentários
        content = content.replaceAll(MULTI_LINE_COMMENT, "");
        content = content.replaceAll(SINGLE_LINE_COMMENT, "");

        // 2. Renomeia variáveis simples
        String[] targets = {"myVar", "inputData", "result", "tempValue"};
        for (String target : targets) {
            if (content.contains(target)) {
                String replacement = "v" + (++varCounter);
                content = content.replaceAll("\\b" + target + "\\b", replacement);
            }
        }

        // 3. Remove espaços extras
        content = content.replaceAll("\\s+", " ").trim();

        // Java 8 também NÃO tem Files.writeString
        Files.write(outputPath, content.getBytes("UTF-8"));

        System.out.println("Obfuscation complete: " + outputPath.getFileName());
    }

    public static void main(String[] args) {
        Obfuscator engine = new Obfuscator();
        try {
            Path source = Paths.get("InputFile.java");
            Path target = Paths.get("ObfuscatedFile.java");
            engine.obfuscate(source, target);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
