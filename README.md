# Projeto 2: Sistema de Empréstimo de Equipamentos

API REST para controlar o empréstimo de equipamentos da empresa (notebooks, monitores, headsets...) aos colaboradores. Ela cuida do cadastro, dos empréstimos, das devoluções e dos atrasos.

**Stack:** Java 21 · Spring Boot 3.5 · Spring Web · Spring Data JPA · H2 (arquivo) · Bean Validation · springdoc (Swagger) · Actuator · JUnit 5 + MockMvc · Docker

> **Link do deploy (Render):** https://sistema-emprestimos-equipamento.onrender.com (a raiz abre o Swagger; plano gratuito: a primeira chamada depois de um tempo parado leva cerca de 1 minuto)

## Demonstração

![Demonstração da API no Swagger](docs/video/demonstracao.gif)

Versão em vídeo, com mais qualidade: [docs/video/demonstracao.mp4](docs/video/demonstracao.mp4) (1min39s).

## Como rodar

```powershell
git clone https://github.com/raffashefc/sistema-emprestimos-equipamento.git
```

**IntelliJ (JDK 21):** abrir a pasta e dar play em `EmprestimosApplication`.

**Maven:**
```powershell
mvn spring-boot:run
```

**Docker (sem precisar de Java instalado):**
```powershell
docker build -t emprestimos .
```
```powershell
docker run -p 8080:8080 emprestimos
```

Endereços úteis:
- Swagger: http://localhost:8080/swagger-ui.html
- Saúde: http://localhost:8080/actuator/health
- Banco: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./dados/emprestimos`, usuário e senha vazios)

Testes automáticos: `mvn test` (17 testes).

## Rotas

| Método | Rota | O que faz | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/equipamentos` | cadastra (já nasce disponível) | 201 | 400 dados inválidos, 409 patrimônio repetido |
| GET | `/equipamentos?tipo=&disponivel=` | lista, com filtros opcionais | 200 | |
| GET | `/equipamentos/{id}` | busca um | 200 | 404 |
| PUT | `/equipamentos/{id}` | atualiza nome e tipo | 200 | 404 |
| DELETE | `/equipamentos/{id}` | remove | 204 | 404, 409 se já teve empréstimo |
| POST | `/colaboradores` | cadastra | 201 | 400, 409 e-mail repetido |
| GET | `/colaboradores` | lista | 200 | |
| GET | `/colaboradores/{id}` | busca um | 200 | 404 |
| GET | `/colaboradores/{id}/emprestimos` | histórico da pessoa | 200 | 404 |
| POST | `/emprestimos?equipamentoId=&colaboradorId=` | empresta (14 dias) | 201 | 404, 409 indisponível ou com atraso |
| GET | `/emprestimos?atrasados=true` | lista (ou só os atrasados) | 200 | |
| GET | `/emprestimos/{id}` | busca um | 200 | 404 |
| PUT | `/emprestimos/{id}/devolucao` | devolve | 200 | 404, 409 já devolvido |

Os erros sempre voltam como `{"message": "..."}`. O 400 de validação traz também a lista `campos`.

Tipos de equipamento: `NOTEBOOK`, `MONITOR`, `HEADSET`, `TECLADO`, `MOUSE`.

## Bônus

| Bônus | Situação |
|---|---|
| N1: Swagger + Actuator | ✅ feito |
| N2: validação com `@Valid` (400) | ✅ feito |
| N2: tratamento global de erros (404/409 em vez de 500) | ✅ feito (`TratadorDeErros`) |
| N2: testes de controller com MockMvc | ✅ feito |
| N2: CI no GitHub Actions | ✅ `.github/workflows/ci.yml` roda os testes a cada push e pull request |
| N3: relacionamento `@ManyToOne` | ❌ não feito: segui o modelo com ids, como o enunciado pede na base |
| N3: segurança com JWT | ❌ não feito |

## Como o projeto foi construído

O histórico do Git segue as partes do enunciado. Cada parte foi feita na branch `develop` e entrou na `main` por um pull request:

