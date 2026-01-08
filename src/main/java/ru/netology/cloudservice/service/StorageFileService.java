package ru.netology.cloudservice.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudservice.exception.DeleteFileException;
import ru.netology.cloudservice.exception.GettingFileListException;
import ru.netology.cloudservice.exception.InputDataException;
import ru.netology.cloudservice.exception.UploadFileException;
import ru.netology.cloudservice.model.StorageFile;
import ru.netology.cloudservice.model.User;
import ru.netology.cloudservice.repository.StorageFileRepository;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class StorageFileService {

    private final StorageFileRepository storageFileRepository;

    public void uploadFile(User user, String filename, MultipartFile file) {

        if (file.isEmpty()) {

            throw new InputDataException("File is empty");
        }
        if (storageFileRepository.findByUserAndFilename(user, filename) != null) {

            throw new UploadFileException("File already exists");
        }
        try {

            StorageFile storageFile = new StorageFile(filename, LocalDateTime.now(), file.getSize(), file.getBytes(), user);

            storageFileRepository.save(storageFile);

            log.info("User {} uploaded file: {}", user.getUsername(), filename);
        }
        catch (IOException e) {

            log.error("Error uploading file: {}", filename, e);

            throw new UploadFileException("Error uploading file: " + filename);
        }
    }

    public void deleteFile(User user, String filename) {

        if (storageFileRepository.findByUserAndFilename(user, filename) == null) {

            throw new InputDataException("File not found");
        }
        try {

            storageFileRepository.deleteByUserAndFilename(user, filename);

            log.info("User {} deleted file: {}", user.getUsername(), filename);
        }
        catch (Exception e) {

            log.error("Error deleting file: {}", filename, e);

            throw new DeleteFileException("Error deleting file: " + filename);
        }
    }

    public byte[] downloadFile(User user, String filename) {

        StorageFile storageFile = storageFileRepository.findByUserAndFilename(user, filename);

        if (storageFile == null) {

            throw new InputDataException("File not found");
        }

        log.info("User {} downloaded file: {}", user.getUsername(), filename);

        return storageFile.getContent();
    }

    public void editFileName(User user, String oldFilename, String newFilename) {

        if (storageFileRepository.findByUserAndFilename(user, oldFilename) == null) {

            throw new InputDataException("File not found");
        }
        if (storageFileRepository.findByUserAndFilename(user, newFilename) != null) {

            throw new InputDataException("File with new name already exists");
        }
        try {

            storageFileRepository.updateFileNameByUser(user, oldFilename, newFilename);

            log.info("User {} renamed file from {} to {}", user.getUsername(), oldFilename, newFilename);
        }
        catch (Exception e) {

            log.error("Error renaming file from {} to {}: {}", oldFilename, newFilename, e);

            throw new InputDataException("Error renaming file: " + oldFilename);
        }
    }

    public List<StorageFile> listFiles(User user, Integer limit) {

        try {
            // Теперь метод возвращает список доменных сущностей StorageFile
            // Логика преобразования в DTO переносится в контроллер.
            return storageFileRepository.findAllByUserOrderByCreatedAtDesc(user);
        } catch (Exception e) {
            log.error("Error getting file list for user {}: {}", user.getUsername(), e);
            throw new GettingFileListException("Error getting file list");
        }
    }
}
