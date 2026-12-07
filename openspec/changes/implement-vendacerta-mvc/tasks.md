# Tarefas — Implementação do VendaCerta MVC

## 0. Decisões pendentes e pré-condições

- [x] 0.1 Aprovar e registrar a stack definitiva, resolvendo o conflito entre as instruções do repositório (MySQL e API REST) e o `openspec/config.yaml` (MySQL, Thymeleaf e renderização no servidor); não iniciar tarefas dependentes de persistência, Controller ou View antes dessa decisão. **Verificação:** proposta, design, configuração e instruções do projeto estão coerentes e não deixam duas stacks simultaneamente aplicáveis.
- [x] 0.2 Definir e aprovar os campos obrigatórios de `Product`, suas restrições e os critérios de pesquisa, incluindo a decisão sobre código de barras. **Requisitos:** RF01, RF02, RF03. **Verificação:** regras de obrigatoriedade, formato, unicidade e pesquisa estão documentadas com exemplos válidos e inválidos.
- [x] 0.3 Definir e aprovar se o cadastro de produto pode informar estoque inicial ou se todo saldo inicial deve ser criado por uma entrada de estoque. **Requisitos:** RF01, RF06, RF07. **Verificação:** existe uma única regra aprovada para criação do saldo e de sua movimentação correspondente.
- [x] 0.4 Definir e aprovar as restrições da quantidade mínima de reposição, incluindo valor padrão e possibilidade de zero. **Requisitos:** RF01, RF02, RF08, RF12. **Verificação:** limites e mensagens de validação estão documentados.
- [x] 0.5 Confirmar que as quantidades serão exclusivamente inteiras e que produtos vendidos por peso ou quantidade fracionária permanecem fora desta mudança. **Requisitos:** RF06, RF09. **Verificação:** tipos de dados e validações refletem a decisão aprovada.
- [x] 0.6 Definir e aprovar como os atores “funcionário” e “responsável” serão tratados nesta mudança, considerando que autenticação e autorização não possuem requisitos funcionais especificados. **Requisitos:** RF01–RF13. **Verificação:** fica explícito se os termos representam apenas atores dos cenários ou se uma nova especificação será necessária antes de implementar controle de acesso.
- [ ] 0.7 Confirmar que cancelamento de venda e exportação de relatórios permanecem fora do escopo desta mudança, pois não existem requisitos aprovados para esses comportamentos. **Requisitos:** RF09–RF13. **Verificação:** nenhuma tarefa de implementação ou teste inclui cancelamento ou exportação.
- [x] 0.8 Definir e aprovar a estratégia técnica de concorrência para impedir estoque negativo em vendas simultâneas, sem alterar o comportamento funcional especificado. **Requisitos:** RF07, RF09. **Verificação:** o design identifica o mecanismo de controle, o limite transacional e o cenário de teste concorrente.

## 1. Estrutura base e persistência compartilhada

- [x] 1.1 **Model:** criar a estrutura de pacotes/camadas para domínio, serviços e persistência, mantendo regras de negócio fora de Controllers e Views. **Requisitos:** suporte arquitetural a RF01–RF13. **Depende de:** 0.1. **Verificação:** dependências entre camadas respeitam o MVC descrito no design.
- [x] 1.2 **Controller:** criar a estrutura comum de tratamento de validações e erros, sem expor detalhes internos ou dados sensíveis. **Requisitos:** suporte a cenários inválidos de RF01, RF02, RF06, RF09 e RF13. **Depende de:** 0.1. **Verificação:** uma requisição inválida de exemplo produz mensagem compreensível e não persiste alterações.
- [x] 1.3 **View:** criar o layout base, a navegação entre Produtos, Estoque, Vendas e Relatórios e os componentes comuns de confirmação, erro e estado vazio na tecnologia aprovada. **Requisitos:** suporte de apresentação a RF01–RF13. **Depende de:** 0.1 e 0.6. **Verificação:** todas as áreas previstas são acessíveis e os três tipos de feedback são exibidos sem regra de negócio na View.
- [x] 1.4 **Model:** configurar o banco relacional aprovado, o esquema inicial e a estratégia de criação/evolução das tabelas de produtos, movimentações, vendas e itens. **Requisitos:** suporte de persistência a RF01–RF13. **Depende de:** 0.1–0.5. **Verificação:** o esquema é criado em ambiente limpo e preserva os relacionamentos definidos no design.
- [x] 1.5 **Testes de integração:** preparar banco isolado e infraestrutura de testes para repositórios, transações e camada HTTP/MVC. **Requisitos:** suporte de teste a RF01–RF13. **Depende de:** 1.1–1.4. **Verificação:** um teste mínimo de contexto e persistência executa com sucesso e sem usar dados do ambiente de desenvolvimento.

