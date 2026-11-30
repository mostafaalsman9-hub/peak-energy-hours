package com.mano.peak;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#07130F"), CARD = Color.parseColor("#102A22"), AMB = Color.parseColor("#FBBF24"),
            TXT = Color.parseColor("#ECFDF5"), SUB = Color.parseColor("#8FB5A8"), GRN = Color.parseColor("#34D399");
    SharedPreferences sp; JSONArray log; LinearLayout body; String tag = "عمل";
    static final String[] FACES = {"😴", "😕", "😐", "🙂", "🔥"};
    static final String[] TAGS = {"عمل", "دراسة", "برمجة", "رياضة"};

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t;
    }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    class Bars extends View {
        double[] avg = new double[24]; int[] cnt = new int[24]; Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Bars(android.content.Context c) { super(c); }
        @Override protected void onMeasure(int w, int h) { setMeasuredDimension(MeasureSpec.getSize(w), dp(170)); }
        @Override protected void onDraw(Canvas c) {
            int W = getWidth(), H = getHeight() - dp(22); float bw = W / 24f;
            p.setTextAlign(Paint.Align.CENTER); p.setTextSize(dp(9));
            for (int h = 0; h < 24; h++) {
                float x = h * bw;
                if (cnt[h] > 0) {
                    float bh = (float) (avg[h] / 5.0 * H);
                    p.setColor(avg[h] >= 3.8 ? GRN : avg[h] >= 2.8 ? AMB : Color.parseColor("#F87171"));
                    c.drawRoundRect(x + bw * 0.15f, H - bh, x + bw * 0.85f, H, dp(3), dp(3), p);
                } else { p.setColor(Color.parseColor("#17382E")); c.drawRect(x + bw * 0.15f, H - dp(3), x + bw * 0.85f, H, p); }
                if (h % 3 == 0) { p.setColor(SUB); c.drawText(String.valueOf(h), x + bw / 2, getHeight() - dp(4), p); }
            }
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { log = new JSONArray(sp.getString("log", "[]")); } catch (Exception e) { log = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(16), dp(40), dp(16), dp(40));
        sv.addView(body); setContentView(sv); render();
    }

    void render() {
        body.removeAllViews();
        body.addView(tv("⚡ ذروتي", 30, AMB, true));
        body.addView(tv("اعرف ساعات طاقتك الحقيقية وحط شغلك الصعب فيها", 14, SUB, false));
        LinearLayout in = new LinearLayout(this); in.setOrientation(LinearLayout.VERTICAL); in.setPadding(dp(14), dp(14), dp(14), dp(14)); in.setBackground(bg(CARD, 20));
        in.addView(tv("طاقتك دلوقتي عاملة إزاي؟", 16, TXT, true));
        LinearLayout tags = new LinearLayout(this);
        for (String t : TAGS) {
            TextView c = tv(t, 13, t.equals(tag) ? Color.BLACK : TXT, true); c.setPadding(dp(14), dp(6), dp(14), dp(6)); c.setGravity(Gravity.CENTER);
            c.setBackground(bg(t.equals(tag) ? AMB : Color.parseColor("#1B4034"), 16)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(8));
            c.setOnClickListener(v -> { tag = t; render(); }); tags.addView(c, p);
        }
        in.addView(tags, lp(8));
        LinearLayout faces = new LinearLayout(this); faces.setWeightSum(5);
        for (int i = 0; i < 5; i++) {
            final int lv = i + 1; TextView f = tv(FACES[i] + "\n" + lv, 22, TXT, false); f.setGravity(Gravity.CENTER); f.setPadding(0, dp(10), 0, dp(10));
            f.setBackground(bg(Color.parseColor("#1B4034"), 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0);
            f.setOnClickListener(v -> add(lv)); faces.addView(f, p);
        }
        in.addView(faces, lp(10)); body.addView(in, lp(16));

        Bars bars = new Bars(this); int n = log.length(); double[] s = new double[24]; int[] c = new int[24];
        for (int i = 0; i < n; i++) { JSONArray e = log.optJSONArray(i); int h = e.optInt(1); s[h] += e.optInt(0); c[h]++; }
        for (int h = 0; h < 24; h++) { bars.cnt[h] = c[h]; bars.avg[h] = c[h] > 0 ? s[h] / c[h] : 0; }
        LinearLayout ch = new LinearLayout(this); ch.setOrientation(LinearLayout.VERTICAL); ch.setPadding(dp(14), dp(14), dp(14), dp(10)); ch.setBackground(bg(CARD, 20));
        ch.addView(tv("📊 متوسط طاقتك على مدار اليوم (الساعة)", 14, TXT, true)); ch.addView(bars, lp(10)); body.addView(ch, lp(14));

        LinearLayout rec = new LinearLayout(this); rec.setOrientation(LinearLayout.VERTICAL); rec.setPadding(dp(14), dp(14), dp(14), dp(14)); rec.setBackground(bg(Color.parseColor("#14463A"), 20));
        int best = -1, low = -1; double bs = -1, ls = 9;
        for (int h = 0; h < 24; h++) if (c[h] >= 2) { double a = s[h] / c[h]; if (a > bs) { bs = a; best = h; } if (a < ls) { ls = a; low = h; } }
        if (best < 0) rec.addView(tv("سجّل طاقتك كذا مرة في أوقات مختلفة. التحليل يظهر بعد ساعتين مسجلتين على الأقل في نفس الساعة.", 14, TXT, false));
        else {
            rec.addView(tv("🏆 ذروتك: " + hr(best) + " (متوسط " + String.format(Locale.US, "%.1f", bs) + " من 5)", 16, GRN, true));
            rec.addView(tv("خلي أصعب مهمة (برمجة، مذاكرة، قرار مهم) في الوقت ده.", 14, TXT, false), lp(4));
            if (low != best) rec.addView(tv("🔋 أقل طاقة: " + hr(low) + ". استخدمه في شغل خفيف أو راحة.", 14, SUB, false), lp(6));
        }
        body.addView(rec, lp(14));
        body.addView(tv("🗂️ إجمالي التسجيلات: " + n, 13, SUB, false), lp(12));
        TextView clr = tv("حذف كل البيانات", 13, Color.parseColor("#F87171"), false); clr.setPadding(0, dp(10), 0, dp(10));
        clr.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("تحذف كل التسجيلات؟").setPositiveButton("حذف", (d, w) -> { log = new JSONArray(); save(); }).setNegativeButton("إلغاء", null).show());
        body.addView(clr);
    }

    String hr(int h) { int x = h % 12 == 0 ? 12 : h % 12; return x + (h < 12 ? " ص" : " م"); }

    void add(int lv) {
        try { JSONArray e = new JSONArray(); e.put(lv); e.put(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)); e.put(tag); e.put(System.currentTimeMillis()); log.put(e); } catch (Exception x) {}
        save(); Toast.makeText(this, "تم التسجيل " + FACES[lv - 1], Toast.LENGTH_SHORT).show();
    }
    void save() { sp.edit().putString("log", log.toString()).apply(); render(); }
}
