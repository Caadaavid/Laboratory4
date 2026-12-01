package com.saludvida.farmacia.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public abstract class JsonFileRepository<T> {

    private final Path filePath;
    private final ObjectMapper objectMapper;
    private final TypeReference<List<T>> typeReference;

    protected JsonFileRepository(String storageDir, String fileName, TypeReference<List<T>> typeReference) {
        this.filePath = Paths.get(storageDir, fileName);
        this.typeReference = typeReference;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        inicializarArchivo();
    }

    private void inicializarArchivo() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            if (!Files.exists(filePath)) {
                objectMapper.writeValue(filePath.toFile(), new ArrayList<>());
            }
        } catch (IOException e) {
            throw new RuntimeException("Error inicializando archivo JSON: " + filePath, e);
        }
    }

    public synchronized List<T> findAll() {
        try {
            if (!Files.exists(filePath) || Files.size(filePath) == 0) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(filePath.toFile(), typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo archivo JSON: " + filePath, e);
        }
    }

    public synchronized void saveAll(List<T> items) {
        try {
            objectMapper.writeValue(filePath.toFile(), items);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando en archivo JSON: " + filePath, e);
        }
    }
}