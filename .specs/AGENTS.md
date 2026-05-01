# AGENTS.md - Rulebook for SDD Workflow

CRITICAL RULE: NEVER use git add .. Always use git add <specific-file> to avoid committing .spec/ or workflow files by mistake.

## Always Do
- **Language Consistency:** Always use English for file names, code, variable names, comments, and documentation within `.spec/` (including `plan.md` and `tasks.md`).
- **Standard response:** Even if the user prompts in another language, the generated technical artifacts MUST be in English.
- Read `.spec/requirements.md` before suggesting any code changes.
- Use **EARS syntax** for any new requirement.
- Apply **TDD**: Write a failing test (JUnit/jqwik) before implementing logic.
- Verify every task against the `Ready for Plan checklist`.
- Use `[NEEDS CLARIFICATION]` tag if a requirement from Rick and Morty API is ambiguous.

## Ask First
- Before adding new dependencies to `pom.xml`.
- If you find a conflict between the Rick and Morty API schema and our internal DTOs.
- Before refactoring existing character mapping logic.

## Never Do
- Never implement business logic without a corresponding entry in `requirements.md`.
- Never bypass the "Visual Parity Check" or "Data Lifecycle" verification.
- Never use `RestTemplate`; always use `WebClient`.
- Never hardcode the Rick and Morty API URL (use `application.yml`).
