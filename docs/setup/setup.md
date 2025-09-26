## Project Setup ##

You should already have your preferred IDE installed, however since this is a KMM project it’s best to be able to run both the Android and iOS projects.

1. Install Android Studio `Electric Eel` and Xcode `14.2`. This step could be time-consuming, so best to get started right away!
    1. Android developers don’t ****need**** Xcode, however it helps to ensure bugs aren’t introduced by occasionally running the project.
    2. iOS developers will need Android Studio to run gradle from time to time to ensure the KMM framework is up-to-date.
2. Clone the [sixflags-kmm repo](https://github.com/Fueled/sixflags-kmm).
3. Add a file named `local.properties` to the root of the project.
    1. Populate this file with API keys and secrets. One of your team members can provide this; otherwise a version should exist in the [SixFlags 1Password vault](https://my.1password.com/vaults/loon76kdqloa2h5jt3knhwixmu/allitems/yveaqpl3tw3ncwl2eqkhbgasqu). (For access to the Fueled 1Passwords vaults, please contact the Project Manager or Fueled Ops team).
4. Have [twine](https://github.com/scelis/twine) & [arkana](https://github.com/rogerluan/arkana) installed by running `bundle install`.
    1. For iOS run `bundle exec arkana -e local.properties` to point Arkana to the correct secrets file.
    2. For iOS run `pod install` to generate correct framework files.
5. Open Android Studio and wait for gradle configuration to sync.

At this stage you should be able to start running the project on Xcode and Android Studio! If not…

### Possible errors and solutions ###

### Xcode ###

- `error: twine is missing, use 'sudo gem install twine' to install it`
    - Run `which twine` in your Terminal to confirm that Twine is installed.
    - If Twine is found, check that the correct Ruby version is being referenced.
        - `/.ruby-version` currently requires `3.1.2`.
        - If the error persists, consider installing [rbenv](https://github.com/rbenv/rbenv) to configure Ruby.
- `Missing package product 'ArkanaKeys'`
    - ArkanaKeys is a local package, which happens to confuse Xcode. Please run `bundle exec arkana -e local.properties` again, quit Xcode, and try again.
    - If this does not work, it may be necessary to remove the package entirely, and re-add the local package to establish a clear reference.
- `The operation couldn't be completed. Unable to locate a Java Runtime`
    - Xcode is unable to find Java, and diagnosis unfortunately depends on your specific local setup. Ensure you have a JRE installed.

### Android Studio ###

- `'pod install' command failed with code 1. rbenv: version '2.7.7' is not installed.`
    - If you opted for using rbenv and Android Studio prints this error during the first Gradle sync, delete the .ruby-version file found in the ios directory and try again. You can restore the file afterward.

### Bonus ###

- Engineers should also consider installing https://github.com/touchlab/xcode-kotlin for Xcode
    - This allows Xcode to present the `/kmm` folder within the project so developers can easily view the ViewModels/States/Actions they are working with, as well as set breakpoints within Kotlin files.
