"""Retry one unassigned Apple job without treating missing tests as passing."""
import json
import os
import subprocess

REPO = "stoyicker-org/kntp"
BUILD = ".github/workflows/build.yml"
APPLE = ".github/workflows/apple.yml"
JOBS = {
    BUILD: {"build", "Apple tests"},
    APPLE: {"swift"},
}
ACQUISITION = "The job was not acquired by Runner of type hosted even after multiple attempts"
CAPACITY = "Due to capacity constraints, jobs targeting macOS arm64 runners may experience longer queue times."


def github(path, method="GET"):
    raw = subprocess.check_output(["gh", "api", "-X", method, f"repos/{REPO}/{path}"])
    return json.loads(raw) if raw else None


def current(run, attempt, api):
    # GITHUB_TOKEN reruns are attributed to a Bot. The original actor stays unchanged.
    if attempt > 1 and (run.get("triggering_actor") or {}).get("type") != "User":
        return False
    if (run["status"] != "completed" or run["conclusion"] not in {"failure", "cancelled"}
            or run["run_attempt"] != attempt or run["path"] not in JOBS
            or run["head_repository"]["full_name"] != REPO):
        return False
    if run["event"] == "push" and run["head_branch"] == "main":
        return api("git/ref/heads/main")["object"]["sha"] == run["head_sha"]
    if run["event"] == "merge_group":
        branch = run["head_branch"]
        if not branch.startswith("gh-readonly-queue/main/"):
            return False
        return api(f"git/ref/heads/{branch}")["object"]["sha"] == run["head_sha"]
    if run["event"] != "pull_request" or len(run["pull_requests"]) != 1:
        return False
    ref = run["pull_requests"][0]
    if ref["base"]["ref"] != "main":
        return False
    pr = api(f"pulls/{int(ref['number'])}")
    return (pr["state"] == "open" and pr["draft"] is False and pr["base"]["ref"] == "main"
            and pr["head"]["repo"]["full_name"] == REPO
            and pr["head"]["ref"] == run["head_branch"]
            and pr["head"]["sha"] == run["head_sha"])


def candidate(run, jobs):
    # The required gate fails when the Mac job is abandoned. All siblings must pass.
    mac = None
    for job in jobs:
        if job["run_id"] != run["id"] or job["run_attempt"] != run["run_attempt"] or job["status"] != "completed":
            return None
        if job["conclusion"] == "success":
            continue
        if (run["path"] == BUILD and job["name"] == "barrier-build"
                and job["conclusion"] == "failure"):
            continue
        if (mac is not None or job["name"] not in JOBS[run["path"]]
                or job["conclusion"] != "cancelled" or job["runner_id"] != 0
                or job["runner_name"] != "" or job["steps"] != []
                or job["labels"] not in (["macos-15"], ["macos-26"], ["macos-latest"])):
            return None
        mac = int(job["id"])
    return mac


def recover(run_id, attempt, api=github):
    path = f"actions/runs/{run_id}"
    run = api(path)
    if run["id"] != run_id or not current(run, attempt, api):
        return "No eligible attempt on the current main branch or ready PR."
    data = api(path + f"/attempts/{attempt}/jobs?per_page=100")
    if len(data["jobs"]) != data["total_count"]:
        return "Incomplete job list."
    job = candidate(run, data["jobs"])
    if job is None:
        return "No isolated, unassigned Apple job."
    notes = api(f"check-runs/{job}/annotations?per_page=100")
    # GitHub sometimes repeats the capacity notice for each allocation attempt.
    evidence = {(n["path"], n["annotation_level"], n["message"]) for n in notes}
    failure = (".github", "failure", ACQUISITION)
    notice = (".github", "notice", CAPACITY)
    if len(notes) >= 100 or evidence not in ({failure}, {failure, notice}):
        return "Missing or conflicting runner allocation evidence."
    # Serialized deliveries recheck both the attempt and source before writing.
    latest = api(path)
    if latest["head_sha"] != run["head_sha"] or not current(latest, attempt, api):
        return "Run already retried or source changed."
    api(f"actions/jobs/{job}/rerun", "POST")
    return f"Retried Apple job {job} and its dependents once for run {run_id}."


if __name__ == "__main__":
    print(recover(int(os.environ["SOURCE_RUN"]), int(os.environ["SOURCE_ATTEMPT"])))
