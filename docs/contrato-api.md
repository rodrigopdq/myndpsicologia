# MYND — Contrato da API

Versão 1.1 · 29/11/2026 · Autor: Rodrigo Pinheiro de Queiroz

Este documento define como o app Android e a API Spring Boot se comunicam. O app é construído chamando exatamente estes endpoints, e a API deve implementá-los com os mesmos nomes de rota, campos, códigos de status e códigos de erro. Qualquer mudança no contrato deve ser combinada entre os dois integrantes e registrada aqui antes de ir para o código.

Fonte das regras: documento de decisões do projeto (regras RN01 a RN04, modelo de dados e backlog US01 a US18).

---

## 1. Convenções gerais

### 1.1 Endereço base

| Ambiente | URL base |
| --- | --- |
| Local (desenvolvimento) | `http://10.0.2.2:8080` (emulador Android acessando o PC) |
| Produção (Render) | `https://myndpsicologia.onrender.com` |

O app lê a URL base de `local.properties` (`API_BASE_URL`), nunca do código-fonte.

### 1.2 Formato

- Corpo das requisições e respostas em **JSON**, codificação **UTF-8**.
- Nomes de campos em **camelCase**, em português (`nome`, `senha`, `psicologaId`).
- Valores fixos (enums) em **MAIÚSCULAS**: `PACIENTE`, `AGENDADA`, `SEGUNDA`.

### 1.3 Datas e horas

| Tipo | Formato | Exemplo |
| --- | --- | --- |
| Data e hora | ISO-8601 com fuso | `"2026-12-04T15:30:00-03:00"` |
| Só data | ISO-8601 | `"2026-12-04"` |
| Só hora | `HH:mm` | `"15:30"` |
| Dia da semana | enum | `"DOMINGO"`, `"SEGUNDA"`, `"TERCA"`, `"QUARTA"`, `"QUINTA"`, `"SEXTA"`, `"SABADO"` |

Fuso de referência do negócio: **America/Sao_Paulo**. Toda sessão dura **50 minutos** (`fim = inicio + 50 min`).

### 1.4 Autenticação

- Login devolve um **token JWT**. O app envia o token em toda requisição protegida:
  `Authorization: Bearer <token>`
- Endpoints marcados como **Público** não exigem token.
- Token ausente, inválido ou expirado → `401 Unauthorized` com código `NAO_AUTENTICADO` (o app volta para a tela de login).
- Todo `401` da API usa o código `NAO_AUTENTICADO`, inclusive login com e-mail ou senha incorretos. O app decide a mensagem pelo contexto: na tela de login, mostra "E-mail ou senha inválidos."; nas demais, volta para o login.
- Token válido, mas perfil sem permissão ou recurso de outra pessoa → `403 Forbidden`.

### 1.5 Perfis

| Perfil | Como é criado |
| --- | --- |
| `PACIENTE` | Cadastro pelo app (`POST /auth/cadastro`) |
| `PSICOLOGA` | Carga inicial no banco (seed). Não há cadastro de psicóloga pelo app. |

No banco, pacientes e psicólogas ficam numa **tabela única `usuarios`**, diferenciados pela coluna `perfil`. Os campos exclusivos da psicóloga (CRP, especialidade, abordagem, bio) ficam nulos para pacientes.

**Autorização por recurso (obrigatória no backend):** o paciente só acessa as próprias sessões; a psicóloga só acessa as sessões e o prontuário dos próprios pacientes.

### 1.6 Formato de erro

Todo erro (status 4xx e 5xx) usa o mesmo formato:

```json
{
  "codigo": "HORARIO_INDISPONIVEL",
  "mensagem": "Este horário não está mais disponível. Escolha outro.",
  "campos": {}
}
```

- `codigo`: identificador fixo, para o app decidir o que fazer.
- `mensagem`: texto em português, pronto para mostrar ao usuário.
- `campos`: só em erros de validação (`400`), com a mensagem de cada campo inválido. Exemplo: `{ "email": "E-mail inválido.", "senha": "Mínimo de 8 caracteres." }`

