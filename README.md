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
| IA: `GET /api/ia/test` e `GET /api/ia/comparar` | Usuário autenticado |
| IA: `GET /api/ia/descricao`, `GET /api/ia/categorias` e `GET /api/categorias/sugerir` | `ADMIN` |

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
- LangChain4j 1.4.0 e API da OpenAI (modelo `gpt-4o-mini`)

## Estrutura

```
src/main/java/br/com/playnest/api
├── ai          # Interface JogoAIAssistant (operações de IA)
├── config      # Segurança, JWT, OpenAPI, OpenAiConfig e dados de demonstração
├── controller  # Endpoints HTTP
├── doc         # Interfaces com a documentação Swagger dos controllers
├── service     # Regras de negócio (inclui IAService)
├── repository  # Acesso aos dados via JPA
├── entity      # Mapeamento das tabelas
├── dto         # Objetos de entrada e saída da API
└── exception   # Tratamento centralizado de erros
src/main/resources/prompts  # Templates de prompt (.st) usados pela IA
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

## Integração com Inteligência Artificial

A API usa o [LangChain4j](https://docs.langchain4j.dev/) com a API da OpenAI para
gerar descrições de jogos, sugerir categorias e comparar jogos.

### Configuração da chave

A chave **nunca** deve ser escrita no código ou enviada ao Git. Crie uma chave em
*platform.openai.com → API keys* e informe-a pela variável de ambiente
`OPENAI_API_KEY` antes de iniciar a aplicação.

No PowerShell (Windows):

```powershell
$env:OPENAI_API_KEY = "sua-chave"
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

No Bash (Linux/macOS):

```bash
export OPENAI_API_KEY=sua-chave
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

As demais opções ficam em `application.yml`:

```yaml
playnest:
  ia:
    openai:
      api-key: ${OPENAI_API_KEY:}
      model: ${OPENAI_MODEL:gpt-4o-mini}   # modelo configurável
      temperature: 0.2
      timeout-seconds: 30
      max-retries: 1
