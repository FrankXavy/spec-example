# Project Learning Table: Rick and Morty Wrapper

This file serves as the project's long-term memory. It captures technical hurdles, edge cases found by PBT, and workflow improvements.


| Date | Category | Issue/Discovery | Root Cause | Solution/Pattern | Key Learning |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 2026-05-01 | Workflow | Agent generated plan in Spanish | Missing language guardrail in AGENTS.md | Added "English Only" rule to AGENTS.md | Explicitly define the language for technical artifacts to maintain consistency. |
| 2026-05-01 | Tech | Rick & Morty API Schema | API returns complex objects for Origin/Location | Simplified DTO mapping to internal records | Always map external complexity to lean internal DTOs early in the process. |

## Knowledge Base
- **PBT Pattern:** Use jqwik `@Provide` to generate IDs in the range [1, 826].
- **Constraint:** No pagination required for V1.
