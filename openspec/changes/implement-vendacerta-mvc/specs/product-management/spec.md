## Purpose

Gerenciar o cadastro ativo de produtos e preservar os registros históricos associados.

## ADDED Requirements

### Requirement: RF01 - Cadastrar produto

O sistema SHALL permitir o cadastro de produtos comercializados pelo estabelecimento.

#### Scenario: Cadastro realizado com sucesso

- **GIVEN** que o funcionário está na interface de cadastro de produtos
- **WHEN** informar os dados obrigatórios válidos e solicitar o cadastro
- **THEN** o sistema deverá armazenar o produto
- **AND** disponibilizá-lo para consulta
- **AND** apresentar uma confirmação de sucesso

#### Scenario: Cadastro com dados inválidos

- **WHEN** o funcionário solicitar o cadastro com dados obrigatórios ausentes ou inválidos
- **THEN** o sistema deverá rejeitar o cadastro
- **AND** informar os dados que precisam ser corrigidos

### Requirement: RF02 - Alterar produto

O sistema SHALL permitir a alteração das informações cadastrais de produtos existentes.

#### Scenario: Alteração realizada com sucesso

- **GIVEN** que existe um produto cadastrado
- **WHEN** o funcionário informar novos dados válidos e salvar as alterações
- **THEN** o sistema deverá atualizar as informações do produto
- **AND** manter seu identificador original

#### Scenario: Alteração com dados inválidos

- **GIVEN** que existe um produto cadastrado
- **WHEN** o funcionário informar dados inválidos
- **THEN** o sistema deverá rejeitar a alteração
- **AND** preservar os dados anteriores

### Requirement: RF03 - Consultar produtos

O sistema SHALL permitir listar e pesquisar produtos cadastrados.

#### Scenario: Listagem de produtos

- **GIVEN** que existem produtos cadastrados
- **WHEN** o funcionário acessar a consulta de produtos
- **THEN** o sistema deverá apresentar os produtos cadastrados

#### Scenario: Pesquisa de produto existente

- **GIVEN** que existe um produto correspondente ao termo pesquisado
- **WHEN** o funcionário realizar uma pesquisa
- **THEN** o sistema deverá apresentar os produtos correspondentes

#### Scenario: Pesquisa sem resultados

- **WHEN** o funcionário pesquisar um produto que não existe
- **THEN** o sistema deverá informar que nenhum produto foi encontrado

### Requirement: RF04 - Excluir produto

O sistema SHALL permitir retirar do cadastro ativo produtos que não são mais comercializados, preservando os registros históricos associados.

#### Scenario: Exclusão confirmada

- **GIVEN** que existe um produto cadastrado
- **WHEN** o funcionário confirmar sua exclusão
- **THEN** o sistema deverá retirar o produto do cadastro ativo
- **AND** apresentar uma confirmação da operação

#### Scenario: Exclusão cancelada

- **GIVEN** que existe um produto cadastrado
- **WHEN** o funcionário cancelar a exclusão
- **THEN** o sistema deverá manter o produto cadastrado

#### Scenario: Produto associado a vendas anteriores

- **GIVEN** que um produto possui vendas registradas
- **WHEN** o funcionário excluir o produto do cadastro ativo
- **THEN** o sistema deverá preservar as informações das vendas anteriores