### 1.7 Códigos de status usados

| Status | Quando |
| --- | --- |
| `200 OK` | Consulta ou alteração bem-sucedida, com corpo |
| `201 Created` | Recurso criado, com o recurso no corpo |
| `204 No Content` | Sucesso sem corpo (exclusão; consulta sem resultado) |
| `400 Bad Request` | Validação de entrada falhou (código `VALIDACAO`) |
| `401 Unauthorized` | Sem token, token inválido/expirado, ou login incorreto (código `NAO_AUTENTICADO`) |
| `403 Forbidden` | Perfil sem permissão ou recurso de outra pessoa |
| `404 Not Found` | Recurso não existe |
| `409 Conflict` | Conflito com dado existente (e-mail/CPF repetido, horário sobreposto) |
| `422 Unprocessable Entity` | Regra de negócio violada (RN01 a RN04) |
| `500 Internal Server Error` | Erro inesperado (código `ERRO_INTERNO`) |

---

## 2. Objetos reutilizados

### 2.1 Usuario (resumo)

```json
{ "id": 7, "nome": "Marina Costa", "email": "marina@email.com", "perfil": "PACIENTE" }
```

### 2.2 Psicologa

```json
{
  "id": 3,
  "nome": "Dra. Ana Beatriz",
  "crp": "09/123456",
  "especialidade": "Psicologia clínica",
  "abordagem": "Terapia cognitivo-comportamental",
  "bio": "Atendimento de adultos com foco em ansiedade."
}
```

### 2.3 Sessao

```json
{
  "id": 42,
  "inicio": "2026-12-04T15:30:00-03:00",
  "fim": "2026-12-04T16:20:00-03:00",
  "status": "AGENDADA",
  "paciente": { "id": 7, "nome": "Marina Costa" },
  "psicologa": { "id": 3, "nome": "Dra. Ana Beatriz", "crp": "09/123456" },
  "salaAberta": false
}
```

- `status`: `AGENDADA`, `REALIZADA`, `CANCELADA`, `CANCELAMENTO_TARDIO`, `FALTA`.
- `salaAberta`: `true` de 10 minutos antes do início até o fim da sessão (RN03). Calculado pela API no momento da resposta.

### 2.4 Disponibilidade

```json
{ "id": 11, "diaSemana": "SEGUNDA", "horaInicio": "08:00", "horaFim": "12:00" }
```

### 2.5 Evolucao

```json
{
  "id": 90,
  "sessaoId": 42,
  "dataSessao": "2026-12-04",
  "texto": "Trabalhamos a identificação de situações que despertam ansiedade.",
  "compartilhada": true,
  "criadaEm": "2026-12-04T16:40:00-03:00",
  "atualizadaEm": "2026-12-04T16:40:00-03:00",
  "podeExcluir": true
}
```

- `podeExcluir`: `true` nas primeiras 24 horas após `criadaEm` (RN04). Calculado pela API.

---

## 3. Endpoints

Resumo:

