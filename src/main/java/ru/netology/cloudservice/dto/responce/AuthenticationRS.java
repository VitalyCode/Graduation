package ru.netology.cloudservice.dto.responce;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class AuthenticationRS {

    @JsonProperty("auth-token")
    private String authToken;

    public AuthenticationRS(String authToken) {
        this.authToken = authToken;
    }
}