## 2. Módulo de gerenciamento de produtos

### 2.1 Model

- [x] 2.1.1 Implementar `Product` com identificador estável, campos aprovados, preço de precisão fixa, quantidade atual, quantidade mínima e indicador de exclusão lógica. **Requisitos:** RF01, RF02, RF04, RF05, RF08. **Depende de:** 0.2–0.5 e 1.4. **Verificação:** a entidade representa todos os dados aprovados e não permite estados inválidos.
- [x] 2.1.2 Implementar validações de cadastro e alteração de produto no domínio/serviço, preservando os dados anteriores quando uma alteração for rejeitada. **Requisitos:** RF01, RF02. **Depende de:** 2.1.1. **Verificação:** dados válidos são aceitos e cada limite inválido aprovado é rejeitado sem alteração persistida.
- [x] 2.1.3 Implementar repositório para criar, atualizar, localizar por identificador, listar e pesquisar produtos ativos com consultas parametrizadas. **Requisitos:** RF01, RF02, RF03. **Depende de:** 2.1.1. **Verificação:** buscas retornam somente correspondências ativas e termos malformados não alteram a consulta.
- [x] 2.1.4 Implementar serviço de consulta com resultado explícito para listagem vazia e pesquisa sem correspondências. **Requisitos:** RF03. **Depende de:** 2.1.3. **Verificação:** os três cenários de RF03 produzem resultados distinguíveis para apresentação.
- [x] 2.1.5 Implementar exclusão lógica e aplicar o filtro de produto ativo nas consultas operacionais e na disponibilidade para novas vendas. **Requisitos:** RF04. **Depende de:** 2.1.3. **Verificação:** o produto excluído deixa o cadastro ativo sem remoção física de seus dados.

### 2.2 Controller

- [x] 2.2.1 Implementar endpoints/ações de exibição e submissão do cadastro, com validação de entrada e confirmação de sucesso. **Requisitos:** RF01. **Depende de:** 2.1.2. **Verificação:** entradas válidas e inválidas seguem os cenários de RF01.
- [x] 2.2.2 Implementar endpoints/ações de exibição e submissão da alteração, mantendo o identificador e apresentando erros sem perder os dados informados. **Requisitos:** RF02. **Depende de:** 2.1.2 e 2.1.3. **Verificação:** alteração válida persiste; alteração inválida preserva o registro anterior.
- [x] 2.2.3 Implementar endpoints/ações de listagem e pesquisa de produtos ativos. **Requisitos:** RF03. **Depende de:** 2.1.4. **Verificação:** listagem, pesquisa com resultado e pesquisa vazia retornam os estados de apresentação corretos.
- [x] 2.2.4 Implementar ações de solicitação, confirmação e cancelamento da exclusão lógica. **Requisitos:** RF04. **Depende de:** 2.1.5. **Verificação:** somente a confirmação exclui logicamente o produto e ambas as escolhas geram a navegação esperada.

### 2.3 View

