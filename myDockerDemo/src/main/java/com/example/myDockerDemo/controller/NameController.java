package com.example.myDockerDemo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

@RestController
@RequestMapping("/names")
public class NameController {

    @Value("${app.file.path}")
    private String filePath;

    @PostMapping
    public String addName(@RequestBody String name) throws IOException {
        File file = new File(filePath);

        //create directory if not exists
        file.getParentFile().mkdirs();

        try(FileWriter w = new FileWriter(file, true)) {
            w.write(name + System.lineSeparator());
        }

        return "Name added successfully";
    }

    @GetMapping
    public List<String> getNames() throws IOException {
        Path path = Paths.get(filePath);

        if (!Files.exists(path))
            return List.of();

        return Files.readAllLines(path);

    }

    @DeleteMapping("/{name}")
    public String deleteName(@PathVariable String name) throws IOException {

        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            return "File does not exist";
        }

        List<String> updatedNames =
                Files.readAllLines(path)
                        .stream()
                        .map(String::trim)                 // 🔥 very important
                        .filter(n -> !n.equalsIgnoreCase(name.trim()))
                        .toList();

        Files.write(path, updatedNames,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.CREATE);

        return "Name removed successfully";
    }
}
