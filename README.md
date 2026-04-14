# Teste Pratico Iniflex Projedata

Projeto Java desenvolvido para resolver o teste prático da Iniflex/Projedata, com foco em modelagem orientada a objetos, manipulação de funcionários e execução facilitada via Docker.

## Objetivo

O projeto implementa os requisitos do teste a partir das classes `Pessoa` e `Funcionario`, além de um fluxo executável em console para:

- carregar a base inicial do enunciado
- listar funcionários agrupados por função
- remover funcionário por `id` ou por nome
- aplicar aumento salarial de 10%
- listar aniversariantes dos meses 10 e 12
- exibir o funcionário com maior idade
- listar funcionários em ordem alfabética
- calcular o total dos salários
- mostrar quantos salários mínimos cada funcionário recebe

## Stack

- Java 21
- Maven
- SQLite
- Docker e Docker Compose

## Estrutura

```text
src/main/java/br/com/industria
├── controller   # fluxo do menu e orquestração da aplicação
├── db           # configuração da conexão com o SQLite
├── model        # entidades Pessoa e Funcionario
├── repository   # acesso e persistência dos dados
├── service      # regras de negócio do teste
└── view         # saída no console
```

## Como executar

### Opção 1: com Docker

Recomendado para quem quiser rodar o projeto sem instalar Java ou Maven na máquina.

Execução recomendada com Docker Compose:

```bash
docker compose run --rm app
```

No Windows com Git Bash, se o terminal não aceitar interação normalmente:

```bash
winpty docker compose run --rm app
```

Alternativa manual com Docker:

```bash
docker build -t industria-java .
docker run --rm -it -v industria_data:/data -e INDUSTRIA_DB_PATH=/data/industria.db industria-java
```

### Opção 2: localmente com Java e Maven

Pré-requisitos:

- Java 21
- Maven 3.9+

Fluxo esperado para execução fora do Docker:

Build:

```bash
mvn clean package
```

Execução:

```bash
java -jar target/industria-1.0.0-jar-with-dependencies.jar
```

## Banco de dados

O projeto usa SQLite.

- em ambiente Docker, o banco fica em `/data/industria.db`
- fora do Docker, o caminho padrão é `data/industria.db`

O caminho pode ser sobrescrito pela variável de ambiente `INDUSTRIA_DB_PATH`.

Exemplo:

```bash
INDUSTRIA_DB_PATH=./data/industria.db java -jar target/industria-1.0.0-jar-with-dependencies.jar
```

## Comportamento da aplicação

- ao iniciar, a aplicação recria a base com os dados iniciais do enunciado
- o menu funciona em loop até o usuário escolher a opção de saída
- a remoção aceita `id` ou nome exato do funcionário
- o aumento de salários é aplicado em transação para evitar atualização parcial

## Decisões do projeto

- `BigDecimal` foi usado para cálculos salariais
- `LocalDate` foi usado para datas de nascimento
- o `id` do SQLite foi exposto no console para tornar a remoção mais previsível
- Docker foi adicionado para facilitar a avaliação do projeto em qualquer ambiente

## Observações

- o projeto foi pensado para demonstração em console, mantendo separação entre `controller`, `service`, `repository` e `view`
- o banco é reinicializado com a massa de dados do teste sempre que a aplicação é iniciada
