# Spring Boot - Golden Raspberry Awards (Worst Picture)

## Requisitos atendidos

- API REST para leitura e cálculo dos intervalos entre prêmios consecutivos de produtores (categoria `Worst Picture`)
- Leitura do arquivo `Movielist.csv` na inicialização e carga em banco **H2 em memória**
- Endpoint REST no nível 2 de maturidade de Richardson
- Apenas **testes de integração** (Spring Boot Test + MockMvc)

## Como rodar

Pré-requisitos:

- Java 17+

Executar a aplicação:

```bash
./mvnw spring-boot:run
```

A API ficará disponível em:

- `GET http://localhost:8080/api/awards/intervals`

Console do H2 (opcional):

- `http://localhost:8080/h2-console`

JDBC URL:

- `jdbc:h2:mem:moviedb`

## Como rodar os testes

```bash
./mvnw test
```
