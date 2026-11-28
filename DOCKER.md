# Запуск автотестов в Docker

Инструкция по запуску UI-автотестов проекта **PobedaAutomationTestIT** (Selenide 6.19.0 → Selenium 4.13.0, JUnit 5, Allure 2.27.0, TestIT adapter 2.10.2) в контейнерах через `docker-compose.yml`.

---

## 1. Что поднимается

В `docker-compose.yml` описаны два сервиса:

| Сервис | Образ | Что делает |
|---|---|---|
| `chrome` | `selenium/standalone-chrome:latest` | Selenium Grid с настоящим Chrome. Тесты в проекте **не headless**, поэтому браузер живёт в отдельном контейнере. Внутри уже есть Xvfb и noVNC. |
| `tests` | `maven:3.9-eclipse-temurin-21` | Maven + JDK 21. Выполняет `mvn -B test`, подключаясь к браузеру по `http://chrome:4444`. |

Особенности конфигурации:

- `shm_size: "2gb"` у `chrome` — без этого Chrome падает на тяжёлых страницах;
- `SE_NODE_MAX_SESSIONS=1` — одна сессия за раз (тесты не параллелятся);
- `depends_on: condition: service_healthy` — тесты стартуют только после того, как Grid ответит `"ready": true`;
- проект монтируется в `/workspace` (`.:/workspace`), поэтому `target/allure-results`, скриншоты и surefire-отчёты остаются на хосте;
- именованный volume `maven-cache` подключён в `/root/.m2` — зависимости Maven скачиваются один раз;
- тесты запускаются от **root**: `-javaagent` в `pom.xml` собирается из `${user.home}/.m2`, что в контейнере равно `/root/.m2`;
- настройки Selenide (`selenide.remote`, `selenide.browser`, таймауты) передаются через `JAVA_TOOL_OPTIONS` — эту переменную читает и Maven, и forked-JVM Surefire, поэтому они не теряются, даже если команда `mvn` переопределена.

---

## 2. Требования

- Docker Desktop (проверено на Docker 24.0.6 + Compose v2.22.0);
- доступ в интернет: тесты открывают `https://www.flypobeda.ru` и `https://pobeda.aero`, а TestIT adapter отправляет результаты на `https://team-0jaz.testit.software`;
- свободное место на диске: ~1 ГБ на образ Selenium + ~500 МБ на зависимости Maven при первом прогоне;
- порты `4444` и `7900` свободны (если заняты — измените левую часть в `ports`).

Проверка:

```bash
docker --version
docker compose version
```

---

## 3. Быстрый старт

```bash
# 1. Перейти в корень проекта
cd /Users/kate/IdeaProjects_JAVA/PobedaAutomationTestIT

# 2. Поднять браузер (в фоне)
docker compose up -d chrome

# 3. Прогнать все тесты
docker compose run --rm tests
```

`run --rm` создаёт одноразовый контейнер и удаляет его после завершения — браузер (`chrome`) при этом продолжает работать, поэтому повторные прогоны не требуют заново поднимать Grid.

Остановить всё:

```bash
docker compose down
```

---

## 4. Запуск конкретных тестов

Класс или метод задаются переменной `TEST_CLASS` (по умолчанию `*Test`, то есть все тесты):

```bash
# один класс
TEST_CLASS=PobedaEx1Test docker compose run --rm tests

# один метод
TEST_CLASS='PobedaEx1Test#testTitlePage' docker compose run --rm tests

# несколько классов
TEST_CLASS='PobedaEx1Test,PobedaEx2Test' docker compose run --rm tests

# по тегу JUnit (в тестах используется @Tags("smoke"))
docker compose run --rm tests mvn -B test -Dgroups=smoke
```

Переменные можно задавать и через файл `.env` в корне проекта — Compose подхватывает его автоматически:

```dotenv
TEST_CLASS=*Test
ADAPTER_MODE=2
```

---

## 5. Переменные окружения

