# The Turing Oven 🍕

Backend de uma pizzaria desenvolvido como projeto final da disciplina de **Fundamentos de Desenvolvimento de Software** (prof. Bernardo Copstein).

## Sobre o projeto

O **The Turing Oven** é um sistema backend voltado à gestão de uma pizzaria, contemplando funcionalidades relacionadas a cardápios, políticas de desconto, cadastro e autenticação de clientes, pedidos, controle de estoque, impostos, pagamento, preparação na cozinha e entregas.

O projeto segue princípios da **Arquitetura Limpa (Clean Architecture)**, separando regras de negócio, casos de uso e componentes responsáveis pela comunicação com recursos externos.

## Tecnologias

- Java 21
- Spring Boot 3.5.4
- Maven (Wrapper 3.9.16)
- Banco de dados H2 (em memória)
- JPA com Hibernate (persistência)
- JUnit 5, Mockito e Spring Boot Test

## Estrutura do projeto

| Caminho | Finalidade |
|---|---|
| `src/main/java` | Código-fonte da aplicação |
| `src/main/resources` | Configurações (`application.yaml`) e scripts do banco de dados (`schema.sql` e `data.sql`) |
| `src/test/java` | Testes automatizados |
| `out/docs/diagrams` | Diagramas de arquitetura e modelagem do estudo de caso |
| `.mvn/wrapper` | Configuração do Maven Wrapper |
| `pom.xml` | Configuração do projeto Maven e suas dependências |

## Arquitetura do projeto

O The Turing Oven utiliza **Arquitetura Limpa (Clean Architecture)**, seguindo a organização apresentada no estudo de caso do professor. O objetivo é separar as responsabilidades da aplicação, evitando que as regras de negócio dependam diretamente das tecnologias utilizadas para executá-las.

### Camadas da aplicação

| Pasta | Responsabilidade |
|---|---|
| `Aplicacao/` | Contém os casos de uso que coordenam as funcionalidades do sistema, como listar cardápios e submeter pedidos. |
| `Dominio/` | Contém as entidades, regras de negócio, serviços de domínio e interfaces que representam as necessidades da pizzaria. |
| `Adaptadores/` | Contém os componentes que conectam a aplicação a recursos externos, como requisições HTTP (`Apresentacao/`) e banco de dados (`Dados/`). |

### Conceitos fundamentais da arquitetura

- **Caso de uso (UC):** representa uma funcionalidade do sistema e coordena as operações necessárias para executá-la.
- **Serviço de domínio (Service):** classe que disponibiliza operações relacionadas às regras e aos conceitos do negócio.
- **Repositório (Repository):** abstração utilizada para consultar ou modificar dados. A interface define as operações disponíveis, enquanto uma implementação concreta determina como elas são executadas.
- **Dependência:** objeto de que uma classe precisa para realizar suas responsabilidades.
- **Injeção de dependência:** técnica pela qual uma classe recebe os objetos de que precisa, em vez de criá-los diretamente.

### Fluxo de uma requisição

O diagrama abaixo complementa os diagramas-base em `out/docs/diagrams`, mostrando o caminho de um pedido (UC6) pelas camadas:

```mermaid
flowchart TD
    A[Cliente envia POST /pedido] --> B[PedidoController<br/>Adaptadores/Apresentacao]
    B --> C[SubmeterPedidoUC<br/>Aplicacao]
    C --> D[PedidoService<br/>Dominio/Servicos]
    D --> E[EstoqueService]
    D --> F[ImpostoService]
    D --> G[PoliticasDescontoService]
    D --> H[PedidosRepository<br/>interface em Dominio/Dados]
    H --> I[PedidosRepositoryJPA<br/>Adaptadores/Dados]
    I --> J[(Banco H2)]
```

De forma geral:

**Controller → Caso de uso → Serviço de domínio → Interface do repositório → Implementação JPA → Banco de dados**

### Interfaces e implementações

Um princípio importante da Arquitetura Limpa é que **o domínio define as operações de que precisa, mas não precisa conhecer a tecnologia utilizada para executá-las**.

Na **UC1 — Listar cardápios disponíveis**, por exemplo:

- `CardapioService` disponibiliza operações relacionadas aos cardápios e solicita a listagem ao repositório.
- `CardapioRepository` é a interface do domínio que declara as operações de acesso aos dados dos cardápios.
- `CardapioRepositoryJPA` é o adaptador que implementa essas operações por meio de JPA.

O `CardapioService` utiliza a interface `CardapioRepository`, sem depender diretamente da classe `CardapioRepositoryJPA`.

