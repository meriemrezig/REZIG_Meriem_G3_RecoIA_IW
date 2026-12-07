package com.recoia.catalog.dto;

import java.util.List;

public record ImportReport(int total, int imported, int skipped, List<String> errors) {
}
