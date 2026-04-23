package com.example.ubstestapplication.controller;

import com.example.ubstestapplication.model.User;
import com.example.ubstestapplication.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping(
            value = "/import/{type}",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE,
                    "text/csv",
                    MediaType.TEXT_PLAIN_VALUE
            }
    )
    public ResponseEntity<User> upload(@PathVariable String type, HttpServletRequest request)
            throws IOException {
        String payload = new String(request.getInputStream().readAllBytes(), request.getCharacterEncoding() == null
                ? java.nio.charset.StandardCharsets.UTF_8
                : java.nio.charset.Charset.forName(request.getCharacterEncoding()));
        User savedUser = service.process(type, payload);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    @GetMapping
    public List<User> export() {
        return service.exportAll();
    }
}