Essa separação foi colocada em prática no projeto: a persistência começou em JDBC e foi migrada para JPA **alterando apenas a pasta `Adaptadores/Dados`**. Interfaces, serviços, casos de uso e controllers não mudaram.

Cada tabela do banco tem três peças em `Adaptadores/Dados`:

| Peça | Exemplo | Papel |
|---|---|---|
| Classe `...JPA` | `PedidoJPA` | Ligada a uma tabela do `schema.sql` (`@Entity`) e converte para a entidade do domínio (`paraDominio`) |
| Interface `..._ItfRep` | `PedidoJPA_ItfRep` | O Spring gera as consultas a partir do nome do método ou de `@Query` |
| Classe `...RepositoryJPA` | `PedidosRepositoryJPA` | Implementa a interface do domínio usando a `..._ItfRep` |

### Injeção de dependência no Spring

O Spring gerencia os componentes da aplicação e fornece os objetos necessários às classes, normalmente por meio de seus construtores.

As principais anotações utilizadas são:

- `@Component`: registra uma classe como componente gerenciado pelo Spring.
- `@Service`: identifica uma classe de serviço gerenciada pelo Spring.
- `@Autowired`: indica um ponto de injeção de dependência. Em classes com apenas um construtor, seu uso é opcional nas versões atuais do Spring.

Assim, uma classe pode utilizar outra sem precisar instanciá-la manualmente com `new`.

## Decisões de projeto

| Tema | Decisão |
|---|---|
| Persistência | JPA com Hibernate. As tabelas continuam sendo criadas pelo `schema.sql` (`ddl-auto: none`), e o Hibernate usa os nomes das tabelas exatamente como estão |
| Banco de dados | H2 em memória: o banco é recriado a partir do `schema.sql` e do `data.sql` a cada vez que a aplicação inicia |
| Cardápio do cliente (UC5) | O cliente vê somente o cardápio definido como atual pelo administrador (UC2) |
| Pedido negado (UC6) | Não é salvo: volta ao cliente com a lista dos itens sem estoque, e esses produtos são marcados como indisponíveis |
| Estoque | Cada ingrediente da receita gasta 1 porção por unidade. As porções são descontadas na aprovação (UC6) e devolvidas no cancelamento (UC8). Ao repor o estoque, os produtos que voltaram a ter ingredientes são reabilitados |
| Endereço de entrega | Se o cliente não informar, é usado o endereço do cadastro |
| Impostos | Escolhidos pela variável de ambiente `IMPOSTO_LEI` e identificados pelo número da lei: `10001` (10% sobre os itens, padrão) e `10002` (10% até R$ 100,00 e 15% sobre o excedente) |
| Descontos | Escolhidos pelo endpoint da UC4 e identificados por código: `Fidelidade` (7% para clientes com mais de 3 pedidos nos últimos 20 dias, política inicial), `PromocaoVerao` (10%) e `PromocaoDiaDosPais` (15%) |
| Cálculo do pedido | Valor cobrado = soma dos itens − desconto + imposto (o imposto incide sobre a soma dos itens). Valores em centavos |
| Pagamento, cozinha e entrega | Pagamento simulado que sempre aprova. Cozinha (20 s de preparo) e entrega (15 s até o entregador e 20 s de transporte) simuladas, gravando cada mudança de status no banco |
| Histórico de status | Toda mudança de status é registrada na tabela `historicoStatus` com data e hora. A UC10 usa a data da mudança para `ENTREGUE` |
| Autenticação | Token gerado no login (UC12) e enviado no cabeçalho `Authorization: Bearer <token>`. O cliente é identificado pelo token e só acessa os próprios pedidos. O administrador vem das variáveis de ambiente `ADMIN_EMAIL` e `ADMIN_SENHA` |
| Serviços simulados | Pagamento, cozinha e entrega dependem de interfaces (`IPagamentoService`, `ICozinhaService`, `IEntregaService`), para facilitar a troca por implementações definitivas |

## Como executar

### Pré-requisitos

- JDK 21 ou versão compatível com a configuração do projeto
- Terminal disponível

Não é necessário instalar o Maven separadamente, pois o projeto inclui o **Maven Wrapper** (`mvnw` no macOS/Linux e `mvnw.cmd` no Windows). Na primeira execução, ele baixa o Maven e as dependências automaticamente.

### Iniciar a aplicação

**macOS / Linux**

```bash
export ADMIN_EMAIL="admin@exemplo.com"
export ADMIN_SENHA="troque-esta-senha"
./mvnw spring-boot:run
```

