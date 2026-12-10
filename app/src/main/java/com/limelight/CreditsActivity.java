package com.limelight;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.limelight.ui.ThemeHelper;
import com.limelight.utils.HelpLauncher;

public class CreditsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.apply(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_credits);

        MaterialToolbar toolbar = findViewById(R.id.credits_toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        TextView versionText = findViewById(R.id.credits_version_text);
        versionText.setText(getString(R.string.credits_version_format, BuildConfig.VERSION_NAME));

        View.OnClickListener openInstagram = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HelpLauncher.launchUrl(CreditsActivity.this, getString(R.string.credits_built_by_instagram_url));
            }
        };
        findViewById(R.id.credits_instagram_link).setOnClickListener(openInstagram);
        findViewById(R.id.credits_bug_report_btn).setOnClickListener(openInstagram);

        findViewById(R.id.credits_github_link).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HelpLauncher.launchUrl(CreditsActivity.this, getString(R.string.credits_built_by_github_url));
            }
        });

        findViewById(R.id.credits_moonlight_link).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HelpLauncher.launchUrl(CreditsActivity.this, getString(R.string.credits_moonlight_url));
            }
        });

        findViewById(R.id.credits_sunshine_link).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HelpLauncher.launchUrl(CreditsActivity.this, getString(R.string.credits_sunshine_url));
            }
        });

        findViewById(R.id.credits_license_link).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HelpLauncher.launchUrl(CreditsActivity.this, getString(R.string.credits_license_url));
            }
        });

        TextView forkRepoText = findViewById(R.id.credits_fork_repo_text);
        if (forkRepoText != null && getString(R.string.credits_fork_repo_todo).startsWith("TODO")) {
            forkRepoText.setVisibility(View.GONE);
        }
    }
}