| # | Método e rota | Perfil | História |
| --- | --- | --- | --- |
| 3.1 | `GET /health` | Público | US02 |
| 3.2 | `POST /auth/cadastro` | Público | US03 |
| 3.3 | `POST /auth/login` | Público | US04 |
| 3.4 | `GET /usuarios/me` | Ambos | US04, US17 |
| 3.5 | `PUT /usuarios/me` | Ambos | US17 |
| 3.6 | `GET /disponibilidades` | Psicóloga | US05 |
| 3.7 | `POST /disponibilidades` | Psicóloga | US05 |
| 3.8 | `PUT /disponibilidades/{id}` | Psicóloga | US05 |
| 3.9 | `DELETE /disponibilidades/{id}` | Psicóloga | US05 |
| 3.10 | `GET /psicologas` | Paciente | US06 |
| 3.11 | `GET /psicologas/{id}/horarios-livres` | Paciente | US07 |
| 3.12 | `POST /sessoes` | Paciente | US07 |
| 3.13 | `GET /sessoes` | Ambos | US08 |
| 3.14 | `GET /sessoes/proxima` | Ambos | Tela Início |
| 3.15 | `GET /sessoes/{id}` | Ambos | US08 |
| 3.16 | `POST /sessoes/{id}/remarcar` | Paciente | US09 |
| 3.17 | `POST /sessoes/{id}/cancelar` | Paciente | US09 |
| 3.18 | `POST /sessoes/{id}/sala` | Ambos | US12 |
| 3.19 | `PATCH /sessoes/{id}/status` | Psicóloga | US14 |
| 3.20 | `GET /pacientes` | Psicóloga | US14 |
| 3.21 | `GET /pacientes/{id}/evolucoes` | Psicóloga | US14 |
| 3.22 | `POST /sessoes/{id}/evolucao` | Psicóloga | US14 |
| 3.23 | `PUT /evolucoes/{id}` | Psicóloga | US14 |
| 3.24 | `DELETE /evolucoes/{id}` | Psicóloga | US14 |
| 3.25 | `GET /jornada` | Paciente | US15 |
| 3.26 | `GET /painel` | Psicóloga | US16 |

---

### 3.1 `GET /health` — Público

Verifica se a API está no ar (usado para "acordar" o Render antes da demonstração).

**200**
```json
{ "status": "ok" }
```

---

### 3.2 `POST /auth/cadastro` — Público

Cadastra um paciente e já devolve o token (o paciente entra no app logo após o cadastro).

**Requisição**
```json
{
  "nome": "Marina Costa",
  "email": "marina@email.com",
  "cpf": "12345678909",
  "telefone": "62999998888",
  "senha": "minhasenha123"
}
```

Validações:
- `nome`: obrigatório, 3 a 100 caracteres.
- `email`: obrigatório, formato válido, único.
- `cpf`: obrigatório, 11 dígitos (só números), dígitos verificadores válidos, único.
- `telefone`: obrigatório, 10 ou 11 dígitos (só números).
- `senha`: obrigatória, mínimo de 8 caracteres. Guardada com hash BCrypt.

**201**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiraEm": "2026-12-05T09:00:00-03:00",
  "usuario": { "id": 7, "nome": "Marina Costa", "email": "marina@email.com", "perfil": "PACIENTE" }
}
```

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 400 | `VALIDACAO` | Algum campo inválido (detalhes em `campos`) |
| 409 | `EMAIL_EM_USO` | E-mail já cadastrado |
| 409 | `CPF_EM_USO` | CPF já cadastrado |

---

### 3.3 `POST /auth/login` — Público

**Requisição**
```json
{ "email": "marina@email.com", "senha": "minhasenha123" }
```

**200**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiraEm": "2026-12-05T09:00:00-03:00",
  "usuario": { "id": 7, "nome": "Marina Costa", "email": "marina@email.com", "perfil": "PACIENTE" }
}
```

O app usa `usuario.perfil` para decidir qual menu inferior mostrar (paciente ou psicóloga).

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 400 | `VALIDACAO` | E-mail ou senha vazios |
| 401 | `NAO_AUTENTICADO` | E-mail ou senha incorretos (mesma mensagem nos dois casos) |

---

### 3.4 `GET /usuarios/me` — Paciente e Psicóloga

Dados completos do usuário logado (tela Perfil).

**200 (paciente)**
```json
{
  "id": 7,
  "nome": "Marina Costa",
  "email": "marina@email.com",
  "perfil": "PACIENTE",
  "cpf": "12345678909",
  "telefone": "62999998888",
  "criadoEm": "2026-11-29T10:00:00-03:00"
}
```

**200 (psicóloga)**
```json
{
  "id": 3,
  "nome": "Dra. Ana Beatriz",
  "email": "ana@mynd.com",
  "perfil": "PSICOLOGA",
  "crp": "09/123456",
  "especialidade": "Psicologia clínica",
  "abordagem": "Terapia cognitivo-comportamental",
  "bio": "Atendimento de adultos com foco em ansiedade.",
  "criadoEm": "2026-11-01T10:00:00-03:00"
}
```

---

