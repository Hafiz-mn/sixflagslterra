
# Certificates & Profiles

## Signing Certificates

Certificates can be downloaded from Six Flags Apple Developer account. Once installed, they can be found on your local Keychain.

Because Github has no dedicated space to store certificates, they are stored as password-protected p12 files containing the certficates and their private keys as base-64 encoded Strings.

### How to export certificates

From the Keychain app, export the certificates alongside their private key

![code-signing](assets/code-signing.png)

Name it however you want (ex `certs.p12`) and make sure *you set the password*.

Ideally this password will be the same `P12_PASSWORD` password stored in 1Password, otherwise you will need to update Github Action Secrets as well. And once that's updated, there's no going back to the original password; the project will be in a very vulnerable state for releases, so be sure it is correct or there could be a lot of back-and-forth before the pipeline and certificates are aligned.

In summary, unless there's good reason, it's best to use the same password so we can revert the certificate to an earlier state if necessary.

### Derive a base-64 String

You can do this by running the following command

```
base64 -i certs.p12 | pbcopy
```

This will copy the base64 string representation to your clipboard. Now paste it in the needed .env file alongside the `BASE64_CERTIFICATE_INPUT` key (found in the `.env.default` folder).

### Set the p12 password as a secret

As mentioned earlier, you should not always need to do this. But it is a necessary step at least for project setup and occassionally maintenance.

The `P12_PASSWORD` needs to be updated in Github Actions Secrets, and so long as the keys are the same, the values will be mapped as expected within the environment files.

## Profiles

These are also found within Six Flags Apple Developer account and can be downloaded and updated as entitlements are added.As mentioned in the CI docs, it's worth noting again that whenever a profile changes, you need to update the corresponding file within `fastlane/profiles`. The names also need to map to their respective bundle identifier within the iOS `build` lane in the Fastfile

## Renewing Certificates

## Apple Pay

### Instructions for Renewing Apple Pay Certificate for Six Flags

### Prerequisites

- Production Apple Pay certificate name is `merchant.sixflags`.
- App Bundle ID is `com.sixflags.ios`.

### Step 1: Log in to the Apple Developer Account

1. Go to the [Apple Developer portal](https://developer.apple.com).
2. Log in with your Apple ID and password.

### Step 2: Navigate to Certificates, Identifiers & Profiles

1. Click on **Account** in the top navigation bar.
2. Select **Certificates, Identifiers & Profiles** from the menu.

### Step 3: Find the Existing Apple Pay Certificate

- In the **Certificates** section, look for the certificate named `merchant.sixflags`.

### Step 4: Generate a New Certificate Signing Request (CSR)

1. On your Mac, open the **Keychain Access** application (found in Applications > Utilities).
2. Go to **Keychain Access > Certificate Assistant > Request a Certificate from a Certificate Authority**.
3. Enter your email address and common name, choose "Saved to disk," and continue to save your CSR file.

### Step 5: Create a New Apple Pay Certificate

1. Back in the Apple Developer portal, choose to create a new certificate if required and select **Apple Pay Payment Processing Certificate**.
2. Upload the CSR file you generated.
3. Once created, download the new certificate.

### Step 6: Install the New Certificate

- Double-click the downloaded certificate to add it to Keychain Access.

### Step 7: Export the Certificate as a .p12 File

1. In Keychain Access, find the certificate for `merchant.sixflags`, right-click, and select **Export**.
2. Save the certificate as a `.p12` file. You’ll be prompted to set a password for the file. Remember this password for deployment.

### Step 8: Update the Certificate in Braintree Portal

1. Transfer the new `.p12` file to Braintree Portal
2. Replace the existing Apple Pay certificate with the new `.p12` file.

### Step 9: Test Mobile Food Orders

- Thoroughly test Apple Pay transactions in Six Flags app with Bundle ID `com.sixflags.ios` to ensure everything works smoothly including Mobile Food Orders after the update.

### Step 10: Update Braintree Dependencies or SDKs

- Ensure Braintree SDKs or libraries utilized for Apple Pay are updated to their latest versions.

## Push Certificates

Push certificates are essential for enabling push notifications in the Six Flags app. They allow Firebase and VenueNext servers to communicate with Apple's Push Notification service (APNs) to deliver notifications to guests.

### Prerequisites

- Access to the Six Flags Apple Developer account.
- Admin permissions on the Apple Developer account.
- App Bundle ID for which you want to set up push notifications, `com.sixflags.ios`.

### Step 1: Log in to the Apple Developer Account

1. Visit the [Apple Developer portal](https://developer.apple.com).
2. Log in using your Apple ID with the necessary permissions.

### Step 2: Navigate to Certificates, Identifiers & Profiles

1. After logging in, click on **Account** from the top navigation.
2. Select **Certificates, Identifiers & Profiles** from the menu.

### Step 3: Create Push Certificate

1. In the **Certificates** section, click on the '+' button to add a new certificate.
2. Select **Apple Push Notification service SSL (Sandbox & Production)** under the *Services* section and click *Continue*.
3. Select your App ID associated with the app bundle, `com.sixflags.ios`, and click *Continue*.

### Step 4: Generate a New Certificate Signing Request (CSR)

1. On your Mac, open **Keychain Access** (found in Applications > Utilities).
2. Navigate to **Keychain Access > Certificate Assistant > Request a Certificate from a Certificate Authority**.
3. Enter your email address and name, choose "Saved to disk," and hit *Continue* to save your CSR file.

### Step 5: Upload the CSR

1. In the Apple Developer portal, upload the generated CSR.
2. Once the process completes, download the new Push Certificate.

### Step 6: Install the Certificate

- Double-click the downloaded certificate to add to **Keychain Access**.

### Step 7: Export the Certificate as a .p12 File

1. In Keychain Access, locate the certificate, right-click, and choose **Export**.
2. Save the file with a `.p12` extension. You'll be prompted to set and remember the password for the file. This password will be needed during the deployment and you might have to use it in Firebase.

### Step 8: Add .p12 to Firebase

- Log in to your Firebase console and navigate to the **Project Settings** for the Six Flags App production project.
- Under the **Cloud Messaging** tab, upload the newly created `.p12` file.

### Step 9: Email .p12 file to VenueNext

- Create a support ticket in VenueNext using the instructions on this page - <https://support.venuenext.net/hc/en-us/articles/360041479494-Submitting-Support-Tickets-to-VenueNext>. Email and attach the `.p12` file to Venue Next team so they can update their servers to use this new certificate to send push notifications for order related updates.

### Maintenance

- Remember that push certificates expire annually. Set a reminder for renewal to ensure uninterrupted push notification services for users.
