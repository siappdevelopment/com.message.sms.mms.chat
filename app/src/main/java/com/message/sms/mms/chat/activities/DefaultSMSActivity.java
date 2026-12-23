package com.message.sms.mms.chat.activities;

import android.Manifest;
import android.app.role.RoleManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.message.sms.mms.chat.Activity.BaseActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.common.EventTrackingHelper;
import com.message.sms.mms.chat.common.Utils;

import java.util.ArrayList;
import java.util.Map;

public class DefaultSMSActivity extends BaseActivity {
    private AppCompatTextView tvTitle, tvDescription, tvSetAsDefault;
    private ShimmerFrameLayout btnSetDefault;
    private boolean navigatedAway;
    private boolean waitingForDefaultResult;
    private boolean handlingDefaultResult;

    private final ActivityResultLauncher<Intent> smsRoleLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        waitingForDefaultResult = false;
        handleAfterDefaultSmsPrompt();
    });

    private final ActivityResultLauncher<String[]> permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
        trackGrantedPermissions(result);
        proceedAfterSmsPermissions();
    });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_default_sms);
        if (savedInstanceState == null) {
            EventTrackingHelper.trackDefaultSmsView();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }

        initViews();
    }

    /** The default-SMS request, once, the first time the SMS screens are opened. */
    public static void showIfNeeded(android.app.Activity activity) {
        if (!Utils.getDefaultSmsFlowCompleted(activity) && !Utils.isDefaultSmsApp(activity)) {
            activity.startActivity(new Intent(activity, DefaultSMSActivity.class));
        }
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        btnSetDefault = findViewById(R.id.btnSetDefault);
        tvSetAsDefault = findViewById(R.id.tvSetAsDefault);

        clickEvents();
    }

    private void clickEvents() {
        btnSetDefault.setOnClickListener(view -> {
            EventTrackingHelper.trackDefaultSmsButtonClick();
            if (Utils.isDefaultSmsApp(this)) {
                proceedAfterSmsPermissions();
            } else {
                waitingForDefaultResult = true;
                requestDefaultSmsApp();
            }
        });
    }

    private void handleAfterDefaultSmsPrompt() {
        if (navigatedAway || isFinishing() || handlingDefaultResult) {
            return;
        }
        handlingDefaultResult = true;
        waitingForDefaultResult = false;

        if (Utils.isDefaultSmsApp(this)) {
            EventTrackingHelper.trackDefaultSmsResult(true);
            proceedAfterSmsPermissions();
            return;
        }

        EventTrackingHelper.trackDefaultSmsResult(false);
        requestMissingPermissionsThenContinue();
    }

    private void requestMissingPermissionsThenContinue() {
        ArrayList<String> missingPermissions = buildMissingPermissions();
        if (missingPermissions.isEmpty()) {
            proceedAfterSmsPermissions();
            return;
        }
        handlingDefaultResult = false;
        permissionLauncher.launch(missingPermissions.toArray(new String[0]));
    }

    private ArrayList<String> buildMissingPermissions() {
        ArrayList<String> permissionList = new ArrayList<>();
        addIfNotGranted(permissionList, Manifest.permission.READ_SMS);
        addIfNotGranted(permissionList, Manifest.permission.RECEIVE_SMS);
        addIfNotGranted(permissionList, Manifest.permission.READ_CONTACTS);
        addIfNotGranted(permissionList, Manifest.permission.READ_PHONE_STATE);
        addIfNotGranted(permissionList, Manifest.permission.CALL_PHONE);
        return permissionList;
    }

    private void addIfNotGranted(ArrayList<String> permissionList, String permission) {
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(permission);
        }
    }

    private void trackGrantedPermissions(Map<String, Boolean> result) {
        EventTrackingHelper.trackRuntimePermissionResults(result);
    }

    private void proceedAfterSmsPermissions() {
        goNextAfterDefaultSms();
    }

    private void goNextAfterDefaultSms() {
        if (navigatedAway || isFinishing()) {
            return;
        }
        navigatedAway = true;
        waitingForDefaultResult = false;
        Utils.setDefaultSmsFlowCompleted(this, true);
        finish();
    }

    private void requestDefaultSmsApp() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                RoleManager roleManager = getSystemService(RoleManager.class);
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_SMS)) {
                    if (roleManager.isRoleHeld(RoleManager.ROLE_SMS)) {
                        proceedAfterSmsPermissions();
                        return;
                    }
                    Intent intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS);
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        smsRoleLauncher.launch(intent);
                        return;
                    }
                }
            }
            openChangeDefaultSmsFallback();
        } catch (Exception e) {
            e.printStackTrace();
            waitingForDefaultResult = false;
            proceedAfterSmsPermissions();
        }
    }

    private void openChangeDefaultSmsFallback() {
        try {
            Intent intent = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT);
            intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, getPackageName());
            if (intent.resolveActivity(getPackageManager()) != null) {
                waitingForDefaultResult = true;
                smsRoleLauncher.launch(intent);
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        waitingForDefaultResult = false;
        proceedAfterSmsPermissions();
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvTitle != null) {
            tvTitle.setText(getString(R.string.set_default_sms));
            tvDescription.setText(getString(R.string.set_default_sms_desc));
            tvSetAsDefault.setText(getString(R.string.set_as_default_sms));
        }

        if (waitingForDefaultResult) {
            waitingForDefaultResult = false;
            handleAfterDefaultSmsPrompt();
        }
    }
}
