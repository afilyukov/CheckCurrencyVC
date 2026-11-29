# CheckCurrencyVC — инструкции для агентов

Сервис сравнивает сегодняшний курс валюты к USD со вчерашним и отдаёт адрес гифки. Пакет `ru.checkcurrency`. База курса — Open Exchange Rates, гифки — Giphy, оба вызова через REST Client.

## Стек

- Java 25, toolchain в `build.gradle`
- Gradle 9.8.2, плагин `io.quarkus` 4.0.1
- Quarkus 4.0.1: `quarkus-rest-jackson` и `quarkus-rest-client-jackson`
- Jackson 3, пакет `tools.jackson.databind`
- Тесты: JUnit 5 и Mockito. Контекст Quarkus в тестах не поднимать

## Команды

- Тесты: `./gradlew test`
- Локально: `./gradlew quarkusDev`
- Jar: `./gradlew build`, запускать `build/CheckCurrencyVC-1.0.0.jar`
- Образ на сервере: `./gradlew buildWithDocker`

## Где что лежит

- Код: `src/main/java/ru/checkcurrency`
- Настройки без секретов: `src/main/resources/application.properties`
- Ключи: `config/application-local.properties`, образец — `config/application-local.properties.example`
- Сервер: `config/deploy.local.properties`, образец — `config/deploy.local.properties.example`
- Образ: `Dockerfile`. База — официальный `library/eclipse-temurin`, тег `25.0.5.1_2-jre-noble`, дайджест индекса записан в `FROM`
- Навык: `.agents/skills/check-currency-vc/SKILL.md`

## Порядок работы

1. Прочитай навык `check-currency-vc`, если задача про курс, гифку, REST-клиент, тесты или образ.
2. Поведение контроллера покрывай прямым вызовом метода и Mockito. Сначала добейся падения теста, потом меняй код.
3. Секреты и адрес сервера пиши только в локальные файлы из `config/`. В пример клади пустые поля и комментарий, куда копировать.
4. Прогони `./gradlew test`. В отчёт вставь итог Gradle, не пересказ.
5. Неясное правило сравнения курсов не выдумывай. Спроси.

## Документация и комментарии

- Как запустить и куда класть ключи — в `README.md`.
- Комментарий в коде — только про ограничение, которое не видно из имён. Не описывай, что строка делает.
- Дайджест базового образа меняй только после сверки с тегом на Docker Hub. В комментарии `Dockerfile` оставь дату сверки.

## Запреты

- Не коммитить `config/application-local.properties` и `config/deploy.local.properties`.
- Не логировать ключи и query `app_id`.
- Не поднимать `@QuarkusTest` ради проверки контроллера.
- Не ставить в `Dockerfile` плавающий тег `25-jre` и не подставлять приватный `docker-dev`.
- Не открывать в образе JDWP, JMX и дополнительный management-порт.
- Не делать jar на сервере доступным на запись всем (`chmod 777`).
- Не вешать Docker на `build` через `finalizedBy`. Образ собирает `buildWithDocker`, внутри него `dockerBuild` зависит от `build`.
- На сервер копировать только jar, `Dockerfile` и файл ключей. Ключи класть в `config` рядом с каталогом `image`, не в контекст `docker build`.
- Не добавлять реестр, JDWP, JMX и порты 5005 и 8090.
- Базовый адрес REST-клиента лежит в `quarkus.rest-client.<configKey>.url`. Путь метода задаётся `@Path` на интерфейсе.
- Не включать Dev UI, welcome-страницу и пути `/q`. `FrameworkSurfaceFilter` закрывает их и в `quarkusDev`, и в jar.
