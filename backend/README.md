# MYND — API (Spring Boot)

API REST do MYND, app de teleatendimento psicológico. Implementa o contrato em `docs/contrato-api.md`.

## Tecnologias

Java 21 · Spring Boot 3.5 (Web, Data JPA, Validation, Security) · PostgreSQL (Neon) · JWT (jjwt) · BCrypt · Docker · Render

## Organização do código

```
src/main/java/br/edu/pucgoias/mynd/api/
├── controller/   recebe a requisição HTTP e devolve a resposta (rotas do contrato)
├── service/      regras de negócio (cadastro, login, token, RN01 a RN04)
├── repository/   acesso ao banco com Spring Data JPA
├── entity/       classes mapeadas para tabelas (Usuario, Perfil...)
├── dto/          objetos de entrada e saída em JSON (records)
├── security/     filtro JWT e respostas 401/403
├── exception/    ApiException e TratadorDeErros (formato de erro do contrato)
├── config/       Spring Security, BCrypt e seed dos dados de teste
└── util/         conversão de datas para America/Sao_Paulo
```

Fluxo de uma requisição protegida: `JwtFiltro` lê o `Authorization: Bearer <token>`, o `TokenService` confere a assinatura e a validade, o usuário é carregado do banco e o controller o recebe com `@AuthenticationPrincipal`.

## Variáveis de ambiente

Nenhuma credencial fica no código. Veja `application-example.properties`.

| Variável | Exemplo | Obrigatória |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://ep-xxxx.sa-east-1.aws.neon.tech/neondb?sslmode=require` | Sim |
| `DB_USERNAME` | `neondb_owner` | Sim |
| `DB_PASSWORD` | senha do Neon | Sim |
| `JWT_SECRET` | texto aleatório com 32+ caracteres | Sim |
| `JWT_VALIDADE_HORAS` | `24` | Não (padrão 24) |
| `BRASILAPI_URL` | `https://brasilapi.com.br` | Não (padrão já é esse) |
| `PORT` | `8080` | Não (o Render define sozinho) |

## Como rodar localmente

1. Abra a pasta `backend/` no IntelliJ IDEA (ele reconhece o `pom.xml`).
2. Em *Run > Edit Configurations > Environment variables*, informe as variáveis acima.
3. Rode `MyndApiApplication`. Teste: `http://localhost:8080/health` → `{"status":"ok"}`.

Pelo terminal: `mvn spring-boot:run` (com as variáveis exportadas). Testes: `mvn test`.

## Deploy (Render)

Serviço *Web Service* com runtime **Docker**, *Root Directory* `backend`, e as variáveis de ambiente acima. O plano grátis dorme após 15 min sem uso: chame `/health` antes da demonstração.

## RN01 e BrasilAPI

`AgendaService` aplica a RN01 tanto na lista de horários livres quanto no agendamento: dentro da disponibilidade, sem conflito com outra sessão (da psicóloga ou do próprio paciente), com 2 horas de antecedência e fora de feriado nacional. Os feriados vêm da BrasilAPI (`FeriadoService`), com timeout de 3 segundos e cache por ano. Se a BrasilAPI falhar, a API registra um aviso no log e continua sem bloquear feriados (tratamento de falha, R10). O agendamento trava a linha da psicóloga no banco (`SELECT ... FOR UPDATE`) para que dois pacientes não reservem o mesmo horário ao mesmo tempo.

## RN02 e RN04

- **RN02** (`SessaoService.cancelar`): com 24 horas ou mais de antecedência a sessão vira `CANCELADA`; com menos, `CANCELAMENTO_TARDIO`. Quem decide é o relógio do servidor.
- **RN04** (`ProntuarioService` e `JornadaService`): só a psicóloga da sessão registra a evolução, e só depois de marcar a sessão como `REALIZADA` (`PATCH /sessoes/{id}/status`). Uma evolução por sessão. Exclusão só nas primeiras 24 horas (`podeExcluir`). O paciente vê na jornada apenas as evoluções compartilhadas.

## Testes automatizados

`mvn test` roda 21 testes de unidade (JUnit 5 + Mockito, sem banco): token JWT, RN01, RN02 e cálculo de frequência da jornada. As regras de horário usam um `Clock` fixo, então os testes não dependem do dia em que rodam.

## Usuários de teste (seed)

Criados automaticamente quando a API sobe (só se ainda não existirem). Dados fictícios. A Dra. Ana atende de segunda a sexta, 08:00–12:00 e 14:00–18:00; o Dr. Lucas às terças, quintas e sábados, 09:00–13:00. A Marina já tem 4 sessões realizadas com a Dra. Ana (terças anteriores à primeira subida), com 3 evoluções compartilhadas e 1 privada, para a demonstração do prontuário e da jornada.

| Perfil | E-mail | Senha |
| --- | --- | --- |
| PSICOLOGA | `ana@mynd.com` | `mynd12345` |
| PSICOLOGA | `lucas@mynd.com` | `mynd12345` |
| PACIENTE | `marina@mynd.com` | `mynd12345` |

## Endpoints implementados

| Rota | Acesso | Situação |
| --- | --- | --- |
| `GET /health` | Público | Pronto |
| `POST /auth/cadastro` | Público | Pronto |
| `POST /auth/login` | Público | Pronto |
| `GET /usuarios/me` | Logado | Pronto |
| `GET/POST/PUT/DELETE /disponibilidades` | Psicóloga | Pronto |
| `GET /psicologas` | Paciente | Pronto |
| `GET /psicologas/{id}/horarios-livres` | Paciente | Pronto (RN01 + BrasilAPI) |
| `POST /sessoes` | Paciente | Pronto (RN01) |
| `GET /sessoes`, `GET /sessoes/proxima`, `GET /sessoes/{id}` | Ambos | Pronto |
| `POST /sessoes/{id}/cancelar` | Paciente | Pronto (RN02) |
| `PATCH /sessoes/{id}/status` | Psicóloga | Pronto |
| `GET /pacientes`, `GET /pacientes/{id}/evolucoes` | Psicóloga | Pronto |
| `POST /sessoes/{id}/evolucao`, `PUT/DELETE /evolucoes/{id}` | Psicóloga | Pronto (RN04) |
| `GET /jornada` | Paciente | Pronto (RN04) |
| `PUT /usuarios/me`, `POST /sessoes/{id}/remarcar`, `GET /painel`, `POST /sessoes/{id}/sala` | — | Prioridade 2 |

Exemplo:

```bash
curl -X POST https://<servico>.onrender.com/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"marina@mynd.com","senha":"mynd12345"}'
```

Erros seguem o formato `{ "codigo", "mensagem", "campos" }`. Token ausente ou inválido → `401 NAO_AUTENTICADO`; perfil sem permissão → `403 ACESSO_NEGADO`.

## Uso de IA

Parte do código foi desenvolvida com apoio do Claude (Anthropic), conforme declarado no relatório técnico.
