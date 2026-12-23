"""Reconcile repository merge settings and the two main branch rulesets."""
import argparse
from copy import deepcopy
import json
from pathlib import Path
import subprocess


def api(endpoint, method="GET", body=None):
    cmd = ["gh", "api", endpoint, "-X", method]
    if body is not None:
        cmd.extend(["--input", "-"])
    return json.loads(subprocess.check_output(
        cmd, text=True, input=json.dumps(body) if body is not None else None))


def normalized(policy):
    # GitHub returns default parameters and may reorder rules and checks.
    result = {key: policy[key] for key in
              ("name", "target", "enforcement", "conditions", "bypass_actors", "rules")}
    result["rules"].sort(key=lambda rule: rule["type"])
    for rule in result["rules"]:
        if rule["type"] == "pull_request":
            rule["parameters"].setdefault("required_reviewers", [])
            rule["parameters"].setdefault("dismissal_restriction", {"allowed_actors": [], "enabled": False})
            rule["parameters"].setdefault("require_extra_approval_for_unattributed_changes", True)
        if rule["type"] == "required_status_checks":
            params = rule["parameters"]
            params.setdefault("do_not_enforce_on_create", False)
            params["required_status_checks"].sort(key=lambda check: check["context"])
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="report drift without writing")
    args = parser.parse_args()
    config = json.loads(Path(".github/merge-policy.json").read_text())
    repo = "repos/" + config["repository"]
    live = api(repo)
    main, reviews = [json.loads(Path(f".github/rulesets/{name}.json").read_text())
                     for name in ("main", "reviews")]
    if main["bypass_actors"] or [rule["type"] for rule in reviews["rules"]] != ["pull_request"]:
        raise SystemExit("Only the review rule may allow bypass")
    if config["queue_enabled"]:
        if live["owner"]["type"] != "Organization":
            raise SystemExit("GitHub requires organization ownership for merge queues")
        for rule in main["rules"]:
            if rule["type"] == "required_status_checks":
                rule["parameters"]["strict_required_status_checks_policy"] = False
        main["rules"].append({"type": "merge_queue", "parameters": config["queue"]})

    endpoint = repo + "/rulesets"
    existing = api(endpoint + "?includes_parents=false&per_page=100")
    drift = []
    settings = config["settings"]
    if any(live[key] != value for key, value in settings.items()):
        if not args.check:
            live = api(repo, "PATCH", settings)
        if any(live[key] != value for key, value in settings.items()):
            drift.append("repository merge settings")
    for policy in (main, reviews):
        ids = [row["id"] for row in existing if row["name"] == policy["name"]]
        if len(ids) > 1:
            raise SystemExit("Ambiguous ruleset name: " + policy["name"])
        path = f"{endpoint}/{ids[0]}" if ids else endpoint
        expected = normalized(deepcopy(policy))
        if ids and normalized(api(path)) == expected:
            continue
        if args.check or normalized(api(path, "PUT" if ids else "POST", policy)) != expected:
            drift.append(policy["name"])
    if drift:
        raise SystemExit("Policy mismatch: " + ", ".join(drift))
    print("Repository merge settings and both managed rulesets match.")


if __name__ == "__main__":
    main()
