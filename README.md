# FridgeFood

Хекслет Колледж  
2025-2026 учебный год  
09.02.07 Информационные системы и программирование  
Учебная практика УП.02 / УП.11  
Баграмов Н.М.

Дипломный проект: веб-приложение для подбора кулинарных рецептов по продуктам, которые есть у пользователя дома.

Сервис позволяет пользователю вести список продуктов, подбирать рецепты по содержимому холодильника, просматривать недостающие ингредиенты, сохранять рецепты в избранное и работать с личным профилем. Для администратора предусмотрена панель управления ингредиентами и рецептами.

Стек: React (Vite) · JavaScript · Java 21 · Spring Boot · Spring Security · PostgreSQL · Docker

## Где открыть

| Среда | Адрес |
|---|---|
| Продакшен | https://fridge-food-70v3.onrender.com/ |
| Frontend локально | http://localhost:5173 |
| Backend локально | http://localhost:8080 |
| API локально | http://localhost:8080/api |

Проект развернут на бесплатном хостинге Render.

В продакшене frontend и backend работают с одного домена: React собирается в статические файлы, после чего Spring Boot отдаёт frontend и API.

## Репозиторий

GitHub: https://github.com/laslomakkara/fridge-food-app

## Возможности

### Пользователь

- регистрация аккаунта;
- вход в систему;
- выход из аккаунта;
- просмотр профиля пользователя;
- добавление продуктов в личный холодильник;
- удаление продуктов из холодильника;
- подбор рецептов по имеющимся продуктам;
- разделение рецептов на доступные и требующие докупки ингредиентов;
- отображение процента совпадения рецепта с продуктами пользователя;
- просмотр подробной карточки рецепта;
- просмотр ингредиентов и инструкции приготовления;
- добавление рецептов в избранное;
- удаление рецептов из избранного;
- поиск и фильтрация рецептов;
- условная покупка продуктов через страницу магазина.

### Администратор

- доступ к административной панели;
- добавление ингредиентов;
- удаление ингредиентов;
- добавление рецептов;
- просмотр списка рецептов;
- удаление рецептов.

## Структура репозитория

```text
fridge-food/
  from-fridge-front/    # frontend-приложение React
  from-fridge-back/     # backend-приложение Spring Boot
  Dockerfile            # Docker-сборка fullstack-приложения
  README.md             # общая документация проекта
  .gitignore            # исключения для Git
```

## Основные страницы

| Страница | URL | Доступ |
|---|---|---|
| Вход | /login | все пользователи |
| Регистрация | /register | все пользователи |
| Главная страница с рецептами | / | авторизованные пользователи |
| Мой холодильник | /fridge | авторизованные пользователи |
| Избранное | /favorites | авторизованные пользователи |
| Профиль | /profile | авторизованные пользователи |
| Магазин | /store | авторизованные пользователи |
| Админ-панель | /admin | только ADMIN |

## Основные API-эндпоинты

| Метод | URL | Описание |
|---|---|---|
| POST | /api/auth/register | регистрация пользователя |
| POST | /api/auth/login | вход пользователя |
| POST | /api/auth/logout | выход пользователя |
| GET | /api/auth/profile | получение профиля |
| GET | /api/ingredients | получение списка ингредиентов |
| GET | /api/recipes | получение списка рецептов |
| GET | /api/recipes/{title} | получение подробной информации о рецепте |
| GET | /api/user/fridge | получение продуктов из холодильника пользователя |
| POST | /api/user/fridge/{ingredientId} | добавление продукта в холодильник |
| DELETE | /api/user/fridge/{ingredientId} | удаление продукта из холодильника |
| GET | /api/user/fridge/match | подбор рецептов по холодильнику |
| GET | /api/favorites | получение избранных рецептов |
| POST | /api/favorites/{recipeId} | добавление рецепта в избранное |
| DELETE | /api/favorites/{recipeId} | удаление рецепта из избранного |
| POST | /api/admin/ingredients | добавление ингредиента администратором |
| DELETE | /api/admin/ingredients/{name} | удаление ингредиента администратором |
| POST | /api/admin/recipes | добавление рецепта администратором |
| DELETE | /api/admin/recipes/{title} | удаление рецепта администратором |

## Требования для локального запуска

- Java 21
- Maven
- Node.js
- npm
- Docker
- PostgreSQL

## Быстрый запуск локально

### 1. Клонировать репозиторий

```bash
git clone https://github.com/laslomakkara/fridge-food-app.git
cd fridge-food
```

### 2. Запустить PostgreSQL в Docker

```bash
docker run --name recipes_postgres -e POSTGRES_PASSWORD=postgres -p 5433:5432 -d postgres:latest
```

Если контейнер уже был создан ранее, его можно просто запустить:

```bash
docker start recipes_postgres
```

### 3. Создать базу данных

```bash
docker exec recipes_postgres psql -U postgres -c "CREATE DATABASE recipes_db WITH ENCODING 'UTF8' LC_COLLATE='C' LC_CTYPE='C' TEMPLATE=template0;"
```

