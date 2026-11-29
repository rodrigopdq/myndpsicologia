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
| `PORT` | `8080` | Não (o Render define sozinho) |

## Como rodar localmente

1. Abra a pasta `backend/` no IntelliJ IDEA (ele reconhece o `pom.xml`).
2. Em *Run > Edit Configurations > Environment variables*, informe as variáveis acima.
3. Rode `MyndApiApplication`. Teste: `http://localhost:8080/health` → `{"status":"ok"}`.

Pelo terminal: `mvn spring-boot:run` (com as variáveis exportadas). Testes: `mvn test`.

## Deploy (Render)

Serviço *Web Service* com runtime **Docker**, *Root Directory* `backend`, e as variáveis de ambiente acima. O plano grátis dorme após 15 min sem uso: chame `/health` antes da demonstração.

## Usuários de teste (seed)

Criados automaticamente quando a API sobe (só se ainda não existirem). Dados fictícios.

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

Exemplo:

```bash
curl -X POST https://<servico>.onrender.com/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"marina@mynd.com","senha":"mynd12345"}'
```

Erros seguem o formato `{ "codigo", "mensagem", "campos" }`. Token ausente ou inválido → `401 NAO_AUTENTICADO`; perfil sem permissão → `403 ACESSO_NEGADO`.

## Uso de IA

Parte do código foi desenvolvida com apoio do Claude (Anthropic), conforme declarado no relatório técnico.
