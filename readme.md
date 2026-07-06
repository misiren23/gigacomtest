# gigacomtest

Сервис принимает текстовый адрес, геокодирует его через Yandex Maps API и Dadata,
считает расстояние между полученными координатами (в метрах), сохраняет результат
в MySQL и отдаёт сравнение.

## Требования

- JDK 17
- Docker и Docker Compose
- API-ключи Yandex и Dadata

## Конфигурация

Настройка через переменные окружения. Значения по умолчанию лежат в
`src/main/resources/application.properties`.

| Переменная | Назначение | По умолчанию |
| --- | --- | --- |
| `DB_HOST` | Хост MySQL | `localhost` |
| `DB_PORT` | Порт MySQL | `3306` |
| `DB_NAME` | Имя базы | `geocoding` |
| `DB_USER` | Пользователь БД | `root` |
| `DB_PASSWORD` | Пароль БД | `root` |
| `YANDEX_API_KEY` | Ключ Yandex Geocoder | обязателен |
| `YANDEX_LANG` | Язык ответа Yandex | `ru_RU` |
| `DADATA_API_KEY` | API-ключ Dadata | обязателен |
| `DADATA_SECRET` | Секретный ключ Dadata | обязателен |

Пример `.env` в корне проекта:

```dotenv
YANDEX_API_KEY=ваш_ключ_yandex
DADATA_API_KEY=ваш_ключ_dadata
DADATA_SECRET=ваш_секрет_dadata
```

## Запуск в Docker Compose

Создайте `.env` с ключами и поднимите MySQL вместе с приложением:

```bash
docker compose up --build
```

Приложение слушает порт 8080. Проверить готовность:

```bash
curl http://localhost:8080/actuator/health
```

Остановить:

```bash
docker compose down
```

## Запуск без Docker

Поднимите MySQL (можно только контейнер БД: `docker compose up mysql`), задайте
переменные окружения с ключами и запустите:

```bash
./gradlew bootRun
```

## Профиль mock

Профиль `mock` подменяет реальные геокодеры детерминированными заглушками:
координаты выводятся из адреса, `/compare` возвращает стабильный ненулевой
результат без обращения к Yandex и Dadata и без API-ключей. Удобно для локального
прогона, демонстрации и зелёного прохода `newman`. По умолчанию (без профиля)
работают реальные геокодеры.

БД при этом всё равно нужна: результат сохраняется в MySQL как обычно.

Включение:

```bash
# bootRun
./gradlew bootRun --args='--spring.profiles.active=mock'

# собранный jar
java -jar app.jar --spring.profiles.active=mock

# через переменную окружения (в том числе в docker compose)
SPRING_PROFILES_ACTIVE=mock
```

## API

### `POST /api/geocode/compare`

```bash
curl -X POST http://localhost:8080/api/geocode/compare \
  -H "Content-Type: application/json" \
  -d '{"address": "москва сухонская 11"}'
```

Ответ `200 OK`:

```json
{
  "address": "москва сухонская 11",
  "yandex": { "lat": 55.878252, "lon": 37.65372 },
  "dadata": { "lat": 55.8782557, "lon": 37.65372 },
  "distanceMeters": 4.1
}
```

Пустой или отсутствующий `address` даёт `400 Bad Request`:

```json
{
  "error": "ValidationError",
  "message": "address: address must not be blank"
}
```

Если адрес не удаётся геокодировать (провайдер ответил штатно, но результата
нет), приходит `422 Unprocessable Entity` с `error: AddressNotFound`. Если
геокодер недоступен или вернул некорректный ответ, статус `502` или `503`. Тело
ошибок единообразное: `{"error": ..., "message": ..., "provider": ...}`. Можно
передать заголовок `X-Request-Id` для сквозной корреляции: он попадёт в логи и в
тело ответов об ошибке (поле `requestId`).

Готовая Postman-коллекция и окружение лежат в [`postman/`](postman/), там же
короткая инструкция.

## Actuator

- `GET /actuator/health`
- `GET /actuator/metrics`
- `GET /actuator/circuitbreakers`

## Тесты

```bash
./gradlew test
```

После тестов формируется отчёт покрытия JaCoCo:
`build/reports/jacoco/test/html/index.html`.

## TODO

Шаги к production-ready, по убыванию эффекта.

**Нагрузка и безопасность** (первоочередное)

- [ ] **Rate limiting** - ограничить нагрузку на сервис и расход квот внешних API
  (Bucket4j / API-шлюз).
- [ ] **Безопасность** - аутентификация/авторизация доступа к API (API-ключ или
  OAuth2/JWT), защита actuator-эндпоинтов.

**Надёжность и производительность**

- [ ] **Параллельные вызовы** Yandex и Dadata вместо последовательных - латентность ниже.
- [ ] **Кэш (по нормализованному адресу?)** (Caffeine / Redis) - снимает повторные обращения к внешним API и лишние записи в БД.
- [ ] **Частичный результат** - предусмотреть сценарий при отказе одного провайдера (вероятно надо специальную ошибку/данные?)
- [ ] **Учитывать точность геокодирования**: `qc_geo` у Dadata и `precision` у Yandex сейчас игнорируются, грубый результат (уровень улицы/города) молча даёт бессмысленный `distanceMeters`. Трактовать низкую точность как «не найдено» или помечать в ответе.

**Данные и персистентность**

- [ ] **Миграции схемы** (Flyway) вместо `ddl-auto=update`.
- [ ] **GET-endpoint истории** результатов с пагинацией (сейчас данные
  сохраняются, но не читаются).
- [ ] **Ретеншн/очистка** старых записей - таблица растёт неограниченно.

**Наблюдаемость**

- [ ] **Distributed tracing** (Micrometer Tracing + OpenTelemetry) с пробросом
  trace-контекста во внешние HTTP-вызовы; `X-Request-Id` уже есть.

**API и разработка**

- [ ] **OpenAPI/Swagger** (springdoc) в дополнение к Postman-коллекции.
- [ ] **Версионирование API** (`/api/v1/...`) до публичного релиза.
- [ ] **Миграция на Spring Boot 4.x и JDK 25 (LTS)**, когда позволит спецификация: вся ветка 3.x в OSS-EOL, активную поддержку имеет только 4.x.

**Тестирование и CI**

- [ ] **Интеграционные тесты на Testcontainers** (реальный MySQL вместо H2).
- [ ] **CI-пайплайн**: build + test + gate по покрытию JaCoCo.
