# OPF-49: Minimatch 11.0.8 Remediation (`GHSA-c859-jr93-m5j4` & `GHSA-g3hv-75wg-m249`)

- **Alerts Covered (`COPUR/OPF-Agentive-Platform`):** `#109` & `#101` (`presentation-layer/internal-hitl-dashboard/package-lock.json`) and `#110` & `#48` (`presentation-layer/developer-portal/package-lock.json`).
- **Remediation:** Pinned `"overrides": { "minimatch": "11.0.8" }` in both `package.json` files and regenerated both `package-lock.json` lockfiles (`npm install --package-lock-only`).
- **Verification Gate:** `scripts/test_portal_lockfile_sync.py` verifies every resolved `minimatch` entry across both portal lockfiles is `>= 11.0.8` (and keeps `cross-spawn >= 7.1.2`).
