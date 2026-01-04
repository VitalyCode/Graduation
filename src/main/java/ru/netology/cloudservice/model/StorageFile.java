package ru.netology.cloudservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "storage_files")
public class StorageFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Long size;

    @Lob
    @Column(nullable = false)
    private byte[] content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Геттер для поля content
    public byte[] getFileContent() {
        return content;
    }

    // Новый конструктор с аргументами
    public StorageFile(String filename, LocalDateTime createdAt, Long size, byte[] content, User user) {
        this.filename = filename;
        this.createdAt = createdAt;
        this.size = size;
        this.content = content;
        this.user = user;
    }
}
