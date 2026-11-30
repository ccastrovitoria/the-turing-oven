# The Turing Oven 🍕

Backend de uma tele-pizza, desenvolvido em Java com Spring Boot e organizado em **Arquitetura Limpa (Clean Architecture)**.

O sistema cobre o caminho completo de um pedido: o cliente se cadastra, entra no sistema, consulta o cardápio e faz o pedido; o sistema confere o estoque, calcula desconto e imposto, recebe o pagamento e acompanha o pedido pela cozinha e pela entrega até ele ser entregue.

Projeto final da disciplina de **Fundamentos de Desenvolvimento de Software**, a partir do estudo de caso apresentado pelo prof. Bernardo Copstein.

## Funcionalidades

| Caso de uso | Quem usa | Descrição |
|---|---|---|
| UC1 — Listar cardápios disponíveis | Administrador | Lista os cardápios cadastrados |
| UC2 — Definir o cardápio corrente | Administrador | Escolhe qual cardápio os clientes veem |
| UC3 — Listar as políticas de desconto | Administrador | Lista as políticas de desconto disponíveis |
| UC4 — Definir a política de desconto corrente | Administrador | Escolhe qual política de desconto é aplicada nos pedidos |
| UC5 — Carregar cardápio | Cliente | Mostra o cardápio atual, com preços e sugestão do chef |
| UC6 — Submeter pedido para aprovação | Cliente | Confere o estoque e aprova o pedido com o valor calculado, ou nega por falta de ingredientes |
| UC7 — Solicitar status de pedido | Cliente | Mostra o status atual de um pedido |
| UC8 — Cancelar pedido | Cliente | Cancela um pedido aprovado e ainda não pago |
| UC9 — Pagar pedido | Cliente | Paga o pedido, que segue sozinho pela cozinha e pela entrega |
| UC10 — Listar os pedidos entregues entre duas datas | Cliente | Lista os pedidos entregues em um período |
| UC11 — Cadastrar um usuário | Qualquer pessoa | Cadastra um novo cliente |
| UC12 — Entrar no sistema | Qualquer pessoa | Faz login e devolve o token de acesso |

Além dos casos de uso, o administrador pode repor o estoque de ingredientes.

## Tecnologias

- Java 21
- Spring Boot 3.5.4
- Maven (Wrapper 3.9.16)
- Banco de dados H2 (em memória)
- JPA com Hibernate
- JUnit 5, Mockito e Spring Boot Test

## Como executar

### Pré-requisitos

- JDK 21 ou versão compatível
- Terminal

Não é necessário instalar o Maven: o projeto inclui o **Maven Wrapper** (`mvnw` no macOS/Linux e `mvnw.cmd` no Windows), que baixa o Maven e as dependências na primeira execução.

### Iniciar a aplicação

O e-mail e a senha do administrador não ficam no código nem no banco de dados. Eles são lidos das variáveis de ambiente `ADMIN_EMAIL` e `ADMIN_SENHA` ao iniciar a aplicação. Sem elas, a aplicação funciona, mas ninguém consegue entrar como administrador.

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

A aplicação fica disponível em `http://localhost:8080`. A mensagem `Started TheTuringOvenApplication` no terminal indica que ela está pronta.

Cuidados com o administrador:

- Não grave a senha real em arquivos do repositório (`application.yaml`, `data.sql`, código ou commits)
- Use uma senha diferente em cada máquina onde o sistema for executado

### Escolher a lei de imposto

O imposto é escolhido pela variável de ambiente `IMPOSTO_LEI`. Sem ela, é usada a lei `10001`.

```bash
IMPOSTO_LEI=10002 ./mvnw spring-boot:run
```

| Lei | Cálculo |
|---|---|
| `10001` | 10% sobre a soma dos itens |
| `10002` | 10% até R$ 100,00 e 15% sobre o que passar desse valor |

### Primeiros passos

Um exemplo do caminho completo, com `curl`. Pode ser feito também em qualquer cliente HTTP, como Postman, Insomnia ou Thunder Client.

**1. Cadastrar um cliente e entrar no sistema**

