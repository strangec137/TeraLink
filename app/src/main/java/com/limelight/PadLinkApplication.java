package com.limelight;

import android.app.Application;

public class PadLinkApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // DynamicColors disabled so the PadLink olive-sage M3 palette is always used
    }
}
