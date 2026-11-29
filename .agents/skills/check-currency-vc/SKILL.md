---
name: check-currency-vc
description: Правила сервиса курса и гифки — REST Client к Open Exchange Rates и Giphy, тесты без контекста Quarkus, ключи в локальном файле, образ на проверенном Temurin 25. Использовать при правках контроллера, клиентов, парсеров, Dockerfile и задачи buildWithDocker.
---

# CheckCurrencyVC

Сервис на `GET /check/currency?cmpr=EUR` сравнивает курс к USD за сегодня и за вчера. Рост числа курса даёт поиск `rich`, падение — `broke`, ноль — `nothing`. Смысл «валюта укрепилась» при `base=USD` не выдумывать: биржа отдаёт, сколько единиц валюты дают за один доллар.

## Внешние вызовы

1. Клиенты — интерфейсы `@RegisterRestClient` в пакете `Client`. Базовый адрес — `quarkus.rest-client.<configKey>.url`.
2. Ответы читать как `tools.jackson.databind.JsonNode`. Список полей объекта — `propertyNames()`, не `fieldNames()`.
3. Ключ Giphy — свойство `gyphi.api.key`. Ключ биржи — `exchange.api.id`. Оба живут в `config/application-local.properties`. В classpath-файле их нет.
4. Пустой ключ не подставлять фиктивным значением в репозиторий. Тест не должен ходить в живой API.

## Тесты

1. Контроллер собирать вручную через `new` и вызывать `getCurrency`. `@QuarkusTest` не использовать.
2. Сервисы в тесте контроллера — Mockito. Проверять ветку роста, падения, нуля, пустой `cmpr` и неизвестную валюту.
3. Ошибку сервиса наружу отдавать как `BadRequestException` или `InternalServerErrorException`. Эти типы JAX-RS сам превращает в статус HTTP.
4. Парсеры JSON тестировать на строке-фикстуре, без Quarkus и без сети.

## Образ

1. База — только `eclipse-temurin:25.0.5.1_2-jre-noble` с дайджестом индекса из `Dockerfile`. Дайджест сверять с `library/eclipse-temurin` на Docker Hub.
2. `./gradlew build` собирает jar и гоняет тесты. Образ она не трогает.
3. `./gradlew buildWithDocker` зависит от `dockerBuild`, а `dockerBuild` зависит от `build`. Пока `build` не прошёл, копирование на сервер не начинается. На сервер уходят jar и `Dockerfile` в каталог `image`. Ключи, если файл есть локально, уходят в соседний `config` и монтируются в контейнер. В контекст `docker build` они не входят.
4. После сборки образа контейнер из `deploy.container` удаляется и запускается заново. Реестр, JMX, JDWP и порты 5005 и 8090 не добавлять.

## Запреты

- Секрет в `src/`, в примере с непустым значением, в аргументах процесса, которые попадают в `docker history`.
- Новое расширение Quarkus «на будущее».
- Dev UI, welcome на `/` и любые пути `/q`. Их закрывает `FrameworkSurfaceFilter`.
- Смена знака сравнения курсов без явной просьбы.
