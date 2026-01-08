package ru.netology.cloudservice.controller;

import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudservice.dto.request.EditFileNameRQ;
import ru.netology.cloudservice.dto.responce.FileRS;
import ru.netology.cloudservice.jwt.JwtTokenUtil;
import ru.netology.cloudservice.model.StorageFile;
import ru.netology.cloudservice.model.User;
import ru.netology.cloudservice.service.StorageFileService;
import ru.netology.cloudservice.service.UserService;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/file")
public class StorageFileController {

    private final StorageFileService storageFileService;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserService userService;

    public StorageFileController(StorageFileService storageFileService, JwtTokenUtil jwtTokenUtil, UserService userService) {
        this.storageFileService = storageFileService;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userService = userService;
    }

    /**
     * Метод загружает новый файл в облачное хранилище.
     *
     * @param authToken Токен авторизации
     * @param filename Имя файла
     * @param file Сам файл
     */
    @PostMapping("")
    public ResponseEntity<Void> uploadFile(@RequestHeader("Authorization") String authToken,
                                           @RequestParam("filename") String filename,
                                           @Valid @RequestPart("file") MultipartFile file) {
        String username = jwtTokenUtil.getUsernameFromToken(authToken.replace("Bearer ", "")); // Извлекаем токен и получаем пользователя
        User user = userService.findByUsername(username);
        storageFileService.uploadFile(user, filename, file);
        return ResponseEntity.status(HttpStatus.CREATED).build(); // Возвращаем статус CREATED (201)
    }

    /**
     * Метод удаляет файл из облачного хранилища.
     *
     * @param authToken Токен авторизации
     * @param filename Имя файла для удаления
     */
    @DeleteMapping("/{filename:.+}") // Регулярное выражение позволяет избежать проблемы с путями
    public ResponseEntity<Void> deleteFile(@RequestHeader("Authorization") String authToken,
                                           @PathVariable String filename) {
        String username = jwtTokenUtil.getUsernameFromToken(authToken.replace("Bearer ", ""));
        User user = userService.findByUsername(username);
        storageFileService.deleteFile(user, filename);
        return ResponseEntity.noContent().build(); // Возвращаем статус NO_CONTENT (204)
    }

    /**
     * Метод скачивает файл из облачного хранилища.
     *
     * @param authToken Токен авторизации
     * @param filename Имя файла для скачивания
     */
    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@RequestHeader("Authorization") String authToken,
                                                 @PathVariable String filename) throws IOException {
        String username = jwtTokenUtil.getUsernameFromToken(authToken.replace("Bearer ", ""));
        User user = userService.findByUsername(username);
        byte[] fileContent = storageFileService.downloadFile(user, filename); // Изменил имя переменной для ясности
        Resource resource = new ByteArrayResource(fileContent);
        return ResponseEntity.ok()
                .contentLength(resource.contentLength())
                .header("Content-Type", MediaType.APPLICATION_OCTET_STREAM_VALUE)
                .header("Content-disposition", "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    /**
     * Метод переименовывает существующий файл.
     *
     * @param authToken Токен авторизации
     * @param oldFilename Текущее имя файла
     * @param editFileNameRQ Объект с новым именем файла
     */
    @PutMapping("/{oldFilename:.+}")
    public ResponseEntity<Void> editFileName(@RequestHeader("Authorization") String authToken,
                                             @PathVariable String oldFilename,
                                             @Valid @RequestBody EditFileNameRQ editFileNameRQ) {
        String username = jwtTokenUtil.getUsernameFromToken(authToken.replace("Bearer ", ""));
        User user = userService.findByUsername(username);
        storageFileService.editFileName(user, oldFilename, editFileNameRQ.getFilename());
        return ResponseEntity.ok().build();
    }

    /**
     * Метод возвращает список файлов текущего пользователя.
     *
     * @param authToken Токен авторизации
     * @param limit Количество файлов для вывода
     */
    @GetMapping("/list")
    public List<FileRS> listFiles(@RequestHeader("Authorization") String authToken,
                                  @RequestParam(defaultValue = "10") Integer limit) {
        String username = jwtTokenUtil.getUsernameFromToken(authToken.replace("Bearer ", ""));
        User user = userService.findByUsername(username);
        // Сервис теперь возвращает List<StorageFile>
        List<StorageFile> storageFiles = storageFileService.listFiles(user, limit);

        // Преобразование StorageFile в FileRS происходит здесь, в контроллере
        return storageFiles.stream()
                .map(file -> new FileRS(file.getFilename(), file.getSize()))
                .limit(limit) // Применяем лимит здесь, после получения списка
                .collect(Collectors.toList());
    }
}
