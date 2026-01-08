package ru.netology.cloudService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import ru.netology.cloudservice.exception.DeleteFileException;
import ru.netology.cloudservice.exception.GettingFileListException;
import ru.netology.cloudservice.exception.InputDataException;
import ru.netology.cloudservice.exception.UploadFileException;
import ru.netology.cloudservice.model.StorageFile;
import ru.netology.cloudservice.model.User;
import ru.netology.cloudservice.repository.StorageFileRepository;
import ru.netology.cloudservice.service.StorageFileService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*; // Для assertThrows
import static org.mockito.Mockito.*; // Для when, verify и т.д.

@ExtendWith(MockitoExtension.class) // Используем расширение Mockito для JUnit 5
class StorageFileServiceTest {

    @Mock // Этот объект будет замокан
    private StorageFileRepository storageFileRepository;

    @InjectMocks // В этот объект будут внедрены замоканные зависимости
    private StorageFileService storageFileService;

    private User testUser;
    private String testFilename;
    private byte[] testContent;
    private MockMultipartFile testMultipartFile;
    private StorageFile existingFile;

    @BeforeEach // Определяет метод, который должен выполняться перед каждым тестовым методом
    void setUp() {
        testUser = new User();
        testUser.setUsername("testUser");
        testUser.setPassword("password"); // Важно задать пароль

        testFilename = "testfile.txt";
        testContent = "file content".getBytes();
        testMultipartFile = new MockMultipartFile("file", testFilename, "text/plain", testContent);

        // Создаем доменный объект StorageFile, который мог бы быть возвращен репозиторием
        existingFile = new StorageFile(testFilename, LocalDateTime.now(), (long) testContent.length, testContent, testUser);
        existingFile.setId(1L); // Устанавливаем ID для мока
    }

    @Test
    void uploadFile_success() throws IOException {
        // Указываем поведение мока: когда вызывается findByUserAndFilename, он должен вернуть null
        // Это означает, что файла с таким именем для этого пользователя ещё нет.
        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(null);

        // Вызываем тестируемый метод
        storageFileService.uploadFile(testUser, testFilename, testMultipartFile);

        // Проверяем, что метод save был вызван ровно один раз
        // Аргумент any(StorageFile.class) означает, что нам не важны детали объекта StorageFile,
        // который сохраняется, лишь бы это был объект этого типа.
        verify(storageFileRepository, times(1)).save(any(StorageFile.class));
    }

    @Test
    void uploadFile_fileAlreadyExists_throwsUploadFileException() {
        // Указываем поведение мока: когда вызывается findByUserAndFilename, он должен вернуть существующий файл
        // Это означает, что файл с таким именем уже есть.
        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(existingFile);

        // Проверяем, что метод выбрасывает ожидаемое исключение
        assertThrows(UploadFileException.class, () ->
                storageFileService.uploadFile(testUser, testFilename, testMultipartFile)
        );

        // Проверяем, что метод save не был вызван, так как файл уже существует
        verify(storageFileRepository, never()).save(any(StorageFile.class));
    }

    @Test
    void deleteFile_success() {
        // Указываем поведение мока: файл существует
        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(existingFile);
        // Мокируем, что deleteByUserAndFilename ничего не выбрасывает
        doNothing().when(storageFileRepository).deleteByUserAndFilename(testUser, testFilename);

        storageFileService.deleteFile(testUser, testFilename);

        verify(storageFileRepository, times(1)).deleteByUserAndFilename(testUser, testFilename);
    }

    @Test
    void deleteFile_notFound_throwsInputDataException() {
        // Указываем поведение мока: файл не найден
        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(null);

        assertThrows(InputDataException.class, () ->
                storageFileService.deleteFile(testUser, testFilename)
        );

        verify(storageFileRepository, never()).deleteByUserAndFilename(any(User.class), anyString());
    }

    @Test
    void downloadFile_success() {
        // Указываем поведение мока: файл существует и его содержимое
        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(existingFile);

        byte[] downloadedContent = storageFileService.downloadFile(testUser, testFilename);

        assertArrayEquals(testContent, downloadedContent);
        verify(storageFileRepository, times(1)).findByUserAndFilename(testUser, testFilename);
    }

    @Test
    void downloadFile_notFound_throwsInputDataException() {
        // Указываем поведение мока: файл не найден
        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(null);

        assertThrows(InputDataException.class, () ->
                storageFileService.downloadFile(testUser, testFilename)
        );
    }
    @Test
    void editFileName_success() {
        String newFilename = "new_testfile.txt";

        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(existingFile);

        when(storageFileRepository.findByUserAndFilename(testUser, newFilename)).thenReturn(null);

        doNothing().when(storageFileRepository).updateFileNameByUser(testUser, testFilename, newFilename);

        storageFileService.editFileName(testUser, testFilename, newFilename);

        verify(storageFileRepository, times(1)).updateFileNameByUser(testUser, testFilename, newFilename);
    }

    @Test
    void editFileName_oldFileNotFound_throwsInputDataException() {
        String newFilename = "new_testfile.txt";

        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(null);

        assertThrows(InputDataException.class, () ->
                storageFileService.editFileName(testUser, testFilename, newFilename)
        );
        verify(storageFileRepository, never()).updateFileNameByUser(any(User.class), anyString(), anyString());
    }

    @Test
    void editFileName_newFileNameAlreadyExists_throwsInputDataException() {
        String newFilename = "new_testfile.txt";

        when(storageFileRepository.findByUserAndFilename(testUser, testFilename)).thenReturn(existingFile);

        when(storageFileRepository.findByUserAndFilename(testUser, newFilename)).thenReturn(new StorageFile()); // Возвращаем любой не-null объект

        assertThrows(InputDataException.class, () ->
                storageFileService.editFileName(testUser, testFilename, newFilename)
        );
        verify(storageFileRepository, never()).updateFileNameByUser(any(User.class), anyString(), anyString());
    }


    @Test
    void listFiles_success() {

        StorageFile file1 = new StorageFile("file1.txt", LocalDateTime.now(), 100L, "content1".getBytes(), testUser);

        StorageFile file2 = new StorageFile("file2.txt", LocalDateTime.now().minusHours(1), 200L, "content2".getBytes(), testUser);

        List<StorageFile> mockFiles = Arrays.asList(file1, file2);

        when(storageFileRepository.findAllByUserOrderByCreatedAtDesc(testUser)).thenReturn(mockFiles);

        List<StorageFile> result = storageFileService.listFiles(testUser, 10);

        assertEquals(2, result.size());
        assertEquals("file1.txt", result.get(0).getFilename());
        assertEquals("file2.txt", result.get(1).getFilename());
        verify(storageFileRepository, times(1)).findAllByUserOrderByCreatedAtDesc(testUser);
    }

    @Test
    void listFiles_repositoryThrowsException_throwsGettingFileListException() {
        when(storageFileRepository.findAllByUserOrderByCreatedAtDesc(testUser))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(GettingFileListException.class, () ->
                storageFileService.listFiles(testUser, 10)
        );
    }
}
