# Digital Store API — Java / Spring Boot

A API da [Digital Store](https://frontend-projeto-scne.vercel.app) refeita em
**Java 21 + Spring Boot 4**, do zero, como projeto de aprendizado e portfólio.

A loja atual continua no ar com a API em Node/Express
([digital-store-api](https://github.com/larissakcarvalho/digital-store-api));
este repositório é a mesma loja, com o mesmo domínio e os mesmos 8 produtos de
exemplo, escrita na stack nova. A ideia é comparar as duas implementações com a
cabeça fresca — e provar a stack com projeto publicado, não com certificado.

## Estado atual

Etapa Java concluída — API completa no escopo combinado:

- `GET /produtos` — lista o catálogo na ordem de cadastro.
- `GET /produtos/{id}` — detalha um produto; id inexistente devolve 404 em
  formato padronizado.
- **CRUD de admin**: `POST /produtos` (201 + `Location`), `PUT /produtos/{id}`
  (substituição inteira) e `DELETE /produtos/{id}` (204). Entrada por DTO
  próprio (`ProdutoRequisicao`) com validação declarativa (`@Valid`): dado
  inválido devolve 400 com o mapa campo → problema; slug repetido devolve 409;
  desconto maior ou igual ao preço devolve 400 pela regra do serviço.
- **Login e cadastro com JWT** (Spring Security): `POST /auth/cadastro` e
  `POST /auth/login` devolvem `{ "token": "..." }`; senha guardada com
  BCrypt; cadastro público só cria cliente; o admin inicial nasce de
  `ADMIN_EMAIL`/`ADMIN_SENHA` na primeira subida; escrita no catálogo exige
  token com papel ADMIN — sem token ou com token de cliente, 403. O segredo
  que assina os tokens vem de `JWT_SECRET` (32+ caracteres); sem ele, a
  aplicação não sobe.
- **Persistência de verdade**: `Produto` é `@Entity` (tabela `produtos`, grade
  em `produto_tamanhos`), o repositório é um `JpaRepository` do Spring Data e
  o banco é **MySQL**, configurado por variáveis de ambiente
  (`DB_URL`/`DB_USERNAME`/`DB_PASSWORD`, ver `.env.example`).
- Na primeira subida, com a tabela vazia, o catálogo é semeado com os mesmos
  8 produtos de exemplo da loja em Node. Banco populado nunca é sobrescrito.
- **Documentação Swagger/OpenAPI** gerada do código (springdoc): interface em
  `/swagger-ui.html` (com botão Authorize pro JWT) e contrato em
  `/v3/api-docs`. `SWAGGER_ENABLED=false` fecha a documentação.
- **Endurecimento de autenticação**: limite de tentativas em
  `/auth/cadastro|login` (por IP e, no login, por conta — 429 com
  `Retry-After`), senha de 8 a 72 bytes (teto do BCrypt), login com tempo
  equalizado para e-mail inexistente e validade do JWT com teto de 7 dias.
- **CORS por allowlist** (`CORS_ORIGENS`, separadas por vírgula; padrão só o
  front local `http://localhost:4200`) e **perfil de produção**
  (`SPRING_PROFILES_ACTIVE=prod`: `ddl-auto=validate`, sem SQL no log, banco
  só por variável de ambiente e Swagger fechado por padrão). O MySQL do
  `docker-compose.yml` escuta só em `127.0.0.1`.
- Testes de rota com MockMvc contra H2 em memória (catálogo, CRUD com token
  de admin, cadastro/login e a porta fechada pra cliente e anônimo) e testes
  unitários do serviço com Mockito: `mvn test` roda sem MySQL instalado e
  prova a persistência junto.

## Como rodar

Pré-requisitos: **JDK 21**, **Maven 3.9+** e **Docker** (pro MySQL local).

```bash
docker compose up -d  # sobe o MySQL com as credenciais padrão de dev
export JWT_SECRET="um-segredo-seu-com-pelo-menos-32-caracteres"
export ADMIN_EMAIL="voce@exemplo.com" ADMIN_SENHA="sua-senha-de-admin"
mvn spring-boot:run   # sobe a API em http://localhost:8080
mvn test              # roda a suíte (JUnit 5 + MockMvc + H2, sem MySQL)
mvn package           # gera o .jar executável em target/
# documentação interativa: http://localhost:8080/swagger-ui.html
```

```bash
curl http://localhost:8080/produtos
curl http://localhost:8080/produtos/2
# login do admin devolve o token; escrita no catálogo exige esse token
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"voce@exemplo.com","senha":"sua-senha-de-admin"}' | cut -d'"' -f4)
curl -X POST http://localhost:8080/produtos \
  -H 'Content-Type: application/json' -H "Authorization: Bearer $TOKEN" -d '{
  "nome": "Boné Trucker", "slug": "bone-trucker", "preco": 79.90,
  "precoComDesconto": 59.90, "estoque": 25, "tamanhos": ["U"] }'
```

## Estrutura

```
src/main/java/br/com/larissakcarvalho/digitalstore/
├── DigitalStoreApplication.java   # ponto de entrada (o server.js daqui)
├── config/
│   ├── TratadorDeErros.java       # erro de domínio → resposta HTTP
│   ├── SemeadorDeProdutos.java    # seed dos 8 produtos (só com tabela vazia)
│   ├── SemeadorDeAdmin.java       # admin inicial via ADMIN_EMAIL/ADMIN_SENHA
│   └── ConfiguracaoOpenApi.java   # Swagger/OpenAPI com bearerAuth
├── seguranca/
│   ├── ConfiguracaoDeSeguranca.java  # regras da porta: público × admin
│   ├── FiltroDeAutenticacao.java     # Bearer token → pessoa logada
│   └── ServicoDeToken.java           # assina/confere o JWT (JJWT)
├── usuario/
│   ├── Usuario.java / Papel.java  # entidade + CLIENTE/ADMIN
│   ├── UsuarioRepository.java     # findByEmail pelo nome do método
│   ├── UsuarioService.java        # cadastro (só cliente) e login
│   └── AuthController.java        # POST /auth/cadastro e /auth/login
└── produto/
    ├── Produto.java               # entidade JPA (@Entity → tabela produtos)
    ├── ProdutoRepository.java     # interface JpaRepository (Spring Data)
    ├── ProdutoService.java        # regra de negócio
    ├── ProdutoController.java     # rotas REST
    ├── ProdutoResposta.java       # DTO de saída (formato do JSON)
    ├── ProdutoRequisicao.java     # DTO de entrada com @Valid (criar/editar)
    ├── ProdutoNaoEncontradoException.java  # 404
    ├── SlugDuplicadoException.java         # 409
    └── DadosInvalidosException.java        # 400 (regra cruzada)
```

A divisão é a mesma da API em Node — rota → regra → dado — com os nomes que o
Spring usa: controller, service, repository. O código é comentado em pt-BR
explicando o porquê de cada peça, principalmente onde o Java difere do
JavaScript/TypeScript.

## Node/Express × Spring Boot — o que muda de verdade

| Na API atual (Node/Express) | Aqui (Java/Spring Boot) | Diferença que pega |
|---|---|---|
| `package.json` + npm | `pom.xml` + Maven | Versões fixas, build mais lento e verboso |
| `app.get('/produtos', handler)` | `@GetMapping` num `@RestController` | Anotação registra a rota; retorno já vira JSON |
| `res.json(objeto)` | `return objeto;` | O Jackson serializa sozinho — e o DTO define o formato |
| Objeto literal / interface TS | `record` / classe | Não existe objeto solto: tudo nasce de um tipo |
| `require` de singleton | Injeção de dependência pelo construtor | O Spring cria e entrega as dependências |
| Sequelize (`Product.init`, `findAll`) | JPA/Hibernate (`@Entity`, `JpaRepository`) | ORM mais opinativo; consulta nasce do nome do método; SQL gerado precisa ser vigiado |
| `sync({ alter: true })` | `ddl-auto=update` | Mesmo perigo: em produção quem manda é migration versionada |
| Seed por script manual | `CommandLineRunner` com guarda de tabela vazia | Roda na subida, nunca sobrescreve dado existente |
| `null` / `undefined` | `null` + `Optional<T>` | Ausência vira tipo, cobrada pelo compilador |
| `number` pra dinheiro | `BigDecimal` | Ponto flutuante arredonda centavo errado |
| Jest + supertest | JUnit 5 + MockMvc | Mesma ideia, outra sintaxe |
| Middleware de erro | `@RestControllerAdvice` | Declarado por anotação, não registrado na mão |
| Schema Zod/Joi no `req.body` | `@Valid` + anotações no DTO | Validação colada no campo; 400 lista todos os erros |
| `findOne` pra checar duplicado | `existsBySlug` / constraint única | Conferência no serviço (409 claro) + banco como última defesa |
| `produto.update(...)` + `save` | Dirty checking do Hibernate | Entidade gerenciada grava sozinha no commit da transação |
| Middleware `auth`/`admin` por rota | Spring Security central (`SecurityFilterChain`) | Regra da porta num lugar só, conferida pelo framework |
| `jsonwebtoken` + `bcryptjs` | JJWT + BCrypt do Spring Security | Mesmo JWT HS256, mesmo hash de senha |
| swagger-jsdoc + comentários mágicos | springdoc gerando do código | Rota nova entra na documentação sozinha |
| `node src/server.js` | `mvn spring-boot:run` / `java -jar` | Servidor embutido: um arquivo só pra rodar |

O que transfere sem mudar: HTTP/REST, SQL/MySQL, Git, testes e a arquitetura
em camadas. O que é novo de verdade: tipagem estrita em tudo, orientação a
objetos levada a sério e o ecossistema Spring.

## Próximas etapas

1. ~~**Persistência** — Spring Data JPA + MySQL, `Produto` vira `@Entity`, o
   repositório em memória vira `JpaRepository` e o catálogo é semeado no
   banco.~~ ✅
2. ~~**CRUD de admin** — criar/editar/excluir produtos com validação (`@Valid`)
   e DTOs de entrada, espelhando o que a API em Node já faz.~~ ✅
3. ~~**Login e cadastro com JWT** — Spring Security no nível básico, com papel
   de admin protegendo as rotas de escrita, igual à loja atual.~~ ✅
4. ~~**Documentação e testes** — Swagger/OpenAPI, testes unitários do serviço e
   de integração das rotas.~~ ✅
5. **Front em Angular** consumindo esta API (repositório separado), fechando o
   par Java + Angular num projeto só. Depois, a mesma API em .NET pra comparar
   os dois backends com o mesmo contrato. (Etapa seguinte do plano de estudos —
   começa quando a autora decidir.)

Fora do escopo, igual à loja atual: pedidos e pagamentos reais não são
declarados lá e não entram aqui pra inflar a entrega.

## Autora

Larissa Carvalho — desenvolvedora full-stack (React, TypeScript, Next.js,
Node.js) aprendendo Java em público, um projeto de cada vez.
[GitHub](https://github.com/larissakcarvalho) ·
[LinkedIn](https://www.linkedin.com/in/larissa-carvalho-b77b4a1a2/)
