# How We Work

Every change to this project follows the same path:

**open an issue → make a branch → work in your folder → commit → push → open a PR → review → merge → the issue closes**

Set up the app first by following the [README](README.md#2-set-up-in-android-studio-step-by-step).

## The rules

1. **Every change starts as an issue, and every issue is atomic.** One issue describes one piece of work. See [Issues first](#issues-first).
2. **Never push to `main`.** Every change goes through a Pull Request (PR). GitHub blocks direct pushes to `main` for everyone except Tristan's owner bypass, and also blocks force pushes and deleting `main`.
3. **Only change files inside your own folder, and leave its `build.gradle.kts` alone.** It's already configured. Need another library, or a change in `app/`, `gradle/`, or another shared file? Ask Tristan.
4. **Never delete, rename, or move your `<Feature>Main.kt`** or its `<Feature>Main()` function.
5. **Never commit API keys or passwords.** This repo is public. See [API keys](README.md#8-api-keys-never-commit-them).
6. **`main` must always build and run.** Don't open a PR for review if the app doesn't start.
7. **Tristan ([@heyimteee](https://github.com/heyimteee)), as code owner, reviews and approves every PR (one approving review is required). After that approval, you may merge your own PR.** Any new push dismisses the approval, so the PR needs a fresh approval before it can merge.

## Issues first

Every piece of work starts as an issue. An issue is atomic when it can be finished, reviewed, and merged on its own.

1. **Check for an existing issue.** Search the [issue list](https://github.com/heyimteee/devstudent-dashboard/issues) before creating a new one.
2. **Create the issue** with the same `type(feature): summary` format as commits. Write the scope and a short acceptance checklist. Create it from the atomic issue template in `.github/ISSUE_TEMPLATE/atomic-work.md`, which pre-fills the scope, acceptance criteria, and out of scope sections.
3. **Claim it.** Comment that you are taking it and assign yourself so nobody duplicates the work.
4. **Keep it small.** If the issue needs more than a couple of days, split it. "Fetch the data" and "draw the chart" are two issues, not one.
5. **Open the PR from that issue.** In the PR description write `Closes #12` (use your issue number). Merging then closes the issue automatically.
6. **After the merge**, check that the issue closed. If it did not, close it with a comment pointing at the PR.

Create issues on GitHub, or from the terminal:

```bash
gh issue create --title "feat(github-trends): fetch trending repos" --label feature
```

## Before your first change (once)

1. Send your GitHub username to Tristan, then accept the invitation at <https://github.com/heyimteee/devstudent-dashboard/invitations>. You can't push without it.
2. Set your Git name and email. Commits in a public repo show your email to everyone, so use the `noreply` address from [GitHub → Settings → Emails](https://github.com/settings/emails). Run these inside the project folder:

```bash
git config user.name "Your Name"
git config user.email "your-noreply-address@users.noreply.github.com"
```

## For every change

The examples use Surya's folder. Replace it with yours.

### 1. Pick an issue and update `main`

```bash
git switch main
git pull
```

### 2. Make a branch

Name it `<your-name>/<what-you-are-doing>`, and use a new branch for each issue.

```bash
git switch -c surya/fetch-repos
```

Good: `reina/rain-advice`, `salma/burn-rate-chart`. Bad: `test`, `fix2`, `new-branch`.

### 3. Work and commit

Commit each time a small piece works, not everything at the end.

```bash
git status                    # check what changed
git add surya-github-trends/  # add ONLY your folder, never "git add ."
git commit -m "feat(github-trends): fetch trending repos"
```

Write messages as `type(feature): what it does`:

| Type | Use it for | Example |
|------|------------|---------|
| `feat` | Something new | `feat(tech-news): filter articles by keyword` |
| `fix` | A bug fix | `fix(holiday-countdown): count days correctly in December` |
| `refactor` | Cleaner code, same behaviour | `refactor(exchange-rate): move conversion to repository` |
| `docs` | README or comments | `docs(password-analyzer): explain entropy formula` |
| `test` | Tests | `test(focus-time-analysis): cover moving average` |

### 4. Get the latest `main` and test

```bash
git pull --no-rebase origin main
```

Then run the app in Android Studio and open your feature from the dashboard.

### 5. Push

```bash
git push -u origin surya/fetch-repos
```

### 6. Open a Pull Request

1. Open the [repo on GitHub](https://github.com/heyimteee/devstudent-dashboard) and click **Compare & pull request**.
2. Check that the base branch is `main`.
3. Use the same title format as commits, e.g. `feat(github-trends): show top languages chart`.
4. In the description, write what you changed, how to test it, and `Closes #12` with your issue number. Add a screenshot if the UI changed.
5. Click **Create pull request**. Tristan is asked to review automatically.

The description is prefilled from `.github/pull_request_template.md`, so fill in each section instead of writing it from scratch. Tick every checklist box with `[x]` once you have checked that item.

Not finished but want feedback? Choose **Create draft pull request**, then click **Ready for review** when it's done.

**Check before you ask for review:**

- [ ] The PR links its issue with `Closes #<number>`
- [ ] **Files changed** shows only files in my folder, and not `build.gradle.kts`
- [ ] The app builds, my feature works, and the dashboard still opens
- [ ] There are no API keys in the code
- [ ] My feature shows a message instead of crashing when there's no internet or no API key (if it uses an API)
- [ ] I can explain all of the code, including any I copied or generated with AI (you need this for your report)

### 7. Review and merge

- If changes are requested, commit and push to the **same branch**. The PR updates itself, so don't open a new one.
- Reply to review comments so it's clear what you fixed.
- Once Tristan approves, merge your own PR with the default merge button. Squash is not required. Any new push after approval dismisses that approval, so wait for a fresh approval before merging the updated PR.
- Merging closes the linked issue automatically through `Closes #N`, so there is nothing you need to close manually.
- After the merge, go back to step 1 and start a new branch for your next piece of work.

**What reviewers check:**

- Only files inside your own folder changed, and no `build.gradle.kts` file was edited.
- There are no API keys or other secrets in the code.
- The app builds, your feature works, and the dashboard still opens.
- If your feature uses an API, it shows a message instead of crashing when offline or when the API key is missing.
- You can explain all of the code, including anything you copied or generated with AI.

Keep issues and PRs small. One working piece, such as "fetch the data" or "show the chart", is much easier to review than a whole feature.

## When something goes wrong

**I committed to `main` by accident (not pushed yet).** Move your commits to a new branch:

```bash
git switch -c surya/my-work           # keeps your commits on a new branch
git fetch origin
git branch -f main origin/main        # puts main back to match GitHub
```

**I changed a file outside my folder.** If it isn't committed yet, this discards your changes to that file:

```bash
git restore --staged --worktree path/to/file
```

**I have a merge conflict.** In Android Studio, use `Git → Resolve Conflicts…`. If the conflict is outside your folder, stop and ask Tristan. To cancel the merge, run `git merge --abort`.

**I pushed an API key.** Revoke it on the provider's website **immediately** and create a new one, then tell Tristan. Deleting it in a new commit isn't enough, because it stays in the Git history.

**I'm stuck.** Ask in the group early, with the full error message and your branch name. Don't use `git push --force`: it can erase work.