- [x] 2.3.1 Criar formulário de cadastro com campos, mensagens de validação e confirmação aprovados. **Requisitos:** RF01. **Depende de:** 2.2.1. **Verificação:** o formulário permite corrigir cada campo inválido sem perder os demais valores.
- [x] 2.3.2 Criar formulário de alteração preenchido com os dados atuais e mensagens de validação. **Requisitos:** RF02. **Depende de:** 2.2.2. **Verificação:** o identificador não é alterável e erros mantêm o registro anterior.
- [x] 2.3.3 Criar listagem e pesquisa de produtos ativos, incluindo mensagens para cadastro e resultado vazios. **Requisitos:** RF03. **Depende de:** 2.2.3. **Verificação:** os três cenários de RF03 são observáveis na interface.
- [x] 2.3.4 Criar diálogo/tela de confirmação de exclusão com opções explícitas para confirmar e cancelar. **Requisitos:** RF04. **Depende de:** 2.2.4. **Verificação:** cancelar não modifica o produto; confirmar mostra sucesso e o remove da lista ativa.

### 2.4 Testes

- [x] 2.4.1 **Testes unitários:** cobrir validações, preservação do identificador, pesquisa e exclusão lógica no domínio/serviço. **Requisitos:** RF01–RF04. **Verificação:** casos válidos, inválidos e limites aprovados passam isoladamente.
- [x] 2.4.2 **Testes de integração:** cobrir persistência e fluxo Controller–Model de cadastro, alteração, consulta, pesquisa e exclusão lógica. **Requisitos:** RF01–RF04. **Verificação:** banco e respostas/Views refletem o estado esperado após cada operação.
- [ ] 2.4.3 **Testes de aceitação:** automatizar todos os cenários de RF01, RF02, RF03 e RF04, incluindo cancelamento da exclusão e preservação do produto associado a vendas anteriores após a infraestrutura de vendas existir. **Depende de:** 2.4.1, 2.4.2 e 4.1.2. **Verificação:** cada cenário possui evidência de execução e resultado esperado.

## 3. Módulo de gerenciamento de estoque

### 3.1 Model

- [x] 3.1.1 Implementar `StockMovement` com vínculo ao produto, tipo de movimento, quantidade inteira positiva e dados necessários para auditoria do saldo. **Requisitos:** RF06, RF07. **Depende de:** 2.1.1. **Verificação:** entradas e saídas podem ser distinguidas e vinculadas ao produto sem permitir quantidade inválida.
- [x] 3.1.2 Implementar repositórios de movimentação e consulta de saldo, com consultas parametrizadas. **Requisitos:** RF05, RF06, RF07. **Depende de:** 3.1.1. **Verificação:** saldo e histórico persistido correspondem às movimentações concluídas.
- [x] 3.1.3 Implementar serviço transacional de entrada que valide produto ativo e quantidade inteira positiva, registre a movimentação e atualize o saldo atomicamente. **Requisitos:** RF06, RF07. **Depende de:** 3.1.2. **Verificação:** sucesso atualiza movimento e saldo; falha não altera nenhum deles.
- [x] 3.1.4 Implementar serviço de consulta do estoque atual dos produtos ativos. **Requisitos:** RF05. **Depende de:** 2.1.3 e 3.1.2. **Verificação:** cada produto consultado apresenta seu saldo persistido correto.
- [x] 3.1.5 Implementar regra de estoque baixo usando `quantidade atual <= quantidade mínima`. **Requisitos:** RF08. **Depende de:** 2.1.1. **Verificação:** valores abaixo, iguais e acima do mínimo produzem as classificações especificadas.
- [x] 3.1.6 Implementar operação transacional reutilizável de saída de estoque, rejeitando saldo insuficiente e impedindo saldo negativo conforme a estratégia de concorrência aprovada. **Requisitos:** RF07, RF09. **Depende de:** 0.8, 3.1.2. **Verificação:** saída válida reduz o saldo; saída inválida ou concorrente não cria movimento parcial nem saldo negativo.

### 3.2 Controller

- [x] 3.2.1 Implementar endpoint/ação de consulta de estoque com saldo atual e indicação de estoque baixo. **Requisitos:** RF05, RF08. **Depende de:** 3.1.4 e 3.1.5. **Verificação:** a resposta contém os valores e classificações calculados pelo Model.
- [x] 3.2.2 Implementar endpoints/ações de exibição e submissão de entrada, validando a estrutura dos dados e apresentando sucesso ou correções necessárias. **Requisitos:** RF06, RF07. **Depende de:** 3.1.3. **Verificação:** quantidades zero, negativas ou não inteiras são rejeitadas sem alteração de saldo.