```bash
curl -X POST http://localhost:8080/cliente -H "Content-Type: application/json" \
  -d '{"cpf":"12345678900","nome":"Ana Teste","celular":"51999990000","endereco":"Rua Teste, 10","email":"ana@teste.com","senha":"123456"}'

curl -X POST http://localhost:8080/cliente/entrar -H "Content-Type: application/json" \
  -d '{"email":"ana@teste.com","senha":"123456"}'
```

A resposta do segundo comando traz um `token`. Ele vai no cabeçalho `Authorization: Bearer <token>` de todas as próximas requisições do cliente.

**2. Entrar como administrador e definir o cardápio atual**

```bash
curl -X POST http://localhost:8080/cliente/entrar -H "Content-Type: application/json" \
  -d '{"email":"admin@exemplo.com","senha":"troque-esta-senha"}'

curl -X PUT http://localhost:8080/cardapio/1/atual -H "Authorization: Bearer TOKEN_DO_ADMIN"
```

**3. Consultar o cardápio e fazer um pedido**

```bash
curl http://localhost:8080/cardapio -H "Authorization: Bearer TOKEN_DO_CLIENTE"

curl -X POST http://localhost:8080/pedido -H "Authorization: Bearer TOKEN_DO_CLIENTE" -H "Content-Type: application/json" \
  -d '{"enderecoEntrega":"","itens":[{"idProduto":1,"quantidade":2},{"idProduto":3,"quantidade":1}]}'
```

**4. Pagar e acompanhar**

```bash
curl -X PUT http://localhost:8080/pedido/1/pagar -H "Authorization: Bearer TOKEN_DO_CLIENTE"

curl http://localhost:8080/pedido/1/status -H "Authorization: Bearer TOKEN_DO_CLIENTE"
```

Consultando o status algumas vezes ao longo de cerca de um minuto, o pedido passa por `PREPARACAO`, `PRONTO`, `TRANSPORTE` e `ENTREGUE`.

### Banco de dados

- O banco H2 fica em memória e é recriado a cada inicialização, a partir do `schema.sql` (tabelas) e do `data.sql` (dados de exemplo): 2 clientes, 29 ingredientes com estoque, 16 pizzas e 4 cardápios, um por estação do ano.
- Os dados cadastrados durante o uso, como clientes e pedidos, são perdidos ao reiniciar a aplicação. Os tokens de acesso também.
- O console do H2 fica em `http://localhost:8080/h2`, com JDBC URL `jdbc:h2:mem:pizzadb`, usuário `sa` e senha em branco.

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
| `AutenticacaoServiceTest` | Unitário | Serviço de autenticação |
| `SubmeterPedidoUCTest` | Unitário | Caso de uso Submeter Pedido, com o `PedidoService` substituído por um dublê (Mockito) |
| `SubmeterPedidoUCIntegracaoTest` | Integração | Caso de uso Submeter Pedido com Spring, JPA e banco H2 |

Os casos de teste de cada arquivo estão descritos em comentário no início dele.

## Endpoints

Todos os endereços começam com `http://localhost:8080`. Os valores monetários estão em centavos (`16500.0` = R$ 165,00).

### Acesso

| Endereços | Quem pode acessar |
|---|---|
| `GET /`, `POST /cliente` (UC11), `POST /cliente/entrar` (UC12), console `/h2` | Qualquer pessoa |
| `GET /cardapio/lista` (UC1), `PUT /cardapio/{id}/atual` (UC2), `/politicas-desconto/...` (UC3 e UC4), `/estoque/...` | Somente `ADMINISTRADOR` |
| `GET /cardapio` (UC5) | Qualquer usuário que entrou no sistema |
| `/pedido/...` (UC6 a UC10) | Somente `CLIENTE`, e só os próprios pedidos |

Sem token ou com token inválido, a resposta é **401**. Com o perfil errado, ou ao tentar acessar o pedido de outro cliente, a resposta é **403**. Dados inválidos (cliente, produto ou pedido inexistente, pedido que não pode ser cancelado ou pago, datas invertidas) retornam **400** com a mensagem do erro.

### Usuários

