import json
from pathlib import Path
import sys
import unittest
from unittest.mock import patch

import merge_policy


class PolicyTest(unittest.TestCase):
    def setUp(self):
        self.config = json.loads(Path(".github/merge-policy.json").read_text())
        self.repo = "repos/" + self.config["repository"]
        self.live = dict(self.config["settings"], owner={"type": "Organization"})
        self.rules = [json.loads(Path(f".github/rulesets/{name}.json").read_text())
                      for name in ("main", "reviews")]
        self.rules[0]["rules"][-1]["parameters"]["strict_required_status_checks_policy"] = False
        self.rules[0]["rules"].append({"type": "merge_queue", "parameters": self.config["queue"]})
        self.writes = []

    def api(self, path, method="GET", body=None):
        if method != "GET":
            self.writes.append((path, method, body))
            return body
        if path == self.repo:
            return self.live
        if "?" in path:
            return [dict(id=i, name=rule["name"]) for i, rule in enumerate(self.rules)]
        return self.rules[int(path.split("/")[-1])]

    def run_policy(self, *args):
        with patch.object(merge_policy, "api", self.api), patch.object(sys, "argv", ["policy", *args]):
            merge_policy.main()

    def test_check_detects_ci_bypass_without_writes(self):
        self.rules[0]["bypass_actors"] = self.rules[1]["bypass_actors"]
        with self.assertRaisesRegex(SystemExit, "Require PR"):
            self.run_policy("--check")
        self.assertFalse(self.writes)

    def test_repair_only_changed_settings(self):
        self.live["allow_squash_merge"] = True
        self.run_policy()
        self.assertEqual(self.writes, [(self.repo, "PATCH", self.config["settings"])])

    def test_queue_requires_organization_before_any_write(self):
        self.rules[0]["rules"].pop()
        self.live["owner"]["type"] = "User"
        with self.assertRaisesRegex(SystemExit, "organization"):
            self.run_policy()
        self.assertFalse(self.writes)
        self.live["owner"]["type"] = "Organization"
        self.run_policy()
        self.assertEqual(len(self.writes), 1)
        policy = self.writes[0][2]
        self.assertFalse(policy["bypass_actors"])
        queue = next(rule for rule in policy["rules"] if rule["type"] == "merge_queue")
        self.assertEqual(queue["parameters"]["merge_method"], "REBASE")
