# DX1234 Mobile Game Programming · AY2026 S2 · ICA1 · Group 2R

## Introduction

This README contains the contributions of each individual and the build instructions in obtaining
the apk from the Gradle Project

## Project Contributions

### Aizzul (TL;DR: Mostly Frontend with a bit of Backend)
- Created the frontend UI for the following pages: **HomePage.kt, CalendarPage.kt, AccountPage.kt**
- Created the UI for certain popups/dialog like exiting the app, and quickly creating a project in HomePage.kt
- Created the initial backbutton, later refined by Jia Heng
- Created the following states: **ThemeMode, TimeFilter, ScopePeek**
- Implemented the SettingsViewModel for System/App-wide settings like Light/Dark Mode
- Updated this README.md for submission (Hello!) 

### Jia Heng (TL;DR A lot of Backend, with some Frontend)
- Implemented the following ViewModels: **AccountViewModel, DatabaseViewModel, StateDirectoryViewModel, ProjectViewModel, UtilityViewModel**
- Implemented the APIs: **AccountAPI and GenericJSONAPI**
- Setup the project to retrieve data from MockAPIDog
- Created the following states: **AccountState, PasswordState, ProjectPageState, ProjectSyncState**
- Setup the color schemes for Light/Dark Mode and the TaskTag 
- Created the frontend UI for the following pages: **LoginPage.kt, ProjectPage.kt, SpecificProjectPage.kt**

## GenAI Use Acknowledgement
**Aizzul:**
I used it mainly to find out about certain functions that I otherwise would never have found out through just lessons alone. 
These include Dialogs, Popups and SecondaryTabRow. Otherwise, I mostly used whatever I learnt during lessons as well as doing
my own research online. Majority of GenAI was also used to generate the mock data that would be stored inside MockAPIDog

**Jia Heng:**
i used it mainly for debug testing and figure out how what functions are used for certain features and how certain things works, like multithread safty and Snackbar
i also make use of AI to get feedback on features i implemented, to get a response on what i can do to make it better

## Build Instructions

I've decided to split this section to multiple parts to list multiple ways to get the apk up and running.
Quick Note: There's actually login credentials you need to use to get in. Here they are:
- Username: qwerty
- Password: qwerty123NYP

### Obtaining APK From Gradle Project (within Android Studio)

1. Download the Gradle Project and open it within Android Studio. Gradle should start doing its imports and syncing. Just wait a little bit.
2. When Gradle is done, click on the hamburger menu on the top left of the Android Studio window. You should see multiple option tabs and a dropdown menu.
![apkbuild-gradle-step02](screenshots/apkbuild-gradle-step02.png)
3. Hover your mouse over to the Build tab. A dropdown menu should appear with one of the options being **Generate App Bundles or APKs**. Click on it.
![apkbuild-gradle-step03](screenshots/apkbuild-gradle-step03.png)
4. Android Studio should start building the Gradle project once more. Once done, a new File Explorer window should appear, and a new file named app-debug.apk there.
![apkbuild-gradle-step04](screenshots/apkbuild-gradle-step04.png)

### Obtaining APK from GitHub Repository
- Go to this [Releases Link](https://github.com/LJH00G/MGP_A1_App/releases) and download the apk straightaway

### Running the APK from an actual device
Note: The following steps assume you get the APK from the Gradle Project. For those getting from the Github Repository, it's the exact same except the folder containing the APK is dependent on where you downloaded it to.
1. Using the File Explorer window from before, type *powershell* into the address bar. This should open up a new Powershell window in the same directory as the APK
2. *(Optional)* Check that your phone is connected to the computer by copy-pasting the line of code below to your Powershell window:
```
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
```
   - This assumes your Android phone has **Developer Mode ON**, **USB Debugging Enabled** and your phone allows USB Debugging from your target machine holding the APK. You also obviously need to be plugged in to your target machine via USB to get this to work
![apkbuild-install-step02](screenshots/apkbuild-install-step02.png)

3. Install the apk onto the Android Phone using the following line of code. When the download finishes, the app appears in the phone's drawer:
```
    & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r  app-debug.apk
```
   - Note: This will uninstall the previous copy of the app if it was installed before