### 3.3 View

- [x] 3.3.1 Criar consulta de estoque com produto, quantidade disponível e indicação visual de estoque baixo. **Requisitos:** RF05, RF08. **Depende de:** 3.2.1. **Verificação:** produtos abaixo, no limite e acima do mínimo são apresentados corretamente.
- [x] 3.3.2 Criar formulário de entrada com seleção de produto ativo, quantidade e mensagens de sucesso/erro. **Requisitos:** RF06, RF07. **Depende de:** 3.2.2. **Verificação:** entrada válida atualiza o saldo exibido e entrada inválida mantém o saldo anterior.

### 3.4 Testes

- [x] 3.4.1 **Testes unitários:** cobrir validação de quantidade, soma de entrada, subtração de saída, bloqueio de saldo negativo e classificação de estoque baixo. **Requisitos:** RF06, RF07, RF08. **Verificação:** casos de zero, negativo, não inteiro, limite mínimo e saldo insuficiente passam.
- [x] 3.4.2 **Testes de integração:** cobrir persistência atômica de entrada e saída, rollback em falha e controle de concorrência aprovado. **Requisitos:** RF06, RF07, RF09. **Verificação:** nenhuma execução falha ou simultânea deixa saldo ou movimentação parcial.
- [x] 3.4.3 **Testes de integração MVC/HTTP:** cobrir consulta do estoque e registro de entrada com dados válidos e inválidos. **Requisitos:** RF05–RF08. **Verificação:** respostas, mensagens e estado persistido correspondem a cada cenário.
- [x] 3.4.4 **Testes de aceitação:** automatizar todos os cenários de RF05, RF06, RF07 e RF08. **Depende de:** 3.4.1–3.4.3. **Verificação:** cada cenário possui evidência de execução e resultado esperado.

## 4. Módulo de gerenciamento de vendas

### 4.1 Model

- [x] 4.1.1 Implementar `Sale` com data, itens obrigatórios e total monetário de precisão fixa. **Requisitos:** RF09, RF10, RF11. **Depende de:** 2.1.1. **Verificação:** uma venda sem itens é inválida e o total representa a soma de seus itens.
- [x] 4.1.2 Implementar `SaleItem` com vínculo à venda e ao produto, quantidade inteira positiva e cópia imutável do preço unitário aplicado. **Requisitos:** RF09, RF10, RF04. **Depende de:** 4.1.1. **Verificação:** alteração posterior do preço ou exclusão lógica do produto não altera o item histórico.
- [x] 4.1.3 Implementar repositórios de venda e itens com carregamento dos detalhes necessários ao histórico. **Requisitos:** RF09, RF11. **Depende de:** 4.1.1 e 4.1.2. **Verificação:** uma venda persistida pode ser recuperada com data, itens, preços e total.
- [x] 4.1.4 Implementar cálculo do subtotal de cada item e do total da venda com `BigDecimal`/representação fixa aprovada. **Requisitos:** RF10. **Depende de:** 4.1.2. **Verificação:** o exemplo de 2 × R$ 10,00 mais 3 × R$ 5,00 resulta em R$ 35,00.
- [x] 4.1.5 Implementar serviço transacional de venda que valide produtos ativos, quantidades e estoque de todos os itens antes de persistir venda, itens, saídas e novos saldos. **Requisitos:** RF07, RF09, RF10. **Depende de:** 3.1.6, 4.1.3 e 4.1.4. **Verificação:** qualquer item inválido ou sem estoque provoca rollback integral.
- [x] 4.1.6 Implementar serviço de histórico de vendas com retorno de data, itens e total e estado explícito para histórico vazio. **Requisitos:** RF11. **Depende de:** 4.1.3. **Verificação:** histórico preenchido e vazio são distinguíveis para apresentação.

### 4.2 Controller

