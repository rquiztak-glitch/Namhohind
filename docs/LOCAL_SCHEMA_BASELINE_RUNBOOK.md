# Namhohind — Safe Local Schema Baseline Runbook

Date: 2026-12-30
Project: `qrgbwqujgbkknhhvohvs`
Repository: `rquiztak-glitch/Namhohind`

## Purpose

Create a reproducible local Supabase schema without copying production user data and without changing production schema, Auth settings, RLS policies, Storage, Edge Functions, or migration history.

This runbook is a preparation document. It does not claim that the local stack has been started or that a baseline has already been exported.

## Current environment check

The available development shell currently has Git, Node.js 22, and npm. It does not have the Supabase CLI, Docker, or Podman installed. Therefore a local Supabase stack cannot be started in this shell at present.

## Safety rules

- Do not create a Supabase cloud project or preview branch for this task.
- Do not run `supabase db push`, `supabase migration up --linked`, `supabase db reset --linked`, or any production DDL/DML.
- Do not export production data, Auth users, emails, phone numbers, DOBs, profile records, learning history, or scores.
- Do not use `supabase db pull --remote` for the initial baseline unless its migration-history side effect has been separately reviewed and explicitly approved. The documented initial pull may record a migration as already applied in the remote migration history.
- Keep credentials out of Git, chat, issue comments, and committed files.

## Recommended approach

Use the Supabase CLI's remote declarative schema export as a read-only schema extraction step, then build and verify the local stack from the exported schema.

The current Supabase documentation describes `supabase db schema declarative generate --remote` as exporting a live database schema into SQL files. It does not describe this command as recording a migration in the remote migration history. Review the CLI output carefully and verify that the target is the Namhohind project before proceeding.

## Prerequisites on a trusted computer

1. Install Git and Node.js 20 or later.
2. Install the current Supabase CLI using the official instructions: https://supabase.com/docs/guides/local-development/cli/getting-started
3. Install and start a Docker-compatible runtime (Docker Desktop, Podman, or another supported runtime).
4. Clone the repository and check out the existing security branch:
   ```bash
   git clone https://github.com/rquiztak-glitch/Namhohind.git
   cd Namhohind
   git checkout security/child-data-protection
   ```

## Export the schema (review before running)

Initialize the local Supabase project:
```bash
supabase init
```

Authenticate and link the local directory to the existing project:
```bash
supabase login
supabase link --project-ref qrgbwqujgbkknhhvohvs
```

The CLI may request the database password. Enter it only into the trusted local CLI prompt. Never paste it into ChatGPT or commit it.

Export the schema as declarative SQL:
```bash
supabase db schema declarative generate --remote
```

Before committing anything, inspect every generated SQL file. Confirm that:
- no production rows, INSERT statements, user emails, phone numbers, DOBs, access tokens, or secrets are present;
- all 18 known public tables are represented;
- expected constraints, indexes, triggers, functions, grants, and RLS policies are represented;
- custom policies/triggers in Supabase-managed schemas are reviewed separately, because the CLI documentation notes managed-schema limitations;
- the export contains no unexpected destructive statements or unrelated platform objects.

If the command reports that the declarative schema feature is unavailable or the project is using the legacy diff engine, stop and review the official migration workflow before trying an alternative. Do not improvise SQL from partial metadata.

## Local-only verification

After the export has been reviewed and committed on the feature branch, start the local stack and test a clean rebuild:
```bash
supabase start
supabase db reset
```

These commands should target the local stack only. Confirm the CLI output names the local database. Do not add `--linked` or `--remote` to these commands.

Use synthetic accounts and fictional learning records only. Never import production rows.

## Completion criteria

This stage is complete only when:
1. the schema export has been reviewed and committed;
2. the local Supabase stack starts successfully;
3. `supabase db reset` rebuilds the local schema without errors;
4. local table, constraint, function, and RLS inventories match the approved baseline;
5. no production data or credentials are present in the repository.

## Official references

- Local development workflow: https://supabase.com/docs/guides/local-development/cli-workflows
- Declarative database schemas: https://supabase.com/docs/guides/local-development/declarative-database-schemas
- CLI schema export: https://supabase.com/docs/reference/cli/supabase-db-schema-declarative-generate
- CLI setup: https://supabase.com/docs/guides/local-development/cli/getting-started
