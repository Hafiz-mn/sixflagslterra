## Description

[text here]

### Why was this change necessary?

[text here]

### How does it address the problem?

[text here]

### Are there any known side effects?

[text here]

### Do you want specific feedback?

[text here]

### Do you have resources that will help the reviewer?

[Links here]

## Checklist

- [ ] I have ensured this change doesn't update existing KMP files. In case it does, I've verified
  that both iOS and Android projects compile and run successfully.
- [ ] I have confirmed that my commits are reasonably focused and that my commit messages adhere to
  the form specified in the repository [guidelines](/docs/tooling/git.md#commits)
- [ ] I have checked that my variables and class names match the stylistic expectation specified in the
  [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- [ ] I have made any relevant corresponding changes to the repo's [README](../docs/README.md) documentation
- [ ] I have included corresponding unit tests that prove my expected logic is sound
- [ ] I have run `./gradlew spotlessCheck detekt testDebugUnitTestCoverage` locally