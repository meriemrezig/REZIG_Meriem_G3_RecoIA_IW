package com.recoia.catalog.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CsvParserTest {

    @Test
    void readsSemicolonFileWithByteOrderMark() {
        List<Map<String, Object>> rows = CsvParser.parse("﻿title;level\r\nJava;DEBUTANT\r\n");

        assertEquals(1, rows.size());
        assertEquals("Java", rows.get(0).get("title"));
        assertEquals("DEBUTANT", rows.get(0).get("level"));
    }

    @Test
    void handlesQuotedDelimitersQuotesAndNewLines() {
        List<Map<String, Object>> rows =
                CsvParser.parse("title,description\n\"A, B\",\"Ligne 1\nil dit \"\"oui\"\"\"\n");

        assertEquals("A, B", rows.get(0).get("title"));
        assertEquals("Ligne 1\nil dit \"oui\"", rows.get(0).get("description"));
    }

    @Test
    void ignoresBlankLinesAndFillsMissingColumns() {
        List<Map<String, Object>> rows = CsvParser.parse("a;b\n\n1\n;\n");

        assertEquals(1, rows.size());
        assertEquals("", rows.get(0).get("b"));
    }

    @Test
    void headerOnlyGivesNoRow() {
        assertTrue(CsvParser.parse("title;level\n").isEmpty());
    }

    @Test
    void unclosedQuoteIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> CsvParser.parse("a;b\n\"x;y\n"));
    }
}
