# My Todo (Android, Kotlin + Jetpack Compose)

## 1. Test APK (bina keystore ke)
1. GitHub par naya **private** repo banao, is zip ki saari files upload karo (branch: main).
2. Actions tab -> "Build Android" chalega -> run kholo -> Artifacts -> `app-debug-apk` download.
3. Zip kholo, APK phone par install karo.

## 2. Play Console ke liye signed AAB
1. Repo Settings -> Secrets and variables -> Actions -> New secret:
   KEYSTORE_PASSWORD, KEY_ALIAS (e.g. upload), KEY_PASSWORD (strong passwords).
2. Actions -> "Create keystore (run once)" -> Run workflow.
3. Artifact `keystore-BACKUP-KEEP-SAFE` download karo (release.jks ko safe jagah backup rakho).
   `keystore_base64.txt` ka poora text copy karke naya secret `KEYSTORE_BASE64` banao.
4. "Build Android" dobara run karo -> artifact `app-release-aab` -> yahi Play Console par upload hoga.

## Update karne par
`app/build.gradle.kts` mein `versionCode` +1 karo. `applicationId` apna unique rakho (com.example. mat rakhna).
