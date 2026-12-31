# Digital Store API — Java / Spring Boot

A API da [Digital Store](https://frontend-projeto-scne.vercel.app) refeita em
**Java 21 + Spring Boot 3**, do zero, como projeto de aprendizado e portfólio.

A loja atual continua no ar com a API em Node/Express
([digital-store-api](https://github.com/larissakcarvalho/digital-store-api));
este repositório é a mesma loja, com o mesmo domínio e os mesmos 8 produtos de
exemplo, escrita na stack nova. A ideia é comparar as duas implementações com a
cabeça fresca — e provar a stack com projeto publicado, não com certificado.

## Estado atual

Esqueleto inicial, em construção:

- `GET /produtos` — lista os 8 produtos de exemplo do catálogo.
- `GET /produtos/{id}` — detalha um produto; id inexistente devolve 404 em
  formato padronizado.
- Dados em memória por enquanto (repositório semeado), testes de rota com
  MockMvc.

## Como rodar

Pré-requisitos: **JDK 21** e **Maven 3.9+**.

```bash
mvn spring-boot:run   # sobe a API em http://localhost:8080
mvn test              # roda a suíte (JUnit 5 + MockMvc)
mvn package           # gera o .jar executável em target/
```

```bash
curl http://localhost:8080/produtos
curl http://localhost:8080/produtos/2
```

## Estrutura

```
src/main/java/br/com/larissakcarvalho/digitalstore/
├── DigitalStoreApplication.java   # ponto de entrada (o server.js daqui)
├── config/
│   └── TratadorDeErros.java       # erro de domínio → resposta HTTP
└── produto/
    ├── Produto.java               # entidade (record imutável)
    ├── ProdutoRepository.java     # de onde o dado vem (hoje: memória)
    ├── ProdutoService.java        # regra de negócio
    ├── ProdutoController.java     # rotas REST
    ├── ProdutoResposta.java       # DTO público (formato do JSON)
    └── ProdutoNaoEncontradoException.java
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
| Sequelize (`Product.init`) | JPA/Hibernate (`@Entity`) — próxima etapa | ORM mais opinativo; SQL gerado precisa ser vigiado |
| `null` / `undefined` | `null` + `Optional<T>` | Ausência vira tipo, cobrada pelo compilador |
| `number` pra dinheiro | `BigDecimal` | Ponto flutuante arredonda centavo errado |
| Jest + supertest | JUnit 5 + MockMvc | Mesma ideia, outra sintaxe |
| Middleware de erro | `@RestControllerAdvice` | Declarado por anotação, não registrado na mão |
| `node src/server.js` | `mvn spring-boot:run` / `java -jar` | Servidor embutido: um arquivo só pra rodar |

O que transfere sem mudar: HTTP/REST, SQL/MySQL, Git, testes e a arquitetura
em camadas. O que é novo de verdade: tipagem estrita em tudo, orientação a
objetos levada a sério e o ecossistema Spring.

## Próximas etapas

1. **Persistência** — Spring Data JPA + MySQL, `Produto` vira `@Entity`, o
   repositório em memória vira `JpaRepository` e o catálogo é semeado no banco.
2. **CRUD de admin** — criar/editar/excluir produtos com validação (`@Valid`)
   e DTOs de entrada, espelhando o que a API em Node já faz.
3. **Login e cadastro com JWT** — Spring Security no nível básico, com papel
   de admin protegendo as rotas de escrita, igual à loja atual.
4. **Documentação e testes** — Swagger/OpenAPI, testes unitários do serviço e
   de integração das rotas.
5. **Front em Angular** consumindo esta API (repositório separado), fechando o
   par Java + Angular num projeto só. Depois, a mesma API em .NET pra comparar
   os dois backends com o mesmo contrato.

Fora do escopo, igual à loja atual: pedidos e pagamentos reais não são
declarados lá e não entram aqui pra inflar a entrega.

## Autora

Larissa Carvalho — desenvolvedora full-stack (React, TypeScript, Next.js,
Node.js) aprendendo Java em público, um projeto de cada vez.
[GitHub](https://github.com/larissakcarvalho) ·
[LinkedIn](https://www.linkedin.com/in/larissa-carvalho-b77b4a1a2/)
