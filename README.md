# Cloud Storage Service (Дипломный проект Нетологии)

## Описание проекта

Это backend-сервис для облачного хранилища файлов, разработанный как дипломный проект в рамках обучения в Нетологии. Сервис предоставляет функционал для авторизации пользователей, загрузки, скачивания, переименования и удаления файлов, а также получения списка файлов пользователя. Безопасность обеспечивается с использованием JWT-токенов.

## Технологический стек

*   **Java 24+**
*   **Spring Boot 3.x**
    *   Spring Web
    *   Spring Data JPA
    *   Spring Security
*   **База данных:** MySQL
*   **ORM:** Hibernate 6.x
*   **Миграции базы данных:** Liquibase
*   **Безопасность:** JSON Web Tokens (JWT)
*   **Инструмент сборки:** Apache Maven
*   **Вспомогательные библиотеки:** Project Lombok, SLF4j (для логирования)

## Функционал / API Endpoints

Сервис предоставляет следующие RESTful API эндпоинты. Для их использования рекомендуется использовать инструмент вроде Postman или аналогичный.

Базовый URL: `http://localhost:5050`

### 1. Авторизация пользователя

*   **URL:** `/login`
*   **Метод:** `POST`
*   **Описание:** Авторизация пользователя и получение JWT-токена.
*   **Request Body (JSON):**
    ```json
    {
        "login": "username",
        "password": "password"
    }
    ```
*   **Response (JSON):**
    ```json
    {
        "auth-token": "Bearer <ВАШ_JWT_ТОКЕН>"
    }
    ```
    *Сохраните полученный токен. Он необходим для доступа к защищённым ресурсам.*

### 2. Выход из системы

*   **URL:** `/logout`
*   **Метод:** `POST`
*   **Описание:** Отключение JWT-токена пользователя.
*   **Headers:**
    *   `auth-token`: `Bearer <ВАШ_JWT_ТОКЕН>`

### 3. Загрузка файла

*   **URL:** `/api/file`
*   **Метод:** `POST`
*   **Описание:** Загрузка файла в облачное хранилище.
*   **Headers:**
    *   `Authorization`: `Bearer <ВАШ_JWT_ТОКЕН>`
*   **Request Body (`multipart/form-data`):**
    *   `filename`: `название_файла.расширение` (например, `my_document.pdf`)
    *   `file`: Выбрать файл для загрузки.

### 4. Удаление файла

*   **URL:** `/api/file/{filename}`
*   **Метод:** `DELETE`
*   **Описание:** Удаление файла из хранилища.
*   **Headers:**
    *   `Authorization`: `Bearer <ВАШ_JWT_ТОКЕН>`
*   **Path Variable:**
    *   `filename`: Имя файла для удаления (например, `my_document.pdf`)

### 5. Скачивание файла

*   **URL:** `/api/file/{filename}`
*   **Метод:** `GET`
*   **Описание:** Скачивание файла из хранилища.
*   **Headers:**
    *   `Authorization`: `Bearer <ВАШ_JWT_ТОКЕН>`
*   **Path Variable:**
    *   `filename`: Имя файла для скачивания (например, `my_document.pdf`)
*   **Response:** Возвращает содержимое файла.

### 6. Переименование файла

*   **URL:** `/api/file/{oldFilename}`
*   **Метод:** `PUT`
*   **Описание:** Переименование файла.
*   **Headers:**
    *   `Authorization`: `Bearer <ВАШ_JWT_ТОКЕН>`
    *   `Content-Type`: `application/json`
*   **Path Variable:**
    *   `oldFilename`: Текущее имя файла (например, `my_document.pdf`)
*   **Request Body (JSON):**
    ```json
    {
        "filename": "новое_имя_файла.расширение"
    }
    ```

### 7. Получение списка файлов

*   **URL:** `/api/file/list`
*   **Метод:** `GET`
*   **Описание:** Получение списка файлов пользователя.
*   **Headers:**
    *   `Authorization`: `Bearer <ВАШ_JWT_ТОКЕН>`
*   **Query Parameter:**
    *   `limit` (необязательный): Максимальное количество файлов в списке (по умолчанию: 10).
*   **Response (JSON):**
    ```json
    [
        {
            "filename": "my_document.pdf",
            "size": 102400
        },
        {
            "filename": "image.jpg",
            "size": 51200
        }
    ]
    ```

## Настройка и запуск проекта

### Требования

*   **Java Development Kit (JDK) 24** (или совместимая версия, проект компилируется с `release 17`)
*   **Maven 3.x**
*   **MySQL Server** (версия 8.x рекомендуется)


