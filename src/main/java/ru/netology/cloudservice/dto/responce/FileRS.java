package ru.netology.cloudservice.dto.responce;

import lombok.Data;

@Data
public class FileRS {

    private String filename;
    private Long size;

    // Новый конструктор с аргументами
    public FileRS(String filename, Long size) {
        this.filename = filename;
        this.size = size;
    }
}
