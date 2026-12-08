---
name: orders-elephant
description: >-
  Carrega o contexto arquitetural, invariantes de domínio e convenções Gradle/Spring
  do projeto egm-orders-lab para sessões de Elephant (brainstorm, draft e implementação).
---

# Orders Lab Project Context (`orders-elephant`)

Use esta skill no início de sessões de design, revisão ou implementação para carregar
rapidamente o contexto do serviço **egm-orders-lab**.

## Stack e Build

- **Linguagem:** Java 25 (toolchain definida em `build.gradle.kts`)
- **Framework:** Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Banco de Dados:** H2 em memória (`jdbc:h2:mem:ordersdb`, `open-in-view: false`)
- **Testes:** JUnit 6 (`useJUnitPlatform()`), `@DataJpaTest` (`spring-boot-starter-data-jpa-test`), `@WebMvcTest` (`spring-boot-starter-webmvc-test`)
- **Comando de verificação:** `./gradlew test` (Linux/macOS) ou `.\gradlew.bat test` (Windows — o wrapper Gradle 9.9.3 já está incluído no repositório)

## Mapa do Código e Documentos

- **Build:** `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`
- **Aplicação:** `src/main/java/dev/egm/orders/OrdersApplication.java`
- **Configuração:** `src/main/resources/application.yml`
- **Domínio:** `src/main/java/dev/egm/orders/domain/Order.java`, `OrderStatus.java`
- **Persistência:** `src/main/java/dev/egm/orders/repository/OrderRepository.java`
- **Serviço:** `src/main/java/dev/egm/orders/service/OrderService.java`, `OrderNotFoundException.java`, `InvalidOrderStateException.java`
- **API Web:** `src/main/java/dev/egm/orders/web/OrderController.java`, `CreateOrderRequest.java`, `OrderResponse.java`, `ApiExceptionHandler.java`
- **Designs EGM:** `docs/designs/SITEMAP.md`, `docs/designs/orders-api.md`

## Invariantes Arquiteturais

1. **Transições de estado ficam na entidade `Order`**: `OrderService` orquestra transações, mas regras de transição (`confirm()`, `cancel()`) residem em `Order`.
2. **Controle de concorrência otimista**: `Order` usa `@Version` para evitar sobrescrita concorrente de status.
3. **Sem `open-in-view`**: `spring.jpa.open-in-view: false` é obrigatório; DTOs (`OrderResponse`) são mapeados dentro ou após a fronteira transacional sem lazy loading na camada web.
4. **Erros padronizados**: exceções de negócio são traduzidas para RFC 9457 `ProblemDetail` em `ApiExceptionHandler`.
5. **Valores monetários em centavos**: valores são armazenados como `long amountCents` + código ISO de 3 letras `currency`.
