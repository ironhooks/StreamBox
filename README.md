# StreamBox Android APK

This repository builds the StreamBox Android app using GitHub Actions.

## Build
1. Push the repository to GitHub (default branch: main).
2. Open the **Actions** tab and select **Build StreamBox APK**.
3. Select **Run workflow** if it has not started automatically.
4. Wait for the workflow to finish.
5. Download `app-debug.apk` from the workflow artifact, or from the GitHub Release created by the workflow.

The app currently uses the source code as supplied. The workflow builds a debug APK; it is suitable for testing and direct installation, but is not a Play Store release-signed APK.
