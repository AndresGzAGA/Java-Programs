import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

class MacroPreProcessorTest {

    // Basic example from problem description
    @Test
    void testExampleFromDescription() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro GREETING = Hello\n" +
                        "@macro TARGET = World\n" +
                        "{{GREETING}}, {{TARGET}}!";
        String expected = "Hello, World!";

        assertEquals(expected, processor.preprocess(input),
                "Should replace placeholders using latest macro definitions and remove definition lines");
    }

    // Placeholder before its definition should not be replaced
    @Test
    void testPlaceholderBeforeDefinitionIsNotReplaced() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "{{FOO}}\n" +
                        "@macro FOO = bar\n" +
                        "{{FOO}}";
        String expected = "{{FOO}}\n" +
                        "bar";

        assertEquals(expected, processor.preprocess(input),
                "Placeholder occurring before its definition should remain unchanged, while later occurrences should use the defined replacement");
    }

    // Later macro definitions override previous ones
    @Test
    void testMacroOverrideLaterDefinition() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro VAR = one\n" +
                        "{{VAR}}\n" +
                        "@macro VAR = two\n" +
                        "{{VAR}}";
        String expected = "one\n" +
                        "two";

        assertEquals(expected, processor.preprocess(input),
                "Later definitions must override earlier ones for subsequent placeholders");
    }

    // Placeholders inside replacement text are not expanded
    @Test
    void testPlaceholdersInsideReplacementNotExpanded() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro A = hi {{B}}\n" +
                        "@macro B = world\n" +
                        "{{A}}";
        String expected = "hi {{B}}";

        assertEquals(expected, processor.preprocess(input),
                "Placeholders inside replacement text should remain literal and not be expanded");
    }

    // Undefined placeholders remain unchanged
    @Test
    void testUndefinedPlaceholderRemainsUnchanged() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "Hello {{NAME}}";
        String expected = "Hello {{NAME}}";

        assertEquals(expected, processor.preprocess(input),
                "Undefined placeholders must stay exactly as they appear in the input");
    }

    // Empty replacement text
    @Test
    void testEmptyReplacementText() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro BLANK =\n" +
                        "start{{BLANK}}end";
        String expected = "startend";

        assertEquals(expected, processor.preprocess(input),
                "Placeholders defined with an empty replacement should disappear from the output");
    }

    // Document without any macros
    @Test
    void testDocumentWithoutMacros() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "Just plain text.";
        String expected = "Just plain text.";

        assertEquals(expected, processor.preprocess(input),
                "A document with no macro-related syntax must be returned unmodified");
    }

    // Multiple occurrences of same placeholder on a single line
    @Test
    void testMultiplePlaceholdersSameLine() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro X = Y\n" +
                        "Line with {{X}} and again {{X}}.";
        String expected = "Line with Y and again Y.";

        assertEquals(expected, processor.preprocess(input),
                "Processor should replace every occurrence of a placeholder on each line");
    }

    // Simple whitespace around '=' in definition line
    @Test
    void testWhitespaceInDefinition() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro ID =   value\n" +
                        "{{ID}}";
        String expected = "value";

        assertEquals(expected, processor.preprocess(input),
                "Processor should parse simple definitions where extra space exists after '='");
    }

    // Identifiers are case sensitive
    @Test
    void testMacroIdentifiersAreCaseSensitive() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro FOO = Bar\n" +
                        "{{FOO}} {{foo}}";
        String expected = "Bar {{foo}}";

        assertEquals(expected, processor.preprocess(input),
                "Macro identifiers should be case-sensitive; only matching-case placeholders are replaced");
    }

    // Redefinition to an empty string overrides previous value
    @Test
    void testRedefinitionToEmptyStringOverridesPreviousValue() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro X = first\n" +
                        "{{X}}\n" +
                        "@macro X =\n" +
                        "{{X}}";
        String expected = "first\n";

        assertEquals(expected, processor.preprocess(input),
                "Later redefinition to an empty replacement must remove the placeholder entirely");
    }

    // Input containing only macro definitions results in empty output
    @Test
    void testOnlyDefinitionLinesProducesEmptyOutput() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro A = alpha\n" +
                        "@macro B = beta\n";
        String expected = "";

        assertEquals(expected, processor.preprocess(input),
                "When the input contains only macro definitions, the processor should return an empty string");
    }

    // Self-referencing macro expands only once
    @Test
    void testSelfReferencingMacroExpandsOnlyOnce() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro LOOP = {{LOOP}}\n" +
                        "{{LOOP}}";
        String expected = "{{LOOP}}";

        assertEquals(expected, processor.preprocess(input),
                "Placeholders produced by an expansion must not be expanded further");
    }

    // Identifiers that include digits and underscores
    @Test
    void testIdentifierWithDigitsAndUnderscores() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro ID_123 = value\n" +
                        "Start {{ID_123}} end.";
        String expected = "Start value end.";

        assertEquals(expected, processor.preprocess(input),
                "Processor should support identifiers that contain digits and underscores");
    }

    // Processing an empty document
    @Test
    void testEmptyDocumentReturnsEmptyString() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "";
        String expected = "";

        assertEquals(expected, processor.preprocess(input),
                "Processing an empty document should yield an empty result");
    }

    // Replacement text containing '=' character should be preserved
    @Test
    void testReplacementTextContainingEqualsCharacter() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro EQ = value=123\n" +
                        "{{EQ}}";
        String expected = "value=123";

        assertEquals(expected, processor.preprocess(input),
                "Replacement text may legally contain '=' characters and they should be preserved");
    }

    // Multiple macros are overridden sequentially
    @Test
    void testSequentialOverridesMultipleMacros() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro A = a1\n" +
                        "@macro B = b1\n" +
                        "{{A}} {{B}}\n" +
                        "@macro A = a2\n" +
                        "@macro B = b2\n" +
                        "{{A}} {{B}}";
        String expected = "a1 b1\n" +
                        "a2 b2";

        assertEquals(expected, processor.preprocess(input),
                "Each macro should track its own latest definition independently of others");
    }

    // Lines that do not start with '@macro' should be left untouched even if they contain the word
    @Test
    void testMacroKeywordNotAtLineStartIsIgnored() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "Intro line\n" +
                        " @macro SKIP = ignored\n" +
                        "{{SKIP}}";
        String expected = "Intro line\n" +
                        " @macro SKIP = ignored\n" +
                        "{{SKIP}}";

        assertEquals(expected, processor.preprocess(input),
                "Only lines starting exactly with '@macro ' qualify as definition lines");
    }

    // Definition line without spaces around '='
    @Test
    void testDefinitionWithoutSpacesAroundEquals() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro NOSPACE=ok\n" +
                        "{{NOSPACE}}";
        String expected = "ok";

        assertEquals(expected, processor.preprocess(input),
                "Processor should handle definition lines where no spaces appear around '='");
    }

    // Multiple macros are overridden sequentially
    @Test
    void testComplexInput() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro W1 = {{X1}}\n"+
                "@macro X1 = a1\n" +
                "@macro Y1 = b1\n" +
                "@macro Z1 = c1\n"+
                "{{W1}} {{X1}} {{X1}} {{Y1}}\n" +
                "@macro W2 = X1\n"+
                "@macro X1 = a2\n" +
                "@macro Y1 = b2\n" +
                "{{W2}} {{X1}} {{Y1}} {{Z1}} Y1";
        String expected = "{{X1}} a1 a1 b1\n" +
                "X1 a2 b2 c1 Y1";

        assertEquals(expected, processor.preprocess(input),
                "Complex scenario with multiple substitutions and edge cases should be handled correctly");
    }

    @Test
    public void testNullInputShouldRaiseException() {
        MacroPreProcessor processor = new MacroPreProcessor();
        assertThrows(NullPointerException.class, () ->
                processor.preprocess(null),"Processor should reject null inputs");
    }

    @Test
    void testInvalidMacroDefinition() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input1 = "@macro NoEquals\n" +
                "{{NoEquals}}";

        assertThrows(IllegalArgumentException.class, () ->
                processor.preprocess(input1),"Processor should reject invalid macro definitions that do not contain an '=' after @macro");

        String input2 = "@macro\n" +
                "{{Empty macro}}";

        assertThrows(IllegalArgumentException.class, () ->
                processor.preprocess(input2),"Processor should reject invalid macro definition with empty content after @macro");
    }

    @Test
    void testValidEmptyMacroDefinition() {
        MacroPreProcessor processor = new MacroPreProcessor();
        String input = "@macro = \n" +
                "Empty placeholder: {{}}";
        String expected = "Empty placeholder: ";

        assertEquals(expected, processor.preprocess(input),
                "Empty placeholder should be well defined and empty value should be correctly substituted");
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(MacroPreProcessorTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}