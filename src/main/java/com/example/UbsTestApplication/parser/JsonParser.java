package com.example.ubstestapplication.parser;

import com.example.ubstestapplication.exception.InvalidInputException;
import com.example.ubstestapplication.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class JsonParser implements ParserStrategy {

    private final ObjectMapper mapper;

    public JsonParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public String supportedType() {
        return "json";
    }

    @Override
    public User parse(String input) {
        try {
            return mapper.readValue(input, User.class);
        } catch (Exception e) {
            throw new InvalidInputException("Invalid JSON payload", e);
        }
    }
}
