# Estoque e vendas

Execute a aplicação com JDK 17 ou superior, Maven e MySQL 8:
configure DB_URL, DB_USERNAME e DB_PASSWORD no ambiente e execute
`mvn spring-boot:run`. A interface fica em http://localhost:8080.

## Utilização

Cadastre produtos e registre entradas inteiras positivas na aba Estoque.
A listagem apresenta saldo, mínimo e classificação calculada pelo servidor.
Na aba Vendas, adicione um ou mais produtos ativos com suas quantidades.
Ao concluir, o servidor calcula o total e atualiza todos os saldos.
O histórico apresenta data, itens, preços aplicados e total, com consulta de detalhes.
Erros preservam os dados digitados para correção.

## API

- GET /api/inventory: saldos e indicação de estoque baixo.
- POST /api/inventory/entries: `{"productId":1,"quantity":10}`.
- POST /api/sales: `{"items":[{"productId":1,"quantity":2}]}`.
- GET /api/sales: histórico de vendas.
- GET /api/sales/{id}: detalhes de uma venda.

## Consistência e testes

Entradas e vendas bloqueiam os produtos para escrita. Vendas agrupam itens
repetidos e adquirem bloqueios em ordem de identificador. Venda, itens,
movimentos e saldos são confirmados ou revertidos na mesma transação.
Edição e exclusão lógica de produtos respeitam os mesmos bloqueios.
Preços históricos são preservados após alterações e exclusão lógica.

Execute `mvn verify` para testes unitários e de integração/aceitação via MockMvc.
A suíte usa H2 isolado em modo MySQL e inclui rollback e vendas concorrentes.
A verificação numa instância MySQL real permanece necessária antes de produção.
Confira manualmente as telas com entrada, venda de múltiplos produtos, erro
de estoque insuficiente, quantidade fracionária e histórico vazio.

Relatórios e cancelamento de vendas não foram implementados nesta etapa.