| UC | Requisição | Exemplo de entrada | Exemplo de saída |
|---|---|---|---|
| UC11 | `POST /cliente` | `{"cpf":"12345678900","nome":"Ana Teste","celular":"51999990000","endereco":"Rua Teste, 10","email":"ana@teste.com","senha":"123456"}` | **201** `{"cpf":"12345678900","nome":"Ana Teste","celular":"51999990000","endereco":"Rua Teste, 10","email":"ana@teste.com"}` |
| UC12 | `POST /cliente/entrar` | `{"email":"ana@teste.com","senha":"123456"}` | `{"token":"...","email":"ana@teste.com","perfil":"CLIENTE"}` |

### Cardápios

| UC | Requisição | Exemplo de saída |
|---|---|---|
| UC1 | `GET /cardapio/lista` | `[{"id":1,"titulo":"Cardápio de Primavera"},{"id":2,"titulo":"Cardápio de Verão"},{"id":3,"titulo":"Cardápio de Outono"},{"id":4,"titulo":"Cardápio de Inverno"}]` |
| UC2 | `PUT /cardapio/1/atual` | **200**, sem corpo |
| UC5 | `GET /cardapio` | `{"titulo":"Cardápio de Primavera","itens":[{"id":1,"descricao":"Pizza calabresa","preco":5500,"indicacao":false},...,{"id":7,"descricao":"Pizza doce de morango com chocolate","preco":4800,"indicacao":false}]}` |

### Políticas de desconto

| UC | Requisição | Exemplo de entrada | Exemplo de saída |
|---|---|---|---|
| UC3 | `GET /politicas-desconto/lista` | | `[{"codigo":"Fidelidade","descricao":"..."},{"codigo":"PromocaoVerao","descricao":"..."},{"codigo":"PromocaoDiaDosPais","descricao":"..."}]` |
| UC4 | `PUT /politicas-desconto/atual` | `{"codigo":"PromocaoVerao"}` | `{"codigo":"PromocaoVerao","descricao":"10% de desconto na promoção de verão"}` |
| UC4 | `GET /politicas-desconto/atual` | | `{"codigo":"Fidelidade","descricao":"..."}` |

### Pedidos

| UC | Requisição | Exemplo de entrada | Exemplo de saída |
|---|---|---|---|
| UC6 | `POST /pedido` | `{"enderecoEntrega":"","itens":[{"idProduto":1,"quantidade":2},{"idProduto":3,"quantidade":1}]}` | `{"aprovado":true,"numero":1,"status":"APROVADO","enderecoEntrega":"Rua Teste, 10","valor":15000.0,"desconto":0.0,"impostos":1500.0,"valorCobrado":16500.0,"itensIndisponiveis":[]}` |
| UC6 (negado) | `POST /pedido` | `{"enderecoEntrega":"","itens":[{"idProduto":1,"quantidade":50}]}` | `{"aprovado":false,"numero":0,"status":"NOVO",...,"itensIndisponiveis":["Pizza calabresa"]}` |
| UC7 | `GET /pedido/1/status` | | `{"numero":1,"status":"APROVADO"}` |
| UC8 | `PUT /pedido/2/cancelar` | | `{"numero":2,"status":"CANCELADO"}` |
| UC9 | `PUT /pedido/1/pagar` | | `{"numero":1,"status":"PREPARACAO","mensagem":"Pagamento confirmado, o pedido número 1 foi enviado para a cozinha"}` |
| UC10 | `GET /pedido/entregues?inicio=2026-11-01&fim=2026-12-31` | | `[{"numero":1,"enderecoEntrega":"Rua Teste, 10","dataHoraPedido":"...","dataHoraPagamento":"...","valorCobrado":16500.0}]` |

### Estoque

| Requisição | Exemplo de saída |
|---|---|
| `PUT /estoque/5/repor?quantidade=20` | `{"idIngrediente":5,"quantidadeAtual":50,"produtosReabilitados":["Pizza calabresa"]}` |

## Arquitetura do projeto

O The Turing Oven utiliza **Arquitetura Limpa (Clean Architecture)**, seguindo a organização apresentada no estudo de caso. O objetivo é separar as responsabilidades da aplicação, evitando que as regras de negócio dependam diretamente das tecnologias utilizadas para executá-las.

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

