# Contributing Guide

Thank you for contributing to **Playwright Java E-Commerce Testing**!

## Workflow Summary

1. Follow the [**Branching Strategy**](docs/BRANCHING_STRATEGY.md) (`GitFlow-Lite`):
   - Branch off `dev` using `feature/<name>`, `fix/<name>`, `docs/<name>`, or `chore/<name>`.
   - Target **`dev`** for feature/fix Pull Requests; only **`dev`** (or `hotfix/*`) merges into **`main`**.
2. Keep locators inside Page Objects (`src/test/java/pages/`) rather than test classes (`src/test/java/tests/`).
3. Run the full suite locally before opening a PR:
   ```powershell
   .\mvnw.cmd clean test
   ```
4. Complete the [Pull Request template](.github/pull_request_template.md) checklist and confirm GitHub Actions CI passes.

For framework internals and examples, see the [**Learning Guide**](docs/LEARNING_GUIDE.md).
