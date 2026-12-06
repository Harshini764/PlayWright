# Branching Strategy (GitFlow-Lite)

This repository uses a **GitFlow-Lite** branching model designed for clean integration, automated CI verification, and stable releases on `main`.

---

## 1. Branch Hierarchy

```text
main   ──────────────────────────────────────────────●──── (Always green / release-ready)
                                                    ▲
dev    ────●────────●────────────●────────●─────────┘     (Integration branch)
          ▲        ▲            ▲        ▲
feature/..┘  fix/..┘     docs/..┘  chore/..┘              (Short-lived working branches)
```

| Branch | Purpose | Branched From | Merges Into | Direct Push |
| :--- | :--- | :--- | :--- | :--- |
| `main` | Production / stable release baseline | — | — | **Blocked** (PR from `dev` or `hotfix/*` only) |
| `dev` | Active integration & QA testing branch | `main` | `main` | **Blocked** (PR from working branches only) |
| `feature/<topic>` | New test suites, page objects, framework features | `dev` | `dev` | Allowed on fork/branch |
| `fix/<topic>` | Bug fixes, flaky selector or timing fixes | `dev` | `dev` | Allowed on fork/branch |
| `docs/<topic>` | Documentation, guides, README updates | `dev` | `dev` | Allowed on fork/branch |
| `chore/<topic>` | Maven, dependencies, CI/CD, config maintenance | `dev` | `dev` | Allowed on fork/branch |
| `hotfix/<topic>` | Urgent fix directly for `main` | `main` | `main` **and** `dev` | Allowed on fork/branch |

---

## 2. Day-to-Day Developer Workflow

### Starting New Work
Always branch off the latest `dev`:

```bash
git checkout dev
git pull origin dev
git checkout -b feature/checkout-tests
```

### Keeping Your Branch Updated
```bash
git fetch origin
git rebase origin/dev
```

### Opening a Pull Request
1. Verify locally before pushing:
   ```powershell
   .\mvnw.cmd clean test
   ```
2. Push your working branch:
   ```bash
   git push -u origin feature/checkout-tests
   ```
3. Open a PR targeting **`dev`** (`feature/*` → `dev`).
4. Once `dev` is tested and ready for release, open a release PR from **`dev` → `main`**.

---

## 3. Merge Strategy & Commit Conventions

### Merge Rules
- **`feature/*`, `fix/*`, `docs/*`, `chore/*` → `dev`**: Use **Squash and Merge** to keep `dev` history clean and atomic. Delete the source branch after merging.
- **`dev` → `main`**: Use **Create a Merge Commit** (or fast-forward) so release milestones remain traceable. Do **not** delete `dev`.

### Conventional Commits
Use clear prefixes on commit and PR titles:
- `feat:` New tests, page objects, or framework capabilities
- `fix:` Test stability, selector, or build fixes
- `docs:` Documentation updates (`README.md`, `docs/`)
- `build:` Maven `pom.xml`, wrapper, or dependency updates
- `ci:` GitHub Actions or workflow updates
- `chore:` Repository hygiene, `.gitignore`, formatting

---

## 4. CI & Recommended GitHub Branch Protection

[`.github/workflows/ci.yml`](../.github/workflows/ci.yml) runs `Java Playwright CI` automatically on every `push` and `pull_request` targeting **`main`** and **`dev`**.

### Recommended GitHub Settings (`Settings → Branches`)
Apply branch protection rules to both `main` and `dev`:
1. **Require a pull request before merging** (at least 1 approving review on `main`).
2. **Require status checks to pass before merging**: select **`test`** (`Java Playwright CI`).
3. **Require branches to be up to date before merging**.
4. **Do not allow bypassing the above settings** / block force pushes.
