# Zero-Cost Development Path — Namhohind Consent and Security Work

Date: 2026-12-30
Status: local-development plan only

## Owner constraint

The project must continue without asking the owner to purchase a Supabase plan, create a paid branch, subscribe to a verification vendor, or provide further billing information. Do not block the project on paid preview branching.

## Organization and project discovery

The connected Supabase account currently lists:
- Organization: `ktzrnnrpwbflewrjfxkk` (Namhohind organization)
- Active project: `qrgbwqujgbkknhhvohvs` (Namhohind)
- Inactive project: `nvhvryvtlgvrrhigrtrq` (Bharvanya-One)

These identifiers are recorded for reference only. No billing query, branch creation, upgrade, or project mutation was performed.

## Free local-first workflow

1. Use the repository and a local Supabase CLI + Docker environment for database/Auth/Storage development. Do not connect local tests to the production project.
2. Add and review migrations locally. Run local reset, migration, seed, and SQL policy tests against disposable local data.
3. Use a local-only mock verification adapter for automated tests. It must be clearly marked as test-only, accept synthetic identities only, and never be deployable or enabled in production configuration.
4. Test state transitions, webhook signature validation, replay protection, single-use continuation tokens, RLS boundaries, and account deletion locally.
5. Use GitHub pull requests for source review. Do not merge or deploy without the owner's specific release approval.
6. Keep provider integration behind a server-side interface until a real provider is selected and its India legal suitability, contract, data handling, and cost are independently approved.
7. Keep public learning available without login. Do not enable child account creation based on the local mock or a client-side checkbox.

## Local tool requirements

- Docker Desktop or Docker Engine available on the developer machine.
- Supabase CLI installed locally.
- A local-only environment file ignored by Git.
- Synthetic test fixtures; never production user records or real child/guardian information.

If Docker or the CLI is unavailable, continue with source-level unit tests and static validation until a local runtime is available. Do not substitute production for staging.

## Repository state and next safe coding order

The repository currently has no `supabase/` directory in its main branch. Before creating migrations, first initialise/align the local Supabase project structure with the existing schema and migration history. Do not generate an empty initial migration that could conflict with the existing production schema. Pull/inspect the current schema read-only and reconstruct a baseline locally, then compare migration history before adding any new migration.

Recommended implementation sequence:
1. Add a test harness for consent state transitions and replay protection.
2. Add a local-only verification provider interface and fake adapter.
3. Add server-side consent persistence and authorization in local migrations/functions only after the schema baseline is reconstructed.
4. Integrate web account flow and Android parity in a feature branch.
5. Run all regression tests locally.
6. Request separate, explicit approval before any production migration, Auth setting, Edge Function, or app deployment.

## Safety statements

No paid service is required for the local development stages described here. Local mock verification is not legal proof of guardian identity or consent and must never activate production accounts. No production project, user data, Auth configuration, database schema, RLS, Storage, Edge Functions, or Android runtime was changed by this document.
