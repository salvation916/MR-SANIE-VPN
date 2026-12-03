name: Build and Release Salvation VPN APK

on:
  push:
    branches: [ "main", "master" ]
    tags:
      - 'v*'
  pull_request:
    branches: [ "main", "master" ]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    name: Build Debug APK
    runs-on: ubuntu-latest

    steps:
      - name: Checkout Repository
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '17'
          cache: 'gradle'

      - name: Grant execute permission for gradlew (if present)
        run: |
          if [ -f "./gradlew" ]; then
            chmod +x ./gradlew
          fi

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v3

      - name: Build Debug APK
        run: |
          if [ -f "./gradlew" ]; then
            ./gradlew assembleDebug --stacktrace
          else
            gradle assembleDebug --stacktrace
          fi

      - name: Prepare APK Output
        run: |
          mkdir -p release-output
          # Find and copy generated debug APK
          APK_PATH=$(find app/build/outputs/apk/debug -name "*.apk" | head -n 1)
          if [ -z "$APK_PATH" ]; then
            APK_PATH=$(find . -name "*debug*.apk" | head -n 1)
          fi
          echo "Found APK at: $APK_PATH"
          cp "$APK_PATH" release-output/Salvation-vpn.apk
          cp "$APK_PATH" release-output/MR-SANIE-VPN.apk

      - name: Upload APK as Artifact
        uses: actions/upload-artifact@v4
        with:
          name: Salvation-vpn-apk
          path: release-output/*.apk
          retention-days: 30

      - name: Create GitHub Release with Direct APK Download
        uses: softprops/action-gh-release@v2
        if: startsWith(github.ref, 'refs/tags/') || github.event_name == 'workflow_dispatch' || github.ref == 'refs/heads/main' || github.ref == 'refs/heads/master'
        with:
          tag_name: ${{ github.ref_name || 'latest' }}
          name: "MR-SANIE-VPN / Salvation VPN Release ${{ github.ref_name || 'latest' }}"
          body: |
            ### 🇿🇦 MR-SANIE-VPNll / Salvation VPN APK
            
            Direct APK Download Links:
            - **[Download Salvation-vpn.apk](https://github.com/salvation916/Salvation-vpn/releases/latest/download/Salvation-vpn.apk)**
            - **[Download MR-SANIE-VPN.apk](https://github.com/salvation916/Salvation-vpn/releases/latest/download/MR-SANIE-VPN.apk)**
            
            **Features:**
            - Luxury Navy & Gold Theme
            - Auto-Connecting Safe VPN Tunnel
            - MTN, Telkom & Cell C Zero-Rated Bundles
            - Admin VLESS Code Generator (up to 25 users)
            - WhatsApp Manager: 0810089597 / +27 810089597
          files: |
            release-output/Salvation-vpn.apk
            release-output/MR-SANIE-VPN.apk
          draft: false
          prerelease: false
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
