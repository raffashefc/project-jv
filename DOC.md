# Projeto 2: Empréstimo de Equipamentos — documentação passo a passo

Este documento mostra **como o projeto foi construído, etapa por etapa**, seguindo as partes do enunciado. Para cada regra (R1 a R10) ele diz **onde ela está no código e por que ela está ali**. No fim vêm o deploy e o plano de testes, com o resultado que obtive.

Para rodar e ver as rotas, veja o [README](README.md).

---

## Visão geral das camadas

```
Requisição HTTP
   │
   ▼
controller/   recebe a requisição, valida o JSON (@Valid), devolve o status certo
   │
   ▼
service/      as regras de negócio que precisam do banco (R1, R3, R9, R10, "existe?")
   │
   ▼
model/        as entidades + as regras que só dependem do próprio objeto (R2*, R4, R5, R6, R7, R8)
   │
   ▼
repository/   conversa com o banco (métodos derivados do nome)
   │
   ▼
H2 (arquivo ./dados/emprestimos)

exception/    transforma exceções em 404 / 409 / 400 com {"message": "..."}
```

\* A R2 é garantida no service (no `cadastrar`), mas o padrão `disponivel = true` também está na entidade.

**Por que separar assim:** o controller não sabe nada de regra, só traduz HTTP. O service orquestra. A entidade protege o próprio estado: ninguém consegue emprestar um equipamento indisponível, porque o método `emprestar()` dela não deixa. Assim dá pra testar as regras do model **sem subir o Spring** (veja `EmprestimoTest`).

```
src/main/java/com/elastech/emprestimos/
├── EmprestimosApplication.java
├── model/        Equipamento, TipoEquipamento, Colaborador, Emprestimo
├── repository/   EquipamentoRepository, ColaboradorRepository, EmprestimoRepository
├── service/      EquipamentoService, ColaboradorService, EmprestimoService
├── controller/   EquipamentoController, ColaboradorController, EmprestimoController
└── exception/    NaoEncontradoException, ConflitoException, ErroResposta, TratadorDeErros
```

---

## Parte 1 — Criação do projeto e configuração

1. **Spring Initializr**: Maven, Java 21, Spring Boot 3.5, grupo `com.elastech`, artefato `emprestimos`.
   Dependências:
   - **Spring Web**: as rotas.
   - **Spring Data JPA**: os repositories.
   - **H2 Database**: o banco.
   - **Validation**: `@NotBlank`, `@Email`...
   - Bônus: **springdoc-openapi** (Swagger) e **Actuator**.
2. **`application.properties`**:
   ```properties
   server.port=${PORT:8080}
   server.error.include-message=always

   spring.datasource.url=jdbc:h2:file:./dados/emprestimos
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   spring.h2.console.enabled=true

   management.endpoints.web.exposure.include=health
   ```
   - `${PORT:8080}`: usa a variável `PORT` se existir (o Render define essa variável) e, se não, 8080.
   - H2 em **arquivo** + `ddl-auto=update`: os dados sobrevivem ao reinício (o mesmo esquema da atividade de Tarefas).
   - O Actuator expõe só o `/actuator/health`, que é o que o deploy precisa pra saber se a app está de pé.
3. **`.gitignore`**: `target/` e `dados/` ficam fora do Git (são coisas geradas, não código).

---

## Parte 2 — As entidades (model)

### `TipoEquipamento` (enum)

```java
public enum TipoEquipamento { NOTEBOOK, MONITOR, HEADSET, TECLADO, MOUSE }
```

Na entidade ele leva `@Enumerated(EnumType.STRING)`. Assim o banco guarda o **texto** `"NOTEBOOK"`, e não o número 0. Se alguém reordenar o enum, os dados antigos não mudam de significado.

### `Equipamento`

| Campo | Tipo | Validação / detalhe |
|---|---|---|
| id | Long | `@Id @GeneratedValue(IDENTITY)` |
| patrimonio | String | `@NotBlank`, `@Column(unique = true)` |
| nome | String | `@NotBlank` |
| tipo | TipoEquipamento | `@NotNull`, `EnumType.STRING` |
| disponivel | boolean | começa `true` |

E dois comportamentos:
```java
public void emprestar() {
    if (!disponivel) throw new ConflitoException("Equipamento indisponível");   // R4
    disponivel = false;
}
public void devolver() { disponivel = true; }                                   // R7
```

### `Colaborador`

`nome` (`@NotBlank`), `email` (`@NotBlank @Email`, único) e `cargo`.

### `Emprestimo`

O coração do sistema. Ele guarda **os ids** do equipamento e do colaborador (não os objetos) e as três datas:

```java
public static final int DIAS_DE_EMPRESTIMO = 14;

public Emprestimo(Long equipamentoId, Long colaboradorId, LocalDate hoje) {   // R5
    this.equipamentoId = equipamentoId;
    this.colaboradorId = colaboradorId;
    this.dataEmprestimo = hoje;
    this.dataPrevistaDevolucao = hoje.plusDays(DIAS_DE_EMPRESTIMO);
}

public void devolver(LocalDate data) {                                         // R6 + R7
    if (dataDevolucao != null) throw new ConflitoException("Empréstimo já devolvido");
    dataDevolucao = data;
}

public boolean estaAtrasadoEm(LocalDate data) {                                // R8
    return dataDevolucao == null && dataPrevistaDevolucao.isBefore(data);
}

public boolean isAtrasado() { return estaAtrasadoEm(LocalDate.now()); }
```

Decisões:
- **A data entra por parâmetro** (`hoje`, `data`), e não com `LocalDate.now()` lá dentro. Isso permite testar "e se hoje fosse daqui a 20 dias?" sem esperar 20 dias.
- **Só getters, sem setters**: ninguém de fora muda a data prevista "na mão". As datas só mudam pelos métodos que aplicam a regra.
- `isAtrasado()` aparece no JSON como `"atrasado": true/false`, e quem consome a API não precisa fazer a conta.
- `isBefore` (e não `!isAfter`): **no próprio dia do prazo ainda não está atrasado**.

---

## Parte 3 — Repositories

Todos estendem `JpaRepository<Entidade, Long>`. O Spring monta a consulta **pelo nome do método**:

```java
// EquipamentoRepository
List<Equipamento> findByTipo(TipoEquipamento tipo);
List<Equipamento> findByDisponivel(boolean disponivel);
List<Equipamento> findByTipoAndDisponivel(TipoEquipamento tipo, boolean disponivel);
boolean existsByPatrimonio(String patrimonio);                          // R1

// ColaboradorRepository
boolean existsByEmail(String email);                                    // R3

// EmprestimoRepository
List<Emprestimo> findByColaboradorId(Long colaboradorId);               // histórico
boolean existsByEquipamentoId(Long equipamentoId);                      // R9
List<Emprestimo> findByDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(LocalDate data);           // R8
boolean existsByColaboradorIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(Long id, LocalDate data); // R10
```

Lendo o último em voz alta: "existe empréstimo **desse colaborador**, **sem data de devolução** e com **prazo antes de** hoje?". É exatamente a R10, e o próprio banco responde, sem carregar a lista toda.

---

## Parte 4 — Services, controllers e as regras

### Tabela das regras

| Regra | O que diz | Onde está | Resposta se violar |
|---|---|---|---|
| **R1** | patrimônio não se repete | `EquipamentoService.cadastrar` → `existsByPatrimonio` | 409 "Patrimônio já cadastrado" |
| **R2** | equipamento nasce disponível | `EquipamentoService.cadastrar` → `setDisponivel(true)` | (ignora o `false` do JSON) |
| **R3** | e-mail não se repete | `ColaboradorService.cadastrar` → `existsByEmail` | 409 "E-mail já cadastrado" |
| **R4** | só empresta o que está disponível | `Equipamento.emprestar()` | 409 "Equipamento indisponível" |
| **R5** | prazo de 14 dias a partir de hoje | construtor de `Emprestimo` | — |
| **R6** | não devolve duas vezes | `Emprestimo.devolver()` | 409 "Empréstimo já devolvido" |
| **R7** | devolução registra a data e libera o equipamento | `Emprestimo.devolver()` + `Equipamento.devolver()` | — |
| **R8** | atrasado = não devolvido e prazo vencido | `Emprestimo.estaAtrasadoEm` + filtro `?atrasados=true` | — |
| **R9** | equipamento com histórico não pode ser removido | `EquipamentoService.remover` → `existsByEquipamentoId` | 409 "Equipamento tem empréstimos registrados" |
| **R10** | quem tem atraso não pega outro | `EmprestimoService.emprestar` | 409 "Colaborador tem empréstimo atrasado" |

### EquipamentoService

- `listar(tipo, disponivel)`: os dois filtros são opcionais. Com os dois usa `findByTipoAndDisponivel`, com um só usa o filtro dele, sem nenhum usa `findAll`.
- `buscar(id)`: `findById(...).orElseThrow(() -> new NaoEncontradoException("Equipamento não encontrado"))`.
- `cadastrar`: confere a R1, zera o id (`setId(null)`, pra ninguém "cadastrar" por cima de um id existente) e força a R2.
- `atualizar`: copia **só `nome` e `tipo`**. Patrimônio é a etiqueta física, e disponibilidade quem controla são os empréstimos. Então o PUT não mexe nesses dois.
- `remover`: confere a R9 antes do `deleteById`.

### EmprestimoService.emprestar (a operação mais importante)

