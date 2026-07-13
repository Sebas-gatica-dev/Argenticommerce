package com.argenticommerce.platform.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class CsvMapper {

    public String encode(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        return values.stream().map(String::trim).filter(v -> !v.isBlank()).collect(Collectors.joining(","));
    }

    public List<String> decode(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(",")).map(String::trim).filter(v -> !v.isBlank()).toList();
    }
}