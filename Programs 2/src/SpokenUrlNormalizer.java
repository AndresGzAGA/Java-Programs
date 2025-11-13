import java.util.*;

public class SpokenUrlNormalizer {

    public String normalize(String phrase) {
        if (phrase == null){
            throw new NullPointerException("phrase cannot be null");
        }

        // Normalize whitespace and convert to lowercase
        phrase = phrase.toLowerCase().trim().replaceAll("\\s+", " ");

        // Split phrase into words
        String[] words = phrase.split(" ");

        // Replace special words with symbols
        StringBuilder urlBuilder = new StringBuilder();
        for (String word : words) {
            switch (word) {
                case "dot":
                    urlBuilder.append('.');
                    break;
                case "slash":
                    urlBuilder.append('/');
                    break;
                case "colon":
                    urlBuilder.append(':');
                    break;
                default:
                    urlBuilder.append(word);
                    break;
            }
        }

        String potentialUrl = urlBuilder.toString();

        // Find the earliest valid scheme separator
        int schemeEnd = findEarliestValidSchemeSeparator(potentialUrl);

        // Split into scheme and rest
        String scheme = potentialUrl.substring(0, schemeEnd);
        String rest = potentialUrl.substring(schemeEnd);

        // Handle leading slashes to ensure non-empty host
        rest = handleLeadingSlashes(rest);

        // Replace any additional scheme separators with a valid query
        rest = rest.replace("://", ":/slash");

        // Reconstruct URL
        String finalUrl = scheme + rest;

        // Validate final URL
        validateUrl(finalUrl);

        return finalUrl;
    }

    private int findEarliestValidSchemeSeparator(String url) {
        int pos = url.indexOf("://");

        if (pos == -1) {
            throw new IllegalArgumentException("Missing scheme separator");
        }
        return pos+3;
    }

    private boolean isValidScheme(String scheme) {
        return scheme.matches("[a-z]+");
    }

    private String handleLeadingSlashes(String rest) {
        // Count leading slashes
        int slashCount = 0;
        while (slashCount < rest.length() && rest.charAt(slashCount) == '/') {
            slashCount++;
        }

        // If all slashes, convert first one to letters
        if (slashCount == rest.length()) {
            return "slash" + "/".repeat(slashCount - 1);
        }

        // If more than one leading slash, convert all but one to letters
        if (slashCount > 1) {
            return "slash".repeat(slashCount - 1) + "/" + rest.substring(slashCount);
        }

        return rest;
    }

    private void validateUrl(String url) {
        // Ensure there's exactly one :// separator
        int schemeEnd = url.indexOf("://");

        if (schemeEnd == -1) {
            throw new IllegalArgumentException("Missing scheme separator");
        }

        // Ensure host is non-empty
        String host = url.substring(schemeEnd + 3);
        if (host.isEmpty()) {
            throw new IllegalArgumentException("Host cannot be empty");
        }

        // Ensure only one scheme separator
        if (url.indexOf("://", schemeEnd + 3) != -1) {
            throw new IllegalArgumentException("Multiple scheme separators");
        }

        // Ensure valid characters
        if (!url.matches("[a-z0-9.:/]+")) {
            throw new IllegalArgumentException("Invalid characters in URL");
        }
    }
}
