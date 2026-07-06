# Postman-коллекция gigacomtest

Коллекция для REST API сервиса сравнения геокодеров.

## Файлы

- `gigacomtest.postman_collection.json` - запросы (Collection v2.1).
- `gigacomtest.postman_environment.json` - окружение `local` с `baseUrl=http://localhost:8080`.

## Импорт в Postman

1. Import, перетащите оба файла (коллекцию и окружение).
2. В правом верхнем углу выберите окружение `gigacomtest local`.
3. При необходимости поправьте `baseUrl` под свой хост и порт.

## Запуск из CLI (newman)

```bash
npm install -g newman
newman run postman/gigacomtest.postman_collection.json \
  -e postman/gigacomtest.postman_environment.json
```

## Что внутри

- Geocoding: `POST /api/geocode/compare` (happy path и вариант с заголовком
  `X-Request-Id` для корреляции).
- Validation & Errors: пустой и отсутствующий `address` дают `400 ValidationError`.
- Actuator: `health`, `info`, `metrics`, `circuitbreakers`.

## Про happy path

Запрос `Compare address` требует поднятого приложения с рабочими геокодерами.
Ключи Yandex и Dadata задаются на сервере через переменные окружения
(`YANDEX_API_KEY`, `DADATA_API_KEY`, `DADATA_SECRET`), Postman их не передаёт.

Без ключей `/compare` вернёт ошибку геокодера (502/503), и тесты happy-path на
таком инстансе будут падать. Для зелёного прогона `newman` поднимите приложение
под мок-профилем геокодеров. Запросы валидации и actuator проходят и без
реальных ключей.