| Переменная | По умолчанию | Назначение |
|---|---|---|
| `TEST_CLASS` | `*Test` | Что запускать: классы/методы (`-Dtest=...`) |
| `ADAPTER_MODE` | `2` | Режим TestIT adapter (`-DadapterMode`); `0` — не отправлять результаты |
| `SELENIDE_REMOTE` | `http://chrome:4444` | Адрес Selenium Grid |
| `SELENIDE_BROWSER` | `chrome` | Браузер Selenide |
| `SELENIDE_BROWSER_SIZE` | `1920x1080` | Размер окна браузера |
| `SELENIDE_PAGE_LOAD_TIMEOUT` | `120000` | Таймаут загрузки страницы, мс (дефолт Selenide — 30 000) |
| `SELENIDE_TIMEOUT` | `10000` | Таймаут ожидания элемента, мс (дефолт Selenide — 4 000) |

Все `SELENIDE_*` попадают в тестовую JVM через `JAVA_TOOL_OPTIONS`, а не через аргументы `mvn`. Это принципиально: если переопределить команду сервиса (`docker compose run --rm tests mvn -B test allure:report`), аргументы из `docker-compose.yml` не применяются, а переменная окружения — применяется, и тесты всё равно идут в Grid. Значения из `JAVA_TOOL_OPTIONS` можно перебить явным `-D` в переопределённой команде.

Примеры:

```bash
# не отправлять результаты в TestIT
ADAPTER_MODE=0 docker compose run --rm tests

# увеличить ожидание элементов
SELENIDE_TIMEOUT=20000 docker compose run --rm tests
```

---

## 6. Отчёты Allure

Результаты тестов пишутся в `target/allure-results` на хосте (папка смонтирована из проекта).

```bash
# прогнать тесты и сгенерировать HTML-отчёт
docker compose run --rm tests mvn -B test allure:report

# открыть отчёт на хосте
open target/allure-report/index.html
```

`allure-maven` при первом запуске скачивает Allure CLI из интернета — это нормально.

Чтобы тренды (`history`) не терялись между прогонами:

```bash
cp -R target/allure-report/history target/allure-results/ 2>/dev/null || true
```

`target/allure-results` **не очищается автоматически** и в нём остаются результаты прошлых запусков (в том числе неудачных). Из-за этого отчёт может показывать не только последний прогон. Чтобы отчёт соответствовал одному запуску:

```bash
# вариант 1: чистая сборка
docker compose run --rm tests mvn -B clean test allure:report

# вариант 2: удалить только результаты Allure
rm -rf target/allure-results && docker compose run --rm tests
```

---

## 7. Наблюдение за браузером (noVNC)

Во время прогона можно смотреть, что происходит в браузере:

1. Открыть в браузере хоста: <http://localhost:7900>
2. Нажать **Connect** (пароль не требуется, `SE_VNC_NO_PASSWORD=1`).

Grid также доступен напрямую: <http://localhost:4444> (UI) и <http://localhost:4444/status> (JSON-статус).

---

## 8. Полезные команды

```bash
# проверить конфигурацию compose без запуска
docker compose config

# список сервисов
docker compose config --services

# статус контейнеров
docker compose ps

# логи браузера
docker compose logs -f chrome

# интерактивная оболочка в Maven-контейнере (для отладки)
docker compose run --rm --entrypoint bash tests

# пересобрать кэш Maven (если зависимости «сломались»)
docker compose down
docker volume rm pobeda-automation-tests_maven-cache

# освободить место: удалить остановленные контейнеры и неиспользуемые образы
docker system prune
```

Полный прогон «в один заход» (без `run`), с остановкой после завершения тестов:

```bash
docker compose up --abort-on-container-exit --exit-code-from tests
```

---

## 9. Возможные проблемы

