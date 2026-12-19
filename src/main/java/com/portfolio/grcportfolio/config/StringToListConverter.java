package com.portfolio.grcportfolio.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.core.convert.converter.Converter;

/**
 * Multi-line textarea value -> List<String> for Website Builder panels
 * (one entry per line, blank lines dropped).
 */
public class StringToListConverter implements Converter<String, List<String>> {

    @Override
    public List<String> convert(String source) {
        List<String> out = new ArrayList<>();
        if (source == null) return out;
        for (String line : source.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) out.add(trimmed);
        }
        return out;
    }
}
