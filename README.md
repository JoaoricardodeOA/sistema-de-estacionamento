# Sistema de Estacionamento (AV1/AV2)

Aplicacao de terminal em Java 17 + JPA/Hibernate + PostgreSQL para
controle de entrada e saida de veiculos.

## Como rodar

1. Subir o PostgreSQL e criar o banco:

   ```sql
   CREATE DATABASE estacionamento;
   ```

2. (Opcional) Rodar o script `sql/schema.sql` no banco. Tambem da pra
   deixar o Hibernate criar/atualizar via `hbm2ddl.auto=update`. O script
   ja insere 10 vagas iniciais.

3. Ajustar usuario/senha em
   `src/main/resources/META-INF/persistence.xml` se necessario
   (padrao: `postgres` / `postgres`).

4. Compilar e executar:

   ```bash
   mvn clean package
   mvn exec:java
   ```

   Ou rodar o jar gerado em `target/` (o `package` ja copia as
   dependencias para `target/lib/`):

   ```bash
   java -jar target/sistema-estacionamento.jar
   ```

   No Windows, da pra usar o script `testar.ps1`, que baixa um Maven
   portatil em `tools/`, compila e roda automaticamente:

   ```powershell
   .\testar.ps1
   ```

## Menu

```
1 - Cadastrar veiculo
2 - Registrar entrada
3 - Registrar saida
4 - Veiculos estacionados agora
5 - Historico de movimentacoes
6 - Listar vagas
7 - Listar veiculos cadastrados
0 - Sair
```

## Classes principais

- `Veiculo` (abstract): atributos comuns (placa, modelo, cor) e metodo
  `calcularValor(horas)` que aplica a regra base + multiplicador.
- `Carro`, `Moto`, `Caminhonete`: herdam `Veiculo` e sobrescrevem
  `getMultiplicador()` (1.0 / 0.5 / 1.5) — polimorfismo.
- `Vaga`: numero, flag `ocupada`, metodos `ocupar()` / `liberar()`.
- `Movimentacao`: liga veiculo + vaga + datas + valor pago. O metodo
  `registrarSaida()` calcula horas (arredondando pra cima) e dispara
  `veiculo.calcularValor(horas)`.
- `VeiculoService`: encapsula regras de negocio e validacoes (cadastro,
  entrada, saida, consultas).
- `JPAUtil`: cria o `EntityManagerFactory`.
- `Main`: menu de terminal.
- `Demo`: roteiro automatizado que executa um fluxo completo
  (cadastro -> entrada -> saida) para demonstracao.

## Regra de cobranca

- Ate 1 hora: R$ 5,00
- Cada hora adicional: R$ 3,00
- Moto: 50% do valor total
- Caminhonete: 150% do valor total

## Tabelas (`sql/schema.sql`)

- `veiculos (id, placa UNIQUE, modelo, cor, tipo CHECK CARRO|MOTO|CAMINHONETE)`
- `vagas (id, numero UNIQUE, ocupada BOOLEAN)`
- `movimentacoes (id, veiculo_id FK, vaga_id FK, data_entrada,
  data_saida, valor_pago)`

Ha indices parciais em `movimentacoes` para acelerar consultas de
veiculos/vagas com saida em aberto.

## Validacoes implementadas

- Placa duplicada -> bloqueia cadastro.
- Tipo invalido -> bloqueia cadastro.
- Entrada de veiculo nao cadastrado -> bloqueia.
- Entrada de veiculo ja estacionado -> bloqueia.
- Entrada em vaga inexistente ou ocupada -> bloqueia.
- Saida sem entrada aberta -> bloqueia.

## Estrutura de pastas

```
src/main/java/br/com/estacionamento/
  Main.java
  Demo.java
  infra/JPAUtil.java
  model/{Veiculo,Carro,Moto,Caminhonete,Vaga,Movimentacao}.java
  service/VeiculoService.java
src/main/resources/META-INF/persistence.xml
sql/schema.sql
pom.xml
testar.ps1
```
