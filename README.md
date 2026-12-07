# VendaCerta

O VendaCerta é um sistema web para gerenciamento de produtos, estoque e vendas,
voltado a pequenos estabelecimentos comerciais. O projeto centraliza operações
do dia a dia, ajuda a acompanhar os saldos disponíveis e mantém o histórico das
vendas realizadas.

## Funcionalidades

- Cadastro, edição, pesquisa e exclusão lógica de produtos.
- Controle de estoque com registro de entradas.
- Identificação de produtos com estoque baixo.
- Registro de vendas com um ou mais produtos.
- Atualização automática do estoque após cada venda.
- Validação de estoque disponível e proteção contra saldos negativos.
- Consulta do histórico e dos detalhes das vendas.
- Interface web responsiva consumindo uma API REST.

O módulo de relatórios está previsto no planejamento OpenSpec e ainda não foi
implementado. Esta versão não possui autenticação nem cancelamento de vendas.

## Tecnologias

- Java 17
- Spring Boot 4
- Spring MVC e API REST
- Spring Data JPA e Hibernate
- MySQL
- Flyway
- HTML, CSS e JavaScript
- Maven
- JUnit, Spring Boot Test, MockMvc e H2 para testes

## Arquitetura

A aplicação segue uma arquitetura MVC monolítica, com responsabilidades
separadas entre:

- **Model:** entidades, serviços, regras de negócio e persistência.
- **Controller:** endpoints REST, validação das requisições e tratamento de erros.
- **View:** interface estática em HTML, CSS e JavaScript.

O desenvolvimento é orientado por especificações com OpenSpec. A proposta, o
design, os requisitos e as tarefas da mudança atual estão em
[`openspec/changes/implement-vendacerta-mvc`](openspec/changes/implement-vendacerta-mvc).

## Pré-requisitos

- JDK 17 ou superior, com `JAVA_HOME` apontando para o JDK
- Maven 3.9 ou superior
- Docker Desktop iniciado com containers Linux e Docker Compose disponível

A aplicação roda no computador e o MySQL roda em um container Docker.

## Configuração do banco de dados

Na raiz do projeto, crie o arquivo local de configuração caso ele ainda não exista:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Edite o `.env` e defina senhas próprias em `DB_PASSWORD` e
`MYSQL_ROOT_PASSWORD`, substituindo os valores de exemplo.
Se o arquivo já estiver configurado, preserve suas credenciais.

| Variável | Configuração local com Docker |
| --- | --- |
| `DB_PORT` | `3307` |
| `DB_URL` | `jdbc:mysql://localhost:3307/vendacerta?allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USERNAME` | `vendacerta` |
| `DB_PASSWORD` | Senha do usuário da aplicação |
| `MYSQL_ROOT_PASSWORD` | Senha administrativa do MySQL, usada pelo container |

Se alterar `DB_PORT`, ajuste também a porta em `DB_URL`.
O MySQL fica acessível somente em `127.0.0.1:3307` e utiliza o volume persistente
`vendacerta_mysql-data`. Parar ou recriar o container preserva os dados.
As variáveis de criação de usuário e senha são aplicadas na primeira
inicialização do volume; editar o `.env` não altera senhas de um banco existente.

O container cria o banco `vendacerta` e seus usuários. O Flyway cria e evolui
as tabelas automaticamente ao iniciar a aplicação.

## Como executar

Na raiz do projeto, execute:

```powershell
docker compose up -d --wait
mvn spring-boot:run
```

Depois, acesse [http://localhost:8080](http://localhost:8080) no navegador.
Mantenha o terminal aberto enquanto utiliza a aplicação.

Para conferir o banco, execute `docker compose ps`. Para encerrar a aplicação,
pressione `Ctrl+C`; em seguida, pare o banco com `docker compose stop`.

Mais detalhes: [MySQL no Docker](docs/docker.md) e
[utilização de Estoque e Vendas](docs/estoque-vendas.md).

## Como executar os testes

```powershell
mvn verify
```

Os testes usam um banco H2 isolado e não alteram os dados do MySQL configurado
para o ambiente de desenvolvimento.
O comando compila, executa os testes e gera o JAR em `target/`.
A suíte cobre validações, persistência, API, rollback de operações e vendas
concorrentes. A validação contra MySQL real e a conferência visual das telas
complementam os testes automatizados.

## Estrutura principal

```text
src/main/java/com/vendacerta/
├── product/      # Cadastro e consulta de produtos
├── inventory/    # Entradas e controle de estoque
├── sales/        # Registro e histórico de vendas
└── shared/       # Componentes compartilhados e tratamento de erros

src/main/resources/
├── db/migration/ # Migrações do Flyway
└── static/       # Interface web
```
