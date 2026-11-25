package com.limelight.ui;

import android.app.Activity;
import android.content.Context;
import android.preference.PreferenceManager;

import com.limelight.R;

public final class ThemeHelper {
    public static final String PREF_APP_THEME = "list_app_theme";
    public static final String THEME_OLIVE = "olive";
    public static final String THEME_JUPITER = "jupiter";

    private ThemeHelper() {
    }

    public static String getCurrentTheme(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString(PREF_APP_THEME, THEME_OLIVE);
    }

    public static String apply(Activity activity) {
        String theme = getCurrentTheme(activity);
        if (THEME_JUPITER.equals(theme)) {
            activity.setTheme(R.style.Theme_PadLink_Jupiter);
        } else {
            activity.setTheme(R.style.Theme_PadLink);
        }
        return theme;
    }
}
