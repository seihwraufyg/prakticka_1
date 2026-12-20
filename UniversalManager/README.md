# Universal Manager

Автономное CRUD-приложение для управления универсальными записями.

## Технологии
- Java 17
- Maven
- Java Swing
- SQLite + JDBC
- JUnit 5 + Mockito
- JaCoCo

## Возможности
- Создание, просмотр, редактирование и удаление записей.
- UUID для каждой записи.
- Автоматические даты создания и изменения.
- Проверка названия (3–50 символов) и описания (до 255 символов).
- Поиск по названию.
- Сортировка по названию, дате создания и дате изменения.
- Пагинация.
- Локальное хранение данных в SQLite.

## Требования
Установленная JDK 17 или новее и Maven 3.8+.

## Запуск из IntelliJ IDEA
1. Откройте папку проекта через `File → Open`.
2. Дождитесь импорта Maven.
3. Убедитесь, что Project SDK установлен на Java 17.
4. Запустите `src/main/java/com/example/crud/Main.java`.

## Сборка JAR
В терминале из корня проекта:

```bash
mvn clean package
```

Исполняемый JAR появится в `target/universal-manager-1.0.0.jar`.

Запуск:

```bash
java -jar target/universal-manager-1.0.0.jar
```

## Тесты и покрытие
Запуск тестов:

```bash
mvn test
```

Отчёт JaCoCo:

```bash
mvn clean verify
```

HTML-отчёт: `target/site/jacoco/index.html`.

Порог покрытия 80% нужно подтвердить по отчёту после запуска тестов; покрытие зависит от того, какие классы и ветви включены в измерение.

## Где хранится база данных
Файл БД создаётся автоматически в пользовательской домашней папке:

- Windows: `%USERPROFILE%/.universal-manager/app.db`
- Linux/macOS: `~/.universal-manager/app.db`

База не хранится внутри JAR, поэтому данные сохраняются между запусками и обновлениями приложения.

## Структура
```text
src/main/java/com/example/crud/
  Main.java
  controller/EntityController.java
  dao/EntityDAO.java
  dao/EntityDAOImpl.java
  database/ConnectionProvider.java
  database/DatabaseConnection.java
  model/Entity.java
  service/EntityService.java
  view/EntityDialog.java
  view/MainFrame.java
  view/EntityTableModel.java

src/test/java/com/example/crud/
  dao/EntityDAOImplTest.java
  service/EntityServiceTest.java
```

## GitHub
Создайте пустой репозиторий на GitHub, затем выполните:

```bash
git init
git add .
git commit -m "Initial CRUD application"
git branch -M main
git remote add origin https://github.com/ВАШ_ЛОГИН/ВАШ_РЕПОЗИТОРИЙ.git
git push -u origin main
```
