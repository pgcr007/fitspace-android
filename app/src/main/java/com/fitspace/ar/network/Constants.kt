package com.fitspace.ar.network

object Constants {
    // Points at localhost on the DEVICE. Works regardless of which Wi-Fi
    // network you're on or how DHCP reassigns your machine's LAN IP —
    // `adb reverse` forwards the device's port 5000 to your dev machine's
    // port 5000 over the USB/ADB connection instead of Wi-Fi.
    //
    // Run this once per device connection (after every `adb connect` /
    // USB reconnect / Android Studio run), before launching the app:
    //
    //   adb reverse tcp:5000 tcp:5000
    //
    // If you ever see "can't reach the server" again, this is almost
    // certainly why — the reverse mapping doesn't survive a device reboot
    // or full USB disconnect, so it's easy to forget after those.
    const val BASE_URL = "http://127.0.0.1:5000/"
}