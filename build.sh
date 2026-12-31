set -e
rm -rf out; mkdir -p out/classes out/gen
aapt package -f -m -J out/gen -M AndroidManifest.xml -S res -I /usr/lib/android-sdk/platforms/android-23/android.jar
javac -nowarn --release 8 -cp android.jar -d out/classes src/*.java out/gen/com/billlens/app/R.java
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I /usr/lib/android-sdk/platforms/android-23/android.jar -F out/u.apk
(cd out && aapt add u.apk classes.dex >/dev/null)
zipalign -f 4 out/u.apk out/a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass billlens -keypass billlens -alias k -keyalg RSA -validity 10000 -dname CN=BillLens
apksigner sign --ks key.jks --ks-pass pass:billlens --out BillLens.apk out/a.apk
