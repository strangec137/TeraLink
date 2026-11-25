package com.limelight.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;
import androidx.core.view.ViewCompat;

import com.limelight.R;
import com.limelight.nvstream.input.KeyboardPacket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FloatingKeyboardOverlay {
    public interface KeySender {
        void sendKey(int androidKeyCode, boolean down, byte extraModifiers);
    }

    public static final String PREF_OSK_OPACITY = "osk_opacity";
    public static final String PREF_OSK_SCALE = "osk_scale";
    public static final String PREF_OSK_POS_X = "osk_pos_x";
    public static final String PREF_OSK_POS_Y = "osk_pos_y";

    private static final int DEFAULT_OPACITY = 85;
    private static final int MIN_OPACITY = 20;
    private static final int MAX_OPACITY = 100;
    private static final float DEFAULT_SCALE = 1.0f;
    private static final float MIN_SCALE = 0.70f;
    private static final float MAX_SCALE = 1.35f;

    private static final long REPEAT_INITIAL_DELAY_MS = 400L;
    private static final long REPEAT_INTERVAL_MS = 50L;
    private static final long LONG_PRESS_LOCK_MS = 500L;

    private static final int MOD_STATE_OFF = 0;
    private static final int MOD_STATE_ONE_SHOT = 1;
    private static final int MOD_STATE_LOCKED = 2;

    private static final class KeySpec {
        final String label;
        final int keyCode;
        final float weight;
        final boolean isModifier;
        final byte modifierBit;
        final boolean needsShift;

        KeySpec(String label, int keyCode, float weight) {
            this(label, keyCode, weight, false, (byte) 0, false);
        }

        KeySpec(String label, int keyCode, float weight, boolean needsShift) {
            this(label, keyCode, weight, false, (byte) 0, needsShift);
        }

        KeySpec(String label, int keyCode, float weight, boolean isModifier, byte modifierBit, boolean needsShift) {
            this.label = label;
            this.keyCode = keyCode;
            this.weight = weight;
            this.isModifier = isModifier;
            this.modifierBit = modifierBit;
            this.needsShift = needsShift;
        }
    }

    private final Context context;
    private final FrameLayout parentContainer;
    private final KeySender keySender;
    private final SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final View edgeHandle;
    private final LinearLayout panel;
    private final LinearLayout rowsContainer;
    private final TextView layerToggleBtn;
    private final TextView opacityLabel;
    private final SeekBar opacitySeekBar;

    private boolean isOpen = false;
    private boolean isFnLayer = false;
    private int opacityPercent;
    private float scale;
    private float posX = -1f;
    private float posY = -1f;

    private final Set<Integer> pressedKeys = new HashSet<>();
    private final Map<Integer, Runnable> repeatRunnables = new HashMap<>();
    private final Map<Byte, Integer> modifierStates = new HashMap<>();
    private final Map<Byte, Integer> modifierKeyCodes = new HashMap<>();
    private final Map<Byte, TextView> modifierViews = new HashMap<>();
    private final List<TextView> keyViews = new ArrayList<>();

    public FloatingKeyboardOverlay(Context context, FrameLayout parentContainer, KeySender keySender) {
        this.context = context;
        this.parentContainer = parentContainer;
        this.keySender = keySender;
        this.prefs = PreferenceManager.getDefaultSharedPreferences(context);

        this.opacityPercent = clampInt(prefs.getInt(PREF_OSK_OPACITY, DEFAULT_OPACITY), MIN_OPACITY, MAX_OPACITY);
        this.scale = clampFloat(prefs.getFloat(PREF_OSK_SCALE, DEFAULT_SCALE), MIN_SCALE, MAX_SCALE);
        this.posX = prefs.getFloat(PREF_OSK_POS_X, -1f);
        this.posY = prefs.getFloat(PREF_OSK_POS_Y, -1f);

        modifierStates.put(KeyboardPacket.MODIFIER_SHIFT, MOD_STATE_OFF);
        modifierStates.put(KeyboardPacket.MODIFIER_CTRL, MOD_STATE_OFF);
        modifierStates.put(KeyboardPacket.MODIFIER_ALT, MOD_STATE_OFF);
        modifierStates.put(KeyboardPacket.MODIFIER_META, MOD_STATE_OFF);

        modifierKeyCodes.put(KeyboardPacket.MODIFIER_SHIFT, KeyEvent.KEYCODE_SHIFT_LEFT);
        modifierKeyCodes.put(KeyboardPacket.MODIFIER_CTRL, KeyEvent.KEYCODE_CTRL_LEFT);
        modifierKeyCodes.put(KeyboardPacket.MODIFIER_ALT, KeyEvent.KEYCODE_ALT_LEFT);
        modifierKeyCodes.put(KeyboardPacket.MODIFIER_META, KeyEvent.KEYCODE_META_LEFT);

        // 1. Edge handle (24dp wide, 48dp tall, left edge)
        edgeHandle = buildEdgeHandle();
        FrameLayout.LayoutParams handleLp = new FrameLayout.LayoutParams(dp(24), dp(48));
        handleLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        parentContainer.addView(edgeHandle, handleLp);

        // 2. Floating keyboard panel
        panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setVisibility(View.GONE);
        panel.setClickable(true);
        panel.setFocusable(false);

        // Header bar (drag grip + opacity slider + layer toggle + close)
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(4), dp(4), dp(4));

        ImageView dragIcon = new ImageView(context);
        dragIcon.setImageResource(R.drawable.ic_m3_drag_indicator);
        LinearLayout.LayoutParams dragIconLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        header.addView(dragIcon, dragIconLp);

        TextView titleView = new TextView(context);
        titleView.setText(R.string.osk_title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(resolveColor(com.google.android.material.R.attr.colorOnSurfaceVariant));
        titleView.setPadding(dp(4), 0, dp(8), 0);
        header.addView(titleView);

        // Drag listener on grip + title
        LinearLayout dragGrip = new LinearLayout(context);
        dragGrip.setOrientation(LinearLayout.HORIZONTAL);
        dragGrip.setGravity(Gravity.CENTER_VERTICAL);
        dragGrip.setMinimumHeight(dp(48));
        // Move dragIcon + titleView into dragGrip
        header.removeAllViews();
        dragGrip.addView(dragIcon, dragIconLp);
        dragGrip.addView(titleView);
        setupDragGrip(dragGrip);
        header.addView(dragGrip, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        opacityLabel = new TextView(context);
        opacityLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        opacityLabel.setTypeface(Typeface.MONOSPACE);
        opacityLabel.setTextColor(resolveColor(com.google.android.material.R.attr.colorOnSurfaceVariant));
        opacityLabel.setText(opacityPercent + "%");
        header.addView(opacityLabel);

        opacitySeekBar = new SeekBar(context);
        opacitySeekBar.setMax(MAX_OPACITY - MIN_OPACITY);
        opacitySeekBar.setProgress(opacityPercent - MIN_OPACITY);
        opacitySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                opacityPercent = MIN_OPACITY + progress;
                opacityLabel.setText(opacityPercent + "%");
                applyOpacity();
                if (fromUser) {
                    prefs.edit().putInt(PREF_OSK_OPACITY, opacityPercent).apply();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(dp(96), ViewGroup.LayoutParams.WRAP_CONTENT);
        seekLp.setMarginEnd(dp(4));
        header.addView(opacitySeekBar, seekLp);

        layerToggleBtn = new TextView(context);
        layerToggleBtn.setText(R.string.osk_layer_fn);
        layerToggleBtn.setGravity(Gravity.CENTER);
        layerToggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        layerToggleBtn.setTypeface(Typeface.DEFAULT_BOLD);
        layerToggleBtn.setMinimumWidth(dp(48));
        layerToggleBtn.setMinimumHeight(dp(48));
        layerToggleBtn.setPadding(dp(8), 0, dp(8), 0);
        layerToggleBtn.setTextColor(resolveColor(com.google.android.material.R.attr.colorOnSecondaryContainer));
        layerToggleBtn.setBackground(makeRoundedBg(
                resolveColor(com.google.android.material.R.attr.colorSecondaryContainer), dp(8), 0, 0));
        layerToggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                releaseAllKeys();
                isFnLayer = !isFnLayer;
                layerToggleBtn.setText(isFnLayer ? R.string.osk_layer_abc : R.string.osk_layer_fn);
                rebuildKeyRows();
            }
        });
        LinearLayout.LayoutParams layerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        layerLp.setMarginEnd(dp(4));
        header.addView(layerToggleBtn, layerLp);

        ImageButton closeBtn = new ImageButton(context);
        closeBtn.setImageResource(R.drawable.ic_m3_close);
        closeBtn.setContentDescription(context.getString(R.string.osk_close_desc));
        closeBtn.setBackgroundColor(Color.TRANSPARENT);
        closeBtn.setMinimumWidth(dp(48));
        closeBtn.setMinimumHeight(dp(48));
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setOpen(false);
            }
        });
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));

        panel.addView(header);

        rowsContainer = new LinearLayout(context);
        rowsContainer.setOrientation(LinearLayout.VERTICAL);
        rowsContainer.setPadding(dp(6), 0, dp(6), dp(2));
        panel.addView(rowsContainer);

        // Bottom resize grip row
        FrameLayout footerRow = new FrameLayout(context);
        ImageView resizeGrip = new ImageView(context);
        resizeGrip.setImageResource(R.drawable.ic_m3_resize);
        resizeGrip.setContentDescription(context.getString(R.string.osk_resize_desc));
        resizeGrip.setPadding(dp(12), dp(6), dp(6), dp(6));
        FrameLayout.LayoutParams gripLp = new FrameLayout.LayoutParams(dp(48), dp(32), Gravity.END | Gravity.BOTTOM);
        footerRow.addView(resizeGrip, gripLp);
        setupResizeGrip(resizeGrip);
        panel.addView(footerRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int baseWidth = computePanelWidth();
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(baseWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        panel.setLayoutParams(panelLp);
        parentContainer.addView(panel);

        rebuildKeyRows();
        applyOpacity();

        parentContainer.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (panel.getWidth() > 0 && panel.getHeight() > 0) {
                    applyInitialOrClampedPosition();
                }
            }
        });
    }

    private View buildEdgeHandle() {
        FrameLayout handle = new FrameLayout(context);
        int bgColor = ColorUtils.setAlphaComponent(
                resolveColor(com.google.android.material.R.attr.colorSurfaceContainerHigh), 220);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        float r = dp(12);
        gd.setCornerRadii(new float[]{0, 0, r, r, r, r, 0, 0});
        handle.setBackground(gd);

        View pill = new View(context);
        pill.setBackground(makeRoundedBg(resolveColor(androidx.appcompat.R.attr.colorPrimary), dp(4), 0, 0));
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(dp(4), dp(24), Gravity.CENTER);
        handle.addView(pill, pillLp);
        handle.setContentDescription(context.getString(R.string.osk_handle_desc));

        handle.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                ViewCompat.setSystemGestureExclusionRects(
                        v, Collections.singletonList(new Rect(0, 0, v.getWidth(), v.getHeight())));
            }
        });

        handle.setOnTouchListener(new View.OnTouchListener() {
            private float downX;
            private boolean swiped;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getRawX();
                        swiped = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (!swiped && (event.getRawX() - downX) > dp(16)) {
                            swiped = true;
                            setOpen(true);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!swiped) {
                            setOpen(!isOpen);
                        }
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        return true;
                }
                return false;
            }
        });
        return handle;
    }

    public void setOpen(boolean open) {
        if (this.isOpen == open) {
            return;
        }
        this.isOpen = open;
        if (open) {
            panel.setAlpha(0f);
            panel.setTranslationX(-dp(24));
            panel.setVisibility(View.VISIBLE);
            panel.post(new Runnable() {
                @Override
                public void run() {
                    applyInitialOrClampedPosition();
                    panel.animate().alpha(1f).translationX(0f).setDuration(180).start();
                }
            });
        } else {
            releaseAllKeys();
            panel.animate().alpha(0f).translationX(-dp(24)).setDuration(150).withEndAction(new Runnable() {
                @Override
                public void run() {
                    panel.setVisibility(View.GONE);
                    panel.setTranslationX(0f);
                }
            }).start();
        }
    }

    public void hideOnStreamEnd() {
        releaseAllKeys();
        isOpen = false;
        panel.setVisibility(View.GONE);
    }

    public void releaseAllKeys() {
        for (Runnable r : repeatRunnables.values()) {
            handler.removeCallbacks(r);
        }
        repeatRunnables.clear();

        if (!pressedKeys.isEmpty()) {
            List<Integer> copy = new ArrayList<>(pressedKeys);
            pressedKeys.clear();
            for (int code : copy) {
                keySender.sendKey(code, false, (byte) 0);
            }
        }

        for (Map.Entry<Byte, Integer> entry : modifierStates.entrySet()) {
            if (entry.getValue() != MOD_STATE_OFF) {
                byte modBit = entry.getKey();
                entry.setValue(MOD_STATE_OFF);
                Integer modKeyCode = modifierKeyCodes.get(modBit);
                if (modKeyCode != null) {
                    keySender.sendKey(modKeyCode, false, (byte) 0);
                }
                updateModifierVisual(modBit);
            }
        }
    }

    private void setupDragGrip(View grip) {
        grip.setOnTouchListener(new View.OnTouchListener() {
            private float startRawX, startRawY, startX, startY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startRawX = event.getRawX();
                        startRawY = event.getRawY();
                        startX = panel.getX();
                        startY = panel.getY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float newX = startX + (event.getRawX() - startRawX);
                        float newY = startY + (event.getRawY() - startRawY);
                        clampAndSetPosition(newX, newY);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        prefs.edit()
                                .putFloat(PREF_OSK_POS_X, panel.getX())
                                .putFloat(PREF_OSK_POS_Y, panel.getY())
                                .apply();
                        return true;
                }
                return false;
            }
        });
    }

    private void setupResizeGrip(View grip) {
        grip.setOnTouchListener(new View.OnTouchListener() {
            private float startRawX, startScale;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startRawX = event.getRawX();
                        startScale = scale;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - startRawX;
                        float newScale = clampFloat(startScale + (dx / dp(320)), MIN_SCALE, MAX_SCALE);
                        if (Math.abs(newScale - scale) > 0.01f) {
                            scale = newScale;
                            ViewGroup.LayoutParams lp = panel.getLayoutParams();
                            lp.width = computePanelWidth();
                            panel.setLayoutParams(lp);
                            rebuildKeyRows();
                            clampAndSetPosition(panel.getX(), panel.getY());
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        prefs.edit().putFloat(PREF_OSK_SCALE, scale).apply();
                        return true;
                }
                return false;
            }
        });
    }

    private int computePanelWidth() {
        int parentW = parentContainer.getWidth();
        int base = dp(Math.round(520 * scale));
        if (parentW > 0) {
            int maxAllowed = Math.max(dp(300), parentW - dp(32));
            return Math.min(base, maxAllowed);
        }
        return base;
    }

    private void applyInitialOrClampedPosition() {
        int pw = parentContainer.getWidth();
        int ph = parentContainer.getHeight();
        int w = panel.getWidth();
        int h = panel.getHeight();
        if (pw <= 0 || ph <= 0 || w <= 0 || h <= 0) {
            return;
        }
        float x = posX >= 0 ? posX : (pw - w) / 2f;
        float y = posY >= 0 ? posY : (ph - h - dp(16));
        clampAndSetPosition(x, y);
    }

    private void clampAndSetPosition(float x, float y) {
        int pw = parentContainer.getWidth();
        int ph = parentContainer.getHeight();
        int w = panel.getWidth();
        int h = panel.getHeight();
        if (pw > w) {
            x = clampFloat(x, dp(4), pw - w - dp(4));
        } else {
            x = 0f;
        }
        if (ph > h) {
            y = clampFloat(y, dp(4), ph - h - dp(4));
        } else {
            y = 0f;
        }
        panel.setX(x);
        panel.setY(y);
        posX = x;
        posY = y;
    }

    private void applyOpacity() {
        int alpha255 = Math.round((opacityPercent / 100f) * 255f);
        int bgColor = ColorUtils.setAlphaComponent(
                resolveColor(com.google.android.material.R.attr.colorSurfaceContainerHigh), alpha255);
        int strokeColor = ColorUtils.setAlphaComponent(
                resolveColor(com.google.android.material.R.attr.colorOutlineVariant), Math.max(80, alpha255));
        panel.setBackground(makeRoundedBg(bgColor, dp(16), dp(1), strokeColor));

        float labelAlpha = Math.max(0.65f, opacityPercent / 100f);
        for (TextView kv : keyViews) {
            kv.setAlpha(labelAlpha);
        }
    }

    private void rebuildKeyRows() {
        rowsContainer.removeAllViews();
        keyViews.clear();
        modifierViews.clear();

        List<KeySpec[]> rows = isFnLayer ? buildFnLayerRows() : buildMainLayerRows();
        int keyHeight = Math.max(dp(40), Math.round(dp(48) * scale));

        for (KeySpec[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(context);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setPadding(0, dp(2), 0, dp(2));

            for (KeySpec spec : row) {
                TextView btn = createKeyButton(spec, keyHeight);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, keyHeight, spec.weight);
                lp.setMargins(dp(2), 0, dp(2), 0);
                rowLayout.addView(btn, lp);
                keyViews.add(btn);
            }
            rowsContainer.addView(rowLayout);
        }

        for (Byte modBit : modifierStates.keySet()) {
            updateModifierVisual(modBit);
        }
        applyOpacity();
    }

    private TextView createKeyButton(final KeySpec spec, int keyHeight) {
        final TextView btn = new TextView(context);
        btn.setText(spec.label);
        btn.setGravity(Gravity.CENTER);
        btn.setMinHeight(keyHeight);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, spec.label.length() > 2 ? 11 : 14);
        btn.setTypeface(Typeface.MONOSPACE);
        btn.setTextColor(resolveColor(com.google.android.material.R.attr.colorOnSurface));
        btn.setBackground(makeRoundedBg(
                resolveColor(com.google.android.material.R.attr.colorSurfaceContainerHighest), dp(8), 0, 0));

        if (spec.isModifier) {
            modifierViews.put(spec.modifierBit, btn);
            btn.setOnTouchListener(new View.OnTouchListener() {
                private boolean longPressed;
                private final Runnable longPressRunnable = new Runnable() {
                    @Override
                    public void run() {
                        longPressed = true;
                        setModifierState(spec.modifierBit, MOD_STATE_LOCKED);
                    }
                };

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            longPressed = false;
                            handler.postDelayed(longPressRunnable, LONG_PRESS_LOCK_MS);
                            return true;
                        case MotionEvent.ACTION_UP:
                            handler.removeCallbacks(longPressRunnable);
                            if (!longPressed) {
                                int current = modifierStates.get(spec.modifierBit);
                                int next = (current == MOD_STATE_OFF) ? MOD_STATE_ONE_SHOT : MOD_STATE_OFF;
                                setModifierState(spec.modifierBit, next);
                            }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            handler.removeCallbacks(longPressRunnable);
                            return true;
                    }
                    return false;
                }
            });
        } else {
            btn.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            pressKey(spec, btn);
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            releaseKey(spec, btn);
                            return true;
                    }
                    return false;
                }
            });
        }
        return btn;
    }

    private void pressKey(final KeySpec spec, TextView btn) {
        btn.setBackground(makeRoundedBg(
                resolveColor(com.google.android.material.R.attr.colorPrimaryContainer), dp(8), 0, 0));
        final byte mods = getEffectiveModifiers(spec);
        pressedKeys.add(spec.keyCode);
        keySender.sendKey(spec.keyCode, true, mods);

        Runnable existing = repeatRunnables.remove(spec.keyCode);
        if (existing != null) {
            handler.removeCallbacks(existing);
        }
        Runnable repeatTask = new Runnable() {
            @Override
            public void run() {
                if (pressedKeys.contains(spec.keyCode)) {
                    byte currentMods = getEffectiveModifiers(spec);
                    keySender.sendKey(spec.keyCode, false, currentMods);
                    keySender.sendKey(spec.keyCode, true, currentMods);
                    handler.postDelayed(this, REPEAT_INTERVAL_MS);
                }
            }
        };
        repeatRunnables.put(spec.keyCode, repeatTask);
        handler.postDelayed(repeatTask, REPEAT_INITIAL_DELAY_MS);
    }

    private void releaseKey(KeySpec spec, TextView btn) {
        Runnable repeatTask = repeatRunnables.remove(spec.keyCode);
        if (repeatTask != null) {
            handler.removeCallbacks(repeatTask);
        }
        if (pressedKeys.remove(spec.keyCode)) {
            byte mods = getEffectiveModifiers(spec);
            keySender.sendKey(spec.keyCode, false, mods);
            clearOneShotModifiers();
        }
        btn.setBackground(makeRoundedBg(
                resolveColor(com.google.android.material.R.attr.colorSurfaceContainerHighest), dp(8), 0, 0));
    }

    private byte getEffectiveModifiers(KeySpec spec) {
        byte mods = spec.needsShift ? KeyboardPacket.MODIFIER_SHIFT : 0;
        for (Map.Entry<Byte, Integer> e : modifierStates.entrySet()) {
            if (e.getValue() != MOD_STATE_OFF) {
                mods |= e.getKey();
            }
        }
        return mods;
    }

    private void setModifierState(byte modBit, int newState) {
        int prev = modifierStates.get(modBit);
        if (prev == newState) {
            return;
        }
        modifierStates.put(modBit, newState);
        Integer modKeyCode = modifierKeyCodes.get(modBit);
        if (modKeyCode != null) {
            if (prev == MOD_STATE_OFF && newState != MOD_STATE_OFF) {
                keySender.sendKey(modKeyCode, true, (byte) 0);
            } else if (prev != MOD_STATE_OFF && newState == MOD_STATE_OFF) {
                keySender.sendKey(modKeyCode, false, (byte) 0);
            }
        }
        updateModifierVisual(modBit);
    }

    private void clearOneShotModifiers() {
        for (Map.Entry<Byte, Integer> entry : modifierStates.entrySet()) {
            if (entry.getValue() == MOD_STATE_ONE_SHOT) {
                byte modBit = entry.getKey();
                entry.setValue(MOD_STATE_OFF);
                Integer modKeyCode = modifierKeyCodes.get(modBit);
                if (modKeyCode != null) {
                    keySender.sendKey(modKeyCode, false, (byte) 0);
                }
                updateModifierVisual(modBit);
            }
        }
    }

    private void updateModifierVisual(byte modBit) {
        TextView view = modifierViews.get(modBit);
        if (view == null) {
            return;
        }
        int state = modifierStates.get(modBit);
        if (state == MOD_STATE_LOCKED) {
            view.setBackground(makeRoundedBg(resolveColor(androidx.appcompat.R.attr.colorPrimary), dp(8), 0, 0));
            view.setTextColor(resolveColor(com.google.android.material.R.attr.colorOnPrimary));
        } else if (state == MOD_STATE_ONE_SHOT) {
            view.setBackground(makeRoundedBg(resolveColor(com.google.android.material.R.attr.colorSecondaryContainer), dp(8), 0, 0));
            view.setTextColor(resolveColor(com.google.android.material.R.attr.colorOnSecondaryContainer));
        } else {
            view.setBackground(makeRoundedBg(resolveColor(com.google.android.material.R.attr.colorSurfaceContainerHighest), dp(8), 0, 0));
            view.setTextColor(resolveColor(com.google.android.material.R.attr.colorOnSurface));
        }
    }

    private List<KeySpec[]> buildMainLayerRows() {
        List<KeySpec[]> rows = new ArrayList<>();
        rows.add(new KeySpec[]{
                new KeySpec("Esc", KeyEvent.KEYCODE_ESCAPE, 1.2f),
                new KeySpec("1", KeyEvent.KEYCODE_1, 1f),
                new KeySpec("2", KeyEvent.KEYCODE_2, 1f),
                new KeySpec("3", KeyEvent.KEYCODE_3, 1f),
                new KeySpec("4", KeyEvent.KEYCODE_4, 1f),
                new KeySpec("5", KeyEvent.KEYCODE_5, 1f),
                new KeySpec("6", KeyEvent.KEYCODE_6, 1f),
                new KeySpec("7", KeyEvent.KEYCODE_7, 1f),
                new KeySpec("8", KeyEvent.KEYCODE_8, 1f),
                new KeySpec("9", KeyEvent.KEYCODE_9, 1f),
                new KeySpec("0", KeyEvent.KEYCODE_0, 1f),
                new KeySpec("Bksp", KeyEvent.KEYCODE_DEL, 1.4f),
        });
        rows.add(new KeySpec[]{
                new KeySpec("Tab", KeyEvent.KEYCODE_TAB, 1.3f),
                new KeySpec("Q", KeyEvent.KEYCODE_Q, 1f),
                new KeySpec("W", KeyEvent.KEYCODE_W, 1f),
                new KeySpec("E", KeyEvent.KEYCODE_E, 1f),
                new KeySpec("R", KeyEvent.KEYCODE_R, 1f),
                new KeySpec("T", KeyEvent.KEYCODE_T, 1f),
                new KeySpec("Y", KeyEvent.KEYCODE_Y, 1f),
                new KeySpec("U", KeyEvent.KEYCODE_U, 1f),
                new KeySpec("I", KeyEvent.KEYCODE_I, 1f),
                new KeySpec("O", KeyEvent.KEYCODE_O, 1f),
                new KeySpec("P", KeyEvent.KEYCODE_P, 1f),
        });
        rows.add(new KeySpec[]{
                new KeySpec("A", KeyEvent.KEYCODE_A, 1f),
                new KeySpec("S", KeyEvent.KEYCODE_S, 1f),
                new KeySpec("D", KeyEvent.KEYCODE_D, 1f),
                new KeySpec("F", KeyEvent.KEYCODE_F, 1f),
                new KeySpec("G", KeyEvent.KEYCODE_G, 1f),
                new KeySpec("H", KeyEvent.KEYCODE_H, 1f),
                new KeySpec("J", KeyEvent.KEYCODE_J, 1f),
                new KeySpec("K", KeyEvent.KEYCODE_K, 1f),
                new KeySpec("L", KeyEvent.KEYCODE_L, 1f),
                new KeySpec(";", KeyEvent.KEYCODE_SEMICOLON, 1f),
                new KeySpec("'", KeyEvent.KEYCODE_APOSTROPHE, 1f),
                new KeySpec("Enter", KeyEvent.KEYCODE_ENTER, 1.6f),
        });
        rows.add(new KeySpec[]{
                new KeySpec("Shift", KeyEvent.KEYCODE_SHIFT_LEFT, 1.5f, true, KeyboardPacket.MODIFIER_SHIFT, false),
                new KeySpec("Z", KeyEvent.KEYCODE_Z, 1f),
                new KeySpec("X", KeyEvent.KEYCODE_X, 1f),
                new KeySpec("C", KeyEvent.KEYCODE_C, 1f),
                new KeySpec("V", KeyEvent.KEYCODE_V, 1f),
                new KeySpec("B", KeyEvent.KEYCODE_B, 1f),
                new KeySpec("N", KeyEvent.KEYCODE_N, 1f),
                new KeySpec("M", KeyEvent.KEYCODE_M, 1f),
                new KeySpec(",", KeyEvent.KEYCODE_COMMA, 1f),
                new KeySpec(".", KeyEvent.KEYCODE_PERIOD, 1f),
                new KeySpec("/", KeyEvent.KEYCODE_SLASH, 1f),
                new KeySpec("↑", KeyEvent.KEYCODE_DPAD_UP, 1f),
        });
        rows.add(new KeySpec[]{
                new KeySpec("Ctrl", KeyEvent.KEYCODE_CTRL_LEFT, 1.2f, true, KeyboardPacket.MODIFIER_CTRL, false),
                new KeySpec("Win", KeyEvent.KEYCODE_META_LEFT, 1.2f, true, KeyboardPacket.MODIFIER_META, false),
                new KeySpec("Alt", KeyEvent.KEYCODE_ALT_LEFT, 1.2f, true, KeyboardPacket.MODIFIER_ALT, false),
                new KeySpec("Space", KeyEvent.KEYCODE_SPACE, 4.4f),
                new KeySpec("←", KeyEvent.KEYCODE_DPAD_LEFT, 1f),
                new KeySpec("↓", KeyEvent.KEYCODE_DPAD_DOWN, 1f),
                new KeySpec("→", KeyEvent.KEYCODE_DPAD_RIGHT, 1f),
        });
        return rows;
    }

    private List<KeySpec[]> buildFnLayerRows() {
        List<KeySpec[]> rows = new ArrayList<>();
        rows.add(new KeySpec[]{
                new KeySpec("Esc", KeyEvent.KEYCODE_ESCAPE, 1.2f),
                new KeySpec("F1", KeyEvent.KEYCODE_F1, 1f),
                new KeySpec("F2", KeyEvent.KEYCODE_F2, 1f),
                new KeySpec("F3", KeyEvent.KEYCODE_F3, 1f),
                new KeySpec("F4", KeyEvent.KEYCODE_F4, 1f),
                new KeySpec("F5", KeyEvent.KEYCODE_F5, 1f),
                new KeySpec("F6", KeyEvent.KEYCODE_F6, 1f),
                new KeySpec("F7", KeyEvent.KEYCODE_F7, 1f),
                new KeySpec("F8", KeyEvent.KEYCODE_F8, 1f),
                new KeySpec("F9", KeyEvent.KEYCODE_F9, 1f),
                new KeySpec("F10", KeyEvent.KEYCODE_F10, 1f),
                new KeySpec("Bksp", KeyEvent.KEYCODE_DEL, 1.4f),
        });
        rows.add(new KeySpec[]{
                new KeySpec("F11", KeyEvent.KEYCODE_F11, 1.1f),
                new KeySpec("F12", KeyEvent.KEYCODE_F12, 1.1f),
                new KeySpec("~", KeyEvent.KEYCODE_GRAVE, 1f, true),
                new KeySpec("!", KeyEvent.KEYCODE_1, 1f, true),
                new KeySpec("@", KeyEvent.KEYCODE_2, 1f, true),
                new KeySpec("#", KeyEvent.KEYCODE_3, 1f, true),
                new KeySpec("$", KeyEvent.KEYCODE_4, 1f, true),
                new KeySpec("%", KeyEvent.KEYCODE_5, 1f, true),
                new KeySpec("^", KeyEvent.KEYCODE_6, 1f, true),
                new KeySpec("&", KeyEvent.KEYCODE_7, 1f, true),
                new KeySpec("*", KeyEvent.KEYCODE_8, 1f, true),
        });
        rows.add(new KeySpec[]{
                new KeySpec("(", KeyEvent.KEYCODE_9, 1f, true),
                new KeySpec(")", KeyEvent.KEYCODE_0, 1f, true),
                new KeySpec("_", KeyEvent.KEYCODE_MINUS, 1f, true),
                new KeySpec("+", KeyEvent.KEYCODE_EQUALS, 1f, true),
                new KeySpec("{", KeyEvent.KEYCODE_LEFT_BRACKET, 1f, true),
                new KeySpec("}", KeyEvent.KEYCODE_RIGHT_BRACKET, 1f, true),
                new KeySpec("|", KeyEvent.KEYCODE_BACKSLASH, 1f, true),
                new KeySpec(":", KeyEvent.KEYCODE_SEMICOLON, 1f, true),
                new KeySpec("\"", KeyEvent.KEYCODE_APOSTROPHE, 1f, true),
                new KeySpec("Enter", KeyEvent.KEYCODE_ENTER, 1.6f),
        });
        rows.add(new KeySpec[]{
                new KeySpec("Shift", KeyEvent.KEYCODE_SHIFT_LEFT, 1.5f, true, KeyboardPacket.MODIFIER_SHIFT, false),
                new KeySpec("-", KeyEvent.KEYCODE_MINUS, 1f),
                new KeySpec("=", KeyEvent.KEYCODE_EQUALS, 1f),
                new KeySpec("[", KeyEvent.KEYCODE_LEFT_BRACKET, 1f),
                new KeySpec("]", KeyEvent.KEYCODE_RIGHT_BRACKET, 1f),
                new KeySpec("\\", KeyEvent.KEYCODE_BACKSLASH, 1f),
                new KeySpec("<", KeyEvent.KEYCODE_COMMA, 1f, true),
                new KeySpec(">", KeyEvent.KEYCODE_PERIOD, 1f, true),
                new KeySpec("?", KeyEvent.KEYCODE_SLASH, 1f, true),
                new KeySpec("`", KeyEvent.KEYCODE_GRAVE, 1f),
                new KeySpec("↑", KeyEvent.KEYCODE_DPAD_UP, 1f),
        });
        rows.add(new KeySpec[]{
                new KeySpec("Ctrl", KeyEvent.KEYCODE_CTRL_LEFT, 1.2f, true, KeyboardPacket.MODIFIER_CTRL, false),
                new KeySpec("Win", KeyEvent.KEYCODE_META_LEFT, 1.2f, true, KeyboardPacket.MODIFIER_META, false),
                new KeySpec("Alt", KeyEvent.KEYCODE_ALT_LEFT, 1.2f, true, KeyboardPacket.MODIFIER_ALT, false),
                new KeySpec("Space", KeyEvent.KEYCODE_SPACE, 4.4f),
                new KeySpec("←", KeyEvent.KEYCODE_DPAD_LEFT, 1f),
                new KeySpec("↓", KeyEvent.KEYCODE_DPAD_DOWN, 1f),
                new KeySpec("→", KeyEvent.KEYCODE_DPAD_RIGHT, 1f),
        });
        return rows;
    }

    private GradientDrawable makeRoundedBg(int fillColor, float radiusPx, int strokePx, int strokeColor) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(radiusPx);
        if (strokePx > 0) {
            gd.setStroke(strokePx, strokeColor);
        }
        return gd;
    }

    private int resolveColor(int attr) {
        TypedValue tv = new TypedValue();
        context.getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }

    private int dp(int val) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, val, context.getResources().getDisplayMetrics()));
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float clampFloat(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