**Windows**

```cmd
set ADMIN_EMAIL=admin@exemplo.com
set ADMIN_SENHA=troque-esta-senha
mvnw.cmd spring-boot:run
```

A aplicação é iniciada em `http://localhost:8080`. A mensagem `Started TheTuringOvenApplication` no terminal indica que ela está pronta.

### Configurar o administrador e a autenticação

O e-mail e a senha do administrador **não ficam no código nem no banco de dados**. Eles são lidos das variáveis de ambiente `ADMIN_EMAIL` e `ADMIN_SENHA` ao iniciar a aplicação. Se elas não forem definidas, ninguém consegue entrar como administrador.

Cuidados:

- Não grave a senha real em arquivos do repositório (`application.yaml`, `data.sql`, código ou commits)
- Use uma senha diferente em cada máquina onde o sistema for executado
- As senhas dos clientes são guardadas criptografadas com BCrypt

Como usar:

1. Entre no sistema com `POST /cliente/entrar` enviando `{ "email": "...", "senha": "..." }`. A resposta traz um `token` e o `perfil` (`CLIENTE` ou `ADMINISTRADOR`)
2. Envie o token nas próximas requisições, no cabeçalho `Authorization: Bearer <token>`
3. Os tokens ficam guardados na memória: ao reiniciar a aplicação, é preciso entrar de novo

| Endereços | Quem pode acessar |
|---|---|
| `GET /`, `POST /cliente` (UC11), `POST /cliente/entrar` (UC12), console `/h2` | Qualquer pessoa |
| `GET /cardapio/lista` (UC1), `PUT /cardapio/{id}/atual` (UC2), `/politicas-desconto/...` (UC3 e UC4), `/estoque/...` | Somente `ADMINISTRADOR` |
| `GET /cardapio` (UC5) | Qualquer usuário que entrou no sistema |
| `/pedido/...` (UC6 a UC10) | Somente `CLIENTE`, e só os próprios pedidos |

Sem token ou com token inválido, a resposta é **401**. Com o perfil errado, ou ao tentar acessar o pedido de outro cliente, a resposta é **403**.

### Trocar a lei de imposto

```bash
IMPOSTO_LEI=10002 ./mvnw spring-boot:run
```

Sem a variável, é usada a lei `10001`.

### Banco de dados

- O console do H2 fica em `http://localhost:8080/h2`, com JDBC URL `jdbc:h2:mem:pizzadb`, usuário `sa` e senha em branco.
- As tabelas são criadas pelo `schema.sql` e preenchidas pelo `data.sql` a cada inicialização: 2 clientes de exemplo, 9 ingredientes com 30 porções cada, 3 pizzas e 2 cardápios.
- Como o banco fica em memória, os dados cadastrados durante o uso são perdidos ao reiniciar a aplicação.

### Executar os testes

**macOS / Linux**

```bash
./mvnw clean test
```

**Windows**

```cmd
mvnw.cmd clean test
```

| Arquivo | Tipo | O que testa |
|---|---|---|
| `PoliticaDescontoTest` | Unitário | Estratégias de desconto |
| `PoliticasDescontoServiceTest` | Unitário | Serviço de descontos |
| `ImpostoServiceTest` | Unitário | Serviço de impostos |
| `SubmeterPedidoUCTest` | Unitário | Caso de uso Submeter Pedido Para Aprovação, com o `PedidoService` substituído por um dublê (Mockito) |
| `SubmeterPedidoUCIntegracaoTest` | Integração | Caso de uso Submeter Pedido Para Aprovação com Spring, JPA e banco H2 |
| `AutenticacaoServiceTest` | Unitário | Serviço de autenticação |

Os casos de teste estão descritos em comentário no início de cada arquivo.

## Endpoints

Todos os endereços começam com `http://localhost:8080`. Valores monetários em centavos (`16500.0` = R$ 165,00).

### Usuários

| UC | Requisição | Exemplo de entrada | Exemplo de saída |
|---|---|---|---|
| UC11 — Cadastrar um usuário | `POST /cliente` | `{"cpf":"12345678900","nome":"Ana Teste","celular":"51999990000","endereco":"Rua Teste, 10","email":"ana@teste.com","senha":"123456"}` | **201** `{"cpf":"12345678900","nome":"Ana Teste","celular":"51999990000","endereco":"Rua Teste, 10","email":"ana@teste.com"}` |
| UC12 — Entrar no sistema | `POST /cliente/entrar` | `{"email":"ana@teste.com","senha":"123456"}` | `{"token":"...","email":"ana@teste.com","perfil":"CLIENTE"}` |

