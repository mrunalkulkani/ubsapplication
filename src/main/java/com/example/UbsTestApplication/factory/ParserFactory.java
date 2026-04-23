package com.example.ubstestapplication.factory;

import com.example.ubstestapplication.exception.UnsupportedFormatException;
import com.example.ubstestapplication.parser.ParserStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ParserFactory {

    private final Map<String, ParserStrategy> parsers;

    public ParserFactory(List<ParserStrategy> parsers) {
        this.parsers = parsers.stream()
                .collect(Collectors.toUnmodifiableMap(
                        parser -> parser.supportedType().toLowerCase(Locale.ROOT),
                        Function.identity()
                ));
    }

    public ParserStrategy getParser(String type) {
        ParserStrategy parser = parsers.get(type.toLowerCase(Locale.ROOT));
        if (parser == null) {
            throw new UnsupportedFormatException(type);
        }
        return parser;
    }
}