| PR | Conteúdo |
|---|---|
| #1 | Parte 1: configuração inicial (pom, classe principal, H2) |
| #2 | Parte 2: entidades |
| #3 | Parte 3: repositories |
| #4 | Parte 4: services, controllers e um commit por regra (R1 a R10) |
| #5 | Bônus: Swagger, Actuator, validação, tratamento de erros, Dockerfile e CI |
| #6 | Testes: um commit por classe |
| #7 | Documentação e evolução do projeto |

## Evolução do projeto

Ideias para os próximos passos, da mais simples para a mais trabalhosa. Nada disso está feito ainda: é um roteiro de estudo.

### 1. Front-end

Hoje a API só é usada pelo Swagger ou pelo Postman. Um front deixaria qualquer pessoa da empresa usar o sistema pelo navegador.

- **Primeira versão:** HTML, CSS e JavaScript puro, com `fetch` chamando a API. Dá para colocar os arquivos em `src/main/resources/static` e o próprio Spring serve as páginas, sem projeto separado.
- **Versão mais completa:** um projeto em React (com Vite) ou Angular, em outro repositório ou numa pasta `frontend/`.
- **Telas sugeridas:**
  - lista de equipamentos com filtro por tipo e disponibilidade;
  - cadastro de equipamento e de colaborador;
  - botão "Emprestar" e botão "Devolver";
  - painel de atrasados em destaque, usando a rota `?atrasados=true`.
- **O que muda no back-end:** se o front rodar em outro endereço (por exemplo `localhost:5173`), é preciso liberar o CORS com `@CrossOrigin` ou com uma configuração global.

### 2. Banco de dados de verdade

- Trocar o H2 por **PostgreSQL**: o Render oferece um banco Postgres gratuito.
- Usar **Flyway** para versionar as tabelas com scripts SQL, em vez de deixar o `ddl-auto=update` criar tudo sozinho.
- Rodar a API e o banco juntos com **Docker Compose**.

### 3. Melhorias na API

- **Relacionamento `@ManyToOne`** (bônus N3): o `Emprestimo` passaria a guardar o `Equipamento` e o `Colaborador` em vez de só os ids.
- **Paginação** nas listas com `Pageable` (`?page=0&size=20`), para quando houver muitos registros.
- **Estado do equipamento na devolução:** registrar se voltou com defeito e criar a situação "em manutenção".
- **Reserva:** permitir reservar um equipamento que ainda está emprestado.
- **Renovação:** estender o prazo de um empréstimo uma vez, se não estiver atrasado.

### 4. Segurança

- **Login com JWT** (bônus N3) usando Spring Security.
- **Perfis de acesso:** quem é do TI cadastra e empresta; o colaborador só vê os próprios empréstimos.

### 5. Automação e relatórios

- **Aviso de atraso:** uma tarefa agendada com `@Scheduled` que roda todo dia e envia um e-mail para quem passou do prazo.
- **Relatórios:** equipamentos mais emprestados, tempo médio de uso, atrasos por mês, com exportação em CSV.

### 6. Qualidade e deploy

- **Cache do Maven no CI:** adicionar `cache: maven` no `setup-java` do `ci.yml`, para não baixar todas as dependências a cada execução.
- **Cobertura de testes** com JaCoCo, mostrando no CI quanto do código os testes exercitam.
- **Testes dos services** com Mockito, isolando as regras de negócio do banco.
- **Deploy automático** no Render a cada merge na `main`.

## Versões

O curso usa Spring Boot 4 e Java 25. Aqui usei **Spring Boot 3.5 e Java 21** (versão LTS, com imagem Docker estável). O código é o mesmo nas duas versões. Se trocar, troque **em três lugares juntos**: `pom.xml` (`<java.version>` e o parent), as duas linhas `FROM` do `Dockerfile` e o `java-version` do `ci.yml`.

O passo a passo completo, com cada parte, cada regra e o plano de testes, está em [DOC.md](DOC.md).
