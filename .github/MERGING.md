# Merge policy

Run `.scripts/github/apply-ruleset.sh --check` from a trusted checkout to
compare repository merge settings and the two managed rulesets with GitHub.
After reviewing changes, run `.scripts/github/apply-ruleset.sh` as an admin
with an authenticated GitHub CLI. It updates only settings and named rulesets
that differ. It leaves unrelated rulesets and classic protections alone.

- `rulesets/main.json` requires rebase-only PRs, linear history, resolved
  discussions and all four checks on an up-to-date branch. No bypass applies.
- `rulesets/reviews.json` requires one approval. Admins may bypass that rule
  through a PR so the sole maintainer can merge their own work. GitHub grants
  this by role regardless of authorship. Review contributions from others.
- `merge-policy.json` controls repository merge methods and the optional queue.
  [GitHub requires organization ownership](https://docs.github.com/en/pull-requests/concepts/deploying-code)
  for a public merge queue. After a transfer, update the repository slug and
  review repository references in workflows, then enable `queue_enabled`.
  Build and Static analysis already listen for `merge_group`. Process one PR
  at a time to limit simultaneous macOS builds. Confirm all four checks report
  on the queue SHA before relying on the queue.

Keep signing local commits. [GitHub rebase merges](https://docs.github.com/en/authentication/managing-commit-signature-verification/about-commit-signature-verification#signature-verification-for-rebase-and-merge)
rewrite commits even when the branch is current. Before adding
`required_signatures` to the main ruleset, test the exact queue configuration
on a disposable branch and verify every resulting commit on the destination.
