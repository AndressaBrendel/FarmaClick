# FarmaClick 

### Backend de um e-commerce de medicamentos

O **FarmaClick** é um sistema backend para um e-commerce de medicamentos, desenvolvido em Java com Quarkus. O projeto permite gerenciar medicamentos e categorias, controlar o carrinho de compras, realizar pedidos e processar pagamentos simulados.

A aplicação foi desenvolvida como trabalho final da disciplina de Programação Web 2, utilizando uma arquitetura baseada em microsserviços, comunicação entre serviços por REST Client e persistência de dados em bancos PostgreSQL independentes.

---

## 1. Objetivo do projeto

O objetivo do FarmaClick é simular o funcionamento de um e-commerce de medicamentos, contemplando desde a consulta dos produtos até a finalização de uma compra.

O sistema permite:

- Cadastrar, consultar, atualizar e excluir medicamentos.
- Organizar medicamentos por categorias.
- Consultar medicamentos por categoria.
- Adicionar medicamentos ao carrinho.
- Alterar ou remover itens do carrinho.
- Calcular o valor total da compra.
- Validar a disponibilidade de estoque.
- Criar e consultar pedidos.
- Processar pagamentos simulados.
- Controlar o status dos pedidos e pagamentos.
- Autenticar usuários e controlar permissões de acesso.

## 2. Tecnologias utilizadas

| Tecnologia | Utilização |
|---|---|
| Java 17 | Linguagem e ambiente de execução |
| Quarkus 3.8.3 | Framework backend |
| REST API | Comunicação HTTP entre cliente e serviços |
| REST Client | Comunicação entre os microsserviços |
| JPA / Hibernate ORM | Persistência e mapeamento objeto-relacional |
| Panache | Simplificação das operações com entidades |
| PostgreSQL | Banco de dados |
| JWT | Autenticação e autorização |
| Maven | Gerenciamento de dependências e build |
| Linux (Kali Linux) | Ambiente utilizado nos testes |

## 3. Por que Java 17?

O projeto utiliza **Java 17** por ser uma versão compatível com o Quarkus 3.8.3 utilizado no desenvolvimento.

Durante a configuração do ambiente, foram realizados testes com versões mais recentes do JDK. Entretanto, foram encontradas incompatibilidades durante o processo de compilação, especialmente relacionadas às ferramentas de build e ao Hibernate.

Com o Java 17, foi possível manter a compatibilidade com as dependências utilizadas, realizar a compilação dos três módulos e executar os serviços corretamente.

A escolha também permite utilizar uma versão consolidada da plataforma Java, adequada ao ambiente do projeto.

## 4. Arquitetura do sistema

O projeto está dividido em três módulos:

```text
FarmaClick/
│
├── users/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
├── catalog/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
├── management/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
└── README.md
```

### 4.1. Users — Autenticação e usuários

Responsável pelo cadastro e autenticação dos usuários.

Principais responsabilidades:

- Cadastro de usuários.
- Login.
- Geração de tokens JWT.
- Identificação do usuário autenticado.
- Definição de permissões por perfil, como `CLIENTE` e `ADMIN`.

Porta padrão: `8083`.

### 4.2. Catalog — Medicamentos, carrinho e pedidos

Responsável pelas funcionalidades principais do e-commerce.

Principais responsabilidades:

- Gerenciamento de medicamentos.
- Gerenciamento de categorias.
- Controle de estoque.
- Gerenciamento do carrinho.
- Cálculo do total da compra.
- Criação e consulta de pedidos.
- Validação das operações realizadas pelos usuários.
- Comunicação com o serviço de pagamentos por meio do REST Client.

Porta padrão: `8082`.

### 4.3. Management — Pagamentos

Responsável pelo gerenciamento e processamento dos pagamentos simulados.

Principais responsabilidades:

- Receber solicitações de pagamento.
- Validar os dados recebidos.
- Validar os métodos de pagamento aceitos.
- Verificar se o pedido já possui pagamento registrado.
- Simular a aprovação do pagamento.
- Armazenar os dados do pagamento.
- Consultar pagamentos por identificador.
- Listar pagamentos para usuários administradores.

Porta padrão: `8081`.

## 5. Comunicação entre os serviços

O fluxo principal de compra acontece da seguinte maneira:

```text
             CLIENTE
                |
                v
          USERS (8083)
        Autenticação JWT
                |
                v
          CATALOG (8082)
       Medicamentos e carrinho
                |
                v
           Finalização
             do pedido
                |
                v
       REST CLIENT (HTTP)
                |
                v
        MANAGEMENT (8081)
          Processamento
           do pagamento
                |
                v
       Retorno do pagamento
                |
                v
          CATALOG (8082)
       Atualiza status do pedido
```

