# Testes E2E — Hotel Aurora

Suíte de testes de interface desenvolvida em TypeScript com Playwright Test.

## Estrutura

- `playwright.config.ts` — configuração do projeto, URL base, relatórios e evidências.
- `pages/` — Page Objects e componentes reutilizáveis da interface.
- `tests/` — fluxos E2E e verificações de regras de negócio.
- `tests/test-data.ts` — dados de cenário, contatos e utilitários de data e horário.

## Pré-requisitos

- Node.js 22, 24 ou 26
- npm
- JDK 21 e Maven para iniciar a aplicação localmente

## Instalação e execução

Na primeira execução, dentro desta pasta:

```powershell
npm ci
```

Inicie a aplicação em um terminal, na raiz do repositório:

```powershell
.\run-preview.ps1
```

Em outro terminal, execute o script de testes, também na raiz. Ele instala o Chromium quando necessário:

```powershell
.\run-qa.ps1
```

Para acompanhar os testes no navegador, use `.\run-qa.ps1 -Headed`.

O relatório HTML é salvo em `playwright-report/`. A URL base pode ser alterada pela variável `QA_BASE_URL`.