```java
@Transactional
public Emprestimo emprestar(Long equipamentoId, Long colaboradorId) {
    // 1. os dois existem?
    Equipamento equipamento = equipamentoRepository.findById(equipamentoId)
            .orElseThrow(() -> new NaoEncontradoException("Equipamento não encontrado"));
    if (!colaboradorRepository.existsById(colaboradorId))
        throw new NaoEncontradoException("Colaborador não encontrado");

    // R10: quem está com empréstimo atrasado não pega outro
    if (emprestimoRepository.existsByColaboradorIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(
            colaboradorId, LocalDate.now()))
        throw new ConflitoException("Colaborador tem empréstimo atrasado");

    // 2. as regras da entidade: R4 no equipamento, R5 nas datas
    equipamento.emprestar();
    Emprestimo emprestimo = new Emprestimo(equipamentoId, colaboradorId, LocalDate.now());

    equipamentoRepository.save(equipamento);
    return emprestimoRepository.save(emprestimo);
}
```

- **Ordem das conferências:** primeiro "existe?" (404), depois as regras (409), e só no fim alterar alguma coisa. Se algo falhar no meio, nada foi mudado.
- **`@Transactional`**: marcar o equipamento como indisponível e criar o empréstimo acontecem **juntos ou nenhum**. Sem isso, um erro entre os dois `save` deixaria um equipamento "emprestado" sem empréstimo nenhum.

`devolver(id)` faz o caminho inverso, também com `@Transactional`: busca o empréstimo (404), chama `emprestimo.devolver(hoje)` (R6/R7), busca o equipamento e chama `equipamento.devolver()` (R7).

### Controllers

- `POST` responde **201** (`@ResponseStatus(HttpStatus.CREATED)`), e `DELETE` responde **204**.
- `@Valid @RequestBody` no POST de equipamento e de colaborador: um JSON sem `nome`, por exemplo, nem chega no service.
- O POST de empréstimo recebe `equipamentoId` e `colaboradorId` por `@RequestParam`, como o enunciado pede: `/emprestimos?equipamentoId=1&colaboradorId=1`.
- `GET /colaboradores/{id}/emprestimos` dá 404 se a pessoa não existe. Não devolve `[]`, que daria a entender "existe, mas não pegou nada".

### Tratamento de erros (`TratadorDeErros`, bônus N2)

```java
@RestControllerAdvice
public class TratadorDeErros {
    @ExceptionHandler(NaoEncontradoException.class)   → 404 {"message": "..."}
    @ExceptionHandler(ConflitoException.class)        → 409 {"message": "..."}
    @ExceptionHandler(MethodArgumentNotValidException.class)
        → 400 {"message": "Dados inválidos", "campos": ["nome: não deve estar em branco", ...]}
}
```

Sem ele, toda regra violada viraria **500 (erro do servidor)**, como se fosse bug. Com ele, quem chama a API sabe que **ela** mandou algo errado (4xx) e por quê.

---

## Testes automáticos (17, todos passando)

| Classe | O que testa |
|---|---|
| `EquipamentoTest` (3) | emprestar deixa indisponível; não empresta indisponível (conflito); devolver deixa disponível |
| `EmprestimoTest` (7) | os casos do PDF: prazo de 14 dias; devolução guarda a data; não devolve duas vezes; dentro do prazo não está atrasado; no dia do prazo ainda não está atrasado; prazo vencido está atrasado; devolvido nunca está atrasado. Sem Spring, só Java puro |
| `EquipamentoControllerTest` (4) | 201 nascendo disponível; 409 patrimônio repetido; 404; 400 com a lista de campos |
| `EmprestimoControllerTest` (3) | empresta (201) e devolve (200); 409 equipamento indisponível; 404 colaborador inexistente **e o equipamento continua disponível** (prova de que nada foi alterado) |

Os de controller usam `@SpringBootTest` + MockMvc com banco em memória (`jdbc:h2:mem`), pra não sujar o arquivo de dados.

---

## Plano de testes manual (Postman), com o resultado obtido

Rodei a aplicação empacotada (num container Docker) e fiz as chamadas na ordem do enunciado:

