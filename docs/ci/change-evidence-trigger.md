# OPF-Agentive-Platform Change Evidence CI Trigger

`COPUR/OPF-Agentive-Platform` previously had no `.github/workflows/` CI workflow files on `master`, so PRs (such as `#13`) showed zero checks.

- Added `.github/workflows/change-evidence.yml` triggering on `pull_request` and `push` to `master`, pinned `actions/checkout` by commit SHA (`11d5960a326750d5838078e36cf38b85af677262`), and routed via `${{ vars.CI_RUNNER || 'ubuntu-latest' }}` (`ADR-021`, public repo free hosted minutes with `copur-free` override).
- Added `scripts/verify_change_evidence.py`, `scripts/test_verify_change_evidence.py`, and `scripts/test_workflow_runners.py`.