### 3.5 `PUT /usuarios/me` — Paciente e Psicóloga

Altera dados do próprio perfil. E-mail, CPF, CRP e perfil **não** podem ser alterados.

**Requisição (paciente)**
```json
{ "nome": "Marina Costa Silva", "telefone": "62988887777" }
```

**Requisição (psicóloga)**
```json
{ "nome": "Dra. Ana Beatriz", "abordagem": "TCC", "bio": "Novo texto." }
```

**200** — mesmo formato de `GET /usuarios/me`, já atualizado.

**Erros:** `400 VALIDACAO`.

---

### 3.6 `GET /disponibilidades` — Psicóloga

Lista as faixas de atendimento da psicóloga logada, ordenadas por dia da semana e hora de início.

**200**
```json
[
  { "id": 11, "diaSemana": "SEGUNDA", "horaInicio": "08:00", "horaFim": "12:00" },
  { "id": 12, "diaSemana": "SEGUNDA", "horaInicio": "14:00", "horaFim": "18:00" },
  { "id": 13, "diaSemana": "QUARTA", "horaInicio": "09:00", "horaFim": "13:00" }
]
```

Lista vazia → `200` com `[]`.

---

### 3.7 `POST /disponibilidades` — Psicóloga

**Requisição**
```json
{ "diaSemana": "SEXTA", "horaInicio": "13:00", "horaFim": "17:00" }
```

Validações:
- `horaInicio` menor que `horaFim`.
- Faixa de pelo menos 50 minutos.
- Sem sobreposição com outra faixa da mesma psicóloga no mesmo dia.

**201** — objeto `Disponibilidade` criado.

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 400 | `VALIDACAO` | Campo ausente, início maior ou igual ao fim, ou faixa menor que 50 min |
| 409 | `DISPONIBILIDADE_SOBREPOSTA` | Faixa se sobrepõe a outra existente |

---

### 3.8 `PUT /disponibilidades/{id}` — Psicóloga

Mesmo corpo e validações do `POST`.

**200** — objeto `Disponibilidade` atualizado.

**Erros:** `400 VALIDACAO`, `403 ACESSO_NEGADO` (faixa de outra psicóloga), `404 NAO_ENCONTRADO`, `409 DISPONIBILIDADE_SOBREPOSTA`.

---

### 3.9 `DELETE /disponibilidades/{id}` — Psicóloga

Remove a faixa. Sessões já agendadas nessa faixa **não** são canceladas.

**204** — sem corpo.

**Erros:** `403 ACESSO_NEGADO`, `404 NAO_ENCONTRADO`.

---

### 3.10 `GET /psicologas` — Paciente

Lista psicólogas para o paciente escolher com quem agendar.

**Parâmetros (opcionais)**
| Parâmetro | Exemplo | Efeito |
| --- | --- | --- |
| `busca` | `ana` | Filtra por nome, sem diferenciar maiúsculas e acentos |
| `especialidade` | `clínica` | Filtra por especialidade |

**200** — lista de `Psicologa`, ordenada por nome. Nenhum resultado → `200` com `[]` (o app mostra o estado de lista vazia).

---

### 3.11 `GET /psicologas/{id}/horarios-livres` — Paciente

Horários em que o paciente **pode** agendar com essa psicóloga. A API já aplica a **RN01**: só devolve horários dentro da disponibilidade, sem conflito com outras sessões, com pelo menos 2 horas de antecedência e fora de feriados nacionais (consultados na BrasilAPI).

**Parâmetros (obrigatórios)**
| Parâmetro | Exemplo |
| --- | --- |
| `inicio` | `2026-11-29` |
| `fim` | `2026-12-05` |

O intervalo pode ter no máximo 31 dias.

**200**
```json
[
  { "data": "2026-11-29", "feriado": false, "horarios": [] },
  { "data": "2026-11-30", "feriado": false, "horarios": ["08:00", "08:50", "09:40", "14:00", "14:50"] },
  { "data": "2026-12-01", "feriado": false, "horarios": ["10:00", "15:30"] },
  { "data": "2026-12-25", "feriado": true, "horarios": [] }
]
```

