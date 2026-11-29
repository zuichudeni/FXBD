package com.xx.UI.complex.textArea.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BracketMatcherTest {

    @Test
    void matchesParens() {
        assertArrayEquals(new int[]{3, 7}, BracketMatcher.findMatchInLine("foo(bar)", 4));
        assertArrayEquals(new int[]{3, 7}, BracketMatcher.findMatchInLine("foo(bar)", 3));
    }

    @Test
    void matchesBracketsAndBraces() {
        assertArrayEquals(new int[]{1, 3}, BracketMatcher.findMatchInLine("a[1]", 1));
        assertArrayEquals(new int[]{1, 3}, BracketMatcher.findMatchInLine("x{ }", 1));
    }

    @Test
    void ignoresStringsAndComments() {
        assertNull(BracketMatcher.findMatchInLine("foo(\"(\")", 5));
        assertNull(BracketMatcher.findMatchInLine("// (", 3));
        assertNull(BracketMatcher.findMatchInLine("/* ( */", 4));
    }

    @Test
    void handlesUnclosedAndEmpty() {
        assertNull(BracketMatcher.findMatchInLine("(a", 0));
        assertNull(BracketMatcher.findMatchInLine("", 0));
        assertNull(BracketMatcher.findMatchInLine("abc", 1));
    }
}