```

**Sem a chave, a aplicação inicia normalmente.** O catálogo, o login, a biblioteca,
as avaliações e o cadastro manual de jogos continuam funcionando; apenas os recursos
de IA respondem com HTTP 503 e uma mensagem explicando que a chave não está configurada.

### Como funciona

| Arquivo | Responsabilidade |
| --- | --- |
| `config/OpenAiConfig.java` | Cria o `ChatModel` da OpenAI (somente quando há chave). |
| `ai/JogoAIAssistant.java` | Interface com as operações de IA do catálogo. |
| `service/IAService.java` | Implementa a interface: valida os parâmetros, preenche os templates com `PromptTemplate`, chama o modelo e valida as respostas. |
| `controller/IAController.java` | Endpoints `/api/ia/*`, sem regras de negócio. |
| `doc/IAControllerDoc.java` | Documentação Swagger dos endpoints de IA. |
| `resources/prompts/*.st` | Templates `gerar-descricao.st`, `sugerir-categorias.st` e `comparar-jogos.st`. |

Os templates são lidos pelo classpath, portanto funcionam também no JAR gerado
por `mvn package`.

### Endpoints de IA

Todos exigem o header `Authorization: Bearer <token>`.

| Endpoint | Acesso | Retorno |
| --- | --- | --- |
| `GET /api/ia/test?prompt=Olá` | Autenticado | `{ "texto": "..." }` |
| `GET /api/ia/descricao?titulo=Minecraft&preco=99.90` | `ADMIN` | `{ "texto": "descrição de até 300 caracteres" }` |
| `GET /api/ia/categorias?termo=Minecraft` | `ADMIN` | `["Sobrevivência", "Sandbox", "Aventura"]` |
| `GET /api/categorias/sugerir?termo=Minecraft` | `ADMIN` | Mesmo formato do endpoint acima |
| `GET /api/ia/comparar?jogoA=Minecraft&jogoB=Terraria` | Autenticado | `{ "texto": "dois parágrafos" }` |

As sugestões de categorias **não** são gravadas no banco: elas apenas ajudam o
administrador a escolher ou cadastrar categorias.

### Cadastro de jogo com descrição automática

```http
POST /api/jogos?autoDescricao=true
Authorization: Bearer <token-admin>
Content-Type: application/json

{ "titulo": "Minecraft", "preco": 99.90, "categoriaIds": [1] }
```

- Com `autoDescricao=true`, a descrição pode ser omitida e é gerada pela IA antes de salvar.
- Sem o parâmetro (ou com `autoDescricao=false`), o comportamento é o mesmo de antes: a descrição é obrigatória.
- Na atualização (`PUT /api/jogos/{id}`), a descrição continua obrigatória.
- Se a IA falhar, a API responde **HTTP 503** e o jogo **não** é salvo.

### Interface web

Na área administrativa, o formulário de jogos possui:

- **Gerar descrição com IA**: preenche o campo de descrição para o administrador revisar e editar antes de salvar.
- **Gerar automaticamente ao salvar** (apenas no cadastro): usa `autoDescricao=true`.
- **Sugerir categorias com IA**: clique em uma sugestão para marcar a categoria correspondente, se já estiver cadastrada.

O formulário de categorias também sugere nomes com IA. No catálogo, usuários
autenticados podem usar **Comparar jogos com IA** para escolher dois jogos e ver a comparação.
Os botões mostram um indicador de carregamento, e as mensagens de erro da IA
(por exemplo, chave ausente ou cota esgotada) aparecem na tela.

### Dados de demonstração com IA

No perfil `dev`, as descrições dos jogos de demonstração continuam estáticas por
padrão. Para gerar a descrição de "Horizonte de Cristal" com IA na inicialização:

```powershell
$env:PLAYNEST_DEV_DESCRICAO_IA = "true"
```

Se a IA estiver indisponível, a descrição estática é usada e a aplicação inicia normalmente.

### Erros tratados

Todos os erros de IA usam o tratamento centralizado (`ApiExceptionHandler`) no formato
`{ "timestamp": "...", "status": 503, "mensagem": "..." }`:

| Situação | Mensagem (resumo) |
| --- | --- |
| Chave não configurada | Defina a variável `OPENAI_API_KEY` |
| Chave inválida | Chave inválida ou sem permissão |
| Limite de requisições (HTTP 429) | Aguarde e tente novamente |
| Saldo ou cota insuficiente (`insufficient_quota`) | Conta sem saldo ou cota |
| Timeout | A OpenAI demorou demais para responder |
| Falha de comunicação | Verifique a conexão |
| Resposta inválida da IA (vazia ou JSON inválido) | Resposta em formato inválido |

Parâmetros inválidos (vazios, muito longos, preço negativo ou não numérico)
retornam HTTP 400 no formato `{ "status": 400, "erros": { "campo": "mensagem" } }`,
sem chamar a OpenAI. Os logs registram apenas o tipo da falha, sem chaves, tokens
ou o conteúdo das respostas da OpenAI.

## Testes

```bash
mvn clean test
```

Os testes usam um `ChatModel` simulado (Mockito) e **não consomem créditos da OpenAI**.
Eles cobrem a geração de descrição, a sugestão de categorias, a comparação, o
cadastro manual, o cadastro com descrição automática, a falha da IA durante o cadastro,
o funcionamento sem chave configurada e as permissões dos endpoints.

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
| `/api/categorias` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}`, GET `/sugerir?termo=` |
| `/api/jogos` | POST (opcional `?autoDescricao=true`), GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/ia` | GET `/test`, GET `/descricao`, GET `/categorias`, GET `/comparar` |
| `/api/bibliotecas` | GET, GET `/usuario/{usuarioId}` |
| `/api/bibliotecas/usuario/{usuarioId}/jogos` | POST |
| `/api/bibliotecas/jogos/{vinculoId}/status` | PATCH com parâmetro `status` |
| `/api/bibliotecas/jogos/{vinculoId}` | DELETE |
| `/api/avaliacoes` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/api/avaliacoes/jogo/{jogoId}` | GET |
