# Electronic Gradebook

**Тема — Электронный журнал успеваемости**

Учебный веб-проект на Java / Spring Boot: журнал успеваемости с просмотром студентов и оценок, добавлением студентов и оценок, аутентификацией через форму логина.

**Автор:** Алексей Сузько (GitHub: [Nullonator](https://github.com/Nullonator))

## Стек

- Java 17
- Spring Boot 4.1.2
- Spring Web MVC
- Spring Data JPA (Hibernate)
- Thymeleaf
- H2 Database (in-memory)
- Spring Security (form login)
- Maven

## Архитектура (MVC)

- **Model**: `Student` (id, fullName), `Grade` (id, gradeValue, discipline, `@ManyToOne` → Student)
- **View**: `grades.html`, `login.html`
- **Controller**: `GradebookController` — `GET /grades`, `POST /add-student`, `POST /add-grade`, `GET /login`
- **Repository**: `StudentRepository`, `GradeRepository` (`JpaRepository`)
- **Security**: `SecurityConfig` — in-memory пользователь, все страницы требуют входа

## Запуск

1. Склонировать репозиторий:
   `git clone https://github.com/Nullonator/electronic-gradebook.git`
2. Перейти в папку:
   `cd electronic-gradebook`
3. Запустить:
   `./mvnw spring-boot:run`
4. Открыть: http://localhost:8080/grades
5. Логин: `teacher` / Пароль: `password`

Или открыть в IntelliJ IDEA и запустить `ElectronicGradebookApplication`.

## Функционал

- Вход по логину и паролю
- Просмотр студентов и их оценок
- Добавление студента
- Добавление оценки (студент, предмет, оценка 1–10)
- Данные сохраняются в H2 через JPA

## Ограничения

- H2 in-memory — данные сбрасываются при перезапуске
- Аутентификация через in-memory пользователя, не OAuth2/OIDC
- CSRF отключён для упрощения
- Нет ролей (учитель/студент)