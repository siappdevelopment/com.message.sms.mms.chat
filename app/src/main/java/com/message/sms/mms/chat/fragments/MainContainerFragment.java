package com.message.sms.mms.chat.fragments;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.message.sms.mms.chat.R;
import com.message.sms.mms.chat.activities.MainActivity;
import com.message.sms.mms.chat.adsmanege.AppControlPreference;
import com.message.sms.mms.chat.adsmanege.ExitDialogViewAd;
import com.message.sms.mms.chat.common.Utils;

public class MainContainerFragment extends Fragment {
    private LinearLayout llMessages, llContacts, llSettings, llBottomSection;
    private AppCompatImageView ivMessages, ivContacts, ivSettings;
    private AppCompatTextView tvMessages, tvContacts, tvSettings;

    private static final String TAG_MESSAGES = "MESSAGES";
    private static final String TAG_CONTACTS = "CONTACTS";
    private static final String TAG_SETTINGS = "SETTINGS";

    private Fragment messagesFragment;
    private Fragment contactsFragment;
    private Fragment settingsFragment;

    private OnBackPressedCallback backPressedCallback;
    private boolean keyboardVisible;
    private boolean bottomSectionHiddenForKeyboard;
    private View keyboardListenRoot;
    private ViewTreeObserver.OnGlobalLayoutListener keyboardLayoutListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_main, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.setBackgroundColor(requireContext().getColor(R.color.white));
        applyMainWindowUi();
        findIDs(view);
    }

    @Override
    public void onDestroyView() {
        teardownKeyboardBottomSectionHandling();
        if (backPressedCallback != null) {
            backPressedCallback.remove();
            backPressedCallback = null;
        }
        llMessages = null;
        llContacts = null;
        llSettings = null;
        llBottomSection = null;
        ivMessages = null;
        ivContacts = null;
        ivSettings = null;
        tvMessages = null;
        tvContacts = null;
        tvSettings = null;
        super.onDestroyView();
    }

    private void findIDs(View view) {
        llBottomSection = view.findViewById(R.id.llBottomSection);
        Utils.applyNavigationBarPadding(llBottomSection);

        llMessages = view.findViewById(R.id.llMessages);
        llContacts = view.findViewById(R.id.llContacts);
        llSettings = view.findViewById(R.id.llSettings);

        ivMessages = view.findViewById(R.id.ivMessages);
        ivContacts = view.findViewById(R.id.ivContacts);
        ivSettings = view.findViewById(R.id.ivSettings);

        tvMessages = view.findViewById(R.id.tvMessages);
        tvContacts = view.findViewById(R.id.tvContacts);
        tvSettings = view.findViewById(R.id.tvSettings);

        initialEvents();
    }

    private void initialEvents() {
        setupFragments();
        setupKeyboardBottomSectionHandling();
        setupBottomNavListeners();
        setupBackPress();
    }

    private void setupFragments() {
        FragmentManager fragmentManager = getChildFragmentManager();
        messagesFragment = fragmentManager.findFragmentByTag(TAG_MESSAGES);
        contactsFragment = fragmentManager.findFragmentByTag(TAG_CONTACTS);
        settingsFragment = fragmentManager.findFragmentByTag(TAG_SETTINGS);

        boolean needsCommit = false;
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        if (messagesFragment == null) {
            messagesFragment = new MessagesFragment();
            transaction.add(R.id.flData, messagesFragment, TAG_MESSAGES);
            needsCommit = true;
        }
        if (contactsFragment == null) {
            contactsFragment = new ContactsFragment();
            transaction.add(R.id.flData, contactsFragment, TAG_CONTACTS).hide(contactsFragment);
            needsCommit = true;
        }
        if (settingsFragment == null) {
            settingsFragment = new SettingsFragment();
            transaction.add(R.id.flData, settingsFragment, TAG_SETTINGS).hide(settingsFragment);
            needsCommit = true;
        }
        if (needsCommit) {
            transaction.commitNow();
        }

        if (Utils.isFromContacts) {
            Utils.isFromContacts = false;
            MainActivity.currentTab = "ContactsFragment";
        } else if (MainActivity.currentTab == null || MainActivity.currentTab.isEmpty()) {
            MainActivity.currentTab = "MessagesFragment";
        }

        showTab(MainActivity.currentTab);
    }

    private void setupKeyboardBottomSectionHandling() {
        View root = getView();
        if (root == null) {
            return;
        }
        teardownKeyboardBottomSectionHandling();
        keyboardListenRoot = root;
        keyboardLayoutListener = () -> {
            if (!isAdded() || keyboardListenRoot == null || llBottomSection == null) {
                return;
            }
            Rect visibleFrame = new Rect();
            keyboardListenRoot.getWindowVisibleDisplayFrame(visibleFrame);
            int rootHeight = keyboardListenRoot.getRootView().getHeight();
            if (rootHeight <= 0) {
                return;
            }
            int heightDiff = rootHeight - visibleFrame.height();
            boolean imeVisible = heightDiff > Math.max(rootHeight * 0.15f, keyboardListenRoot.getResources().getDisplayMetrics().density * 100f);
            applyBottomSectionKeyboardVisibility(imeVisible);
        };
        keyboardListenRoot.getViewTreeObserver().addOnGlobalLayoutListener(keyboardLayoutListener);
    }

    private void teardownKeyboardBottomSectionHandling() {
        if (keyboardListenRoot != null && keyboardLayoutListener != null) {
            ViewTreeObserver observer = keyboardListenRoot.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(keyboardLayoutListener);
            }
        }
        keyboardListenRoot = null;
        keyboardLayoutListener = null;
        keyboardVisible = false;
        bottomSectionHiddenForKeyboard = false;
    }

    private void applyBottomSectionKeyboardVisibility(boolean imeVisible) {
        if (!isAdded() || llBottomSection == null) {
            return;
        }
        keyboardVisible = imeVisible;

        if (imeVisible) {
            if (llBottomSection.getVisibility() != GONE) {
                bottomSectionHiddenForKeyboard = true;
            }
            llBottomSection.setVisibility(GONE);
            return;
        }

        if (bottomSectionHiddenForKeyboard || llBottomSection.getVisibility() != VISIBLE) {
            bottomSectionHiddenForKeyboard = false;
            llBottomSection.setVisibility(VISIBLE);
        }
    }

    private void setupBottomNavListeners() {
        llMessages.setOnClickListener(view -> selectTab("MessagesFragment"));
        llContacts.setOnClickListener(view -> selectTab("ContactsFragment"));
        llSettings.setOnClickListener(view -> selectTab("SettingsFragment"));
    }

    private void selectTab(String tabName) {
        if (tabName != null && tabName.equals(MainActivity.currentTab)) {
            return;
        }
        showTab(tabName);
    }

    boolean isMainUiVisible() {
        return isAdded() && !isHidden() && getView() != null && isResumed();
    }

    public void switchToContactsTab() {
        selectTab("ContactsFragment");
    }

    public void showTab(String tab) {
        if (!isAdded() || getView() == null) {
            MainActivity.currentTab = tab != null ? tab : "MessagesFragment";
            return;
        }

        if (messagesFragment == null || contactsFragment == null || settingsFragment == null) {
            if (tab != null && !tab.isEmpty()) {
                MainActivity.currentTab = tab;
            }
            setupFragments();
            return;
        }

        Fragment targetFragment;
        String selectedTab;
        if ("ContactsFragment".equals(tab)) {
            targetFragment = contactsFragment;
            selectedTab = "ContactsFragment";
        } else if ("SettingsFragment".equals(tab)) {
            targetFragment = settingsFragment;
            selectedTab = "SettingsFragment";
        } else {
            targetFragment = messagesFragment;
            selectedTab = "MessagesFragment";
        }

        MainActivity.currentTab = selectedTab;
        updateBottomNavUi();
        switchFragment(targetFragment);
    }

    private void updateBottomNavUi() {
        if (tvMessages == null || ivMessages == null || ivContacts == null || ivSettings == null) {
            return;
        }

        String currentFragment = MainActivity.currentTab != null ? MainActivity.currentTab : "MessagesFragment";
        if ("MessagesFragment".equals(currentFragment)) {
            ivMessages.setImageResource(R.drawable.ic_message_select);
            tvMessages.setTextColor(getResources().getColor(R.color.primary));
            ivContacts.setImageResource(R.drawable.ic_contact_un_select);
            tvContacts.setTextColor(getResources().getColor(R.color.gray));
            ivSettings.setImageResource(R.drawable.ic_setting_un_select);
            tvSettings.setTextColor(getResources().getColor(R.color.gray));
        } else if ("ContactsFragment".equals(currentFragment)) {
            ivMessages.setImageResource(R.drawable.ic_message_un_select);
            tvMessages.setTextColor(getResources().getColor(R.color.gray));
            ivContacts.setImageResource(R.drawable.ic_contact_select);
            tvContacts.setTextColor(getResources().getColor(R.color.primary));
            ivSettings.setImageResource(R.drawable.ic_setting_un_select);
            tvSettings.setTextColor(getResources().getColor(R.color.gray));
        } else {
            ivMessages.setImageResource(R.drawable.ic_message_un_select);
            tvMessages.setTextColor(getResources().getColor(R.color.gray));
            ivContacts.setImageResource(R.drawable.ic_contact_un_select);
            tvContacts.setTextColor(getResources().getColor(R.color.gray));
            ivSettings.setImageResource(R.drawable.ic_setting_select);
            tvSettings.setTextColor(getResources().getColor(R.color.primary));
        }
    }

    private void setupBackPress() {
        if (!(requireActivity() instanceof MainActivity)) {
            return;
        }
        if (backPressedCallback != null) {
            backPressedCallback.remove();
        }

        backPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                MainActivity activity = (MainActivity) requireActivity();
                if (Utils.isDefaultLauncher(activity)) {
                    activity.finish();
                    activity.overridePendingTransition(0, 0);
                } else if (AppControlPreference.reso__is_Exit_Dialog()) {
                    ExitDialogViewAd.reso__App_Exit_Dialog(activity, () -> leaveApp(activity));
                } else {
                    leaveApp(activity);
                }
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), backPressedCallback);
    }

    /** Not the default Home: leave the app, do not go back to the intro screens below. */
    private static void leaveApp(MainActivity activity) {
        activity.moveTaskToBack(true);
        activity.finishAffinity();
        activity.overridePendingTransition(0, 0);
    }

    private void switchFragment(Fragment fragment) {
        if (fragment == null || !isAdded() || messagesFragment == null || contactsFragment == null || settingsFragment == null) {
            return;
        }
        getChildFragmentManager().beginTransaction().setReorderingAllowed(true).hide(messagesFragment).hide(contactsFragment).hide(settingsFragment).show(fragment).commitNowAllowingStateLoss();
    }

    public void applyMainWindowUi() {
        if (!isAdded() || !(requireActivity() instanceof MainActivity)) {
            return;
        }

        Window window = requireActivity().getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(requireContext().getColor(R.color.white));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.setSystemBarsAppearance(WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        } else {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateBottomNavUi();
        applyMainWindowUi();
        View view = getView();
        if (view != null) {
            view.post(this::applyMainWindowUi);
        }
    }
}
