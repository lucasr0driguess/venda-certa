# MySQL no Docker

O arquivo compose.yaml inicia MySQL 8.4 com banco e usuário vendacerta.
A porta 3307 é publicada apenas em 127.0.0.1. Os dados ficam no volume
vendacerta_mysql-data e persistem após parar ou recriar o container.

As senhas locais geradas estão no arquivo .env, ignorado pelo Git.
Para preparar outro ambiente, copie .env.example para .env e preencha as
duas senhas antes de iniciar.

## Comandos

Na raiz do projeto:

```powershell
docker compose up -d --wait
docker compose ps
docker compose stop
docker compose start
```

## Conectar a aplicação

O Docker Compose e a aplicação Spring Boot leem o arquivo .env automaticamente.
Execute os comandos na raiz do projeto:

```powershell
docker compose up -d --wait
mvn spring-boot:run
```

Utilize um JDK 17 ou superior e ajuste JAVA_HOME caso necessário.
As variáveis já definidas no ambiente têm prioridade sobre o arquivo .env.
Mantenha o arquivo .env fora do versionamento; use .env.example como modelo.
As tabelas são criadas pelas migrações Flyway quando a aplicação iniciar.
O container cria inicialmente somente o banco e os usuários.

Para acessar por um cliente de banco: host 127.0.0.1, porta 3307, banco
vendacerta, usuário vendacerta e senha DB_PASSWORD do .env.
