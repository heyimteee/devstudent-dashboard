# How We Work

Every change to this project follows the same path:

**update `main` → make a branch → work in your folder → commit → push → open a PR → review → merge**

Set up the app first by following the [README](README.md#2-set-up-in-android-studio-step-by-step).

## The rules

1. **Never push to `main`.** Every change goes through a Pull Request (PR).
2. **Only change files inside your own folder, and leave its `build.gradle.kts` alone.** It's already configured. Need another library, or a change in `app/`, `gradle/`, or another shared file? Ask Tristan.
3. **Never delete, rename, or move your `<Feature>Main.kt`** or its `<Feature>Main()` function.
4. **Never commit API keys or passwords.** This repo is public. See [API keys](README.md#8-api-keys-never-commit-them).
5. **`main` must always build and run.** Don't open a PR for review if the app doesn't start.
6. **Tristan ([@heyimteee](https://github.com/heyimteee)) reviews and merges every PR.** Don't merge your own.

## Before your first change (once)

1. Send your GitHub username to Tristan, then accept the invitation at <https://github.com/heyimteee/devstudent-dashboard/invitations>. You can't push without it.
2. Set your Git name and email. Commits in a public repo show your email to everyone, so use the `noreply` address from [GitHub → Settings → Emails](https://github.com/settings/emails). Run these inside the project folder:

```bash
git config user.name "Your Name"
git config user.email "your-noreply-address@users.noreply.github.com"
```

## For every change

The examples use Surya's folder. Replace it with yours.

### 1. Update `main`

```bash
git switch main
git pull
```

### 2. Make a branch

Name it `<your-name>/<what-you-are-doing>`, and use a new branch for each piece of work.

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
4. In the description, write what you changed and how to test it. Add a screenshot if the UI changed.
5. Click **Create pull request**. Tristan is asked to review automatically.

Not finished but want feedback? Choose **Create draft pull request**, then click **Ready for review** when it's done.

**Check before you ask for review:**

- [ ] **Files changed** shows only files in my folder, and not `build.gradle.kts`
- [ ] The app builds, my feature works, and the dashboard still opens
- [ ] There are no API keys in the code
- [ ] My feature shows a message instead of crashing when there's no internet or no API key (if it uses an API)
- [ ] I can explain all of the code, including any I copied or generated with AI (you need this for your report)

### 7. Review and merge

- If changes are requested, commit and push to the **same branch**. The PR updates itself, so don't open a new one.
- Reply to review comments so it's clear what you fixed.
- After the merge, go back to step 1 and start a new branch for your next piece of work.

Keep PRs small. One working piece, such as "fetch the data" or "show the chart", is much easier to review than a whole feature.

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
