import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class SpokenUrlNormalizerTest {

    private int countOccurrences(String haystack, String needle) {
        int count = 0;
        int idx = 0;
        while ((idx = haystack.indexOf(needle, idx)) != -1) {
            count++;
            idx += needle.length();
        }
        return count;
    }

    private boolean containsOnlyAllowedChars(String s) {
        return s.matches("^[a-z.:/]+$");
    }

    @Test
    public void test_basic_http_example_com() {
        // Basic spoken URL with one dot in the host.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash example dot com";
        String expected = "http://example.com";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Failed to reconstruct basic URL from phrase: " + input);
    }

    @Test
    public void test_https_uppercase_phrase_handling() {
        // Verifies lowercasing and reconstruction with https scheme.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "HTTPS COLON SLASH SLASH EXAMPLE DOT COM";
        String expected = "https://example.com";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Uppercase input should normalize to lowercase with proper punctuation.");
    }

    @Test
    public void test_path_segments_and_extension() {
        // Spoken URL with path segments and a dot in the filename/extension.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash example dot com slash foo slash bar dot baz";
        String expected = "http://example.com/foo/bar.baz";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Failed to normalize URL with path segments and dot in filename.");
    }

    @Test
    public void test_minimal_single_char_scheme_and_host() {
        // Minimal valid URL with single character scheme and host.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "a colon slash slash b";
        String expected = "a://b";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Failed to build minimal URL from single-letter scheme and host.");
    }

    @Test
    public void test_avoid_second_scheme_separator_and_lexicographic_tie_break() {
        // Contains a second 'colon slash slash' sequence after the host.
        // Must avoid creating a second '://'; among minimal-length valid reconstructions,
        // the lexicographically smallest should be chosen for that segment.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash example dot com colon slash slash path";
        String expected = "http://example.com:/slashpath"; // minimal valid and lexicographically smallest among length-7 variants
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Failed to avoid second scheme separator with lexicographically smallest minimal reconstruction.");
    }

    @Test
    public void test_double_dot_in_host_minimized() {
        // Two 'dot' words should minimize to two '.' characters in the host.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash example dot dot com";
        String expected = "http://example..com";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Failed to minimize multiple 'dot' tokens within the host to '.' characters.");
    }

    @Test
    public void test_mixed_punctuation_in_path() {
        // Mix of 'slash', 'dot', and 'colon' inside the path portion should prefer punctuation for minimal length.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "ftp colon slash slash host slash dot slash colon slash file";
        String expected = "ftp://host/./:/file";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Failed to minimize mixed punctuation tokens within the path.");
    }

    @Test
    public void test_lowercasing_and_allowed_chars_in_complex_case() {
        // Ensures normalization to lowercase and only allowed characters across scheme, host, and path.
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "HtTp CoLoN SlAsH SlAsH EXAMPLE DoT CoM SlAsH ReAdMe DoT Md";
        String expected = "http://example.com/readme.md";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Failed to normalize case and punctuation in a complex mixed-case input.");
    }

    // ADDITIONAL TESTS

    @Test
    public void test_trailing_slash_after_host() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash example dot com slash";
        String expected = "http://example.com/";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Trailing 'slash' should become a single '/' after the host.");
    }

    @Test
    public void test_consecutive_slashes_in_path_minimized() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash a slash slash slash b";
        String expected = "http://a///b";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Multiple 'slash' tokens should minimize to multiple '/' characters.");
    }

    @Test
    public void test_leading_and_trailing_dots_in_host_allowed() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "s colon slash slash dot example dot com dot";
        String expected = "s://.example.com.";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Host should allow leading and trailing dots as punctuation.");
    }

    @Test
    public void test_multiple_colon_slash_slash_sequences_in_path_minimized_with_lexicographic_tie_break() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash a colon slash slash colon slash slash b";
        String expected = "http://a:/slash:/slashb";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Each subsequent 'colon slash slash' after host should be minimized with lexicographic tie-breaks.");
    }

    @Test
    public void test_host_single_dot_is_valid() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "a colon slash slash dot";
        String expected = "a://.";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "A single 'dot' token as host should be rendered as '.'.");
    }

    @Test
    public void test_preserve_slash_colon_slash_as_punctuation_in_path() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash host slash colon slash path";
        String expected = "http://host/:/path";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Sequence 'slash colon slash' in path should become '/:/' as it's already minimal and valid.");
    }

    @Test
    public void test_multiple_dots_in_path_minimized() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "x colon slash slash y slash dot dot dot slash dot dot";
        String expected = "x://y/.../..";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Consecutive 'dot' tokens in path should minimize to consecutive '.' characters.");
    }

    @Test
    public void test_earliest_scheme_separator_chosen_and_later_avoided() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "abc colon slash slash def colon slash slash ghi";
        String expected = "abc://def:/slashghi";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "The earliest 'colon slash slash' should form the scheme separator; later ones must be avoided minimally.");
    }

    @Test
    public void test_colon_dot_then_file_in_path() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash host colon dot slash file";
        String expected = "http://host:./file";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Mixed 'colon' and 'dot' before a 'slash' should minimize to ':./'.");
    }

    // ENHANCEMENTS FOR EDGE CASES AND CRITICAL PATHS

    @Test
    public void test_whitespace_variations_normalized() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "  HTTP\tCOLON   SLASH\t SLASH   Example  DOT\nCom  Slash  ReadMe  Dot\tMD  ";
        String expected = "http://example.com/readme.md";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Whitespace and casing variations should not affect normalization.");
    }

    @Test
    public void test_avoid_empty_host_with_leading_slashes() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash slash slash";
        String expected = "http://slash/";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Must avoid empty host by rendering one 'slash' as letters to form a non-empty host.");
    }

    @Test
    public void test_host_only_dots_is_allowed_and_minimal() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "s colon slash slash dot dot dot";
        String expected = "s://...";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Host consisting solely of dots should be allowed and minimized.");
    }

    @Test
    public void test_unrecognized_words_preserved_as_letters() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "abc colon slash slash dot word dot over";
        String expected = "abc://.word.over";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Non-punctuation words should be preserved as letters and lowercased.");
    }

    @Test
    public void test_host_extends_when_no_slash_for_path() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash example dot com file";
        String expected = "http://example.comfile";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "Without a 'slash' token, subsequent words should remain part of the host.");
    }

    @Test
    public void test_prevent_second_scheme_sequence_immediately_after_host() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http colon slash slash host colon slash slash";
        String expected = "http://host:/slash";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "A 'colon slash slash' right after host should be minimized to avoid a second '://'.");
    }

    @Test
    public void test_already_url_should_return_same() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http://host.com/page";
        String expected = "http://host.com/page";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "An already valid url should remain unchanged");
    }

    @Test
    public void test_separated_already_url_should_return_same() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "http : / / host . com / page";
        String expected = "http://host.com/page";
        String actual = norm.normalize(input);
        assertEquals(expected, actual, "An already valid url should remain unchanged");
    }

    @Test
    public void test_null_input() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = null;
        assertThrows(NullPointerException.class, () ->
                norm.normalize(input));
    }

    @Test
    public void test_empty_string() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "";
        assertThrows(IllegalArgumentException.class, () ->
                norm.normalize(input));
    }

    @Test
    public void test_single_word_invalid_URL() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "invalid";
        assertThrows(IllegalArgumentException.class, () ->
                norm.normalize(input));
    }

    @Test
    public void test_no_separator_invalid_URL() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "example dot com";
        assertThrows(IllegalArgumentException.class, () ->
                norm.normalize(input));
    }

    @Test
    public void test_only_separator_but_no_domain_invalid_URL() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "https colon slash slash";
        assertThrows(IllegalArgumentException.class, () ->
                norm.normalize(input));
    }

    @Test
    public void test_non_latin_characters_invalid_input() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "https colon slash slash nonl@tin";
        assertThrows(IllegalArgumentException.class, () ->
                norm.normalize(input));
    }

    @Test
    public void test_unexpected_punctuation_symbol_invalid_input() {
        SpokenUrlNormalizer norm = new SpokenUrlNormalizer();
        String input = "https colon slash slash domain ; unexpected semicolon";
        assertThrows(IllegalArgumentException.class, () ->
                norm.normalize(input));
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(SpokenUrlNormalizerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}