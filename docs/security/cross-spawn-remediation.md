# OPF-48: Remediate `cross-spawn` Dependabot Alerts in `OPF-Agentive-Platform`

Updated transitive `cross-spawn` to `>= 7.1.2` across both presentation portals to resolve Dependabot alerts `#107` and `#108` (`GHSA-m6qr-m48x-3xhh`), enforced by `scripts/test_portal_lockfile_sync.py`:

- `presentation-layer/developer-portal/package-lock.json` (`cross-spawn >= 7.1.2`)
- `presentation-layer/internal-hitl-dashboard/package-lock.json` (`cross-spawn >= 7.1.2`)