### 4. Восстановить дамп базы данных

Файл дампа должен находиться на компьютере локально.

Пример восстановления SQL-дампа:

```bash
docker cp recipes_dump_v5.sql recipes_postgres:/recipes_dump_v5.sql
docker exec -i recipes_postgres psql -U postgres -d recipes_db -f /recipes_dump_v5.sql
```

Проверить, что данные загрузились:

```bash
docker exec recipes_postgres psql -U postgres -d recipes_db -c "SELECT id, title, country, category FROM recipes LIMIT 10;"
```

### 5. Разместить изображения рецептов

Изображения рецептов должны находиться в backend-проекте по пути:

```text
from-fridge-back/src/main/resources/static/img/
```

Пример структуры:

```text
from-fridge-back/
  src/
    main/
      resources/
        static/
          img/
            52764.jpg
            52765.jpg
            52767.jpg
```

Backend отдаёт изображения по адресу:

```text
/img/{id}.jpg
```

Например:

```text
http://localhost:8080/img/52764.jpg
```

### 6. Настроить backend

Для локального запуска можно использовать стандартные значения переменных окружения.

Если приложение запускается через терминал, переменные можно указать так:

```bash
export PORT=8080
export DB_HOST=localhost
export DB_PORT=5433
export DB_NAME=recipes_db
export DB_USER=postgres
export DB_PASSWORD=postgres
export APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
```

Для Windows PowerShell:

```powershell
$env:PORT="8080"
$env:DB_HOST="localhost"
$env:DB_PORT="5433"
$env:DB_NAME="recipes_db"
$env:DB_USER="postgres"
$env:DB_PASSWORD="postgres"
$env:APP_CORS_ALLOWED_ORIGINS="http://localhost:5173"
```

### 7. Запустить backend

```bash
cd from-fridge-back
mvn spring-boot:run
```

Backend будет доступен по адресу:

```text
http://localhost:8080
```

### 8. Запустить frontend

В отдельном терминале из корня проекта:

```bash
cd from-fridge-front
npm install
npm run dev
```

Frontend будет доступен по адресу:

```text
http://localhost:5173
```

## Тестовые пользователи

| Роль | Email | Пароль |
|---|---|---|
| ADMIN | admin@example.com | topsecret |
| USER | user@example.com | topsecret |

## Сборка frontend

```bash
cd from-fridge-front
npm install
npm run build
```

После сборки появится папка:

```text
from-fridge-front/dist
```

При fullstack-сборке через Docker содержимое этой папки автоматически копируется в Spring Boot.

## Сборка fullstack-приложения через Docker

Из корня репозитория:

```bash
docker build -t fridgefood .
```

Запуск контейнера при подключении к локальной PostgreSQL-базе:

```bash
docker run --name fridgefood_app -p 8080:8080 \
  -e PORT=8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_PORT=5433 \
  -e DB_NAME=recipes_db \
  -e DB_USER=postgres \
  -e DB_PASSWORD=postgres \
  -e APP_CORS_ALLOWED_ORIGINS=http://localhost:8080 \
  fridgefood
```

После запуска приложение будет доступно по адресу:

```text
http://localhost:8080
```

## Переменные окружения для деплоя

Для размещения проекта на хостинге используются переменные окружения:

```properties
server.port=${PORT:8080}

spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}

app.cors.allowed-origins=${APP_CORS_ALLOWED_ORIGINS:http://localhost:5173}
```

Пример переменных для сервера:

```text
PORT=8080
DB_HOST=host
DB_PORT=5432
DB_NAME=recipes_db
DB_USER=postgres
DB_PASSWORD=password
APP_CORS_ALLOWED_ORIGINS=https://fridge-food-70v3.onrender.com
```

## Подготовка дампа базы данных

Для переноса базы на сервер удобнее использовать custom dump:

```bash
docker exec recipes_postgres pg_dump -U postgres -d recipes_db -Fc --no-owner --no-acl > recipes_render.dump
```

Восстановление custom dump на серверную PostgreSQL-базу:

```bash
pg_restore --no-owner --no-acl --dbname "DATABASE_URL" recipes_render.dump
```

## Команды

| Команда | Действие |
|---|---|
| npm install | установка зависимостей frontend |
| npm run dev | запуск frontend в режиме разработки |
| npm run build | сборка frontend |
| mvn spring-boot:run | запуск backend |
| mvn clean package | сборка backend |
| docker build -t fridgefood . | сборка fullstack Docker-образа |
| docker run --name fridgefood_app -p 8080:8080 fridgefood | запуск fullstack-контейнера |

## Развернутое приложение

Проект развернут на бесплатном хостинге Render.

Ссылка на приложение: https://fridge-food-70v3.onrender.com/

Для деплоя используется Docker-сборка fullstack-приложения: frontend собирается в статические файлы, после чего backend на Spring Boot отдаёт frontend и API с одного домена.