- Um item por dia do intervalo, em ordem.
- Horários gerados em blocos de 50 minutos a partir de `horaInicio` de cada faixa de disponibilidade.
- `feriado: true` → o app mostra o dia como indisponível.

**Erros:** `400 VALIDACAO` (datas ausentes, `inicio` depois de `fim`, intervalo acima de 31 dias), `404 NAO_ENCONTRADO`.

Se a BrasilAPI estiver fora do ar, a API **continua respondendo** e registra o problema no log; nesse caso feriados não são bloqueados. Esse comportamento deve constar no relatório (R10, tratamento de falhas).

---

### 3.12 `POST /sessoes` — Paciente

Agenda uma sessão. A API valida a **RN01** de novo (o horário pode ter sido ocupado entre a consulta e o agendamento).

**Requisição**
```json
{ "psicologaId": 3, "inicio": "2026-12-04T15:30:00-03:00" }
```

**201** — objeto `Sessao` com `status: "AGENDADA"`.

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 400 | `VALIDACAO` | Campo ausente ou data inválida |
| 404 | `NAO_ENCONTRADO` | Psicóloga não existe |
| 409 | `HORARIO_OCUPADO` | Já existe sessão nesse horário |
| 422 | `FORA_DA_DISPONIBILIDADE` | Horário fora das faixas da psicóloga |
| 422 | `ANTECEDENCIA_MINIMA` | Menos de 2 horas até o início |
| 422 | `DATA_FERIADO` | Dia é feriado nacional |

---

### 3.13 `GET /sessoes` — Paciente e Psicóloga

Lista as sessões do usuário logado: o paciente vê as próprias; a psicóloga vê as dos seus pacientes.

**Parâmetros (opcionais)**
| Parâmetro | Exemplo | Efeito |
| --- | --- | --- |
| `status` | `AGENDADA` | Filtra por um status |
| `de` | `2026-12-01` | Sessões a partir desta data |
| `ate` | `2026-12-31` | Sessões até esta data |
| `ordem` | `asc` ou `desc` | Ordenação por `inicio` (padrão: `desc`) |
| `pacienteId` | `7` | Só psicóloga: filtra por paciente |

**200** — lista de `Sessao`. Nenhum resultado → `200` com `[]`.

---

### 3.14 `GET /sessoes/proxima` — Paciente e Psicóloga

Próxima sessão com `status: "AGENDADA"` e `fim` no futuro (card "Próxima sessão" da tela Início).

**200** — objeto `Sessao`.
**204** — não há próxima sessão (o app mostra o estado vazio com o atalho "Agendar sessão").

---

### 3.15 `GET /sessoes/{id}` — Paciente e Psicóloga

**200** — objeto `Sessao`.

**Erros:** `403 ACESSO_NEGADO` (sessão de outra pessoa), `404 NAO_ENCONTRADO`.

---

### 3.16 `POST /sessoes/{id}/remarcar` — Paciente

Muda o horário de uma sessão `AGENDADA`. Aplica a **RN01** ao novo horário e a **RN02** ao horário antigo: remarcar com menos de 24 horas de antecedência é recusado (o paciente deve cancelar).

**Requisição**
```json
{ "novoInicio": "2026-12-07T10:00:00-03:00" }
```

**200** — objeto `Sessao` atualizado.

**Erros:** os mesmos de `POST /sessoes`, mais:
| Status | `codigo` | Quando |
| --- | --- | --- |
| 403 | `ACESSO_NEGADO` | Sessão de outro paciente |
| 422 | `SESSAO_NAO_AGENDADA` | Sessão já cancelada, realizada ou com falta |
| 422 | `PRAZO_REMARCACAO_EXPIRADO` | Menos de 24 horas para a sessão atual |

---

### 3.17 `POST /sessoes/{id}/cancelar` — Paciente

Cancela uma sessão `AGENDADA` aplicando a **RN02**:
- 24 horas ou mais antes do início → `status: "CANCELADA"`.
- Menos de 24 horas → `status: "CANCELAMENTO_TARDIO"`.

