package com.hellobrother.demo;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String PREFS = "hello_brother_kiosk";
    private static final String KEY_ACTIVE = "kiosk_active";
    private DevicePolicyManager dpm;
    private boolean activationInProgress = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        enableImmersiveMode();
        if (isDeviceOwner() && getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_ACTIVE, false)) {
            activateKiosk();
        } else {
            showWelcome();
        }
    }

    private boolean isDeviceOwner() {
        return dpm != null && dpm.isDeviceOwnerApp(getPackageName());
    }

    private void showWelcome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = page();
        root.setPadding(dp(24), dp(28), dp(24), dp(28));

        TextView brand = text("HELLO BROTHER", 15, CYAN, true);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand, fullWrap(0, dp(12)));

        ImageView art = new ImageView(this);
        art.setImageResource(R.drawable.cyber_guardian);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setBackground(round(0xff0b1b31, 22));
        art.setClipToOutline(true);
        root.addView(art, new LinearLayout.LayoutParams(-1, dp(250)));

        TextView title = text("Hi, welcome to HelloBrother!", 27, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, fullWrap(dp(22), dp(12)));

        TextView intro = text("This is a Demo Cyber Practice. Before proceeding, please review and grant the access required to enable the demonstration mode.", 15, 0xffc7d5e7, false);
        intro.setGravity(Gravity.CENTER);
        root.addView(intro, fullWrap(0, dp(20)));

        TextView status = text(isDeviceOwner()
                ? "DEVICE OWNER VERIFIED  •  READY TO ACTIVATE"
                : "DEVICE OWNER ENROLLMENT REQUIRED FOR FULL KIOSK", 12,
                isDeviceOwner() ? 0xff71e5b5 : 0xffffcc80, true);
        status.setGravity(Gravity.CENTER);
        root.addView(status, fullWrap(0, dp(16)));

        Button go = button(isDeviceOwner() ? "VERIFY & ACTIVATE KIOSK" : "CHECK DEVICE SETUP");
        go.setOnClickListener(v -> {
            if (isDeviceOwner()) activateKiosk();
            else showEnrollmentInfo();
        });
        root.addView(go, fullWrap(0, dp(12)));

        TextView note = text("No hidden activation. Kiosk restrictions are enabled only after the device owner setup has been completed on a device you own or are authorized to manage.", 12, 0xff91a4bb, false);
        note.setGravity(Gravity.CENTER);
        root.addView(note, fullWrap(0, 0));

        scroll.addView(root);
        setContentView(scroll);
        enableImmersiveMode();
    }

    private void showEnrollmentInfo() {
        String command = "adb shell dpm set-device-owner com.hellobrother.demo/.KioskDeviceAdminReceiver";
        new AlertDialog.Builder(this)
                .setTitle("Device Owner setup required")
                .setMessage("Android does not provide a normal permission popup for Device Owner. Full kiosk mode requires official enrollment on a dedicated device, normally after a factory reset. Back up the phone first.\n\nOn a computer with Android Platform Tools, connect the phone with USB debugging enabled and run:\n\n" + command + "\n\nAfter enrollment, open HelloBrother again. It will verify Device Owner and activate kiosk mode automatically.")
                .setPositiveButton("Understood", (d, w) -> d.dismiss())
                .show();
    }

    private void activateKiosk() {
        if (activationInProgress) return;
        if (!isDeviceOwner()) { showEnrollmentInfo(); return; }
        activationInProgress = true;
        try {
            ComponentName admin = new ComponentName(this, KioskDeviceAdminReceiver.class);
            dpm.setLockTaskPackages(admin, new String[]{getPackageName()});
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                dpm.setLockTaskFeatures(admin, 0);
            }
            dpm.setStatusBarDisabled(admin, true);
            IntentFilter homeFilter = new IntentFilter(Intent.ACTION_MAIN);
            homeFilter.addCategory(Intent.CATEGORY_HOME);
            homeFilter.addCategory(Intent.CATEGORY_DEFAULT);
            dpm.addPersistentPreferredActivity(admin, homeFilter,
                    new ComponentName(this, MainActivity.class));
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ACTIVE, true).apply();
            showLockedScreen();
            startLockTask();
            Toast.makeText(this, "HelloBrother demo mode activated", Toast.LENGTH_SHORT).show();
        } catch (SecurityException | IllegalStateException e) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ACTIVE, false).apply();
            new AlertDialog.Builder(this).setTitle("Kiosk activation could not complete")
                    .setMessage("Android did not accept kiosk activation on this device. Confirm that HelloBrother is the Device Owner and try again. Details: " + e.getMessage())
                    .setPositiveButton("OK", null).show();
        } finally { activationInProgress = false; }
    }

    private void showLockedScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = page();
        root.setPadding(dp(22), dp(22), dp(22), dp(24));

        TextView eyebrow = text("CYBERSECURITY TRAINING DEMO", 12, CYAN, true);
        eyebrow.setGravity(Gravity.CENTER);
        root.addView(eyebrow, fullWrap(0, dp(10)));

        ImageView art = new ImageView(this);
        art.setImageResource(R.drawable.cyber_guardian);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setBackground(round(0xff0b1b31, 20));
        art.setClipToOutline(true);
        root.addView(art, new LinearLayout.LayoutParams(-1, dp(300)));

        TextView title = text("HELLO BROTHER", 30, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, fullWrap(dp(20), dp(8)));

        TextView message = text("THIS IS A DEMO CYBER PRACTICE", 17, CYAN, true);
        message.setGravity(Gravity.CENTER);
        root.addView(message, fullWrap(0, dp(10)));

        TextView details = text("This device is running a demonstration kiosk session. No personal files are accessed, erased, or transmitted by this demo.", 14, 0xffc4d2e3, false);
        details.setGravity(Gravity.CENTER);
        root.addView(details, fullWrap(0, dp(22)));

        Button exit = button("ADMINISTRATOR UNLOCK");
        exit.setOnClickListener(v -> showAdministratorExit());
        root.addView(exit, fullWrap(0, dp(6)));

        TextView footer = text("DEMO MODE ACTIVE  •  ADMIN CONTROL ENABLED", 10, 0xff7f93aa, true);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer, fullWrap(0, 0));

        scroll.addView(root);
        setContentView(scroll);
        enableImmersiveMode();
    }

    private void showAdministratorExit() {
        EditText pin = new EditText(this);
        pin.setSingleLine(true);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setHint("Administrator PIN");
        new AlertDialog.Builder(this).setTitle("Administrator unlock")
                .setMessage("Enter your configured administrator PIN to end this demo kiosk session.")
                .setView(pin).setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .setPositiveButton("Unlock", (d, w) -> {
                    if (getString(R.string.admin_exit_pin).equals(pin.getText().toString())) {
                        leaveKiosk();
                    } else Toast.makeText(this, "Incorrect administrator PIN", Toast.LENGTH_SHORT).show();
                }).show();
    }

    private void leaveKiosk() {
        try {
            if (isDeviceOwner()) {
                stopLockTask();
                ComponentName admin = new ComponentName(this, KioskDeviceAdminReceiver.class);
                dpm.clearPackagePersistentPreferredActivities(admin, getPackageName());
                dpm.setStatusBarDisabled(admin, false);
                dpm.setLockTaskPackages(admin, new String[0]);
            }
        } catch (RuntimeException ignored) { }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ACTIVE, false).apply();
        finish();
    }

    private LinearLayout page() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        l.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff071321, 0xff101f35, 0xff071321}));
        return l;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER); return t;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(0xff061321);
        b.setTextSize(13); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(round(CYAN, 14)); b.setAllCaps(false); return b;
    }
    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        return d;
    }
    private LinearLayout.LayoutParams fullWrap(int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = top; p.bottomMargin = bottom; return p;
    }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private static final int CYAN = 0xff43d9ff;

    private void enableImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }
    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus); if (hasFocus) enableImmersiveMode();
    }
}
