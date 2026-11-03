# PlayNest API

API REST para catálogo, biblioteca pessoal e avaliações de jogos. Projeto da disciplina de Desenvolvimento Backend com Spring Boot - UNESC.

**Integrantes:** Matheus Mantovani e Arthur Meira.

## Segurança

A API usa Spring Security sem sessão (stateless), senha protegida com BCrypt e JWT assinado. O cadastro e o login são públicos; os demais endpoints seguem as permissões abaixo.

| Recurso | Acesso |
| --- | --- |
| `POST /auth/registro` e `POST /auth/login` | Público |
| Leitura de jogos, categorias e avaliações | Público |
| Criar, editar ou remover jogos e categorias | `ADMIN` |
| Gerenciar usuários | `ADMIN` |
| Biblioteca e criação/edição de avaliações | Usuário autenticado |

Crie uma conta normal por `POST /auth/registro`. Para o primeiro administrador de desenvolvimento, promova uma conta diretamente no PostgreSQL e faça login novamente para receber um token com a nova permissão:

```sql
UPDATE usuarios SET role = 'ADMIN' WHERE email = 'seu-email@exemplo.com';
```

Em cada chamada protegida, envie o token retornado pelo login:

```http
Authorization: Bearer <token>
```

## Tecnologias

- Java 17 e Spring Boot 3
- Spring Web, Spring Data JPA e Bean Validation
- Spring Security, BCrypt e JWT (java-jwt)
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
export JWT_SECRET=uma-chave-longa-aleatoria-com-pelo-menos-32-caracteres
```

O Flyway executa automaticamente `V1__cria_tabelas_iniciais.sql`. O Hibernate está configurado com `validate`, portanto ele valida o esquema, mas não cria ou altera tabelas por conta própria.

## Como executar

```bash
mvn spring-boot:run
```

A API inicia em `http://localhost:8080`.

Ao acessar esse endereço no navegador, também é exibida a interface web do
PlayNest. Ela consome a própria API e permite demonstrar o catálogo, cadastro,
login, gerenciamento dos jogos da biblioteca e publicação, edição e exclusão
de avaliações próprias. A área administrativa gerencia jogos, categorias e
usuários.

### Swagger e OpenAPI

- [Swagger UI](http://localhost:8080/swagger-ui.html)
- [Especificação JSON](http://localhost:8080/v3/api-docs)
- [Especificação YAML](http://localhost:8080/v3/api-docs.yaml)

Para testar operações protegidas, execute `POST /auth/login` no Swagger,
copie o valor de `token` e cole em **Authorize**, no campo `bearerAuth`.
Use uma conta com o perfil `ADMIN` para as operações administrativas.

As anotações seguem o modelo da pasta `security`. Cada controller implementa
uma interface em `br.com.playnest.api.doc`, e `OpenAPIConfig` define os dados
da API e o esquema JWT.

### Desenvolvimento local sem PostgreSQL

Para testar a API rapidamente, sem instalar o PostgreSQL, existe o perfil `dev`.
Ele usa um banco H2 temporário em memória e aplica a mesma migration do Flyway:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Os dados são descartados quando a aplicação é encerrada. O perfil padrão continua
configurado para PostgreSQL e deve ser usado na entrega do projeto.

O perfil `dev` também cria dados apenas para a demonstração, incluindo a conta
administrativa abaixo:

```text
E-mail: admin@playnest.local
Senha: admin123
```

Depois de iniciar a aplicação, abra `http://localhost:8080` no navegador. Para
a apresentação, use essa conta para mostrar as funções administrativas; também
é possível criar uma conta comum diretamente pela interface.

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

1. Crie uma conta com `POST /auth/registro` e faça login em `POST /auth/login`.
2. Promova a conta a `ADMIN` no banco, caso precise criar categorias ou jogos, e faça login outra vez.
3. Envie o token no header `Authorization` para criar categorias e jogos.
4. Use uma conta autenticada para adicionar o jogo à biblioteca e criar uma avaliação.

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

`POST /auth/registro`

```json
{
  "nome": "Matheus Mantovani",
  "email": "matheus@playnest.com",
  "senha": "senha123"
}
```

`POST /auth/login`

```json
{ "email": "matheus@playnest.com", "senha": "senha123" }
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
| `/auth` | `POST /registro`, `POST /login` |
| `/api/usuarios` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/categorias` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/jogos` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/bibliotecas` | GET, GET `/usuario/{usuarioId}` |
| `/api/bibliotecas/usuario/{usuarioId}/jogos` | POST |
| `/api/bibliotecas/jogos/{vinculoId}/status` | PATCH com parâmetro `status` |
| `/api/bibliotecas/jogos/{vinculoId}` | DELETE |
| `/api/avaliacoes` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/avaliacoes/jogo/{jogoId}` | GET |
