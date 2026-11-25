package com.limelight.grid;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.limelight.PcView;
import com.limelight.R;
import com.limelight.nvstream.http.ComputerDetails;
import com.limelight.nvstream.http.PairingManager;
import com.limelight.preferences.PreferenceConfiguration;

import java.util.Collections;
import java.util.Comparator;

public class PcGridAdapter extends GenericGridAdapter<PcView.ComputerObject> {

    public PcGridAdapter(Context context, PreferenceConfiguration prefs) {
        super(context, getLayoutIdForPreferences(prefs));
    }

    private static int getLayoutIdForPreferences(PreferenceConfiguration prefs) {
        return R.layout.pc_grid_item;
    }

    public void updateLayoutWithPreferences(Context context, PreferenceConfiguration prefs) {
        // This will trigger the view to reload with the new layout
        setLayoutId(getLayoutIdForPreferences(prefs));
    }

    public void addComputer(PcView.ComputerObject computer) {
        itemList.add(computer);
        sortList();
    }

    private void sortList() {
        Collections.sort(itemList, new Comparator<PcView.ComputerObject>() {
            @Override
            public int compare(PcView.ComputerObject lhs, PcView.ComputerObject rhs) {
                return lhs.details.name.toLowerCase().compareTo(rhs.details.name.toLowerCase());
            }
        });
    }

    public boolean removeComputer(PcView.ComputerObject computer) {
        return itemList.remove(computer);
    }

    private int resolveThemeColor(int attr) {
        TypedValue tv = new TypedValue();
        context.getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }

    @Override
    public void populateView(View parentView, ImageView imgView, ProgressBar prgView, TextView txtView, ImageView overlayView, PcView.ComputerObject obj) {
        MaterialCardView card = parentView.findViewById(R.id.pc_card);
        View iconBg = parentView.findViewById(R.id.pc_icon_bg);
        TextView addressView = parentView.findViewById(R.id.pc_address_text);
        TextView badgeView = parentView.findViewById(R.id.pc_status_badge);

        imgView.setImageResource(R.drawable.ic_m3_computer);
        txtView.setText(obj.details.name);

        if (addressView != null) {
            if (obj.details.activeAddress != null && obj.details.activeAddress.address != null) {
                addressView.setText(obj.details.activeAddress.address);
                addressView.setVisibility(View.VISIBLE);
            } else if (obj.details.localAddress != null && obj.details.localAddress.address != null) {
                addressView.setText(obj.details.localAddress.address);
                addressView.setVisibility(View.VISIBLE);
            } else {
                addressView.setVisibility(View.GONE);
            }
        }

        boolean isOnline = obj.details.state == ComputerDetails.State.ONLINE;
        boolean isUnknown = obj.details.state == ComputerDetails.State.UNKNOWN;

        if (isUnknown) {
            prgView.setVisibility(View.VISIBLE);
            imgView.setVisibility(View.INVISIBLE);
        } else {
            prgView.setVisibility(View.INVISIBLE);
            imgView.setVisibility(View.VISIBLE);
        }

        if (isOnline) {
            imgView.setAlpha(1.0f);
            txtView.setAlpha(1.0f);
            if (card != null) {
                card.setCardBackgroundColor(resolveThemeColor(com.google.android.material.R.attr.colorSurfaceContainerHighest));
                card.setStrokeWidth(0);
            }
            if (iconBg != null) {
                iconBg.setBackgroundTintList(ColorStateList.valueOf(
                        resolveThemeColor(com.google.android.material.R.attr.colorSurfaceContainerLow)));
            }
            overlayView.setImageResource(R.drawable.pc_status_dot_online);
            overlayView.setVisibility(View.VISIBLE);

            if (badgeView != null) {
                if (obj.details.pairState == PairingManager.PairState.PAIRED) {
                    badgeView.setText(R.string.pc_status_paired);
                    badgeView.setBackgroundTintList(ColorStateList.valueOf(
                            ContextCompat.getColor(context, R.color.padlink_successContainer)));
                    badgeView.setTextColor(ContextCompat.getColor(context, R.color.padlink_onSuccessContainer));
                } else {
                    badgeView.setText(R.string.pc_status_needs_pairing);
                    badgeView.setBackgroundTintList(ColorStateList.valueOf(
                            resolveThemeColor(com.google.android.material.R.attr.colorPrimaryContainer)));
                    badgeView.setTextColor(resolveThemeColor(com.google.android.material.R.attr.colorOnPrimaryContainer));
                }
            }
        } else {
            imgView.setAlpha(0.5f);
            txtView.setAlpha(0.75f);
            if (card != null) {
                card.setCardBackgroundColor(resolveThemeColor(com.google.android.material.R.attr.colorSurface));
                card.setStrokeWidth((int) TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, 1, context.getResources().getDisplayMetrics()));
                card.setStrokeColor(resolveThemeColor(com.google.android.material.R.attr.colorOutlineVariant));
            }
            if (iconBg != null) {
                iconBg.setBackgroundTintList(ColorStateList.valueOf(
                        resolveThemeColor(com.google.android.material.R.attr.colorSurfaceContainer)));
            }
            overlayView.setImageResource(R.drawable.pc_status_dot_offline);
            overlayView.setVisibility(isUnknown ? View.GONE : View.VISIBLE);

            if (badgeView != null) {
                badgeView.setText(isUnknown ? R.string.pc_status_checking : R.string.pc_status_offline);
                badgeView.setBackgroundTintList(ColorStateList.valueOf(
                        resolveThemeColor(com.google.android.material.R.attr.colorSurfaceContainerHigh)));
                badgeView.setTextColor(resolveThemeColor(com.google.android.material.R.attr.colorOnSurfaceVariant));
            }
        }
    }
}
