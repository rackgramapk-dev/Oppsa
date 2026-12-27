set -e
python3 android-native/patch_www.py www/index.html
python3 android-native/patch_ui.py www/index.html
R=android/app/src/main/res
mkdir -p $R/layout $R/drawable
cp android-native/res/call_notif.xml $R/layout/
cp android-native/res/bg_*.xml android-native/res/ic_*.xml $R/drawable/
M=android/app/src/main/AndroidManifest.xml
sed -i 's#<application#<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />\n    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MICROPHONE" />\n    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />\n    <application#' $M
sed -i 's#</application>#    <service android:name=".CallService" android:foregroundServiceType="microphone" android:exported="false" />\n    </application>#' $M

# package name: the workflow copies our Java into com/rackgram/app, move it to the real package
J=android/app/src/main/java/com/rackgram
mkdir -p $J/social
sed -i 's/com\.rackgram\.app/com.rackgram.social/g' $J/app/*.java www/index.html
mv -f $J/app/*.java $J/social/
rmdir $J/app

# always sign with the fixed keystore (written later by the workflow), so updates install over the old app
# version goes up with every build (setVersionCode is not touched by the workflow's "Set version" sed)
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
    defaultConfig {
        def run = (System.getenv("GITHUB_RUN_NUMBER") ?: "1") as int
        setVersionCode(100 + run)
        setVersionName("4." + run)
    }
}
GRADLE
