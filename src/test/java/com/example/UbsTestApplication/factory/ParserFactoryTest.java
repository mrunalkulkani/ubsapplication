package com.example.ubstestapplication.factory;

import com.example.ubstestapplication.exception.UnsupportedFormatException;
import com.example.ubstestapplication.parser.CsvParser;
import com.example.ubstestapplication.parser.JsonParser;
import com.example.ubstestapplication.parser.XmlParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParserFactoryTest {

    @Test
    void shouldRejectUnsupportedType() {
        ParserFactory factory = new ParserFactory(List.of(
                new JsonParser(new ObjectMapper()),
                new CsvParser(),
                new XmlParser()
        ));

        assertThatThrownBy(() -> factory.getParser("yaml"))
                .isInstanceOf(UnsupportedFormatException.class)
                .hasMessageContaining("yaml");
    }
}
