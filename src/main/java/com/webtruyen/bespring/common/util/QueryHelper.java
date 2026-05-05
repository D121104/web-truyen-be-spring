package com.webtruyen.bespring.common.util;

import org.springframework.data.domain.Sort;

import java.util.Map;

public final class QueryHelper {

    private QueryHelper() {
    }

    public static int current(Map<String, String> params, int defaultValue) {
        return parseInt(params.get("current"), defaultValue);
    }

    public static int pageSize(Map<String, String> params, int defaultValue) {
        return parseInt(params.get("pageSize"), defaultValue);
    }

    public static int limit(Map<String, String> params, int defaultValue) {
        return parseInt(params.get("limit"), defaultValue);
    }

    public static Sort parseSort(Map<String, String> params, Sort defaultSort) {
        String sortValue = params.get("sort");
        if (sortValue == null || sortValue.isBlank()) {
            return defaultSort;
        }

        String field = sortValue;
        Sort.Direction direction = Sort.Direction.ASC;
        if (sortValue.startsWith("-")) {
            field = sortValue.substring(1);
            direction = Sort.Direction.DESC;
        }

        if (field.isBlank()) {
            return defaultSort;
        }

        return Sort.by(direction, field);
    }

    public static int parseInt(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }
}
