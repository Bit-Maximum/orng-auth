# ORNG Auth service & starter

Сервис Авторизации и стартер для JWT авторизации:

* Транспорт: `Authorization: Bearer` заголовок.
* Стратегия: автономный JWT (JSON Web Token).

## Обязательные параметры

В `application.properties` можно конфигурировать обработку необработанных исключений:

```properties
security.jwt.verification.public-key=Публичный ключ из RSA256 пары
security.jwt.verification.jwt-issuer=Сервис, выпускающий токены (JWT Issuer)
```

## Импорт в другие сервисы

Добавляем как обычную зависимость

В корневой `pom.xml` проекта сервиса

```xml

<properties>
    ....
    <orng-auth-starter.version>0.1.0-SNAPSHOT</orng-auth-starter.version>
</properties>

<dependencyManagement>
<dependencies>
    ...
    <dependency>
        <groupId>plugin</groupId>
        <artifactId>orng-auth-starter</artifactId>
        <version>${orng-auth-starter.version}</version>
    </dependency>
    ...
</dependencies>
</dependencyManagement>
```

В `pom.xml` самого сервиса без версии

```xml

<dependencies>

    <dependency>
        <groupId>plugin</groupId>
        <artifactId>orng-auth-starter</artifactId>
    </dependency>

</dependencies>
```

## Получение доступа к репозиторию для локальной разработки

```
https://gitlab.atbplugin.tech/-/user_settings/personal_access_tokens
```

Идет на страницу и создаем токен с правами `read_api`

Добавляем токен в `~/.m2/settings.xml`

```xml

<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd">
    <localRepository>${user.home}/.m2/repository</localRepository>

    <servers>
        <server>
            <id>gitlab-maven</id>
            <configuration>
                <httpHeaders>
                    <property>
                        <name>Private-Token</name>
                        <value>PLACE_TOKEN_VALUE_HERE</value>
                    </property>
                </httpHeaders>
            </configuration>
        </server>
    </servers>
</settings>
```

## Основная идея

Использование автономных JWT токенов:

1. **Создание токена в сервисе Авторизации**: генерируется JWT токен и подписывается приватным
   ключём.

2. **Верификация токена**: токен извлекается из заголовков запроса и проверяется самостоятельно
   внутри вашего сервиса.

3. **Извлечение данных из токена**: информация о текущем пользователе может быть извлечена из
   токена.
