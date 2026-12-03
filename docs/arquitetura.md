# Arquitetura e decisões técnicas

## Caminho de uma solicitação

```mermaid
flowchart LR
    Navegador --> Controle[Controlador Spring MVC]
    Controle --> Servico[Serviço de reservas]
    Servico --> Politica[Política de reservas]
    Servico --> Repositorios[Repositórios de salas, reservas, empresas e estoque]
    Repositorios --> Banco[(Banco relacional)]
    Controle --> Paginas[Páginas Thymeleaf]
    Paginas --> Navegador
```

O controlador recebe os formulários HTTP e escolhe a página a devolver. O serviço coordena a persistência e a transação da reserva. `BookingPolicy` concentra as regras de data, expediente, intervalos, limpeza e capacidade. Essa classe não depende do Spring nem do banco, então suas regras ficam mais fáceis de entender e de avaliar por meio dos comportamentos visíveis no site.

## Recomendação e validação

A lista mantém todas as salas visíveis. `RoomOffer` informa se a configuração pedida pode ser reservada e se a sala está entre as recomendações. A ordem favorece salas compatíveis com uma capacidade mais próxima do tamanho do grupo. Ao confirmar, o sistema verifica as regras novamente, pois outra empresa pode ter reservado a sala ou o último quadro depois que a lista foi exibida.

Capacidade, agenda da sala, restrições operacionais e estoque de quadros são regras obrigatórias. Todas as salas têm projetor. O intervalo ocupado pela sala e pelos quadros inclui o período de limpeza configurado. Uma reserva que começa exatamente quando esse intervalo termina é permitida; usamos intervalos semiabertos: `[início, término + limpeza)`.

## Concorrência ao criar reservas

A criação bloqueia linhas em uma ordem fixa: primeiro a linha do estoque compartilhado; depois, a linha da sala escolhida. Dentro da transação, o serviço carrega as reservas daquele dia, verifica conflitos e estoque e só grava se todas as regras forem satisfeitas. O bloqueio do estoque serializa pedidos concorrentes de quadros mesmo quando usam salas diferentes; o bloqueio da sala protege a disponibilidade do espaço. Manter uma ordem única reduz a chance de impasses entre transações.

A abordagem atende a uma unidade hoteleira com estoque compartilhado limitado. Se o volume ou a distribuição de equipamentos crescer, os bloqueios podem ser particionados por tipo de equipamento ou período, preservando as regras observadas no fluxo de reserva.

## Modelo de tempo

As reservas usam a data e o horário locais do hotel; o `ZoneId` do hotel vem da configuração. A antecedência mínima também usa o calendário local do hotel. Assim, o expediente não depende do fuso da empresa. A interface mostra o fuso nos resultados e na confirmação.

## Evolução do banco

O Flyway define o esquema em migrações SQL. Ao iniciar, o Hibernate valida se as entidades Java correspondem ao esquema, sem alterá-lo silenciosamente. Assim, cada mudança no banco pode ser revisada e versionada junto com o código.