| Симптом | Причина / решение |
|---|---|
| `selenium/standalone-chrome` не стартует, контейнер перезапускается | Обычно не хватает `/dev/shm` — проверьте `shm_size: "2gb"`; также посмотрите `docker compose logs chrome`. |
| Тесты падают с `SessionNotCreatedException` / `Unable to create session` | Grid ещё не готов либо закончились слоты (`SE_NODE_MAX_SESSIONS=1`). Дождитесь `healthy`: `docker compose ps`. |
| `Element not found`, `TimeoutException: Timed out receiving message from renderer` | Медленная сеть/сайт. Увеличьте `SELENIDE_TIMEOUT` и `SELENIDE_PAGE_LOAD_TIMEOUT`. |
| Тесты «прошли» с exit code 0, хотя в отчёте есть падения | В `pom.xml` у Surefire стоит `<testFailureIgnore>true</testFailureIgnore>`, поэтому контейнер всегда завершается успешно. Проверяйте `target/surefire-reports/*.txt` или Allure-отчёт. |
| Долгая первая сборка | Скачиваются образ Selenium (~1 ГБ) и зависимости Maven. Повторные прогоны используют volume `maven-cache`. |
| `Permission denied` при записи в `target/` | На macOS с Docker Desktop проблема обычно не проявляется; на Linux контейнер пишет от root. Вариант — заранее `chmod -R u+w target`. |
| Ошибки `no such host` при обращении к сайтам/TestIT | Проверьте доступ в интернет из контейнера: `docker compose run --rm --entrypoint sh tests -c 'curl -sI https://pobeda.aero | head -1'`. |
| На Apple Silicon странные падения браузера | Используется `selenium/standalone-chrome:latest` (есть arm64). Если нужна точная версия Selenium 4.13.0, добавьте `platform: linux/amd64` к сервису `chrome` — но это эмуляция, медленнее и менее стабильно. |
| В Allure все тесты `broken` (жёлтые), 0% passed, в трейсе `Driver server process died prematurely` | Тесты запускались **без** `-Dselenide.remote`: Selenide пытался поднять локальный Chrome внутри Maven-контейнера, где браузера нет. Проверка — в логах Grid не появляется `Session created` за время прогона: `docker compose logs chrome \| grep 'Session created'`. Сейчас настройки идут через `JAVA_TOOL_OPTIONS`, поэтому не теряются при переопределении `command`; просто перезапустите прогон. |
| В отчёте видны тесты из предыдущих прогонов | `target/allure-results` копится между запусками. Используйте `mvn -B clean test` или удалите папку результатов перед прогоном (см. раздел 6). |

---

## 10. Ограничения текущей конфигурации

- **Exit code контейнера не отражает результат тестов** из-за `testFailureIgnore=true` в `pom.xml`. Для CI это нужно исправить (параметризовать настройку Surefire).
- **Нужен интернет**: тесты работают с реальными сайтами `flypobeda.ru` / `pobeda.aero`; сайты могут блокировать датацентровые IP или требовать геолокацию РФ.
- **TestIT**: при `ADAPTER_MODE=2` результаты уходят в `team-0jaz.testit.software`; для локальных прогонов удобнее `ADAPTER_MODE=0`.
- **Только Chrome**: конфигурация рассчитана на браузер Chrome; для Firefox потребуется отдельный сервис `selenium/standalone-firefox` и `-Dselenide.browser=firefox`.
- **Параллельный запуск** (`junit.jupiter.execution.parallel.enabled`) не настроен, Grid ограничен одной сессией.

---

## 11. Структура файлов

```
PobedaAutomationTestIT/
├── docker-compose.yml     # описание сервисов chrome + tests
├── DOCKER.md              # этот документ
├── pom.xml                # Maven-проект (Java 21, Surefire, Allure, TestIT)
├── MakeFile.mk            # локальные команды: mvn test, mvn allure:report, ...
├── src/test/java/...      # тесты и Page Object'ы
└── target/                # allure-results, allure-report, surefire-reports (появляются после прогона)
```
