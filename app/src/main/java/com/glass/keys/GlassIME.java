package com.glass.keys;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.InputConnection;
import android.widget.*;
import java.util.ArrayList;
public class GlassIME extends InputMethodService {
    boolean caps = false;
    ArrayList<TextView> letters = new ArrayList<>();
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    TextView key(String label, float w, Runnable action) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(Color.WHITE);
        t.setTextSize(20);
        t.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xAAFFFFFF, 0x44FFFFFF, 0x22FFFFFF});
        g.setCornerRadius(dp(12));
        g.setStroke(dp(1), 0x88FFFFFF);
        t.setBackground(g);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), w);
        p.setMargins(dp(3), dp(4), dp(3), dp(4));
        t.setLayoutParams(p);
        t.setOnClickListener(v -> action.run());
        return t;
    }
    LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER);
        return r;
    }
    void type(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }
    @Override
    public View onCreateInputView() {
     @Override
    public View onCreateInputView() {
        letters.clear();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xEAE6FAFF, 0xEE1B2A49}));
        root.setPadding(dp(4), dp(8), dp(4), dp(12));

        for (String s : new String[]{"qwertyuiop", "asdfghjkl", "zxcvbnm"}) {
            LinearLayout r = row();
            for (char c : s.toCharArray()) {
                String ch = String.valueOf(c);
                TextView k = key(ch, 1f, () -> type(caps ? ch.toUpperCase() : ch));
                letters.add(k);
                r.addView(k);
            }
            root.addView(r);
        }

        LinearLayout b = row();
        b.addView(key("Shift", 1.5f, () -> {
            caps = !caps;
            for (TextView t : letters) {
                String x = t.getText().toString();
                t.setText(caps ? x.toUpperCase() : x.toLowerCase());
            }
        }));
        b.addView(key("space", 5f, () -> type(" ")));
        b.addView(key("Del", 1.5f, () -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        }));
        b.addView(key("Enter", 1.5f, () -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        }));
        root.addView(b);
        return root;
    }

    }
}
