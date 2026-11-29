// @ts-check
const path = require('node:path');
const eslint = require('@eslint/js');
const { defineConfig } = require('eslint/config');
const tseslint = require('typescript-eslint');
const angular = require('angular-eslint');
const boundaries = require('eslint-plugin-boundaries');

module.exports = defineConfig([
  {
    files: ['**/*.ts'],
    extends: [
      eslint.configs.recommended,
      tseslint.configs.recommended,
      tseslint.configs.stylistic,
      angular.configs.tsRecommended,
    ],
    processor: angular.processInlineTemplates,
    rules: {
      '@angular-eslint/directive-selector': [
        'error',
        { type: 'attribute', prefix: 'app', style: 'camelCase' },
      ],
      '@angular-eslint/component-selector': [
        'error',
        { type: 'element', prefix: 'app', style: 'kebab-case' },
      ],
      '@typescript-eslint/explicit-member-accessibility': 'error',
    },
  },
  {
    files: ['**/*.html'],
    extends: [angular.configs.templateRecommended, angular.configs.templateAccessibility],
    rules: {},
  },

  /*
   * Architectural boundaries (see README, "Regras"). Each feature is one element; imports inside it are free.
   *   dashboard -> groups, matches; matches -> groups; layout -> groups, auth; core and shared import no feature.
   */
  {
    files: ['src/app/**/*.ts'],
    ignores: ['src/app/**/*.spec.ts'],
    plugins: { boundaries },
    settings: {
      'import/resolver': {
        node: {
          extensions: ['.ts', '.js'],
          paths: [path.resolve(__dirname, 'src')],
        },
      },
      'boundaries/elements': [
        { type: 'environments', pattern: 'src/environments' },
        { type: 'core', pattern: 'src/app/core' },
        { type: 'layout', pattern: 'src/app/layout' },
        { type: 'shared', pattern: 'src/app/shared' },
        { type: 'auth', pattern: 'src/app/features/auth' },
        { type: 'profile', pattern: 'src/app/features/profile' },
        { type: 'groups', pattern: 'src/app/features/groups' },
        { type: 'matches', pattern: 'src/app/features/matches' },
        { type: 'dashboard', pattern: 'src/app/features/dashboard' },
      ],
    },
    rules: {
      'boundaries/dependencies': [
        'error',
        {
          default: 'disallow',
          policies: [
            { allow: { to: { element: { types: ['core', 'shared'] } } } },
            { from: { element: { type: 'core' } }, allow: { to: { element: { types: ['environments'] } } } },
            { from: { element: { type: 'layout' } }, allow: { to: { element: { types: ['groups', 'auth'] } } } },
            { from: { element: { type: 'matches' } }, allow: { to: { element: { types: ['groups'] } } } },
            { from: { element: { type: 'dashboard' } }, allow: { to: { element: { types: ['groups', 'matches'] } } } },
          ],
        },
      ],
    },
  },
]);




