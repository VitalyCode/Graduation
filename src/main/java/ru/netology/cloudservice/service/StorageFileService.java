package ru.netology.cloudservice.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudservice.dto.request.EditFileNameRQ;
import ru.netology.cloudservice.dto.responce.FileRS;
import ru.netology.cloudservice.exception.InputDataException;
import ru.netology.cloudservice.model.StorageFile;
import ru.netology.cloudservice.model.User;
import ru.netology.cloudservice.repository.StorageFileRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class StorageFileService {

    private final Logger log = LoggerFactory.getLogger(StorageFileService.class);

    private final StorageFileRepository storageFileRepository;

    /**
     * Загружает файл в облако от имени конкретного пользователя.
     */
    public boolean uploadFile(User user, String filename, MultipartFile file) {
        try {
            storageFileRepository.save(new StorageFile(filename, LocalDateTime.now(), file.getSize(), file.getBytes(), user));
            log.info("Файл успешно загружён. Пользователь {}", user.getUsername());
            return true;
        } catch (IOException e) {
            log.error("Ошибка загрузки файла.", e);
            throw new InputDataException("Ошибка загрузки файла.");
        }
    }

    /**
     * Удаляет файл по имени от имени указанного пользователя.
     */
    @Transactional
    public void deleteFile(User user, String filename) {
        storageFileRepository.deleteByUserAndFilename(user, filename);

        final StorageFile deletedFile = storageFileRepository.findByUserAndFilename(user, filename);
        if (deletedFile != null) {
            log.error("Удаление файла невозможно.");
            throw new InputDataException("Ошибка удаления файла.");
        }
        log.info("Файл успешно удалён. Пользователь {}", user.getUsername());
    }

    /**
     * Скачивает файл по имени от имени указанного пользователя.
     */
    public byte[] downloadFile(User user, String filename) {
        final StorageFile file = storageFileRepository.findByUserAndFilename(user, filename);
        if (file == null) {
            log.error("Файл не найден.");
            throw new InputDataException("Файл не найден.");
        }
        log.info("Файл успешно скачался. Пользователь {}", user.getUsername());
        return file.getFileContent();
    }

    /**
     * Переименовывает файл от имени указанного пользователя.
     */
    @Transactional
    public void editFileName(User user, String oldFilename, String newFilename) {
        storageFileRepository.updateFileNameByUser(user, oldFilename, newFilename);

        final StorageFile renamedFile = storageFileRepository.findByUserAndFilename(user, oldFilename);
        if (renamedFile != null) {
            log.error("Переименование файла невозможно.");
            throw new InputDataException("Ошибка переименования файла.");
        }
        log.info("Имя файла успешно обновлено. Пользователь {}", user.getUsername());
    }

    /**
     * Получает список файлов пользователя.
     */
    public List<FileRS> getAllFiles(User user, Integer limit) {
        log.info("Запрошен список файлов. Пользователь {}", user.getUsername());
        return storageFileRepository.findAllByUser(user).stream()
                .map(f -> new FileRS(f.getFilename(), f.getSize()))
                .collect(Collectors.toList());
    }

    public List<FileRS> listFiles(User user, Integer limit) {
        List<StorageFile> files = storageFileRepository.findAllByUserOrderByCreatedAtDesc(user, limit);
        return files.stream()
                .map(storageFile -> new FileRS(storageFile.getFilename(), storageFile.getSize()))
                .collect(Collectors.toList());
    }
}
