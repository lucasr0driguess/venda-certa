# Design — VendaCerta

## Context

O VendaCerta é um sistema de controle de estoque e vendas destinado a pequenos estabelecimentos comerciais.

A aplicação será organizada utilizando o padrão arquitetural Model-View-Controller (MVC), visando separar as responsabilidades de apresentação, controle e domínio.

O sistema deverá atender aos requisitos de gerenciamento de produtos, controle de estoque, registro de vendas e geração de relatórios.

## Goals / Non-Goals

**Goals:**

- Separar as responsabilidades da aplicação utilizando MVC.
- Centralizar as regras de negócio na camada de domínio.
- Garantir a consistência das informações de estoque e vendas.
- Facilitar a manutenção e evolução do sistema.
- Permitir a realização de testes automatizados.
- Persistir as informações em um banco de dados relacional.

**Non-Goals:**

- Implementar arquitetura de microsserviços.
- Desenvolver aplicativo para dispositivos móveis.
- Implementar controle financeiro completo.
- Integrar serviços bancários, fiscais ou fornecedores.
- Introduzir padrões arquiteturais desnecessários para a complexidade inicial do projeto.

## Decisions

### D01 — Arquitetura MVC

A aplicação será estruturada em três camadas principais:

**Model**

Responsável pela representação das entidades, regras de negócio e operações de persistência.

**View**

Responsável pela apresentação das informações, formulários, listagens, mensagens e relatórios.

**Controller**

Responsável por receber solicitações da interface, validar suas estruturas, acionar as operações de negócio e encaminhar os resultados para apresentação.

As regras de negócio não deverão ser implementadas diretamente nas Views.

### D02 — Organização dos módulos

O sistema será dividido em quatro módulos funcionais:

- Gerenciamento de produtos.
- Gerenciamento de estoque.
- Gerenciamento de vendas.
- Gerenciamento de relatórios.

Cada módulo deverá possuir responsabilidades bem definidas dentro da arquitetura MVC.

### D03 — Modelo de domínio

As principais entidades serão:

- Product: representa um produto comercializado.
- StockMovement: representa uma entrada ou saída de estoque.
- Sale: representa uma venda realizada.
- SaleItem: representa um produto pertencente a uma venda.

Um produto poderá estar associado a diversas movimentações de estoque e itens de venda.

Uma venda deverá possuir um ou mais itens.

### D04 — Persistência

Os dados serão armazenados em um banco de dados relacional.

O acesso ao banco deverá ser encapsulado na camada Model, utilizando mecanismos de persistência adequados à tecnologia selecionada.

As Views não deverão acessar diretamente o banco de dados.

### D05 — Controle de estoque

A entidade Product manterá a quantidade atual disponível em estoque e a quantidade mínima para reposição.

As entradas e vendas deverão gerar registros de movimentação.

A quantidade disponível não deverá ser negativa.

A atualização das quantidades deverá ocorrer por meio das operações de negócio responsáveis pelas movimentações.

### D06 — Consistência das vendas

O registro de uma venda, seus itens, as movimentações e a atualização do estoque deverão ocorrer dentro de uma mesma transação.

Caso alguma operação falhe, todas as alterações relacionadas deverão ser revertidas.

A implementação deverá impedir que operações concorrentes produzam estoque negativo.

### D07 — Exclusão de produtos

Será utilizada exclusão lógica para produtos.

Produtos excluídos não deverão aparecer no cadastro ativo nem estar disponíveis para novas vendas.

Os dados relacionados às vendas anteriores deverão ser preservados.

### D08 — Valores monetários

Os valores monetários deverão utilizar uma representação de precisão fixa.

O preço unitário aplicado no momento da venda deverá ser armazenado no item da venda.

Alterações posteriores no preço do produto não deverão modificar os valores históricos.

### D09 — Validação e tratamento de erros

Os dados recebidos deverão ser validados antes da execução das operações.

As regras de negócio deverão ser aplicadas independentemente da interface utilizada.

As mensagens de erro deverão ser apresentadas de forma compreensível aos usuários.

Detalhes internos e informações sensíveis não deverão ser expostos na interface.

### D10 — Estratégia de testes

Os testes deverão verificar:

- Cadastro, consulta, alteração e exclusão de produtos.
- Validação de dados.
- Entradas de estoque.
- Atualização automática das quantidades.
- Impedimento de estoque negativo.
- Identificação de estoque baixo.
- Registro de vendas.
- Preservação do histórico.
- Consistência transacional.
- Geração de relatórios.

Os cenários definidos nas especificações deverão servir como critérios de aceitação.

### D11 — Stack e integração da interface

A aplicação utilizará Java 17, Spring Boot 4, Spring MVC, Spring Data JPA,
Hibernate, Jakarta Bean Validation, Maven e MySQL.

A interface será implementada com HTML, CSS e JavaScript estáticos e consumirá
uma API REST. Os Controllers coordenarão as requisições HTTP e delegarão as
regras de negócio aos serviços do Model. Não haverá renderização com Thymeleaf.

### D12 — Cadastro de produtos

O produto possuirá nome obrigatório com até 120 caracteres, código de barras
obrigatório e único com até 64 caracteres, descrição opcional com até 500
caracteres, preço positivo, quantidade atual inteira não negativa, quantidade
mínima inteira não negativa e indicador de cadastro ativo.

O cadastro sempre iniciará a quantidade atual com zero. Alterações futuras do
saldo ocorrerão apenas pelas operações de estoque. A pesquisa textual de
produtos será realizada pelo nome sem diferenciar letras maiúsculas e
minúsculas.

Produtos vendidos por peso ou quantidade fracionária não fazem parte desta
mudança.

### D13 — Atores e controle de acesso

Os termos “funcionário” e “responsável” identificam os atores dos cenários de
aceitação. Esta mudança não implementará autenticação nem autorização.

## Risks / Trade-offs

### Concorrência aprovada para Estoque e Vendas

Entradas e vendas adquirem bloqueio pessimista de escrita nos produtos ativos.
Vendas adquirem os bloqueios em ordem crescente de identificador, agrupando
quantidades de itens repetidos antes da validação. Os bloqueios permanecem até
o fim da transação. Venda, itens, movimentos e saldos são confirmados juntos;
qualquer falha provoca rollback integral. O teste concorrente executará duas
vendas disputando um saldo insuficiente para ambas, verificando que apenas
uma é confirmada e que nenhum movimento parcial ou saldo negativo permanece.

- Uma arquitetura MVC monolítica facilita a implementação inicial, mas poderá exigir reorganização conforme o crescimento do sistema.
- A manutenção da quantidade atual em estoque exige consistência entre o saldo e as movimentações registradas.
- A exclusão lógica exige filtros nas consultas de produtos ativos.
- Operações simultâneas de venda exigem controle transacional para evitar inconsistências.
- A ausência de requisitos detalhados sobre autenticação impede definir uma política completa de segurança e acesso.

## Migration Plan

Como esta é a implementação inicial, não existe uma base de dados anterior conhecida a ser migrada.

1. Criar a estrutura MVC.
2. Configurar o banco de dados.
3. Criar as entidades e suas relações.
4. Implementar o gerenciamento de produtos.
5. Implementar as movimentações de estoque.
6. Implementar o registro de vendas.
7. Implementar os relatórios.
8. Executar os testes de aceitação.

## Open Questions

- Será permitido cancelar uma venda?
- Os relatórios deverão permitir exportação?
- Qual estratégia de concorrência será utilizada para impedir estoque negativo
  em vendas simultâneas?