- [x] 4.2.1 Implementar endpoints/ações para montar e submeter venda com um ou mais itens, validando a estrutura da entrada e delegando regras ao serviço. **Requisitos:** RF09, RF10. **Depende de:** 4.1.5. **Verificação:** venda válida confirma o total; qualquer item inválido retorna mensagem sem alteração parcial.
- [x] 4.2.2 Implementar endpoints/ações de histórico e detalhe de venda. **Requisitos:** RF11. **Depende de:** 4.1.6. **Verificação:** a consulta apresenta data, itens e total ou informa histórico vazio.

### 4.3 View

- [x] 4.3.1 Criar interface de registro de venda com inclusão de múltiplos produtos ativos, quantidades e apresentação do total calculado pelo sistema. **Requisitos:** RF09, RF10. **Depende de:** 4.2.1. **Verificação:** permite ao menos um item, múltiplos itens e correção de erros de quantidade/estoque.
- [x] 4.3.2 Criar histórico e detalhe de vendas com data, itens, preços aplicados e total, incluindo estado vazio. **Requisitos:** RF11. **Depende de:** 4.2.2. **Verificação:** os dois cenários de RF11 são observáveis na interface.

### 4.4 Testes

- [x] 4.4.1 **Testes unitários:** cobrir itens obrigatórios, quantidades positivas, cálculo monetário, cópia do preço unitário e validação de estoque. **Requisitos:** RF09, RF10. **Verificação:** casos unitários e múltiplos, limites e exemplo monetário especificado passam.
- [x] 4.4.2 **Testes de integração:** cobrir transação completa de venda, atualização de todos os saldos, criação das saídas e rollback integral por estoque insuficiente ou falha. **Requisitos:** RF07, RF09. **Verificação:** venda, itens, movimentos e saldos sempre são confirmados ou revertidos juntos.
- [x] 4.4.3 **Testes de integração:** simular vendas concorrentes sobre o mesmo produto conforme a estratégia aprovada. **Requisitos:** RF07, RF09. **Verificação:** o total vendido nunca excede o saldo inicial e nenhum saldo fica negativo.
- [x] 4.4.4 **Testes de integração MVC/HTTP:** cobrir registro de venda e consulta de histórico/detalhe. **Requisitos:** RF09–RF11. **Verificação:** respostas, mensagens e banco correspondem aos cenários de sucesso, erro e vazio.
- [x] 4.4.5 **Testes de aceitação:** automatizar todos os cenários de RF09, RF10 e RF11, incluindo venda com múltiplos produtos e preservação do preço histórico. **Depende de:** 4.4.1–4.4.4. **Verificação:** cada cenário possui evidência de execução e resultado esperado.

## 5. Módulo de gerenciamento de relatórios

### 5.1 Model

- [ ] 5.1.1 Implementar consulta de relatório de estoque com produto, quantidade disponível, quantidade mínima e indicação de estoque baixo. **Requisitos:** RF12. **Depende de:** 3.1.4 e 3.1.5. **Verificação:** dados e classificação coincidem com o estoque atual e existe resultado explícito para ausência de produtos.
- [ ] 5.1.2 Implementar objeto de período e validação de data inicial menor ou igual à data final. **Requisitos:** RF13. **Depende de:** 1.1. **Verificação:** período válido é aceito e período invertido é rejeitado com erro identificável.
- [ ] 5.1.3 Implementar consulta parametrizada de vendas por período, incluindo os limites do período aprovado, quantidade de vendas e soma monetária total. **Requisitos:** RF13. **Depende de:** 4.1.3 e 5.1.2. **Verificação:** somente vendas do período são agregadas; período vazio retorna quantidade e valor zero.

### 5.2 Controller

- [ ] 5.2.1 Implementar endpoint/ação do relatório de estoque e tratamento do estado sem produtos. **Requisitos:** RF12. **Depende de:** 5.1.1. **Verificação:** o Controller entrega todos os campos especificados ou a mensagem de ausência.
- [ ] 5.2.2 Implementar endpoint/ação do relatório de vendas por período, validando datas e apresentando resultados ou erro compreensível. **Requisitos:** RF13. **Depende de:** 5.1.3. **Verificação:** períodos com vendas, sem vendas e inválidos seguem os cenários da especificação.

