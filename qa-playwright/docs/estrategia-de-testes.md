# Estratégia de testes — Hotel Aurora

## Objetivo

Validar pela interface os principais fluxos de busca e reserva de salas, incluindo regras operacionais e limites de disponibilidade.

## Cobertura

| Área | Comportamento verificado |
| --- | --- |
| Busca e recomendação | Ordenação das salas recomendadas sem ocultar outras opções |
| Compatibilidade | Capacidade e restrições configuradas para cada sala |
| Antecedência | Primeira data disponível no calendário |
| Reserva | Confirmação da sala, empresa e representante |
| Intervalo de limpeza | Indisponibilidade durante a preparação e liberação após o intervalo configurado |
| Equipamentos | Consumo do estoque compartilhado entre salas |
| Expediente | Aceitação do último horário permitido |
| Formulário | Bloqueio de envio com e-mail inválido |

## Organização

- Os testes são escritos em TypeScript com Playwright Test.
- Page Objects mantêm seletores e interações separados das expectativas de cada teste.
- Componentes reutilizáveis representam formulários presentes em mais de um fluxo.
- Dados e utilitários compartilhados dos cenários ficam em `tests/test-data.ts`.
- Cada teste usa um contexto de navegador isolado.
- Datas de cenários que criam reservas são geradas dinamicamente para evitar conflitos entre execuções.
- A aplicação é iniciada separadamente e os testes apontam para sua URL base configurada.
- Capturas de tela e traces são preservados em caso de falha.

## Próximas áreas

1. Concorrência entre reservas simultâneas.
2. Testes de API para operações de busca e reserva.
3. Execução automatizada em pipeline de integração contínua.
