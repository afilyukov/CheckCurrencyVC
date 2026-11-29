Сервис сравнивает сегодняшний курс валюты к USD со вчерашним и отдаёт гифку.

## Что нужно

- JDK 25. Сборка скачает его сама, если в системе его нет.
- Ключ [Open Exchange Rates](https://docs.openexchangerates.org/).
- Ключ [Giphy](https://developers.giphy.com/docs/api#quick-start-guide).
- Docker на сервере, если нужен образ. База образа — официальный Eclipse Temurin 25 JRE, дайджест записан в `Dockerfile`. На машине, где запускается Gradle, Docker не нужен.

## Ключи

Ключи не лежат в `src/main/resources/application.properties` и в git не попадают.

1. Скопируйте `config/application-local.properties.example` в `config/application-local.properties`.
2. Впишите значения в два поля:

```
gyphi.api.key=ключ-giphy
exchange.api.id=ключ-open-exchange-rates
```

Quarkus читает этот файл из корня проекта при `./gradlew quarkusDev` и при `java -jar`. Имя `config/application-local.properties` уже есть в `.gitignore`.

В образ этот файл не копируется. Контейнер на сервере монтирует его с диска сервера, только на чтение.

## Сборка и запуск

```
./gradlew test
./gradlew quarkusDev
```

`quarkusDev` поднимает сервис на порту 8080 и перечитывает код, пока команда запущена. Остановить её можно через Ctrl+C.

Jar:

```
./gradlew build
java -jar build/CheckCurrencyVC-1.0.0.jar
```

`./gradlew build` компилирует код, прогоняет тесты и собирает один uber-jar. Образ эта команда не собирает.

## Образ на сервере

На сервер уходят jar и `Dockerfile`. Образ собирается уже там, в каталоге `image`: база Temurin остаётся в кэше Docker на сервере, а ключи лежат рядом в `config` и в контекст сборки не попадают. Потом контейнер с тем же именем удаляется и запускается заново. Portainer показывает его в списке контейнеров этого Docker. Отдельный реестр не используется.

Адрес сервера лежит рядом с ключами, тоже вне git.

1. Скопируйте `config/deploy.local.properties.example` в `config/deploy.local.properties`.
2. Заполните `deploy.host`, `deploy.user` и `deploy.path`.
3. Проверьте, что `ssh пользователь@хост` с этой машины проходит по ключу и не спрашивает пароль.

```
./gradlew buildWithDocker
```

`buildWithDocker` сначала запускает `build`. Если компиляция или тесты падают, копирование и `docker build` на сервере не начинаются. Задача `dockerBuild` висит на `build` зависимостью: Gradle не выполняет её, пока `build` не завершился успешно.

Если локальный `config/application-local.properties` есть, задача копирует его на сервер в `deploy.path/config/` и ставит права `600`. Если файла нет локально, на сервере он уже должен лежать по этому пути. В контейнер он монтируется в `/app/config/application-local.properties` только на чтение. Порт берётся из `deploy.publish`, по умолчанию `8080:8080`.

## Запрос

```
GET http://localhost:8080/check/currency?cmpr=EUR
```

Параметр `cmpr` — код валюты, с которой сравнивается USD. База задаётся `exchange.base`, сейчас это USD.
