
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MacroPreProcessor {

    public String preprocess(String document) {
        if (document == null) {
            throw new NullPointerException("Input document cannot be null");
        }

        Map<String, String> macros = new HashMap<>();
        StringBuilder result = new StringBuilder();
        String[] lines = document.split("\\r?\\n");

        // First pass: collect all macros
        for (String line : lines) {
            // Collect macro
            if (line.startsWith("@macro")) {
                String[] parts = line.substring(6).trim().split("=", 2);
                if (parts.length == 2) {
                    String identifier = parts[0].trim();
                    String replacement = parts[1].trim();
                    macros.put(identifier, replacement);
                } else {
                    throw new IllegalArgumentException("Invalid macro definition");
                }
            } else {
                // Process lines and replace placeholders
                String processedLine = line;
                // Use pattern matching to find all placeholders
                Pattern pattern = Pattern.compile("\\{\\{(.*?)\\}\\}");
                Matcher matcher = pattern.matcher(processedLine);
                StringBuffer sb = new StringBuffer();

                while (matcher.find()) {
                    String identifier = matcher.group(1);
                    String replacement = macros.getOrDefault(identifier, matcher.group());
                    matcher.appendReplacement(sb, replacement);
                }
                matcher.appendTail(sb);
                result.append(sb.toString()).append("\n");
            }

        }

        // Remove the last newline character if the document had one
        if (result.length() > 0 && document.endsWith("\n")) {
            return result.toString();
        }
        return result.length() > 0 ? result.substring(0, result.length() - 1) : "";
    }
}