### Cardápios (administrador, exceto UC5)

| UC | Requisição | Exemplo de saída |
|---|---|---|
| UC1 — Listar cardápios disponíveis | `GET /cardapio/lista` | `[{"id":1,"titulo":"Cardapio de Agosto"},{"id":2,"titulo":"Cardapio de Setembro"}]` |
| UC2 — Definir o cardápio corrente | `PUT /cardapio/2/atual` | **200**, sem corpo |
| UC5 — Carregar cardápio | `GET /cardapio` | `{"titulo":"Cardapio de Setembro","itens":[{"id":1,"descricao":"Pizza calabresa","preco":5500,"indicacao":false},{"id":3,"descricao":"Pizza margherita","preco":4000,"indicacao":false}]}` |

### Políticas de desconto (administrador)

| UC | Requisição | Exemplo de entrada | Exemplo de saída |
|---|---|---|---|
| UC3 — Listar as políticas de desconto | `GET /politicas-desconto/lista` | | `[{"codigo":"Fidelidade","descricao":"..."},{"codigo":"PromocaoVerao","descricao":"..."},{"codigo":"PromocaoDiaDosPais","descricao":"..."}]` |
| UC4 — Definir a política de desconto corrente | `PUT /politicas-desconto/atual` | `{"codigo":"PromocaoVerao"}` | `{"codigo":"PromocaoVerao","descricao":"10% de desconto na promoção de verão"}` |
| UC4 — Consultar a política corrente | `GET /politicas-desconto/atual` | | `{"codigo":"Fidelidade","descricao":"..."}` |

### Pedidos (cliente)

| UC | Requisição | Exemplo de entrada | Exemplo de saída |
|---|---|---|---|
| UC6 — Submeter pedido para aprovação | `POST /pedido` | `{"enderecoEntrega":"","itens":[{"idProduto":1,"quantidade":2},{"idProduto":3,"quantidade":1}]}` | `{"aprovado":true,"numero":1,"status":"APROVADO","enderecoEntrega":"Rua Teste, 10","valor":15000.0,"desconto":0.0,"impostos":1500.0,"valorCobrado":16500.0,"itensIndisponiveis":[]}` |
| UC6 — Pedido negado | `POST /pedido` | `{"enderecoEntrega":"","itens":[{"idProduto":1,"quantidade":50}]}` | `{"aprovado":false,"numero":0,"status":"NOVO",...,"itensIndisponiveis":["Pizza calabresa"]}` |
| UC7 — Solicitar status de pedido | `GET /pedido/1/status` | | `{"numero":1,"status":"APROVADO"}` |
| UC8 — Cancelar pedido | `PUT /pedido/2/cancelar` | | `{"numero":2,"status":"CANCELADO"}` (só pedidos `APROVADO`) |
| UC9 — Pagar pedido | `PUT /pedido/1/pagar` | | `{"numero":1,"status":"PREPARACAO","mensagem":"Pagamento confirmado, o pedido número 1 foi enviado para a cozinha"}` |
| UC10 — Listar os pedidos entregues entre duas datas | `GET /pedido/entregues?inicio=2026-11-01&fim=2026-12-31` | | `[{"numero":1,"enderecoEntrega":"Rua Teste, 10","dataHoraPedido":"...","dataHoraPagamento":"...","valorCobrado":16500.0}]` |

Depois do pagamento (UC9), o status muda sozinho: `PAGO` → `AGUARDANDO` → `PREPARACAO` → `PRONTO` → `TRANSPORTE` → `ENTREGUE`.

### Estoque (administrador)

| Requisição | Exemplo de saída |
|---|---|
| `PUT /estoque/5/repor?quantidade=20` | `{"idIngrediente":5,"quantidadeAtual":50,"produtosReabilitados":["Pizza calabresa"]}` |

Erros de dados inválidos (cliente, produto ou pedido inexistente, pedido que não pode ser cancelado ou pago, datas invertidas) retornam **400** com a mensagem do erro.

## Entrega

Para gerar o `.zip` com os arquivos-fonte para o Moodle, na raiz do projeto:

```bash
git archive --format=zip -o the-turing-oven.zip HEAD
```

O arquivo inclui apenas o que está no repositório: sem a pasta `target`, sem o histórico do Git e sem configurações locais.

## Status do projeto

**Concluído.** Casos de uso UC1 a UC12, serviços de domínio, persistência com JPA, autenticação e testes exigidos implementados.

Desenvolvido por Vitória Castro e Manoela d'Avila.
