# State on feature/issue-29

**Established from source.** The handoff baseline is
`34252a76f7ade254ec7d5390e3935728703583e2`. The branch adds expandable
categories in Overview, predefined second-level categories, and combinable
History filters for date, category, direction, and tags. Room stays v6 and JSON
backup stays v7. This is the earlier feature branch, before the Expenses Only
setting, account filters, spending trends, new activity-date workflow, PDF,
and existing tag suggestions.
[First feature commit](https://github.com/amanfucci/Vectorint/commit/ef8bf97)

**Verified run.** At the baseline, GitHub Actions passed the workflow in
`.github/workflows/build-unsigned-apk.yml`, which builds the unsigned release
APK and debug APK and verifies the debug signature. The run is historical
evidence of the build, not a device, test, or lint result.
[GitHub Actions run](https://github.com/amanfucci/Vectorint/actions/runs/46247301487)

**Open work.** No additional Issue 29 implementation has been commissioned
in this handoff. Device checks and the branch's integration disposition are open.
[Verification tasks](TASKS.md)

## Branch map

These are the inspected source commits immediately before the documentation
handoff on 2026-12-03. Subsequent documentation commits advance the refs.
Run `git rev-parse HEAD` for the current commit.

| Branch in the fork | Source baseline | Role |
| --- | --- | --- |
| `main` | [`717c458`](https://github.com/amanfucci/Vectorint/commit/717c458aea8471cec2e0f45ad64667dd33c03ac6) | Default branch and shared upstream source baseline. |
| `feature/issue-29` | [`34252a7`](https://github.com/amanfucci/Vectorint/commit/34252a76f7ade254ec7d5390e3935728703583e2) | First category hierarchy, History filters, and APK workflow. |
| `feature/expenses-only` | [`d4468d1`](https://github.com/amanfucci/Vectorint/commit/d4468d193ae2e2664cf3f350f42e73bf8a19e1a7) | Broader fork features, PDF export, existing tag suggestions, and README screenshots. |

Source ancestry at handoff runs from the shared baseline through Issue 29 to
Expenses Only. These handoff changes are documentation on each branch.
[Compare the source baselines](https://github.com/amanfucci/Vectorint/compare/717c458...d4468d1)
