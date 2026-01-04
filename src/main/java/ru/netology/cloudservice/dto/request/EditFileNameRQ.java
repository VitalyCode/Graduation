package ru.netology.cloudservice.dto.request;

import lombok.Data;

@Data
public class EditFileNameRQ {

    private String filename;

    public String getFilename() {
        return filename;
    }
}