O app avisa o paciente **antes** de chamar este endpoint, calculando a diferença a partir de `inicio`. Quem decide o status final é a API.

**Requisição:** sem corpo.

**200**
```json
{
  "sessao": { "id": 42, "status": "CANCELAMENTO_TARDIO", "...": "demais campos de Sessao" },
  "tardio": true
}
```

**Erros:** `403 ACESSO_NEGADO`, `404 NAO_ENCONTRADO`, `422 SESSAO_NAO_AGENDADA`.

---

### 3.18 `POST /sessoes/{id}/sala` — Paciente e Psicóloga

Gera as credenciais para entrar na videochamada (Agora) aplicando a **RN03**: só os dois participantes da sessão, e só de 10 minutos antes do início até o fim.

**Requisição:** sem corpo.

**200**
```json
{
  "appId": "a1b2c3d4...",
  "canal": "mynd-sessao-42",
  "uid": 7,
  "token": "006a1b2c3d4...",
  "expiraEm": "2026-12-04T16:20:00-03:00"
}
```

- `canal`: sempre `mynd-sessao-{id}`.
- `uid`: id do usuário logado.
- O **App Certificate** da Agora fica só no backend, em variável de ambiente; nunca vai para o app.

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 403 | `ACESSO_NEGADO` | Usuário não é participante da sessão |
| 404 | `NAO_ENCONTRADO` | Sessão não existe |
| 422 | `SALA_FECHADA` | Fora da janela de 10 min antes até o fim, ou sessão não `AGENDADA` |

---

### 3.19 `PATCH /sessoes/{id}/status` — Psicóloga

A psicóloga registra o que aconteceu com uma sessão que já começou. Necessário para a **RN04** (evolução só em sessão `REALIZADA`).

**Requisição**
```json
{ "status": "REALIZADA" }
```
Valores aceitos: `REALIZADA` ou `FALTA`.

**200** — objeto `Sessao` atualizado.

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 400 | `VALIDACAO` | Status diferente de `REALIZADA` ou `FALTA` |
| 403 | `ACESSO_NEGADO` | Sessão de outra psicóloga |
| 422 | `SESSAO_NAO_INICIADA` | A sessão ainda não começou |
| 422 | `SESSAO_NAO_AGENDADA` | Sessão cancelada ou já marcada |

---

### 3.20 `GET /pacientes` — Psicóloga

Pacientes que têm ou tiveram sessão com a psicóloga logada.

**Parâmetros (opcional):** `busca` (por nome).

**200**
```json
[
  {
    "id": 7,
    "nome": "Marina Costa",
    "totalSessoes": 6,
    "ultimaSessao": "2026-11-27",
    "proximaSessao": "2026-12-04T15:30:00-03:00"
  }
]
```

`proximaSessao` é `null` quando não há sessão agendada.

---

### 3.21 `GET /pacientes/{id}/evolucoes` — Psicóloga

Prontuário do paciente: todas as evoluções registradas pela psicóloga logada, da mais recente para a mais antiga.

**200** — lista de `Evolucao`. Nenhum registro → `200` com `[]`.

**Erros:** `403 ACESSO_NEGADO` (paciente sem sessão com essa psicóloga), `404 NAO_ENCONTRADO`.

---

### 3.22 `POST /sessoes/{id}/evolucao` — Psicóloga

Registra a evolução de uma sessão aplicando a **RN04**: só a psicóloga responsável, e só em sessão `REALIZADA`. Uma evolução por sessão.

**Requisição**
```json
{ "texto": "Trabalhamos a identificação de situações que despertam ansiedade.", "compartilhada": true }
```

Validações: `texto` obrigatório, 10 a 5000 caracteres.

**201** — objeto `Evolucao`.

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 400 | `VALIDACAO` | Texto vazio ou fora do tamanho |
| 403 | `ACESSO_NEGADO` | Sessão de outra psicóloga |
| 409 | `EVOLUCAO_JA_REGISTRADA` | Sessão já tem evolução (usar `PUT`) |
| 422 | `SESSAO_NAO_REALIZADA` | Sessão não está `REALIZADA` |

