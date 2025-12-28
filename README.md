# Микросервисная архитектура: Реализация паттернов Spring Cloud

## Задание
Реализация четырех ключевых паттернов микросервисной архитектуры на базе Spring Cloud 2023 и Spring Boot 3.2.

## Архитектура
Проект состоит из четырех независимых сервисов, работающих вместе:
microservices-demo/
- config-server/ # External Configuration (Config Server)
- discovery-server/ # Service Discovery (Eureka Server)
- api-gateway/ # API Gateway + Circuit Breaker
- user-service/ # Бизнес-сервис + Circuit Breaker

## Сервисы и порты

| Сервис | Порт | Назначение |
|--------|------|------------|
| Config Server | 8888 | Централизованное хранение конфигураций |
| Discovery Server (Eureka) | 8761 | Реестр и обнаружение сервисов |
| User Service | 8081 | CRUD операции с пользователями |
| API Gateway | 8090 | Единая точка входа, маршрутизация |

## технологии
- Java 17, Spring Boot 3.2.3
- Spring Cloud 2023.0.0 (Config, Gateway, Netflix Eureka, Circuit Breaker)
- PostgreSQL 15 - реляционная база данных
- Resilience4j - реализация Circuit Breaker паттерна
- Spring Cloud Gateway - реактивный API Gateway
- Spring Data JPA, Hibernate - работа с БД
- Spring HATEOAS - гипермедиа в REST API
- SpringDoc OpenAPI 3 - документация API