package com.hellobrother.demo;

import android.app.admin.DevicePolicyManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/** Starts the enrolled demo after boot when Android permits background launch. */
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        boolean active = context.getSharedPreferences("hello_brother_kiosk", Context.MODE_PRIVATE)
                .getBoolean("kiosk_active", false);
        if (dpm != null && dpm.isDeviceOwnerApp(context.getPackageName()) && active) {
            Intent launch = new Intent(context, MainActivity.class);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            try { context.startActivity(launch); } catch (RuntimeException ignored) { }
        }
    }
}