A comunicação entre Catalog e Management é realizada utilizando **Quarkus REST Client**.

Dessa forma, o serviço responsável pelos pedidos solicita o processamento do pagamento ao serviço responsável pelos pagamentos e recebe o resultado da operação.

O projeto não utiliza API Gateway.

## 6. Bancos de dados

Cada módulo de negócio possui sua própria configuração de persistência, utilizando PostgreSQL.

| Serviço | Banco de dados |
|---|---|
| Catalog | `ecommerce_catalog` |
| Management | `ecommerce_management` |
| Users | `ecommerce_users` |

A separação permite que os serviços mantenham seus próprios dados e responsabilidades.

As configurações de conexão estão nos arquivos `application.properties` de cada módulo.

> **Importante:** configure o endereço, usuário e senha do PostgreSQL no ambiente em que o projeto for executado. Não compartilhe credenciais reais no repositório.

## 7. Segurança

A autenticação é realizada pelo módulo Users, que gera tokens JWT após o login.

Os outros serviços utilizam o token recebido para identificar o usuário e verificar suas permissões.

O projeto trabalha com dois perfis principais:

- `CLIENTE`: realiza operações relacionadas à própria conta, carrinho, pedidos e pagamentos.
- `ADMIN`: possui permissões administrativas para consultar e gerenciar informações.

As senhas dos usuários são armazenadas utilizando hash com PBKDF2, em vez de serem armazenadas em texto puro.

## 8. Principais endpoints

Os endpoints abaixo representam as rotas implementadas nos serviços.

### Users — Porta 8083

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/users/register` | Cadastrar usuário |
| POST | `/users/login` | Realizar login |
| GET | `/users/{id}` | Consultar usuário |
| GET | `/users` | Listar usuários |

### Catalog — Porta 8082

**Medicamentos**

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/medicamentos` | Listar medicamentos |
| GET | `/medicamentos/{id}` | Consultar medicamento |
| GET | `/medicamentos/buscar` | Buscar medicamentos |
| GET | `/medicamentos/categoria/{id}` | Filtrar por categoria |
| POST | `/medicamentos` | Cadastrar medicamento |
| PUT | `/medicamentos/{id}` | Atualizar medicamento |
| DELETE | `/medicamentos/{id}` | Excluir medicamento |

**Categorias**

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/categorias` | Listar categorias |
| GET | `/categorias/{id}` | Consultar categoria |
| POST | `/categorias` | Cadastrar categoria |
| PUT | `/categorias/{id}` | Atualizar categoria |
| DELETE | `/categorias/{id}` | Excluir categoria |

**Carrinho**

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/carrinhos/usuario/{usuarioId}` | Consultar carrinho |
| POST | `/carrinhos/usuario/{usuarioId}/itens` | Adicionar item |
| PUT | `/carrinhos/usuario/{usuarioId}/itens/{itemId}` | Atualizar quantidade |
| DELETE | `/carrinhos/usuario/{usuarioId}/itens/{itemId}` | Remover item |

**Pedidos**

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/pedidos/usuario/{usuarioId}` | Criar pedido |
| POST | `/pedidos/usuario/{usuarioId}/finalizar` | Finalizar compra |
| GET | `/pedidos/usuario/{usuarioId}` | Consultar pedidos do usuário |
| GET | `/pedidos/{id}` | Consultar pedido |
| PUT | `/pedidos/{id}/status` | Atualizar status |

### Management — Porta 8081

**Pagamentos**

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/pagamentos` | Registrar pagamento |
| GET | `/pagamentos` | Listar pagamentos |
| GET | `/pagamentos/{id}` | Consultar pagamento |

Métodos de pagamento aceitos na simulação: `PIX`, `CARTAO` e `BOLETO`.

## 9. Execução do projeto

### Pré-requisitos

- JDK 17.
- PostgreSQL instalado e em execução.
- Linux ou outro ambiente compatível com Java e Maven.
- Configurações de banco de dados preenchidas nos módulos.

Verifique a versão do Java:

```bash
java -version
```

Inicie o PostgreSQL:

```bash
sudo service postgresql start
```

### Executando os serviços

Entre na pasta de cada módulo e execute:

**Users**

```bash
cd users
./mvnw quarkus:dev -Dquarkus.enforceBuildGoal=false
```

**Catalog**

