## Purpose

Registrar vendas de produtos com consistência de estoque e preservar seu histórico de valores.

## ADDED Requirements

### Requirement: RF09 - Registrar venda

O sistema SHALL permitir registrar vendas contendo um ou mais produtos ativos, com quantidades positivas e estoque suficiente.

#### Scenario: Venda realizada com sucesso

- **GIVEN** que um produto possui 10 unidades disponíveis
- **WHEN** o funcionário registrar uma venda de 3 unidades
- **THEN** o sistema deverá registrar a venda
- **AND** atualizar o estoque para 7 unidades
- **AND** disponibilizar a venda no histórico

#### Scenario: Estoque insuficiente

- **GIVEN** que um produto possui 5 unidades disponíveis
- **WHEN** o funcionário tentar vender 8 unidades
- **THEN** o sistema deverá rejeitar a venda
- **AND** informar que o estoque é insuficiente
- **AND** manter as 5 unidades em estoque

#### Scenario: Venda com múltiplos produtos

- **GIVEN** que todos os produtos selecionados possuem estoque suficiente
- **WHEN** o funcionário concluir a venda
- **THEN** o sistema deverá registrar todos os itens da venda
- **AND** atualizar o estoque de cada produto vendido

#### Scenario: Um dos produtos possui estoque insuficiente

- **GIVEN** que uma venda contém múltiplos produtos
- **AND** pelo menos um produto não possui estoque suficiente
- **WHEN** o funcionário tentar concluir a venda
- **THEN** o sistema deverá rejeitar toda a operação
- **AND** preservar o estoque de todos os produtos envolvidos

### Requirement: RF10 - Calcular valor da venda

O sistema SHALL calcular o valor total da venda a partir das quantidades e dos preços unitários dos produtos.

#### Scenario: Cálculo do valor total

- **GIVEN** que uma venda contém 2 unidades de um produto de R$ 10,00
- **AND** 3 unidades de um produto de R$ 5,00
- **WHEN** o funcionário registrar a venda
- **THEN** o sistema deverá calcular o valor total de R$ 35,00

#### Scenario: Alteração posterior do preço do produto

- **GIVEN** que existe uma venda registrada
- **WHEN** o preço atual de um dos produtos vendidos for alterado
- **THEN** o valor histórico da venda deverá permanecer inalterado

### Requirement: RF11 - Consultar histórico de vendas

O sistema SHALL permitir consultar as vendas registradas no estabelecimento.

#### Scenario: Consulta de vendas existentes

- **GIVEN** que existem vendas registradas
- **WHEN** o responsável acessar o histórico de vendas
- **THEN** o sistema deverá apresentar as vendas realizadas
- **AND** permitir consultar sua data, seus itens e seu valor total

#### Scenario: Histórico vazio

- **GIVEN** que nenhuma venda foi registrada
- **WHEN** o responsável acessar o histórico
- **THEN** o sistema deverá informar que não existem vendas registradas
