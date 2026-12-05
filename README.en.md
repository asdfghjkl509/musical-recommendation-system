# 幕间集 | Chinese Musical Theatre Recommendation System

[简体中文](README.md) | **English**

An application for musical theatre audiences and administrators, built with Java 21, Spring Boot 3.2, Thymeleaf, MyBatis-Plus, and MySQL.

## Features

- Search performances by musical, theatre, or city, and browse musical details and upcoming performances.
- Create an account to save favourites, rate and review musicals, mark them as watched, and get recommendations based on your preferences.
- Manage musicals and performances, review proposed corrections, and manage users and featured recommendations through the admin interface.
- Configure DeepSeek to enable natural-language recommendations, synopsis generation, and user analytics.

## Screenshots

These screenshots show the application running locally with demo musicals and performances.

| Sign-in | Musical catalogue |
| --- | --- |
| ![Sign-in page](screenshots/login.png) | ![Musical catalogue and filters](screenshots/musicals.png) |

### Musical details

![Musical details and performance schedule](screenshots/musical-detail.png)

## Run locally

Install JDK 21, Maven 3.8+, and MySQL 8. Create a MySQL database named `musical_recommend` with the `utf8mb4` character set, then import `schema.sql` from the repository root. The script initializes an empty database. Import musical and performance data separately or add it through the admin interface.

```sql
CREATE DATABASE musical_recommend CHARACTER SET utf8mb4;
```

Run these commands from the project root in Windows PowerShell.

```powershell
mysql -u YOUR_DB_USER -p --default-character-set=utf8mb4 -e "SOURCE schema.sql" musical_recommend
$env:DB_USERNAME = 'YOUR_DB_USER'
$env:DB_PASSWORD = Read-Host 'MySQL password' -MaskInput
mvn spring-boot:run
```

Open <http://localhost:8080> and create an account on the registration page. To access the admin interface, set the account's `用户.角色` field to `admin` in your local database, then sign in again.

| Environment variable | Purpose |
| --- | --- |
| `DB_USERNAME` / `DB_PASSWORD` | Local MySQL credentials |
| `JDBC_URL` | Optional custom JDBC connection URL |
| `DEEPSEEK_API_KEY` | Optional API key supplied through the runtime environment to enable AI features |

## Repository layout

- `src/main/java/com/musical/` contains controllers, services, entities, and MyBatis mappers.
- `src/main/resources/` contains Thymeleaf templates, static files, and application configuration.
- `schema.sql` contains the database initialization script.
- `screenshots/` contains the interface screenshots.
