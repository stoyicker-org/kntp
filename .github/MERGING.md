# Merge policy

Run `.scripts/github/apply-ruleset.sh --check` from a trusted checkout to
compare repository merge settings and the two managed rulesets with GitHub.
After reviewing changes, run `.scripts/github/apply-ruleset.sh` as an admin
with an authenticated GitHub CLI. It updates only settings and named rulesets
that differ. It leaves unrelated rulesets and classic protections alone.

- `rulesets/main.json` requires rebase-only PRs, linear history, resolved
  discussions and all four checks on the queue candidate. No bypass applies.
- `rulesets/reviews.json` requires one approval. Only @stoyicker (user ID 1732935)
  can bypass this through a PR. GitHub applies the exception to the person
  merging, regardless of authorship. Review contributions from others.
- `merge-policy.json` enables a rebase queue for one PR at a time to limit
  concurrent Apple builds. Build and Static analysis run on `merge_group`.
  The queue checks the candidate against the latest main, so individual PR
  branches need not be updated before entering it.

Keep signing local commits. In the isolated [queue test](https://github.com/stoyicker-org/kntp/pull/37)
GitHub rewrote an up-to-date signed commit as an unsigned commit. Requiring
signed commits on the destination would conflict with rebase merging.
