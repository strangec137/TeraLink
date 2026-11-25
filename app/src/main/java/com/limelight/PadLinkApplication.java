package com.limelight;

import android.app.Activity;
import android.app.Application;

import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.DynamicColorsOptions;

public class PadLinkApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(
                this,
                new DynamicColorsOptions.Builder()
                        .setPrecondition(new DynamicColors.Precondition() {
                            @Override
                            public boolean shouldApplyDynamicColors(Activity activity, int theme) {
                                // Keep Game streaming window background black/transparent without dynamic color override
                                return !(activity instanceof Game);
                            }
                        })
                        .build()
        );
    }
}
