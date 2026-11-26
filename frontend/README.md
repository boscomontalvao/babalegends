# BabaLegends Web

Painel do organizador do BabaLegends: grupos, partidas, presença, sorteio de times e estatísticas.
Os jogadores usam o app mobile.

Stack: Angular 22 (standalone, signals), Tailwind CSS v4, Vitest.

## Rodando localmente

1. Suba o backend com o perfil `dev` (carrega os dados de seed) em `http://localhost:8080` e com `http://localhost:4200` liberado em `app.cors.allowed-origins`.
2. Instale as dependências e rode o frontend:

```bash
npm install
npm start
```

Abra `http://localhost:4200`. O navegador chama o backend diretamente em `http://localhost:8080` via CORS.

### Usuários de seed

Senha de todos: `password123`.

- `ana@example.com`: `ADMIN` do grupo "Pelada de Quinta"
- `bruno@`, `carlos@`, `diego@`, `eduardo@`, `felipe@`, `gabriel@`, `henrique@`, `igor@`, `joao@example.com`: `MEMBER`s

## Scripts

| Comando | O que faz |
|---|---|
| `npm start` | Servidor de desenvolvimento (`http://localhost:4200`) |
| `npm run build` | Build de produção em `dist/` |
| `npm test` | Testes unitários (Vitest) |
| `npm run lint` | ESLint (angular-eslint) + regras de fronteira entre pastas |

## Configuração

- `src/environments/environment.development.ts`: usado no `ng serve` (`apiBaseUrl: 'http://localhost:8080'`, substituído via `fileReplacements` no `angular.json`).
- `src/environments/environment.ts`: usado no `npm run build` (ajuste `apiBaseUrl` para a URL pública do backend no deploy).

Tudo que está nesses arquivos vai para o bundle do navegador — nunca coloque segredos neles.

## Estrutura

```
src/
├── environments/        URL base da API por ambiente (dev / prod)
├── styles/
│   ├── tokens.css       design tokens (@theme do Tailwind): cores, fontes, tamanhos
│   └── base.css         estilos base globais (fundo, tipografia, foco)
├── styles.css           entrada dos estilos globais
└── app/
    ├── core/            infraestrutura sem UI e sem conhecer features
    │   ├── auth/        sessão, guard, interceptor do token
    │   ├── http/        interceptors e ApiError
    │   └── router/      estado reativo derivado da rota ativa
    ├── layout/          shell da área autenticada (sidebar, topbar); pode importar features
    ├── shared/          só o que já tem 2+ consumidores (componentes genéricos, utils)
    └── features/
        ├── auth/        login
        ├── groups/      grupos e membros (não conhece nenhuma outra feature)
        ├── matches/     partidas e presença (depende só de groups/data-access)
        └── dashboard/   composição de groups + matches (a tela inicial)
public/
└── icons/               SVGs estáticos exportados do Figma
```

### Regras

- **Direção das dependências:** `dashboard → matches → groups`; `layout → groups, auth`; `core` não importa features.
  Isso é verificado pelo `npm run lint` (`eslint-plugin-boundaries`, regras em `eslint.config.js`).
  Cada feature é um bloco: imports dentro dela são livres; entre features valem só as setas acima.
- **O código nasce na feature** e sobe para `shared/` quando aparecer o segundo consumidor.
  Enums e tipos do contrato ficam com o dono (`GroupRole` em `groups`, `MatchStatus` em `matches`).
- **Grupo atual:** vem só da URL (`:groupId`). O estado é derivado da rota e nunca é setado à mão.
- **Estado das telas x `store`:** o estado local de uma página (`rxResource`, `signal`, `computed` e ações) fica direto no próprio componente; `store` (em `data-access/`) é usado apenas para estado compartilhado entre telas ou componentes.
- **Textos** ficam nos templates (o app é só pt-BR). Se virar multi-idioma, usar o i18n nativo do Angular.
- **Nomes:** componentes e páginas sem sufixo (`dashboard.ts`, como o CLI gera); classes que não são
  componentes levam o papel no nome do arquivo (`groups.api.ts`, `session.store.ts`).
- Componentes não chamam `HttpClient` direto: HTTP fica em `data-access/*.api.ts`.
- Só o 401 é tratado globalmente. Os demais erros viram `ApiError` e cada tela decide como mostrar.

## Estilo

Os componentes usam apenas os tokens de `src/styles/tokens.css`. A paleta padrão do Tailwind foi
removida, então só existem as cores do design (`bg-surface`, `text-text-muted`, `bg-success/15`, ...).
Fontes: Barlow Condensed (`font-display`) para títulos e números, Inter (`font-sans`) para texto.

