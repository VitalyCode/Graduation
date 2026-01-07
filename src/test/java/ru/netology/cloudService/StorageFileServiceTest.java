package ru.netology.cloudService;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

@RunWith(SpringRunner.class)

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)

class StorageFileServiceTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void testUploadFile() {
        // Подготовка
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new MockMultipartFile("test.txt", "Hello World!".getBytes()));

        // Выполнение
        ResponseEntity<String> response = restTemplate.postForEntity("/file/upload", body, String.class);

        // Проверка результата
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }
}
