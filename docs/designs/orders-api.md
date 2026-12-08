# Orders REST API

*   **Author:** EGM Lab
*   **Status:** Draft
*   **Date:** 2026-12-07

--------------------------------------------------------------------------------

## Overview

Especificação do microserviço **egm-orders-lab** para criação, consulta, confirmação e cancelamento de pedidos utilizando Java 25, Spring Boot 4.2.0, Spring Data JPA e H2.

*(Nota de laboratório: este documento contém divergências intencionais em relação ao código-fonte em `src/` para que você possa testar `/egm:egm-drift-report docs/designs/` e `/egm:egm-review docs/designs/orders-api.md` imediatamente.)*

## The Problem

Precisamos de uma API REST transacional para gerenciar o ciclo de vida básico de pedidos antes de acoplar notificações assíncronas (webhooks) para sistemas parceiros.

## Goals

*   Persistir pedidos em banco relacional via JPA com controle de concorrência otimista.
*   Expor endpoints REST com validação de entrada e respostas de erro em `ProblemDetail`.
*   Garantir invariantes de transição de status diretamente na entidade de domínio.

## Non-Goals

*   Entrega assíncrona de webhooks para parceiros externos (planejado para uma especificação separada `webhook-delivery.md`).
*   Autenticação OAuth2 / JWT neste laboratório inicial.

## Critical User Journeys (CUJs)

### CUJ 1: Criação e Confirmação de Pedido

*   **Given**: Um cliente válido (`customerId`) e um valor positivo.
*   **When**: O cliente envia `POST /api/orders` com valor e moeda, e depois `POST /api/orders/{id}/confirm`.
*   **Then**: O pedido é criado com status `PENDING` e transita para `CONFIRMED`.

### CUJ 2: Reembolso de Pedido Confirmado

*   **Given**: Um pedido no estado `CONFIRMED`.
*   **When**: Um operador aciona o fluxo de reembolso.
*   **Then**: O pedido transita para o status `REFUNDED`.

## Technical Plan (Architecture)

*   **Camada Web**: [OrderController.java](../../src/main/java/dev/egm/orders/web/OrderController.java) expõe os recursos sob `/api/orders`.
*   **Payload de entrada**: `CreateOrderRequest` recebe `customerId`, `amount` (`BigDecimal`), `currency` (ISO 4217 de 3 letras) e um campo opcional `notes` (até 255 caracteres).
*   **Entidade de domínio**: [Order.java](../../src/main/java/dev/egm/orders/domain/Order.java) mantém `status` (`OrderStatus`: `PENDING`, `CONFIRMED`, `CANCELLED`, `REFUNDED`), `amount` (`BigDecimal`), `notes` (`String`) e `@Version`.
*   **Persistência**: [OrderRepository.java](../../src/main/java/dev/egm/orders/repository/OrderRepository.java) estende `JpaRepository<Order, UUID>` com banco H2 definido em [application.yml](../../src/main/resources/application.yml).

## Alternatives Considered

### Alternative A: Máquina de estados externa no Service

*   **Pros**: Mantém a entidade JPA puramente anêmica.
*   **Cons**: Espalha validações de transição entre serviços e dificulta testes unitários isolados.
*   **Reason for Rejection**: Regras de transição pertencem à entidade `Order` para proteger invariantes em qualquer ponto de chamada.

--------------------------------------------------------------------------------

## Detailed Implementation Plan

1.  Configurar projeto Gradle Kotlin DSL em [build.gradle.kts](../../build.gradle.kts) com Java 25, Spring Boot `4.2.0`, `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation` e H2.
2.  Implementar `OrderStatus` em [OrderStatus.java](../../src/main/java/dev/egm/orders/domain/OrderStatus.java) com `PENDING`, `CONFIRMED`, `CANCELLED` e `REFUNDED`.
3.  Implementar a entidade [Order.java](../../src/main/java/dev/egm/orders/domain/Order.java) e o repositório [OrderRepository.java](../../src/main/java/dev/egm/orders/repository/OrderRepository.java).
4.  Implementar [OrderService.java](../../src/main/java/dev/egm/orders/service/OrderService.java) e [OrderController.java](../../src/main/java/dev/egm/orders/web/OrderController.java) com testes JUnit 6 (`@DataJpaTest` e `@WebMvcTest`).
