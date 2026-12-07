## Purpose

Disponibilizar relatórios básicos para acompanhamento do estoque atual e das vendas por período.

## ADDED Requirements

### Requirement: RF12 - Gerar relatório de estoque

O sistema SHALL disponibilizar um relatório básico contendo a situação atual do estoque.

#### Scenario: Relatório de estoque

- **GIVEN** que existem produtos cadastrados
- **WHEN** o responsável solicitar o relatório de estoque
- **THEN** o sistema deverá apresentar os produtos
- **AND** suas quantidades disponíveis
- **AND** suas quantidades mínimas
- **AND** a indicação de estoque baixo

#### Scenario: Relatório sem produtos

- **GIVEN** que não existem produtos cadastrados
- **WHEN** o responsável solicitar o relatório
- **THEN** o sistema deverá informar que não existem produtos para apresentar

### Requirement: RF13 - Gerar relatório de vendas

O sistema SHALL disponibilizar um relatório básico das vendas realizadas em um período selecionado.

#### Scenario: Relatório de vendas por período

- **GIVEN** que existem vendas registradas em diferentes datas
- **WHEN** o responsável selecionar um período
- **THEN** o sistema deverá apresentar as vendas realizadas nesse período
- **AND** a quantidade de vendas
- **AND** o valor total das vendas

#### Scenario: Período sem vendas

- **WHEN** o responsável selecionar um período sem vendas registradas
- **THEN** o sistema deverá informar que não existem vendas no período
- **AND** apresentar os totais com valor zero

#### Scenario: Período inválido

- **WHEN** o responsável informar uma data inicial posterior à data final
- **THEN** o sistema deverá rejeitar a consulta
- **AND** informar que o período é inválido