O caminho de um pedido (UC6) pelas camadas:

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

### Persistência com JPA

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

## Diagramas

Os diagramas ficam em `out/docs/diagrams`, cada um em sua pasta, com o código-fonte em PlantUML (`.puml`) e a imagem gerada (`.png`).

| Pasta | Diagrama |
|---|---|
| `Atores/` | Atores do sistema |
| `ContextoC1/` | Contexto do sistema |
| `Dominio/` | Classes de domínio |
| `DestaqueDominio/` | Nível de domínio |
| `DestaqueAdaptadores/` | Adaptadores |
| `DrgClasses4camadas/` | Organização em 4 camadas |
| `OrganizacaoEmPacotes/` | Organização dos níveis em pacotes |
| `Diagrama/` | Diagrama de classes |
| `FluxoSubmeterPedido/` | Sequência da UC6 pelas camadas, com pedido aprovado e negado |
| `EstadosPedido/` | Estados do pedido, de NOVO a ENTREGUE ou CANCELADO |
| `PersistenciaJPA/` | Classes da persistência com JPA, usando os pedidos como exemplo |

Para gerar a imagem de um `.puml`, use a extensão PlantUML do VS Code ou o site do PlantUML.

## Decisões de projeto

| Tema | Decisão |
|---|---|
| Persistência | JPA com Hibernate. As tabelas continuam sendo criadas pelo `schema.sql` (`ddl-auto: none`), e o Hibernate usa os nomes das tabelas exatamente como estão |
| Cardápio do cliente | O cliente vê somente o cardápio definido como atual pelo administrador (UC2) |
| Cardápios de exemplo | Um cardápio por estação do ano. Todos têm as 4 pizzas clássicas (calabresa, queijo e presunto, margherita e frango com catupiry) e mais 3 pizzas temáticas da estação, sendo uma doce |
| Pedido negado | Não é salvo: volta ao cliente com a lista dos itens sem estoque, e esses produtos são marcados como indisponíveis |
| Estoque | Cada ingrediente da receita gasta 1 porção por unidade. As porções são descontadas na aprovação (UC6) e devolvidas no cancelamento (UC8). Ao repor o estoque, os produtos que voltaram a ter ingredientes são reabilitados |
| Endereço de entrega | Se o cliente não informar, é usado o endereço do cadastro |
| Impostos | Escolhidos pela variável de ambiente `IMPOSTO_LEI` e identificados pelo número da lei |
| Descontos | Escolhidos pela UC4 e identificados por código: `Fidelidade` (7% para clientes com mais de 3 pedidos nos últimos 20 dias, política inicial), `PromocaoVerao` (10%) e `PromocaoDiaDosPais` (15%) |
| Cálculo do pedido | Valor cobrado = soma dos itens − desconto + imposto. O imposto incide sobre a soma dos itens |
| Pagamento, cozinha e entrega | Pagamento simulado que sempre aprova. Cozinha (20 s de preparo) e entrega (15 s até o entregador e 20 s de transporte) simuladas, gravando cada mudança de status no banco |
| Histórico de status | Toda mudança de status é registrada na tabela `historicoStatus` com data e hora. A UC10 usa a data da mudança para `ENTREGUE` |
| Autenticação | Token gerado no login (UC12) e guardado em memória. O cliente é identificado pelo token e só acessa os próprios pedidos. As senhas dos clientes são guardadas criptografadas com BCrypt |
| Serviços simulados | Pagamento, cozinha e entrega dependem de interfaces (`IPagamentoService`, `ICozinhaService`, `IEntregaService`), para facilitar a troca por implementações definitivas |

## Estrutura do repositório

| Caminho | Finalidade |
|---|---|
| `src/main/java` | Código-fonte da aplicação |
| `src/main/resources` | Configurações (`application.yaml`) e scripts do banco de dados (`schema.sql` e `data.sql`) |
| `src/test/java` | Testes automatizados |
| `out/docs/diagrams` | Diagramas de arquitetura e modelagem |
| `.mvn/wrapper` | Configuração do Maven Wrapper |
| `pom.xml` | Configuração do projeto Maven e suas dependências |

## Autoras

Vitória Castro e Manoela d'Avila.
