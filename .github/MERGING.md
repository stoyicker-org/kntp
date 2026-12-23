# Merge policy

Run `.scripts/github/apply-ruleset.sh --check` from a trusted checkout to
compare repository merge settings and the two managed rulesets with GitHub.
After reviewing changes, run `.scripts/github/apply-ruleset.sh` as an admin
with an authenticated GitHub CLI. It updates only settings and named rulesets
that differ. It leaves unrelated rulesets and classic protections alone.

- `rulesets/main.json` requires rebase-only PRs, linear history, resolved
  discussions and all four checks on an up-to-date branch. No bypass applies.
- `rulesets/reviews.json` requires one approval. Only @stoyicker (user ID 1732935)
  can bypass approval and the queue through a PR. GitHub applies the exception to the person
  merging, regardless of authorship. Review contributions from others.
- `merge-policy.json` enables a rebase queue for one PR at a time to limit
  concurrent Apple builds. Build and Static analysis run on `merge_group`.
  The queue cannot use a personal approval exception. For your own PRs,
  update the branch, wait for required checks and use the direct rebase
  bypass. Everyone else must obtain approval and use the queue.

Keep signing local commits. In the isolated [queue test](https://github.com/stoyicker-org/kntp/pull/37)
GitHub rewrote an up-to-date signed commit as an unsigned commit. Requiring
signed commits on the destination would conflict with rebase merging.
