set -e
python3 android-native/patch_www.py www/index.html
R=android/app/src/main/res
mkdir -p $R/layout $R/drawable
cp android-native/res/call_notif.xml $R/layout/
cp android-native/res/bg_*.xml android-native/res/ic_*.xml $R/drawable/
M=android/app/src/main/AndroidManifest.xml
sed -i 's#<application#<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />\n    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE" />\n    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />\n    <application#' $M
sed -i 's#</application>#    <service android:name=".CallService" android:foregroundServiceType="microphone" android:exported="false" />\n    </application>#' $M

# always sign with the fixed keystore (written later by the workflow), so updates install over the old app
cat >> android/app/build.gradle <<'GRADLE'

android {
    signingConfigs {
        debug {
            storeFile file(System.getenv("HOME") + "/.android/debug.keystore")
            storePassword "android"
            keyAlias "androiddebugkey"
            keyPassword "android"
        }
    }
}
GRADLE
