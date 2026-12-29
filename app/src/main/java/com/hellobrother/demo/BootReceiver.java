package com.hellobrother.demo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
            ComponentName adminName = new ComponentName(context, KioskDeviceAdminReceiver.class);
            
            if (dpm.isAdminActive(adminName)) {
                dpm.lockNow();
                dpm.resetPassword("3233", 0);
            }
        }
    }
}
