package dev.khloeleclair.create.additionallogistics.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.regex.PatternSyntaxException;

import static org.junit.jupiter.api.Assertions.*;

class RegexTokenizerTest {

    @Test
    void unmatchedClosingDelimitersParseAsLiterals() {
        assertEquals(new RegexTokenizer.LiteralNode("}"), RegexTokenizer.parse("}"));
        assertEquals(new RegexTokenizer.LiteralNode("]"), RegexTokenizer.parse("]"));
        assertEquals(new RegexTokenizer.LiteralNode("a}b]c"), RegexTokenizer.parse("a}b]c"));
    }

    @Test
    void unmatchedClosingDelimitersInLargerPatterns() {
        RegexTokenizer.Node dotStarBrace = RegexTokenizer.parse(".*}");
        assertEquals(".*}", dotStarBrace.toString());
        assertEquals(1, dotStarBrace.starHeight());

        RegexTokenizer.Node anchoredBrace = RegexTokenizer.parse("^a}$");
        assertEquals("^a}$", anchoredBrace.toString());
        assertEquals(0, anchoredBrace.starHeight());

        RegexTokenizer.Node quantifiedBrace = RegexTokenizer.parse("}+");
        assertInstanceOf(RegexTokenizer.QuantifierNode.class, quantifiedBrace);
        assertEquals("}+", quantifiedBrace.toString());

        RegexTokenizer.Node quantifiedBracket = RegexTokenizer.parse("]{2,3}");
        assertInstanceOf(RegexTokenizer.QuantifierNode.class, quantifiedBracket);
        assertEquals("]{2,3}", quantifiedBracket.toString());

        RegexTokenizer.Node grouped = RegexTokenizer.parse("(a}|b])");
        assertEquals("(a}|b])", grouped.toString());

        RegexTokenizer.Node charClassFollowedByBracket = RegexTokenizer.parse("[a-z]]");
        assertEquals("[a-z]]", charClassFollowedByBracket.toString());
    }

    @Test
    void validPatternsRemainSupported() {
        assertEquals(RegexTokenizer.EmptyNode.INSTANCE, RegexTokenizer.parse(""));
        assertEquals("|", RegexTokenizer.parse("|").toString());
        assertEquals("()", RegexTokenizer.parse("()").toString());
        assertEquals("a{2}", RegexTokenizer.parse("a{2}").toString());
        assertEquals("a*?", RegexTokenizer.parse("a*?").toString());
        assertEquals("a*+", RegexTokenizer.parse("a*+").toString());
        assertEquals("a??", RegexTokenizer.parse("a??").toString());
        assertEquals("a++", RegexTokenizer.parse("a++").toString());
        assertEquals("[a-z0-9]", RegexTokenizer.parse("[a-z0-9]").toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "*",
            "+",
            "?",
            "{",
            "{2}",
            "a**",
            "(*)",
            "(",
            ")",
            "[",
            "a{",
            "a{2",
            "a{foo}",
            "a{999999999999}",
            "a{1,999999999999}",
            "\\",
            "[\\",
            "[a-"
    })
    void malformedPatternsThrowPatternSyntaxException(String pattern) {
        assertThrows(PatternSyntaxException.class, () -> RegexTokenizer.parse(pattern));
    }

    @Test
    void globConvertedPatternsWithUnmatchedClosingDelimiters() {
        RegexTokenizer.Node addressBrace = RegexTokenizer.parse("^a}$");
        assertEquals("^a}$", addressBrace.toString());
        assertEquals(0, addressBrace.starHeight());

        RegexTokenizer.Node addressBracket = RegexTokenizer.parse("^a]$");
        assertEquals("^a]$", addressBracket.toString());
        assertEquals(0, addressBracket.starHeight());

        RegexTokenizer.Node wildcardBrace = RegexTokenizer.parse("^.*}$");
        assertEquals("^.*}$", wildcardBrace.toString());
        assertEquals(1, wildcardBrace.starHeight());
    }

}
