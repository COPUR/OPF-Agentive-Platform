import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
WORKFLOW = ROOT / ".github" / "workflows" / "change-evidence.yml"


class WorkflowRunnersTest(unittest.TestCase):
    def test_change_evidence_workflow_triggers_on_pr_and_push_with_runner_var(self):
        self.assertTrue(WORKFLOW.exists(), f"Missing {WORKFLOW}")
        content = WORKFLOW.read_text(encoding="utf-8")
        self.assertIn("pull_request:", content)
        self.assertIn("branches:\n      - master", content)
        self.assertIn("vars.CI_RUNNER", content)
        self.assertIn("scripts/test_verify_change_evidence.py", content)
        self.assertIn("scripts/verify_change_evidence.py", content)
        self.assertIn("scripts/test_workflow_runners.py", content)


if __name__ == "__main__":
    unittest.main()
