# Why

Pequenos estabelecimentos comerciais que realizam o controle manual de estoque e vendas estão sujeitos a erros nos registros, dificuldades no acompanhamento das quantidades disponíveis e problemas na identificação de produtos que precisam ser repostos.

O VendaCerta tem como objetivo centralizar e simplificar o gerenciamento de produtos, estoque e vendas, auxiliando funcionários e responsáveis pelo estabelecimento em suas atividades diárias.

# What Changes

- Implementar o cadastro, consulta, alteração e exclusão de produtos.
- Implementar o controle das quantidades disponíveis em estoque.
- Permitir o registro de entradas de produtos.
- Permitir o registro de vendas.
- Atualizar automaticamente o estoque após entradas e vendas.
- Identificar produtos com estoque baixo.
- Disponibilizar o histórico de vendas.
- Disponibilizar relatórios básicos de estoque e vendas.
- Estruturar a aplicação utilizando o padrão arquitetural MVC.

# Capabilities

## New Capabilities

- `product-management`: gerenciamento do cadastro de produtos.
- `inventory-management`: controle de estoque, entradas e identificação de estoque baixo.
- `sales-management`: registro e consulta de vendas.
- `report-management`: geração de relatórios de estoque e vendas.

## Modified Capabilities

Nenhuma. Esta proposta corresponde à implementação inicial do sistema.

# Impact

- Criação da estrutura inicial da aplicação.
- Criação dos modelos de domínio.
- Criação dos controladores responsáveis pelas operações do sistema.
- Criação das interfaces de interação com os usuários.
- Implementação da persistência de dados.
- Implementação das regras de negócio.
- Criação de testes para validação dos comportamentos esperados.

# Out of Scope

- Controle financeiro completo da empresa.
- Folha de pagamento dos funcionários.
- Emissão de nota fiscal.
- Integração com bancos.
- Integração com fornecedores.
- Aplicativo para celular.
- Sistema de entrega de produtos.