### 5.3 View

- [ ] 5.3.1 Criar relatório de estoque com quantidades atual/mínima, indicação de estoque baixo e estado sem produtos. **Requisitos:** RF12. **Depende de:** 5.2.1. **Verificação:** os dois cenários de RF12 são observáveis sem cálculo de regra na View.
- [ ] 5.3.2 Criar seleção de período e relatório de vendas com lista, quantidade de vendas, valor total, estado vazio e mensagem de período inválido. **Requisitos:** RF13. **Depende de:** 5.2.2. **Verificação:** os três cenários de RF13 são observáveis na interface.

### 5.4 Testes

- [ ] 5.4.1 **Testes unitários:** cobrir classificação usada no relatório de estoque, validação de período e agregação de quantidade/valor de vendas. **Requisitos:** RF12, RF13. **Verificação:** limites de estoque, datas iguais/invertidas e período vazio passam.
- [ ] 5.4.2 **Testes de integração:** cobrir consultas parametrizadas dos dois relatórios e agregação por período. **Requisitos:** RF12, RF13. **Verificação:** resultados são obtidos do banco com filtros e totais corretos.
- [ ] 5.4.3 **Testes de integração MVC/HTTP:** cobrir relatórios preenchidos, vazios e período inválido. **Requisitos:** RF12, RF13. **Verificação:** respostas e Views apresentam os estados especificados.
- [ ] 5.4.4 **Testes de aceitação:** automatizar todos os cenários de RF12 e RF13. **Depende de:** 5.4.1–5.4.3. **Verificação:** cada cenário possui evidência de execução e resultado esperado.

## 6. Validação integrada e conclusão da mudança

- [ ] 6.1 Executar a suíte completa de testes unitários e registrar o resultado. **Requisitos:** RF01–RF13. **Depende de:** 2.4.1, 3.4.1, 4.4.1 e 5.4.1. **Verificação:** todos os testes unitários passam sem falhas ocultadas.
- [ ] 6.2 Executar a suíte completa de testes de integração, incluindo persistência, MVC/HTTP, rollback e concorrência, e registrar o resultado. **Requisitos:** RF01–RF13. **Depende de:** 2.4.2, 3.4.2–3.4.3, 4.4.2–4.4.4 e 5.4.2–5.4.3. **Verificação:** todos os testes de integração passam no banco aprovado.
- [ ] 6.3 Executar todos os testes de aceitação e montar uma matriz de rastreabilidade entre RF01–RF13, cenários e evidências. **Requisitos:** RF01–RF13. **Depende de:** 2.4.3, 3.4.4, 4.4.5 e 5.4.4. **Verificação:** cada requisito e cada cenário das quatro especificações possuem ao menos uma evidência aprovada.
- [ ] 6.4 Executar o build e a suíte completa com Maven usando o comando definido pelo projeto. **Requisitos:** RF01–RF13. **Depende de:** 6.1–6.3. **Verificação:** build termina com sucesso, sem testes ignorados indevidamente.
- [ ] 6.5 Revisar o código quanto à separação MVC, validação de entradas, consultas parametrizadas, limites transacionais, ausência de segredos e aderência ao escopo. **Requisitos:** RF01–RF13. **Depende de:** 6.4. **Verificação:** revisão não encontra regra de negócio em View/Controller nem funcionalidade fora da proposta.
- [ ] 6.6 Atualizar a documentação técnica e operacional apenas com as decisões aprovadas e o comportamento efetivamente implementado. **Requisitos:** RF01–RF13. **Depende de:** 6.5. **Verificação:** documentação, proposta, design, especificações e implementação não apresentam contradições.
- [ ] 6.7 Realizar revisão humana final dos critérios de aceitação e obter aprovação para concluir a mudança. **Requisitos:** RF01–RF13. **Depende de:** 6.6. **Verificação:** todos os requisitos, testes e tarefas estão aprovados e nenhuma pendência permanece aberta.
