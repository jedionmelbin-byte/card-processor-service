# Card Processor Service

Microservicio encargado de consumir eventos Kafka para procesar solicitudes de emisión de tarjetas.

Implementado con:

- Spring Boot
- Spring WebFlux
- Apache Kafka
- Reactor
- Arquitectura Hexagonal

---

# Flujo

```txt
io.cards.requested.v1
        ↓
card-processor-service
        ↓ success
io.cards.issued.v1

        ↓ fail after retries
io.cards.requested.dlq.v1
```

---

# Responsabilidades

- Consumir solicitudes de emisión de tarjeta.
- Simular procesamiento externo.
- Simular generación de tarjeta VISA.
- Publicar eventos de éxito.
- Reintentar automáticamente ante errores.
- Publicar eventos DLQ cuando se agotan los reintentos.

---

# Levantar Apache Kafka

```bash
docker compose up -d
```

Ver logs:

```bash
docker logs -f kafka
```

Entrar al contenedor:

```bash
docker exec -it kafka bash
```

---

# Crear tópicos

## Solicitudes

```bash
kafka-topics \
--bootstrap-server localhost:9092 \
--create \
--topic io.cards.requested.v1 \
--partitions 3 \
--replication-factor 1
```

## Tarjetas emitidas

```bash
kafka-topics \
--bootstrap-server localhost:9092 \
--create \
--topic io.cards.issued.v1 \
--partitions 3 \
--replication-factor 1
```

## DLQ

```bash
kafka-topics \
--bootstrap-server localhost:9092 \
--create \
--topic io.cards.requested.dlq.v1 \
--partitions 1 \
--replication-factor 1
```

Listar tópicos:

```bash
kafka-topics \
--bootstrap-server localhost:9092 \
--list
```

---

# Configuración Kafka

## application.properties

```properties
server.port=8089

spring.application.name=card-processor-service

spring.kafka.bootstrap-servers=localhost:9092

# Consumer
spring.kafka.consumer.group-id=card-processor-group
spring.kafka.consumer.auto-offset-reset=earliest

spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer

spring.kafka.consumer.properties.spring.json.trusted.packages=*
spring.kafka.consumer.properties.spring.json.use.type.headers=false
spring.kafka.consumer.properties.spring.json.value.default.type=com.xprotech.cardprocessor.domain.event.CloudEvent

# Producer
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer

# Topics
app.kafka.topics.card-requested=io.cards.requested.v1
app.kafka.topics.card-issued=io.cards.issued.v1
app.kafka.topics.card-requested-dlq=io.cards.requested.dlq.v1
```

---

# Ejecutar aplicación

## Maven

```bash
mvn spring-boot:run
```

---

# Docker

## Compilar imagen

```bash
docker build -t card-processor-service:latest .
```

## Ejecutar contenedor

```bash
docker run -d \
--name card-processor-service \
-p 8089:8089 \
card-processor-service:latest
```

Ver logs:

```bash
docker logs -f card-processor-service
```

---

# Simulación de procesamiento

El processor:

- simula llamada externa
- espera entre 200ms y 500ms
- genera éxito o fallo aleatorio

Probabilidad aproximada:

```txt
70% éxito
30% error
```

---

# Reintentos automáticos

Configuración:

```txt
Retry 1 → 1 segundo
Retry 2 → 2 segundos
Retry 3 → 4 segundos
```

Si falla después de los reintentos:

```txt
io.cards.requested.dlq.v1
```

---

# Forzar errores para probar DLQ

Request ejemplo:

```json
{
  "documentNumber": "12345678",
  "email": "cliente@test.com",
  "age": 25,
  "type": "VISA",
  "currency": "PEN",
  "forceError": true
}
```

Cuando:

```json
"forceError": true
```

el processor siempre fallará.

---

# Evento consumido

## io.cards.requested.v1

```json
{
  "id": 1,
  "source": "uuid",
  "type": "io.cards.requested.v1",
  "time": "2026-05-23T16:30:00Z",
  "data": {
    "id": "uuid",
    "status": "PENDING",
    "documentNumber": "12345678",
    "email": "cliente@test.com",
    "age": 25,
    "type": "VISA",
    "currency": "PEN"
  }
}
```

---

# Evento publicado exitoso

## io.cards.issued.v1

```json
{
  "id": 2,
  "source": "uuid",
  "type": "io.cards.issued.v1",
  "time": "2026-05-23T16:31:00Z",
  "data": {
    "requestId": "uuid",
    "cardId": "uuid",
    "cardNumber": "4111111111111111",
    "expirationDate": "2030-05",
    "cvv": "123",
    "type": "VISA",
    "currency": "PEN",
    "status": "ISSUED"
  }
}
```

---

# Evento DLQ

## io.cards.requested.dlq.v1

```json
{
  "id": 3,
  "source": "uuid",
  "type": "io.cards.requested.dlq.v1",
  "time": "2026-05-23T16:32:00Z",
  "data": {
    "requestId": "uuid",
    "reason": "Random card processor error",
    "attempts": 3,
    "originalPayload": {
      "id": "uuid",
      "status": "PENDING"
    }
  }
}
```

---

# Consumir mensajes Kafka

## Solicitudes

```bash
kafka-console-consumer \
--bootstrap-server localhost:9092 \
--topic io.cards.requested.v1 \
--from-beginning
```

## Tarjetas emitidas

```bash
kafka-console-consumer \
--bootstrap-server localhost:9092 \
--topic io.cards.issued.v1 \
--from-beginning
```

## DLQ

```bash
kafka-console-consumer \
--bootstrap-server localhost:9092 \
--topic io.cards.requested.dlq.v1 \
--from-beginning
```

---

# Arquitectura Hexagonal

```txt
application
 ├── port
 │   ├── input
 │   └── output
 └── service

domain
 └── event

infrastructure
 ├── adapter
 │   ├── input
 │   └── output
 └── config
```

---

# Stack Tecnológico

- Java 17
- Spring Boot 4
- Spring WebFlux
- Apache Kafka
- Reactor
- Docker
- Arquitectura Hexagonal