```bash
cd catalog
./mvnw quarkus:dev -Dquarkus.enforceBuildGoal=false
```

**Management**

```bash
cd management
./mvnw quarkus:dev -Dquarkus.enforceBuildGoal=false
```

Cada serviço deve ser executado em um terminal separado, respeitando a disponibilidade de recursos da máquina.

## 10. Compilação dos módulos

Para verificar a compilação de cada módulo, execute dentro de sua respectiva pasta:

```bash
./mvnw clean package -DskipTests
```

O comando realiza a limpeza dos arquivos gerados anteriormente e compila o projeto, sem executar testes automatizados.

A compilação foi realizada individualmente nos três módulos.

## 11. Testes realizados

Os testes funcionais foram realizados manualmente pelo terminal Linux, utilizando comandos `curl` para enviar requisições HTTP aos endpoints dos serviços.

Foram verificadas operações de autenticação, consulta de dados, gerenciamento do carrinho, finalização de pedidos, integração entre os microsserviços e processamento de pagamentos.

Os testes permitiram verificar tanto respostas de sucesso quanto situações de erro e validação.

### Evidências dos testes

Os prints abaixo apresentam os testes executados diretamente no terminal.

**1. Compilação dos módulos**

<img width="1550" height="415" alt="Captura de tela 2026-12-06 211009" src="https://github.com/user-attachments/assets/2aa0e74d-7b91-48d1-ae7d-a1b0bc5d3e7e" />
<img width="1554" height="421" alt="Captura de tela 2026-12-06 211037" src="https://github.com/user-attachments/assets/072bc3e3-02ff-49c3-ab3d-6ddb34ff2671" />
<img width="1541" height="417" alt="Captura de tela 2026-12-06 210935" src="https://github.com/user-attachments/assets/b12b0208-6cfd-4e46-aeae-e02f44a8af40" />

**2. Login e geração do token JWT**
<img width="1540" height="290" alt="Captura de tela 2026-12-06 211154" src="https://github.com/user-attachments/assets/783b2395-5c2e-4392-b224-950846644dae" />

**3. Consulta de medicamentos e categorias**
<img width="1533" height="320" alt="Captura de tela 2026-12-06 211358" src="https://github.com/user-attachments/assets/fae82a96-527e-4e6f-9f29-9526b3fbf253" />

**4. Adição de item ao carrinho e consulta do total**

<img width="863" height="237" alt="Captura de tela 2026-12-06 211430" src="https://github.com/user-attachments/assets/eff4e1ab-08da-4561-83e9-49cda8ef7899" />
<img width="1040" height="151" alt="Captura de tela 2026-12-06 211438" src="https://github.com/user-attachments/assets/1fddb8ea-5c9c-4bad-82fe-4082f58af301" />

**5. Finalização do pedido e aprovação do pagamento**
<img width="1544" height="235" alt="Captura de tela 2026-12-06 211504" src="https://github.com/user-attachments/assets/672c5814-e94d-47d3-8882-ce478162a0c0" />

**6. Consulta do pedido e do pagamento**

<img width="584" height="154" alt="Captura de tela 2026-12-06 212235" src="https://github.com/user-attachments/assets/7f76b287-5b89-4aba-8dc8-75c2a4cd5976" />

**7. Verificação da atualização do estoque e esvaziamento do carrinho**
<img width="1523" height="290" alt="Captura de tela 2026-12-06 212318" src="https://github.com/user-attachments/assets/a4e7f495-750d-4c18-8db8-7c58783bccaf" />

**8. Validação de método de pagamento inválido**
<img width="793" height="403" alt="Captura de tela 2026-12-06 212414" src="https://github.com/user-attachments/assets/ac42c287-1387-44f9-ba6f-1d2dae2ac2cd" />

## 12. Considerações finais

O FarmaClick foi desenvolvido com o objetivo de aplicar os conceitos estudados na disciplina de Programação Web 2, especialmente desenvolvimento de APIs REST, persistência com JPA/Hibernate, autenticação JWT, comunicação entre microsserviços e organização de responsabilidades.

O projeto contempla o fluxo principal de um e-commerce de medicamentos, desde a consulta e seleção dos produtos até a finalização do pedido e o processamento do pagamento.

Os testes realizados pelo terminal permitiram verificar o funcionamento dos principais recursos e a comunicação entre os serviços.

---

**Projeto acadêmico — Programação Web 2**  
**Tecnologias principais:** Java 17, Quarkus 3.8.3 e PostgreSQL.**
**readme feito com ia**
