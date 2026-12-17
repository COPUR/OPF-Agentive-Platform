import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PORTALS = (
    "presentation-layer/developer-portal",
    "presentation-layer/internal-hitl-dashboard",
)


class PortalLockfileSyncTest(unittest.TestCase):
    def _assert_package_min_version(self, package_name: str, min_version: tuple[int, int, int]) -> None:
        for target in PORTALS:
            lock = json.loads((ROOT / target / "package-lock.json").read_text(encoding="utf-8"))
            suffix = f"/node_modules/{package_name}"
            direct = f"node_modules/{package_name}"
            versions = [
                meta.get("version")
                for name, meta in lock.get("packages", {}).items()
                if name == direct or name.endswith(suffix)
            ]
            self.assertTrue(versions, f"{target}: missing {package_name}")
            for version in versions:
                parsed = tuple(int(part) for part in version.split(".")[:3])
                self.assertGreaterEqual(parsed, min_version, f"{target}: {package_name}@{version}")

    def test_cross_spawn_lock_entries_are_patched(self):
        self._assert_package_min_version("cross-spawn", (7, 1, 2))

    def test_minimatch_lock_entries_are_patched(self):
        self._assert_package_min_version("minimatch", (11, 0, 13))


if __name__ == "__main__":
    unittest.main()