---

### 3.23 `PUT /evolucoes/{id}` — Psicóloga

Altera texto e compartilhamento. Pode ser feito a qualquer momento; `atualizadaEm` é atualizado.

**Requisição:** mesmo corpo do `POST`.

**200** — objeto `Evolucao` atualizado.

**Erros:** `400 VALIDACAO`, `403 ACESSO_NEGADO`, `404 NAO_ENCONTRADO`.

---

### 3.24 `DELETE /evolucoes/{id}` — Psicóloga

Exclui uma evolução **somente nas primeiras 24 horas** após o registro (RN04, guarda de prontuário do CFP). Depois disso, só é possível editar.

**204** — sem corpo.

**Erros**
| Status | `codigo` | Quando |
| --- | --- | --- |
| 403 | `ACESSO_NEGADO` | Evolução de outra psicóloga |
| 404 | `NAO_ENCONTRADO` | Evolução não existe |
| 422 | `PRAZO_EXCLUSAO_EXPIRADO` | Mais de 24 horas desde o registro |

---

### 3.25 `GET /jornada` — Paciente

Dados da tela "Minha jornada". Contém **apenas** evoluções com `compartilhada: true` (RN04).

**200**
```json
{
  "totalSessoes": 6,
  "inicioProcesso": "2026-10-12",
  "frequencia": "SEMANAL",
  "proximaSessao": "2026-12-04T15:30:00-03:00",
  "evolucoes": [
    {
      "id": 90,
      "dataSessao": "2026-11-27",
      "texto": "Trabalhamos a identificação de situações que despertam ansiedade."
    }
  ]
}
```

- `totalSessoes`: sessões `REALIZADA`.
- `inicioProcesso`: data da primeira sessão `REALIZADA`; `null` se ainda não houver.
- `frequencia`: `SEMANAL` (média de até 9 dias entre as últimas sessões), `QUINZENAL` (até 18 dias), `MENSAL` (acima disso) ou `null` com menos de 2 sessões.
- `proximaSessao`: `null` quando não houver.

---

### 3.26 `GET /painel` — Psicóloga

Indicadores da tela inicial da psicóloga (visão consolidada, R9).

**Parâmetro (opcional):** `semana` = qualquer data da semana desejada (padrão: hoje). A semana vai de domingo a sábado.

**200**
```json
{
  "semanaInicio": "2026-11-29",
  "semanaFim": "2026-12-05",
  "sessoesNaSemana": 12,
  "realizadas": 8,
  "faltas": 1,
  "cancelamentosTardios": 1,
  "taxaComparecimento": 0.89,
  "sessoesHoje": [ { "...": "objetos Sessao de hoje, em ordem de horário" } ]
}
```

- `taxaComparecimento` = `realizadas / (realizadas + faltas)`; `null` se o divisor for 0.

---

## 4. Dados de teste (seed)

A API deve subir com estes usuários fictícios, usados no README e na entrega da N2 (credenciais de teste por perfil):

| Perfil | Nome | E-mail | Senha |
| --- | --- | --- | --- |
| PSICOLOGA | Dra. Ana Beatriz (CRP 09/123456) | `ana@mynd.com` | `mynd12345` |
| PSICOLOGA | Dr. Lucas Almeida (CRP 09/654321) | `lucas@mynd.com` | `mynd12345` |
| PACIENTE | Marina Costa | `marina@mynd.com` | `mynd12345` |

Todos os dados são fictícios. Nenhum dado real de paciente deve ser usado no projeto, inclusive nos testes de usabilidade.

---

## 5. Histórico de alterações

| Versão | Data | Autor | Alteração |
| --- | --- | --- | --- |
| 1.0 | 29/11/2026 | Rodrigo | Versão inicial |
| 1.1 | 29/11/2026 | Rodrigo e Filipe | URL de produção; todo 401 usa `NAO_AUTENTICADO`; tabela única `usuarios` para os dois perfis |
