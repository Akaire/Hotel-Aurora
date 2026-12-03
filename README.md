# Reservas de coworking do Hotel Aurora

Aplicação web para busca e reserva de salas de coworking em um hotel. O sistema aplica regras de agenda, capacidade, restrições operacionais, equipamentos e preparação entre reservas. A interface é validada por uma suíte E2E independente, desenvolvida com Playwright e TypeScript.

## Mapa do repositório

| Pasta/arquivo | O que contém |
| --- | --- |
| `app/` | Aplicação do hotel: Java, Spring Boot, páginas Thymeleaf e configuração do banco. |
| `qa-playwright/` | Testes E2E em TypeScript, Playwright e Page Objects. |
| `docs/` | Documentação de arquitetura e decisões técnicas. |
| `run-preview.ps1` | Inicia o site para uso manual. |
| `run-qa.ps1` | Executa a suíte Playwright. |
| `compose.yaml` | Banco PostgreSQL para desenvolvimento. |
| `.toolchain/` | Ferramentas locais, dependências Maven e navegador Playwright ignorados pelo Git. |

A aplicação Java e a suíte Playwright são projetos independentes. A suíte inicia o navegador, executa os fluxos e produz um relatório HTML.

## Tecnologias e motivos

- **Java 21 e Spring Boot 3.5**: fornecem a base da aplicação web e integram persistência, validação e configuração.
- **Spring MVC e Thymeleaf**: renderizam páginas HTML no servidor, integrando a interface à aplicação Java.
- **PostgreSQL**: oferece transações e bloqueios de linha para proteger a disponibilidade de salas e o estoque compartilhado de quadros. O perfil `postgres` usa esse banco.
- **H2 no perfil de visualização**: permite abrir o site sem instalar o Docker ou configurar um banco externo. Os dados ficam em memória e são recriados quando a aplicação reinicia.
- **Flyway**: guarda cada mudança no banco como uma migração SQL revisável. O Hibernate valida o mapeamento das entidades sem alterar o esquema por conta própria.
- **Maven**: gerencia dependências e compilação com uma estrutura comum em projetos Java.
- **TypeScript e Playwright Test**: tipam os testes de interface, isolam o contexto do navegador por teste e geram evidências e relatório HTML.

A aplicação segue um **monólito modular**: uma aplicação implantável, dividida em áreas de negócio com responsabilidades claras. Isso permite evoluir as regras sem antecipar a complexidade operacional de vários serviços distribuídos.

## Regras de negócio atuais

- O coworking funciona todos os dias no expediente e fuso configurados para o hotel.
- A antecedência mínima, os intervalos de horário e o período de limpeza são configuráveis.
- Todas as salas têm projetor. Os quadros são compartilhados e existem em quantidade limitada.
- A capacidade máxima e as restrições operacionais de cada sala são obrigatórias.
- Todas as salas aparecem na busca; as que melhor atendem ao pedido aparecem primeiro, com o motivo da recomendação.
- Qualquer representante de empresa pode reservar informando empresa, nome e e-mail. Não é necessário criar uma conta para usar o coworking.
- O fluxo de hospedagem não está incluído nesta versão.

## Execução local

- JDK 21
- Maven 3.6.3 ou superior

O perfil `preview` é ativado por padrão e usa um banco H2 temporário. O script de inicialização configura o JDK e o Maven locais:

```powershell
.\run-preview.ps1
```

Depois acesse `http://localhost:8080`. Em ambientes com JDK 21 e Maven no `PATH`, o comando equivalente é `mvn -f app/pom.xml spring-boot:run`. As configurações do hotel e o catálogo inicial de salas ficam em `app/src/main/resources/application.yml`.

Para usar PostgreSQL, inicie o Docker Desktop e execute os comandos abaixo no PowerShell. Escolha uma senha local; o banco é publicado apenas no loopback da máquina.

```powershell
$env:POSTGRES_PASSWORD = Read-Host 'Senha local do PostgreSQL'
docker compose up -d
mvn -f app/pom.xml spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

## Arquitetura e decisões

Veja [docs/arquitetura.md](docs/arquitetura.md) para acompanhar o caminho de uma reserva, as decisões de concorrência e a separação entre recomendação e validação.

## Testes E2E

A suíte Playwright está no projeto [qa-playwright/](qa-playwright/). Execute `npm ci` uma vez nessa pasta. Inicie a aplicação com `.\run-preview.ps1` e, em outro terminal, rode `.\run-qa.ps1` na raiz do repositório. O script instala o Chromium quando necessário.

