# Tools Pro — Full Setup Guide (Phone Only, No Computer Needed)

This guide takes you from zero to an installed APK on your phone, using only
GitHub's website in Chrome. No Android Studio, no computer, no compiling
anything yourself — GitHub's servers do the actual build.

The app currently includes 4 working tools:
- **ZIP Password Tool** — recovers a forgotten password on a ZIP file you own (tries numeric PINs + a common-password list)
- **Unit Converter** — length, weight, temperature
- **QR Code Tool** — generates a QR code from text/URL
- **Text Tools** — case convert, word count, Base64 encode/decode, SHA-256 hash

---

## Part 1 — Create a GitHub account

1. Open **Chrome** on your phone
2. Go to **github.com**
3. Tap **Sign up**, enter email, password, username
4. Verify your email (GitHub will send a code)

---

## Part 2 — Create the repository

1. Once logged in, tap the **+** icon (top right) → **New repository**
2. Repository name: `ToolsApp`
3. Set it to **Public** (required for free GitHub Actions build minutes)
4. Check **"Add a README file"**
5. Tap **Create repository**

---

## Part 3 — Upload the project files

You have two options. **Option A is much faster** — do this if possible.

### Option A: Upload the ZIP and let GitHub extract it (recommended)
GitHub's web uploader doesn't auto-extract zips, so instead:
1. In your repo, tap **Add file → Upload files**
2. You'll need to upload the files **one by one** using Option B below, OR
3. Use the GitHub mobile app instead of Chrome — download **"GitHub"** from the Play Store, it has a slightly better file browser but still requires manual file creation for now (GitHub doesn't support zip-upload-and-extract from mobile web).

### Option B: Create each file manually (guaranteed to work)
This is the reliable method on mobile:
1. In your repo, tap **Add file → Create new file**
2. In the "Name your file" box, type the **full path**, e.g. `app/build.gradle` — GitHub automatically creates the folders for you as you type `/`
3. Paste the matching file's content (from the zip I gave you — open each file in any file/text viewer app to copy its content)
4. Scroll down, tap **Commit changes**
5. Repeat for **every file** in the zip. The full file list is:

```
build.gradle
settings.gradle
gradle.properties
app/build.gradle
app/proguard-rules.pro
app/src/main/AndroidManifest.xml
app/src/main/java/com/toolsapp/MainActivity.kt
app/src/main/java/com/toolsapp/tools/ZipToolActivity.kt
app/src/main/java/com/toolsapp/tools/UnitConverterActivity.kt
app/src/main/java/com/toolsapp/tools/QrToolActivity.kt
app/src/main/java/com/toolsapp/tools/TextToolsActivity.kt
app/src/main/java/com/toolsapp/ui/ToolItem.kt
app/src/main/java/com/toolsapp/ui/ToolAdapter.kt
app/src/main/res/layout/activity_main.xml
app/src/main/res/layout/item_tool_card.xml
app/src/main/res/layout/activity_zip_tool.xml
app/src/main/res/layout/activity_unit_converter.xml
app/src/main/res/layout/activity_qr_tool.xml
app/src/main/res/layout/activity_text_tools.xml
app/src/main/res/values/strings.xml
app/src/main/res/values/colors.xml
app/src/main/res/values/themes.xml
app/src/main/res/drawable/ic_launcher_foreground.xml
app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml
app/src/main/res/raw/common_passwords.txt
.github/workflows/build.yml
```

**Tip:** Do `.github/workflows/build.yml` last — the moment it exists on the
`main` branch, GitHub will try to build automatically.

> Tedious but one-time. Once this base is uploaded, adding new tools later is
> just 1-2 new files, and I'll walk you through each one.

---

## Part 4 — Let GitHub build your APK

1. After committing `.github/workflows/build.yml`, tap the **Actions** tab in your repo
2. You should see a workflow run called **"Build APK"** — tap it
3. Wait 2-5 minutes for it to finish (green checkmark = success)
4. If it fails (red X), tap into the failed step to see the error, and send me a screenshot or the error text — I'll fix the file for you

---

## Part 5 — Download the APK

1. Once the build succeeds, stay on that workflow run page
2. Scroll down to **Artifacts**
3. Tap **ToolsApp-debug-apk** to download it (downloads as a `.zip` containing the `.apk`)
4. Open your phone's **Files** app, find the downloaded zip, extract it — you'll get `app-debug.apk`

---

## Part 6 — Install the APK on your phone

1. Tap the extracted `app-debug.apk` file
2. Android will block it the first time — tap **Settings** in the popup
3. Enable **"Allow from this source"** for your file manager / Chrome
4. Go back, tap the APK again, tap **Install**
5. Open **Tools Pro** from your app drawer 🎉

---

## Notes & honest limitations

- This is a **debug build** — fine for personal use and testing, but before
  publishing to the Play Store you'd need a signed **release build** (I can
  guide you through that later — it needs a signing key).
- The **ZIP tool** tries numeric PINs (4-6 digits) and a small built-in
  password list — it works well for weak/forgotten passwords on your own
  files, but it can't break strong random passwords or AES-256 zips in
  reasonable time (that's true of any tool, not a limitation of this app).
- For **premium/paid unlocking**, the next step is wiring up **Google Play
  Billing** — that requires a Play Console developer account ($25 one-time
  fee) and a bit more setup. Ask me when you're ready and I'll add it.
- Want more tools (PDF merger, image compressor, password generator, file
  hider, etc.)? Tell me which ones and I'll give you the new files to add the
  same way.

---

## If something breaks

Copy the exact error text from the failed GitHub Actions step and send it to
me — I'll tell you exactly which file to fix and what to change.
