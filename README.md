# PlayNest API

API REST para catálogo, biblioteca pessoal e avaliações de jogos. Projeto da disciplina de Desenvolvimento Backend com Spring Boot - UNESC.

**Integrantes:** Matheus Mantovani e Arthur Meira.

## Escopo da entrega atual

Esta etapa implementa os CRUDs e relacionamentos do DER. A autenticação JWT e as permissões de `ADMIN` serão adicionadas na próxima etapa; por isso, nesta versão os endpoints estão temporariamente públicos para que os CRUDs possam ser testados.

## Tecnologias

- Java 17 e Spring Boot 3
- Spring Web, Spring Data JPA e Bean Validation
- PostgreSQL
- Flyway para criação versionada do banco
- Lombok

## Estrutura

```
src/main/java/br/com/playnest/api
├── controller  # Endpoints HTTP
├── service     # Regras de negócio
├── repository  # Acesso aos dados via JPA
├── entity      # Mapeamento das tabelas
├── dto         # Objetos de entrada e saída da API
└── exception   # Tratamento centralizado de erros
```

## Banco de dados

Crie o banco PostgreSQL:

```sql
CREATE DATABASE playnest;
```

Por padrão, a aplicação usa `postgres` / `postgres` em `localhost:5432`. Caso necessário, informe as variáveis abaixo antes de iniciar:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/playnest
export DB_USERNAME=postgres
export DB_PASSWORD=sua_senha
```

O Flyway executa automaticamente `V1__cria_tabelas_iniciais.sql`. O Hibernate está configurado com `validate`, portanto ele valida o esquema, mas não cria ou altera tabelas por conta própria.

## Como executar

```bash
mvn spring-boot:run
```

A API inicia em `http://localhost:8080`.

## Entidades e regras

| Entidade | Regra principal |
| --- | --- |
| Usuário | E-mail único e criação automática de uma única biblioteca. |
| Biblioteca | Relação 1:1 com usuário. |
| Jogo | Pode ter várias categorias. |
| Categoria | Pode classificar vários jogos. |
| BibliotecaJogo | Impede o mesmo jogo duplicado na mesma biblioteca. |
| Avaliação | Uma por usuário/jogo; nota de 1 a 5. |

## Fluxo de teste rápido

1. Crie categorias (`POST /api/categorias`).
2. Crie um jogo apontando os IDs das categorias (`POST /api/jogos`).
3. Crie um usuário (`POST /api/usuarios`). A biblioteca é criada automaticamente.
4. Adicione o jogo à biblioteca do usuário (`POST /api/bibliotecas/usuario/{usuarioId}/jogos`).
5. Crie uma avaliação (`POST /api/avaliacoes`).

### Exemplos de requisição

`POST /api/categorias`

```json
{ "nome": "RPG", "descricao": "Jogos de interpretação" }
```

`POST /api/jogos`

```json
{
  "titulo": "Elden Ring",
  "descricao": "Jogo de ação e RPG em mundo aberto.",
  "preco": 249.90,
  "dataLancamento": "2022-02-25",
  "ativo": true,
  "categoriaIds": [1]
}
```

`POST /api/usuarios`

```json
{
  "nome": "Matheus Mantovani",
  "email": "matheus@playnest.com",
  "senha": "senha123",
  "role": "USUARIO"
}
```

`POST /api/bibliotecas/usuario/1/jogos`

```json
{ "jogoId": 1, "status": "JOGANDO" }
```

`POST /api/avaliacoes`

```json
{ "usuarioId": 1, "jogoId": 1, "nota": 5, "comentario": "Excelente jogo." }
```

## Endpoints

| Recurso | Operações |
| --- | --- |
| `/api/usuarios` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/categorias` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/jogos` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/bibliotecas` | GET, GET `/usuario/{usuarioId}` |
| `/api/bibliotecas/usuario/{usuarioId}/jogos` | POST |
| `/api/bibliotecas/jogos/{vinculoId}/status` | PATCH com parâmetro `status` |
| `/api/bibliotecas/jogos/{vinculoId}` | DELETE |
| `/api/avaliacoes` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/avaliacoes/jogo/{jogoId}` | GET |
