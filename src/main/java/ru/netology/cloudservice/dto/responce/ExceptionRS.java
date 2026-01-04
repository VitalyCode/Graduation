package ru.netology.cloudservice.dto.responce;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class ExceptionRS {

    private String message;
    private int statusCode;

    public ExceptionRS(String message, int statusCode) {
        this.message = message;
        this.statusCode = statusCode;
    }
}
