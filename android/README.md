# MYND — App Android

App de teleatendimento psicológico do Projeto Integrador ADS 2026/2 (PUC Goiás).
O paciente agenda, acompanha e cancela sessões e vê a própria jornada; a psicóloga
gerencia horários, sessões e prontuário. Este diretório contém só o app; a API
está em [`../backend`](../backend).

**Equipe:** Rodrigo Pinheiro de Queiroz (app do paciente, contrato da API) e
Filipe Costa Junqueira (API, área da psicóloga no app, testes).

## Como rodar

1. Instale o **Android Studio** (versão recente, com o JDK que ele já traz).
2. Abra a pasta `android/` (não a raiz do repositório).
3. Espere o Gradle sincronizar.
4. Rode no emulador ou em um celular com **Android 8.0 (API 26) ou superior**.

O app usa a API publicada em **https://myndpsicologia.onrender.com**, definida em
`app/build.gradle.kts` (`API_BASE_URL`). Não há chave nem senha no código.

> O Render gratuito "dorme" após 15 min sem uso. A primeira chamada pode levar
> cerca de 1 minuto; o app mostra um aviso de espera. Antes de uma demonstração,
> abra https://myndpsicologia.onrender.com/health no navegador.

## Credenciais de teste

Todos os dados são **fictícios**. Senha de todos: `mynd12345`.

| Perfil | E-mail | Observação |
|---|---|---|
| Paciente | `marina@mynd.com` | Tem histórico: 4 sessões realizadas e 3 evoluções compartilhadas |
| Paciente | `elis@mynd.com` | Conta nova, sem sessões |
| Psicóloga | `ana@mynd.com` | Atende seg a sex, 08h–12h e 14h–18h |
| Psicóloga | `lucas@mynd.com` | Atende ter, qui e sáb, 09h–13h |

Novos pacientes podem ser criados pela tela de Cadastro (use um CPF fictício válido).
Psicólogas só entram pela carga inicial da API, porque precisam de CRP verificado.

## Funcionalidades

**Paciente:** login e cadastro; Início com a próxima sessão; Agenda com escolha
da psicóloga e horários livres da semana; Minhas sessões com filtro, ordenação e
cancelamento; Minha jornada com o resumo do processo e as evoluções compartilhadas;
lembrete por notificação 1 h antes da sessão; consulta das sessões sem internet.

**Psicóloga:** Início com a próxima sessão e o resumo da semana (agendadas,
realizadas e faltas); Sessões com filtro por status e marcação de realizada ou
falta; Pacientes com busca por nome; Prontuário com registro, edição e exclusão
de evoluções e opção de compartilhar com o paciente; Horários com cadastro,
edição e exclusão das faixas de atendimento.

## Regras de negócio no app

| Regra | Onde aparece |
|---|---|
| RN01 — horários válidos, 2 h de antecedência, sem feriado | Agenda (horários vêm prontos da API; feriado mostra aviso) |
| RN02 — cancelamento com 24 h ou tardio | Minhas sessões (avisa antes de confirmar se será tardio) |
| RN04 — evolução só em sessão realizada; exclusão em 24 h; paciente vê só as compartilhadas | Prontuário (psicóloga) e Minha jornada (paciente) |

## Arquitetura

Java + XML, Material 3, View Binding (sem `findViewById`) e Navigation com menu inferior.

```
br.edu.pucgoias.mynd
├── ui/          telas (Fragments/Activities), uma pasta por área
├── domain/      objetos e regras usados pelas telas (Sessao, StatusSessao, ValidadorCpf)
├── data/
│   ├── remoto/       Retrofit: MyndApi, MyndApiPsicologa, ClienteApi, DTOs
│   ├── local/        UsuarioLogado (SharedPreferences) e banco Room
│   └── repositorio/  PacienteRepository e PsicologaRepository
└── lembrete/    notificação de lembrete (WorkManager)
```

As telas pedem os dados aos repositórios e não sabem se vieram da API ou do aparelho.
A área da psicóloga usa também ViewModel entre a tela e o repositório.

## Bibliotecas

| Biblioteca | Para quê |
|---|---|
| Retrofit + Gson + OkHttp logging | Chamadas à API e conversão do JSON |
| Navigation | Navegação entre abas |
| Room | Cópia local das sessões (modo offline) |
| WorkManager | Agendar o lembrete mesmo com o app fechado |
| Material Components | Componentes visuais do protótipo |

Fontes DM Sans e Manrope (licença OFL, em `licencas-fontes/`).

## Decisões de segurança e privacidade (LGPD)

- Token JWT guardado só no aparelho; a cada chamada vai no cabeçalho `Authorization`.
  Se a API responder 401, o app limpa o login e volta para a tela de entrada.
- Sem internet, só as **sessões** (data, horário, psicóloga, status) ficam disponíveis.
  Os textos das evoluções não são guardados no aparelho.
- **Sair da conta** apaga o login, a cópia local e os lembretes agendados.
- Na tela bloqueada, o lembrete mostra só "Você tem um lembrete do MYND".
- Backup automático do Android desligado (`allowBackup="false"`).
- Log de rede só em versão de desenvolvimento e sem corpo (senha e token não aparecem).

## Limitações e próximos passos

- **Videochamada:** o botão "Entrar na consulta" está no Início, mas a chamada
  integrada (SDK Agora com token gerado no servidor) ficou para a