| # | Chamada | Esperado | Obtido |
|---|---|---|---|
| 1 | POST `/equipamentos` NB-001 Notebook | 201, `disponivel: true` | ✅ 201 |
| 2 | POST `/equipamentos` NB-001 de novo | 409 (R1) | ✅ 409 "Patrimônio já cadastrado" |
| 3 | POST `/equipamentos` MN-001 com `"disponivel": false` | 201 e `disponivel: true` (R2) | ✅ 201, `true` |
| 4 | POST `/equipamentos` HS-001 Headset | 201 | ✅ 201 |
| 5 | POST `/colaboradores` (pessoa fictícia, e-mail `@empresa.com`) | 201 | ✅ 201 |
| 6 | POST `/colaboradores` mesmo e-mail | 409 (R3) | ✅ 409 "E-mail já cadastrado" |
| 7 | POST `/emprestimos?equipamentoId=1&colaboradorId=1` | 201, prevista = hoje + 14 (R5); equipamento 1 fica `false` | ✅ 201; GET `/equipamentos/1` → `false` |
| 8 | mesmo empréstimo de novo | 409 (R4) | ✅ 409 "Equipamento indisponível" |
| 9 | POST `/emprestimos?equipamentoId=2&colaboradorId=99` | 404, e o equipamento 2 continua disponível | ✅ 404; equipamento 2 `true` |
| 10 | GET `/equipamentos?disponivel=false` | só o NB-001 | ✅ |
| 11 | PUT `/emprestimos/1/devolucao` | 200 com `dataDevolucao`; equipamento 1 volta a `true` (R7) | ✅ |
| 12 | PUT `/emprestimos/1/devolucao` de novo | 409 (R6) | ✅ 409 "Empréstimo já devolvido" |
| 13 | DELETE `/equipamentos/1` | 409 (R9) | ✅ 409 "Equipamento tem empréstimos registrados" |
| 14 | POST `/emprestimos?equipamentoId=2&colaboradorId=1`, e então o prazo foi "vencido" direto no banco | GET `/emprestimos?atrasados=true` traz esse empréstimo com `atrasado: true` (R8) | ✅ |
| 15 | POST `/emprestimos?equipamentoId=3&colaboradorId=1` | 409 (R10) | ✅ 409 "Colaborador tem empréstimo atrasado" |
| 16 | GET `/colaboradores/1/emprestimos` | histórico com os 2 empréstimos | ✅ |
| extra | PUT `/equipamentos/3` com nome novo | 200, patrimônio não muda | ✅ |
| extra | `/swagger-ui/index.html` e `/actuator/health` | página abre; `UP` | ✅ |

**Como simulei o atraso (passo 14):** como ninguém quer esperar 15 dias, mudei a data prevista direto no H2 console:

```sql
UPDATE EMPRESTIMO SET DATA_PREVISTA_DEVOLUCAO = '2026-11-01' WHERE ID = 2;
```

---

## Deploy (Docker + Render)

### Dockerfile (multi-stage)

```dockerfile
# Etapa 1: compilar (imagem com Maven)
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -q -DskipTests package

# Etapa 2: rodar (só o Java, imagem menor)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx350m", "-jar", "app.jar"]
```

- **Dois estágios:** a imagem final não carrega Maven nem código-fonte, só o `.jar` e o Java.
- **`-Xmx350m`:** o plano grátis do Render tem 512 MB, e isso deixa a JVM dentro do limite.
- **A versão do Java tem que ser igual** no `pom.xml`, nas duas linhas `FROM` e no `ci.yml`. Se o curso usar Java 25, troque `21` por `25` nos três.

### Passo a passo no Render

1. Subir o projeto pro GitHub (com esta pasta como raiz do repositório).
2. No Render: **New → Web Service** → conectar o repositório.
3. **Language:** Docker (ele acha o `Dockerfile` sozinho). **Instance type:** Free.
4. **Health check path:** `/actuator/health`.
5. **Create Web Service** e acompanhar o log até aparecer `Started EmprestimosApplication`.
6. Testar `https://SEU-APP.onrender.com/swagger-ui.html` e colocar o link no README.

Avisos:
- Não precisa configurar porta: o Render define `PORT`, e o `server.port=${PORT:8080}` pega.
- No plano grátis o disco **não é permanente**. A cada novo deploy ou reinício, o banco H2 começa vazio. Pra uma demonstração isso basta; num sistema de verdade usaria um banco gerenciado (Postgres).
- No plano grátis, a app "dorme" depois de um tempo sem uso, e a primeira chamada demora uns 50 segundos.

> O deploy em si **não foi feito** aqui (precisa da sua conta no GitHub e no Render). Os passos acima, mais o Dockerfile testado localmente, deixam tudo pronto.

### CI (GitHub Actions)

`.github/workflows/ci.yml` roda `mvn -B test` com Java 21 a cada push e pull request. Se algum dos 17 testes quebrar, o GitHub marca o commit com ❌. Pra funcionar, a pasta `.github` precisa estar na **raiz** do repositório.

---

## O que ficou de fora (e como seria)

- **`@ManyToOne` (N3):** trocar `Long equipamentoId` por `@ManyToOne Equipamento equipamento` no `Emprestimo`. O JSON passaria a trazer o equipamento inteiro, e os métodos do repository mudariam para `findByColaborador_Id`.
- **JWT (N3):** adicionar Spring Security, uma rota `/login` que devolve o token e um filtro que confere o `Authorization: Bearer ...` nas outras rotas.
