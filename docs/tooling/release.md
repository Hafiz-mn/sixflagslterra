## Pipeline & Release Strategy ##

### Build Variants ###

The application has 4 primary build variants defined in the codebase and on CI:
* `DEBUG` - A build variant that is built locally on developers machines. Should never be deployed anywhere 
<br><br>
* `SNAPSHOT` - A QA build that typically points to the QA backend environment. This is typically a 
reflection of what is currently on the `develop` branch.
<br><br>
* `RELEASE` - A Release-Candidate build that gets deployed to App Center, that points to the backend
production environment. This is considered as a "preview" to a production build and is primarily 
used for internal and stakeholder testing. This should _never_ make it to the app stores. Typically
a reflection of what is currently on the latest `release/x`branch.
<br><br>
* `PRODUCTION` - A store ready build that is the live user facing build. This is a reflection of
the latest `main` branch

### Deployments ### 
CI/CD is run using Github actions alongside [Fastlane](https://fastlane.tools/) for ease of deployment.
Currently there are 5 primary workflows configured on github actions:
* [PR Check](../../.github/workflows/pr-check.yml) - Compiles both iOS and Android builds, runs all 
unit tests and linting tools to ensure that the build is stable and that the code changes meet 
the projects standards. Runs on every PR to `develop` branch.
* [Alpha Snapshot](../../.github/workflows/deploy-alpha_snapshot.yml) - Builds and deploys a `SNAPSHOT`
build to App Center. Runs at 00:30 UTC every week day off `develop` branch. Will _not_ run if there
have been no changes made to `develop`.
* [Alpha Release](../../.github/workflows/deploy-alpha_release.yml) - Builds and deploys a `RELEASE` 
build to App Center. Needs to be manually triggered and can be run on any branch.
* [Production](../../.github/workflows/deploy-production.yml) - Builds and deploys a `PRODUCTION`
build to Play Store & App Store. Needs to be manually triggered and can be run on any branch.
* [Manual](../../.github/workflows/manual.yml) - A full customisable build that can be triggered 
manually for any type of build variant to any particular deployment lane.

### Release Strategy ###
The project follows a strict strategy for managing releases in order to avoid conflicts and non-production
ready code slipping into a release. The following steps are taken:

#### Preparing a Release ####
* When ready to prepare for a release a new `release/x.x.x` branch should be created off `develop`.
Given that we typically wont know the patch number, this is usually named based on major and minor
versions for example `release/4.6.x`
* Development can continue as normal to `develop` while a release is being prepared.
* An `alpha_release` build should then be kicked off using the Manual Workflow found in Github Actions. Depending on the intended destination, the new release branch will deploy a `RELEASE` (R/C) build to AppCenter or App/Play Stores. Usually this is done using the `both` selection for Android and iOS so that both platforms are aligned in versioning.
* Regression tests are performed by QA team on that build. Any bugs/issues that are identified are
to be addressed by branching off `release/x.x.x` then PRd and merged into `release/x.x.x`. This
keeps the release build and ongoing development completely isolated. 
> **Note**
> At the end of the working day, if a `release/x.x.x` is still active, a merge commit should be done
from that branch into develop, to ensure the Daily Snapshots also contain the fixes that have been
merged into `release/x.x.x`. This can be done by checking out `develop` and running 
`git merge origin/release/x.x.x`

* Once all fixes have been merged to `release/x.x.x` a new `Release` build can be deployed again
from that same `release/x.x.x` branch, which will deploy the updated build to the intended destination again for
further regression testing.
* Once validated and ready for launch a `production` build should be manually triggered for branch
`release/x.x.x` which will deploy iOS to Testflight and Android to `internal` track of Play Store.
* QA can then run a final review of this build, before it gets promoted to live/production on each 
of the stores.

#### Post Release Branch Management ####
Once the latest release is live in the stores, its time to consolidate the release branch and
bring all of our branches up to date. At this stage we potentially have changes in `develop`, changes
in `release/x.x.x` and `main` representing the previous release.

* Start by opening a PR to merge `release/x.x.x` to `main`. Once approved proceed with merging.
* `release/x.x.x` can be deleted as it is now correctly reflected in `main`.
* Pull down latest changes on `develop` locally and merge in the changes from `main` by running:
`git merge origin/main`.
* Once complete, push these changes to the remote. 
* You should be left with `main` 0 commits ahead of `develop`

> **Note**
> `main` should never be left _ahead_ of `develop`. While this can be the case shortly after merging
> `release/x.x.x` to `main` it should be a temporary step before doing a final merge commit from main
> to develop. 