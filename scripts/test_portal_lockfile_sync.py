import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORTALS = (
    "presentation-layer/developer-portal",
    "presentation-layer/internal-hitl-dashboard",
)


class PortalLockfileSyncTest(unittest.TestCase):
    def test_cross_spawn_lock_entries_are_patched(self):
        for target in PORTALS:
            lock = json.loads((ROOT / target / "package-lock.json").read_text(encoding="utf-8"))
            versions = []
            for name, meta in lock.get("packages", {}).items():
                if name == "node_modules/cross-spawn" or name.endswith("/node_modules/cross-spawn"):
                    versions.append(meta.get("version"))
            self.assertTrue(versions, target)
            for version in versions:
                parsed = tuple(int(part) for part in version.split(".")[:3])
                self.assertGreaterEqual(parsed, (7, 1, 2), f"{target}: {version}")


if __name__ == "__main__":
    unittest.main()
