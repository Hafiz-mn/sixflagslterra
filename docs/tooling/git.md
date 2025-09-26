## Git - Commits - Pull Requests - Best practices ##

* [Commits](#commits)
* [Branches](#branches)
* [Pull Requests](#pull-requests)
* [Versioning via Config](#versioning-via-config)
* [Postman / API Exploring](#postman--api-exploring)
* [Readme / Markup Table of Contents Generator](#readme--markup-table-of-contents-generator)
* [Misc](#misc)

### Commits ###

We format our commit messages using the patterns below in order to include them in a clean, readable
format in the changelogs. When this format is followed, it makes it easy generate documentation of
the changes included in each release.

This is the recommended format for all git commits:

`type(scope): description`

e.g

`fix(thing): updated to use the local ID`

`feature(login): added routes, tests`

Types of commits:

- `feature`
- `fix`
- `build`
- `chore`
- `ci`
- `docs`
- `style`
- `refactor`
- `perf`
- `test`

### Branches ###

Branch naming convention:

In order to keep clarity amongst the team in a mono-repo we follow a fairly strict branch naming
strategy, to avoid accidental merges or conflicts between engineers.

`type/area/scope`<br>
`type` - the type of work on the branch (i.e feat/chore/fix/docs etc...)<br>
`area` - The area/platform being worked on (typically ios/and/kmp)<br>
`scope` - the scope of the work. Typically a short description or jira ticket number

e.g

`feat/kmp/SFMOB-142`<br>
`fix/and/gaming-house-ui-bug`<br>

Branches for development work should be created off the latest `develop` branch and should 
subsequently be PR'd to `develop`.

### Pull Requests ###

We recommend only allowing updates to the `/develop` branch to be made via Pull Requests. There is a
standard checklist of items included in this project to be reviewed for each PR in order to ensure
smooth builds & prevent common bugs / errors from getting through.

For best results, it's ideal to make separate PRs for the KMP, Android, and iOS layers in order to
minimize conflicts & introduce breaking changes.

When making a PR for the KMP layer, be sure to include unit tests to ensure the business logic is
sound. Note: to test the `ViewModel` logic, tests are stored & run from the
`/shared/androidUnitTest` folder because we utilize [`turbine`](https://github.com/cashapp/turbine) to 
test `StateFlow` emissions, which is not broadly available on the JVM.

### Postman / API Exploring ###

We have used Postman to explore & test APIs. To use the included postman requests, download Postman
and import the collection files in:

`/postman/*`

Make sure to choose an `environment` from the drop down menu in the top-right of the app. You can
set up multiple `environment` configurations with different parks.

### Misc ###

> If stuck on an error/bug, make sure you're working on the latest `develop` branch changes, in case something "breaking" changed. If not on latest `develop` changes, pull/fetch the latest changes