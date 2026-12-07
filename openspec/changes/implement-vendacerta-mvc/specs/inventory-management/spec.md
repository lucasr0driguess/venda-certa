## Purpose

Controlar entradas, saldos de estoque e indicação dos produtos que precisam de reposição.

## ADDED Requirements

### Requirement: RF05 - Consultar estoque

O sistema SHALL disponibilizar a quantidade atual em estoque dos produtos cadastrados.

#### Scenario: Consulta de estoque

- **GIVEN** que existe um produto cadastrado
- **WHEN** o funcionário consultar o estoque
- **THEN** o sistema deverá apresentar a quantidade disponível do produto

### Requirement: RF06 - Registrar entrada de produtos

O sistema SHALL permitir registrar entradas de produtos com quantidades inteiras positivas.

#### Scenario: Entrada realizada com sucesso

- **GIVEN** que um produto possui 10 unidades em estoque
- **WHEN** o funcionário registrar uma entrada de 5 unidades
- **THEN** o sistema deverá registrar a entrada
- **AND** atualizar o estoque para 15 unidades

#### Scenario: Entrada com quantidade inválida

- **GIVEN** que existe um produto cadastrado
- **WHEN** o funcionário informar uma quantidade menor ou igual a zero ou não inteira
- **THEN** o sistema deverá rejeitar a entrada
- **AND** manter a quantidade anterior em estoque

### Requirement: RF07 - Atualizar estoque automaticamente

O sistema SHALL atualizar automaticamente a quantidade disponível após o registro de entradas ou vendas, impedindo que o estoque fique negativo.

#### Scenario: Atualização após entrada

- **GIVEN** que um produto possui 20 unidades em estoque
- **WHEN** uma entrada de 10 unidades for concluída
- **THEN** o estoque deverá apresentar 30 unidades

#### Scenario: Atualização após venda

- **GIVEN** que um produto possui 20 unidades em estoque
- **WHEN** uma venda de 5 unidades for concluída
- **THEN** o estoque deverá apresentar 15 unidades

#### Scenario: Operação não concluída

- **GIVEN** que uma operação de entrada ou venda apresenta uma falha
- **WHEN** a operação não puder ser concluída
- **THEN** o sistema deverá preservar a consistência do estoque
- **AND** não deverá registrar uma movimentação parcial

### Requirement: RF08 - Identificar produtos com estoque baixo

O sistema SHALL identificar produtos cuja quantidade disponível seja menor ou igual à quantidade mínima definida para reposição.

#### Scenario: Produto com estoque baixo

- **GIVEN** que um produto possui estoque mínimo de 5 unidades
- **WHEN** sua quantidade disponível for de 3 unidades
- **THEN** o sistema deverá identificá-lo como produto com estoque baixo

#### Scenario: Produto no limite mínimo

- **GIVEN** que um produto possui estoque mínimo de 5 unidades
- **WHEN** sua quantidade disponível for de 5 unidades
- **THEN** o sistema deverá identificá-lo como produto com estoque baixo

#### Scenario: Estoque suficiente

- **GIVEN** que um produto possui estoque mínimo de 5 unidades
- **WHEN** sua quantidade disponível for de 10 unidades
- **THEN** o sistema não deverá identificá-lo como produto com estoque baixo
