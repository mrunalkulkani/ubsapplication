package com.example.ubstestapplication.parser;

import com.example.ubstestapplication.model.User;

public interface ParserStrategy {
    String supportedType();

    User parse(String input);
}
