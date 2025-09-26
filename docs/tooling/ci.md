# CI/CD Documentation

Detailed here will be each of the steps taken during the release process, and accompanying links to further documentation.

## Process overview ##

As an example, we will cover a Manual production release. 

![manual-workflow](assets/manual-workflow.png)

In laypersons terms, we are telling the CI to check out to the commit found at `release/x.x.x`, run the `deploy_to_store` lane, building a `production` scheme for `both` platforms, and incrementing the version by the minor numeral (`x.X.x`).

By choosing the Manual workflow, the entry point for this execution is the `.github/workflows/manual.yml` file. Here we can see all the input options, as well as initial steps such as `Checkout repository` which will check out to the branch; `Install JDK 11` and `Install Ruby`; [Install the specific version of Xcode](https://github.com/XcodesOrg/xcodes#readme) we wish to use for iOS; and create a cache. We can also see all the secret keys we expect to be added to the codebase.

At this stage Fastlane is ready to run `bundle exec fastlane ${{ github.event.inputs.platform }} ${{ github.event.inputs.lane }} --env ${{ github.event.inputs.environment }}`. 

`platform` and `lane` we'll cover shortly; and `environment` will determine which of the `.env` files will be referenced to configure the app. Most of the properties reside within `.env.default`, however a few environment-specific configurations are set explicitly within their respective files.

Between `platform`, `lane`, and `environment`, Fastlane knows exacly what to execute to give us our desired build. But before taking a look at the steps within the Fastfile, it's important to understand how the app's secrets are stored and set.


## Secrets ##

There are a number of repository secrets required for the CI pipeline to run. Each of these are
stored securely using [Github Encrypted Secrets](https://docs.github.com/en/actions/security-guides/encrypted-secrets)
and are added to the build during each deployment. 

When adding a new secret, a couple factors must be taken into consideration. For instance, whether the secret is platform-specific (such as `AppCenterSecretIOS` or `APPCENTER_SECRET_ANDROID`) or if the secret is shared across platforms, as well as which Fastlane workflow it applies to. In most cases it will be used on both platforms, and will get set and exist within the KMM framework. 

The process for adding a secret to the shared codebase is as follows:

1. Add secret to secure location following the existing naming convention `NAME_ENVIRONMENT_PLATFORM`. This location will be `local.properties` file on your local device, and [Github Actions Secrets](https://github.com/sixflags/sixflags-kmm/settings/secrets/actions) for the remote CI.

    a. Optional: because Github Actions secrets are not user-facing and cannot be viewed, it is also helpful to store in a visible yet Password Manager. This allows users to see and update passwords, as well as give the team the ability to debug without relying on one member for a point of access to a specific secret.
2. With the secret stored externally it is ready to be consumed by the app within `build.gradle.kts` files. The app will either detect the system environment file (provided by the CI) or fall back on a `local.properties` file; if neither is found, the app will fail to build.

3. In order to run the CI, ensure that the secret key is added to each of the relevant workflow files. This will make sure the secret is imported from Github Action Secrets

    a. If the key used within the app is different than that in Github Action Secrets, the name can be re-assigned within the environment files; ex: `TESTFLIGHT_USERNAME=$TESTFLIGHT_APPLE_ID`.
    
    Additionally, in this above case, the secret is only required for `production` workflow, as it is only required when uploading to TestFlight.

For iOS-specific keys that must be referenced directly within the iOS codebase, we use a tool called [Arkana](https://github.com/rogerluan/arkana) to manage secrets. (This is also a key management framework recommended by the tried-and-true [CocoapodsKeys](https://github.com/orta/cocoapods-keys), and indicates it would integrate with Android too!).

To add an iOS-specific secret:
1. Add the secret to `local.properties` and Github Actions Secrets
2. Add the secret key to `.arkana.yml` with camel-case formatting (this ensures the key follows iOS formatting conventions when referenced in the codebase)
3. Bridge the Github Actions Secrets key with the camel-case key within `.env.arkana_ci` (this file is used when [generating iOS secrets via CI](https://github.com/Fueled/fastlane-plugin-fueled#generate_secrets_ios)), as well as each of the relevant Fastlane environment files
4. Run Arkana as mentioned in [step 4 of Project Setup](https://github.com/sixflags/sixflags-kmm/blob/ios/chore/ci-docs/docs/setup/setup.md#project-setup) to generate keys
5. Reference the Arkana key in Swift file by calling `ArkanaKeys.Global().youSecretKeyHere`


### Secrets Examples ###
See the following table covering all secrets
and their purpose. Some are self explanatory, but for sake of clarity all secrets are detailed:

| Secret Key                        | Description                                                       |
|:----------------------------------|-------------------------------------------------------------------|
| BASE_URL_PROD                     | Base URL for the production environment                           |
| BASE_URL_QA                       | Base URL for the QA environment                                   |
| CLIENT_ID_PROD_ANDROID            | Android client ID for the production environment                  |
| CLIENT_ID_PROD_IOS                | iOS client ID for the production environment                      |
| CLIENT_ID_QA_ANDROID              | Android client ID for the QA environment                          |
| CLIENT_ID_QA_IOS                  | iOS client ID for the QA environment                              |
| CLIENT_SECRET_PROD_ANDROID        | Android client secret for production environment                  |
| CLIENT_SECRET_PROD_IOS            | iOS client secret for production environment                      |
| CLIENT_SECRET_QA_ANDROID          | Android client secret for QA environment                          |
| CLIENT_SECRET_QA_IOS              | iOS client secret for QA environment                              |
| CONCEPT_3D_API_KEY                | Concept3D API key required for authenticate concept 3d API calls  |
| CONCEPT_3D_BASE_URL               | Base URL for the Concept3D API                                    |
| KEY_ALIAS                         | Android keystore alias for signing builds                         |
| KEY_PASS                          | Android keystore key-password for signing builds                  |
| GOOGLE_AUTH_PRIVATE_KEY           | Private key for Google authentication                             |
| GOOGLE_AUTH_SERVICE_ACCOUNT       | Google service account for authentication                         |
| P12_PASSWORD                      | Password for iOS p12 certificates file                            |
| PLAY_STORE_CONFIG_JSON            | Google service account to enable deployment from CI to play store |
| QUANTUMMETRIC_SUBSCRIPTION        | Quantummetric subscription ID                                     |
| QUANTUMMETRIC_UID                 | Quantummetric user ID                                             |
| STORE_PASS                        | Android keystore password for signing builds                      |                             
| TESTFLIGHT_APP_SPECIFIC_PASSWORD  | Testflight password                                               |
| TESTFLIGHT_USERNAME               | Testflight username                                               |


## Fastfile

Before diving in, it's important to note that all of the actions within the Fastfile can be found either in the [Fastlane actions documentation](https://docs.fastlane.tools/actions/) or in [Fueled’s Fastlane Plugin repo](https://github.com/Fueled/fastlane-plugin-fueled/tree/main)

### Common steps

`before_all` - first step that gets called before all others. Sets a few global constants for timeouts, and detects whether the [build is necessary](https://github.com/Fueled/fastlane-plugin-fueled#user-content-is_build_necessary) for uploading to App Center. If there was no new commit since the last build, the CI will exit.

`after_all` - runs after lanes have successfully completed. This will tag the commit with the version, as well as [send artifacts to the Github repo](https://github.com/sixflags/sixflags-kmm/releases).

`platform: both` - often we want to ship both iOS and Android builds simultaneously (or rather sequentially, as it were; not sure if we can parellelize Fastlane). The `both` platform runs the respective iOS lane first, then switches the runner to the Android lane. Order does not matter; this is just the way it was setup. However if changes are made, be sure to understand the ramifications if one platform's build were to fail before another.

## iOS platform

The iOS platform declares a few local variables: the Xcode version (`14.2`) and the Keychain name/password. These are safe to store explicitly as they are only run on remote devices, and the Keychain is created and destroyed within the Fastlane execution.

As our working example references the `deploy_to_store` lane, we will follow the same lane (and nested/corresponding `app_store` lane); `app_center` lane is similar, and `pr_check` even more simplified.

### prebuild
- `gradle(tasks:["generateDummyFramework"])` is ran to generate the KMM framework
- `cocoapods` will install a fresh version of this dependency manager, and import the KMM framework
- `create_keychain` , `install_wwdr_certificate` creates a Keychain on the remote device to import and stores certificates and profiles. Effectively it is the same as the Keychain on your local computer.
- `install_profiles` will install the profiles found in `/fastlane/profiles`
    - If you ever change the Provisioning Profiles for whatever reason, you **need** to update the corresponding file or else the builds will fail at a later stage. The names also need to map to their respective bundle identifier so that the iOS `build` lane can assign them correctly
- `import_base64_certificates` will import the base64 certificate stored within the `.env.default` file; this does not need to be encrypted as certificates are public.
- `generate_changelog` will combine all the commit messages into a visible changelog for AppCenter
- `generate_secrets_ios` will fetch the secrets from Github Actions and assign them to Arkana
- `define_versions_ios` defines the expected versioning and build number
- `set_app_versions_xcodeproj_ios` sets the version within the app bundle

### build
- `sh("cd .. && ios/Tools/run_sourcery.sh")` will run Sourcery for code-generation
- [`build_ios_app`](https://docs.fastlane.tools/actions/build_ios_app/) is a Fastlane action that adds specific parameters for `xcodebuild` command. It is also where we map profiles to specific bundle identifiers

### post build
- Simply deletes the Keychain


## Useful tip

If something is broken on the pipeline, you can always test locally to debug. This is helpful for most steps as you don't need to continuously push the branch and retry. However it should be noted that local CI will not publish to AppCenter or AppStore. For those steps you can either add test code, or push to the repo and run on the actual CI.

For example: a build is failing on the CI, you can debug by essentially running the manual work flow with the specified parameters:
```
bundle exec fastlane ios deploy_to_app_store --env production

or

bundle exec fastlane both deploy_to_app_center --env alpha_release
```

You can also view the code for each Fueled Fastlane Plugin action within its source code. Here you can see that `upload_to_app_store` is little more than the script
```
sh("xcrun altool --upload-app -t #{params[:target_platform]} -u #{params[:username]} -p #{params[:password]} -f #{params[:file_path]}")
```

Which can be tested locally with an exported .ipa file (as well as the correct profiles/certificates) by running
```
xcrun altool --upload-app -t ios -u deans@fueled.com -p ******** -f Desktop/SixFlags\ 2023-04-28\ 15-49-23/SixFlags.ipa
```