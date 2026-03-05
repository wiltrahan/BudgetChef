
---

# AGENTS.md

```md
# BudgetChef Agents

## Source of Truth

spec.md defines:

- API contracts
- request/response schemas
- system behavior

Do not change API shapes unless spec.md changes.

---

# Backend Rules

Language: Kotlin  
Framework: Spring Boot

Structure:

controller
service
model
repository

Controllers must stay thin.

Business logic goes in services.

---

# Frontend Rules

Framework: SwiftUI

Structure:

Views
ViewModels
APIClient

Networking uses async/await.

UI must support loading states for recipe generation and image generation.

---

# Implementation Strategy

Build vertical slices.

Order:

1. API contract + mock backend
2. SwiftUI screens calling mock backend
3. Replace mock with LLM recipe generation
4. Add async image generation
5. Add caching + ranking

---

# General Coding Rules

Prefer simple readable code.

Avoid unnecessary abstractions.

Validate all request inputs.

Return errors using the error schema defined in spec.md.
```