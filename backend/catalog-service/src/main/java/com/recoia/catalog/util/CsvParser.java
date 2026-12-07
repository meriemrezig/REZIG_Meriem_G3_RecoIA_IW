package com.recoia.catalog.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Petit lecteur CSV (format RFC 4180) : guillemets, séparateurs et retours à la ligne dans les champs.
 * Le séparateur (« ; » comme Excel en français, ou « , ») est détecté sur la ligne d'en-tête.
 */
public final class CsvParser {

    private CsvParser() {
    }

    /** @return une table « colonne → valeur » par ligne de données */
    public static List<Map<String, Object>> parse(String content) {
        String text = content.startsWith("﻿") ? content.substring(1) : content;
        List<List<String>> records = records(text, delimiter(text));
        if (records.size() < 2) {
            return List.of();
        }
        List<String> headers = records.get(0);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (List<String> record : records.subList(1, records.size())) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 0; i < headers.size(); i++) {
                row.put(headers.get(i).trim(), i < record.size() ? record.get(i).trim() : "");
            }
            rows.add(row);
        }
        return rows;
    }

    private static char delimiter(String text) {
        int end = text.indexOf('\n');
        String header = end < 0 ? text : text.substring(0, end);
        long semicolons = header.chars().filter(c -> c == ';').count();
        long commas = header.chars().filter(c -> c == ',').count();
        return semicolons >= commas ? ';' : ',';
    }

    private static List<List<String>> records(String text, char delimiter) {
        List<List<String>> records = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c != '"') {
                    field.append(c);
                } else if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                    field.append('"');   // guillemet doublé = guillemet littéral
                    i++;
                } else {
                    quoted = false;
                }
            } else if (c == '"' && field.isEmpty()) {
                quoted = true;
            } else if (c == delimiter) {
                record.add(field.toString());
                field.setLength(0);
            } else if (c == '\n') {
                record.add(field.toString());
                field.setLength(0);
                addIfNotBlank(records, record);
                record = new ArrayList<>();
            } else if (c != '\r') {
                field.append(c);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("Guillemet non fermé dans le fichier CSV");
        }
        record.add(field.toString());
        addIfNotBlank(records, record);
        return records;
    }

    private static void addIfNotBlank(List<List<String>> records, List<String> record) {
        if (record.stream().anyMatch(value -> !value.isBlank())) {
            records.add(record);
        }
    }
}
