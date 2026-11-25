package com.limelight.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.snackbar.Snackbar;
import com.limelight.AppView;
import com.limelight.PcView;
import com.limelight.R;
import com.limelight.computers.ComputerManagerService;
import com.limelight.preferences.StreamSettings;

public final class BottomNavHelper {
    public static final String PREF_LAST_PC_UUID = "last_pc_uuid";
    public static final String PREF_LAST_PC_NAME = "last_pc_name";
    public static final String EXTRA_PICK_PC_HINT = "padlink_pick_pc_hint";

    private BottomNavHelper() {
    }

    public static void saveLastPc(Context context, String uuid, String name) {
        if (uuid == null || uuid.isEmpty() || name == null || name.isEmpty()) {
            return;
        }
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit()
                .putString(PREF_LAST_PC_UUID, uuid)
                .putString(PREF_LAST_PC_NAME, name)
                .apply();
    }

    public static void setup(final Activity activity,
                             final View snackbarAnchor,
                             final int activeItemId,
                             final ComputerManagerService.ComputerManagerBinder managerBinder) {
        final BottomNavigationView nav = activity.findViewById(R.id.bottom_navigation);
        if (nav == null) {
            return;
        }

        // Set initial selection without firing navigation
        nav.setOnItemSelectedListener(null);
        nav.setSelectedItemId(activeItemId);

        nav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == activeItemId) {
                    return true;
                }

                if (itemId == R.id.nav_pcs) {
                    Intent intent = new Intent(activity, PcView.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(0, 0);
                    return false;
                }

                if (itemId == R.id.nav_apps) {
                    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(activity);
                    String lastUuid = prefs.getString(PREF_LAST_PC_UUID, null);
                    String lastName = prefs.getString(PREF_LAST_PC_NAME, null);

                    boolean pcMissing = (lastUuid == null || lastName == null)
                            || (managerBinder != null && managerBinder.getComputer(lastUuid) == null);

                    if (pcMissing) {
                        if (activeItemId == R.id.nav_pcs) {
                            if (snackbarAnchor != null) {
                                Snackbar.make(snackbarAnchor, R.string.nav_pick_pc_first, Snackbar.LENGTH_SHORT).show();
                            }
                        } else {
                            Intent intent = new Intent(activity, PcView.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            intent.putExtra(EXTRA_PICK_PC_HINT, true);
                            activity.startActivity(intent);
                            activity.overridePendingTransition(0, 0);
                        }
                        return false;
                    }

                    Intent intent = new Intent(activity, AppView.class);
                    intent.putExtra(AppView.NAME_EXTRA, lastName);
                    intent.putExtra(AppView.UUID_EXTRA, lastUuid);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(0, 0);
                    return false;
                }

                if (itemId == R.id.nav_settings) {
                    Intent intent = new Intent(activity, StreamSettings.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    activity.startActivity(intent);
                    activity.overridePendingTransition(0, 0);
                    return false;
                }

                return false;
            }
        });
    }
}
