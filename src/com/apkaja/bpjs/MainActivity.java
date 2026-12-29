package com.apkaja.bpjs;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Kalkulator Iuran BPJS - APK Aja (com.apkaja.bpjs)
 * Tab 1: Karyawan (PPU) - Kesehatan, JHT, JP, JKK (5 kelas), JKM.
 * Tab 2: Mandiri (PBPU) - KRIS A/B/C (eks Kelas 1/2/3).
 * Tab 3: Tabel tarif & catatan.
 * Tanpa internet, tanpa izin.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF081020;
    private static final int CARD = 0xFF122040;
    private static final int ROW_BG = 0xFF1A2D55;
    private static final int BLUE = 0xFF5B9BFF;
    private static final int GOLD = 0xFFF5CD69;
    private static final int TEXT = 0xFFF3F7FE;
    private static final int MUTED = 0xFF93AEDC;
    private static final int DARK = 0xFF06203C;
    private static final int GREEN = 0xFF6FE0A8;
    private static final int PINK = 0xFFFF9DB0;

    private static final long CAP_KES = 12000000L;
    private static final long CAP_JP = 11086300L;
    private static final double[] JKK_RATES = {0.0024, 0.0054, 0.0089, 0.0127, 0.0174};
    private static final String[] JKK_LABEL = {"0,24%", "0,54%", "0,89%", "1,27%", "1,74%"};
    private static final String[] JKK_DESC = {"Risiko sangat rendah", "Risiko rendah", "Risiko menengah", "Risiko tinggi", "Risiko sangat tinggi"};

    private static final long[] KRIS_IURAN = {150000, 100000, 42000};
    private static final String[] KRIS_NAME = {"KRIS A", "KRIS B", "KRIS C"};
    private static final String[] KRIS_OLD = {"(eks Kelas 1)", "(eks Kelas 2)", "(eks Kelas 3)"};
    private static final String[] KRIS_NOTE = {
            "Rawat inap di kelas perawatan melengkapi kelas rawat inap standar (KRIS) kelompok A. Iuran penuh Rp150.000.",
            "Rawat inap KRIS kelompok B. Iuran penuh Rp100.000.",
            "Iuran Rp42.000 = peserta membayar Rp35.000 + subsidi pemerintah Rp7.000."
    };

    private SharedPreferences prefs;
    private EditText etWage, etMembers;
    private LinearLayout resKaryawan, krisBox, resMandiri;
    private TextView[] jkkBtns = new TextView[5];
    private TextView[] krisBtns = new TextView[3];
    private TextView[] tabBtns = new TextView[3];
    private LinearLayout[] pages = new LinearLayout[3];
    private int jkkIdx = 2;
    private int krisIdx = 2;
    private int memCount = 1;

    // ---------- helpers ----------

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(CARD, 0, 22));
        c.setPadding(dp(14), dp(14), dp(14), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        c.setLayoutParams(lp);
        return c;
    }

    private TextView button(String s) {
        TextView b = label(s, DARK, 16, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(BLUE, 0, 14));
        b.setPadding(dp(8), dp(12), dp(8), dp(12));
        return b;
    }

    private EditText edit(String hint, boolean numeric) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setBackground(round(ROW_BG, 0x555B9BFF, 12));
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        e.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        return e;
    }

    static long roundR(double x) { return (long) Math.floor(x + 0.5 + 1e-9); }

    static String rp(long v) {
        String s = String.format("%,d", v).replace(',', '.');
        return "Rp" + s;
    }

    static long parseLong(String s) {
        if (s == null) return -1;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') sb.append(c);
        }
        if (sb.length() == 0 || sb.length() > 13) return -1;
        try { return Long.parseLong(sb.toString()); } catch (Exception e) { return -1; }
    }

    // ---------- lifecycle ----------

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("bpjs", MODE_PRIVATE);
        jkkIdx = prefs.getInt("jkk", 2);
        krisIdx = prefs.getInt("kris", 2);
        memCount = prefs.getInt("mem", 1);
        String savedWage = prefs.getString("wage", "");

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(28), dp(16), dp(24));
        sv.addView(root);

        root.addView(label("Kalkulator Iuran BPJS", GOLD, 23, true));
        root.addView(label("BPJS Kesehatan, JHT, JP, JKK, JKM \u2022 tarif 2026", MUTED, 12, false));

        // Tab bar
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(14);
        root.addView(tabs, tlp);
        String[] tabNames = {"Karyawan", "Mandiri", "Tarif"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView t = label(tabNames[i], TEXT, 14, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(4), dp(10), dp(4), dp(10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            lp.setMargins(dp(3), 0, dp(3), 0);
            tabs.addView(t, lp);
            tabBtns[i] = t;
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { pilihTab(idx); }
            });
        }

        // ===== Halaman 0 : Karyawan =====
        LinearLayout p0 = new LinearLayout(this);
        p0.setOrientation(LinearLayout.VERTICAL);
        pages[0] = p0;
        {
            LinearLayout c = card();
            p0.addView(c);
            c.addView(label("Upah / gaji bulanan (bruto)", GOLD, 14, true));
            etWage = edit("mis. 6000000", true);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = dp(8);
            c.addView(etWage, elp);
            etWage.setText(savedWage);

            TextView lj = label("Kelas risiko JKK (dibayar perusahaan)", GOLD, 14, true);
            LinearLayout.LayoutParams ljlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ljlp.topMargin = dp(12);
            c.addView(lj, ljlp);
            LinearLayout jrow = new LinearLayout(this);
            jrow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams jrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            jrlp.topMargin = dp(6);
            c.addView(jrow, jrlp);
            for (int i = 0; i < 5; i++) {
                final int k = i;
                TextView jb = label(JKK_LABEL[i], TEXT, 12, true);
                jb.setGravity(Gravity.CENTER);
                jb.setPadding(0, dp(9), 0, dp(9));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                lp.setMargins(dp(2), 0, dp(2), 0);
                jrow.addView(jb, lp);
                jkkBtns[i] = jb;
                jb.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        jkkIdx = k;
                        prefs.edit().putInt("jkk", jkkIdx).apply();
                        refreshJkk();
                        hitungKaryawan();
                    }
                });
            }
            TextView jdesc = label(JKK_DESC[jkkIdx] + " (" + JKK_LABEL[jkkIdx] + " dari upah)", MUTED, 12, false);
            LinearLayout.LayoutParams jdlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            jdlp.topMargin = dp(6);
            c.addView(jdesc, jdlp);
            jdesc.setTag("jdesc");
            jdesc.setId(android.R.id.text1);

            TextView btn = button("Hitung iuran");
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = dp(14);
            c.addView(btn, blp);
            btn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { hitungKaryawan(); }
            });
        }
        resKaryawan = new LinearLayout(this);
        resKaryawan.setOrientation(LinearLayout.VERTICAL);
        p0.addView(resKaryawan);

        // ===== Halaman 1 : Mandiri =====
        LinearLayout p1 = new LinearLayout(this);
        p1.setOrientation(LinearLayout.VERTICAL);
        pages[1] = p1;
        {
            LinearLayout c = card();
            p1.addView(c);
            c.addView(label("Peserta mandiri (PBPU) \u2014 mulai 1 Desember 2026 kelas rawat inap menjadi KRIS", GOLD, 14, true));
            krisBox = new LinearLayout(this);
            krisBox.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            klp.topMargin = dp(10);
            c.addView(krisBox, klp);
            for (int i = 0; i < 3; i++) {
                final int k = i;
                LinearLayout r = new LinearLayout(this);
                r.setOrientation(LinearLayout.HORIZONTAL);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(dp(12), dp(12), dp(12), dp(12));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(8);
                krisBox.addView(r, lp);
                TextView n = label(KRIS_NAME[i] + " " + KRIS_OLD[i], TEXT, 15, true);
                r.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                r.addView(label(rp(KRIS_IURAN[i]) + "/bln", GOLD, 15, true));
                krisBtns[i] = n;
                r.setTag("row" + i);
                r.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        krisIdx = k;
                        prefs.edit().putInt("kris", krisIdx).apply();
                        refreshKris();
                        hitungMandiri();
                    }
                });
            }

            TextView lm = label("Jumlah anggota keluarga yang ditanggung", GOLD, 14, true);
            LinearLayout.LayoutParams lmlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lmlp.topMargin = dp(12);
            c.addView(lm, lmlp);
            LinearLayout mrow = new LinearLayout(this);
            mrow.setOrientation(LinearLayout.HORIZONTAL);
            mrow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams mrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mrlp.topMargin = dp(8);
            c.addView(mrow, mrlp);
            TextView minus = button("\u2212");
            mrow.addView(minus, new LinearLayout.LayoutParams(dp(56), ViewGroup.LayoutParams.WRAP_CONTENT));
            etMembers = edit("1", true);
            etMembers.setText("" + memCount);
            etMembers.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams emlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            emlp.setMargins(dp(8), 0, dp(8), 0);
            mrow.addView(etMembers, emlp);
            TextView plus = button("+");
            mrow.addView(plus, new LinearLayout.LayoutParams(dp(56), ViewGroup.LayoutParams.WRAP_CONTENT));
            minus.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setMembers(memCount - 1); }
            });
            plus.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setMembers(memCount + 1); }
            });
            TextView btn = button("Hitung iuran mandiri");
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = dp(14);
            c.addView(btn, blp);
            btn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    long v2 = parseLong(etMembers.getText().toString());
                    if (v2 < 1) v2 = 1;
                    if (v2 > 20) v2 = 20;
                    memCount = (int) v2;
                    etMembers.setText("" + memCount);
                    prefs.edit().putInt("mem", memCount).apply();
                    hitungMandiri();
                }
            });
        }
        resMandiri = new LinearLayout(this);
        resMandiri.setOrientation(LinearLayout.VERTICAL);
        p1.addView(resMandiri);

        // ===== Halaman 2 : Tarif =====
        LinearLayout p2 = new LinearLayout(this);
        p2.setOrientation(LinearLayout.VERTICAL);
        pages[2] = p2;
        {
            LinearLayout c = card();
            p2.addView(c);
            c.addView(label("BPJS Kesehatan \u2014 peserta penerima upah (PPU)", GOLD, 14, true));
            addRow(c, "Iuran total", "5% dari upah");
            addRow(c, "Karyawan", "1% dari upah");
            addRow(c, "Perusahaan", "4% dari upah");
            addRow(c, "Batas upah terendah", "UMK/UMP daerah setempat");
            addRow(c, "Batas upah tertinggi", "Rp12.000.000");
        }
        {
            LinearLayout c = card();
            p2.addView(c);
            c.addView(label("BPJS Ketenagakerjaan \u2014 PPU", GOLD, 14, true));
            addRow(c, "JHT (5,7%)", "Karyawan 2% + perusahaan 3,7% \u2014 tanpa batas upah");
            addRow(c, "JP (3%)", "Karyawan 1% + perusahaan 2% \u2014 batas upah Rp11.086.300 (sejak Maret 2026)");
            addRow(c, "JKK", "0,24% / 0,54% / 0,89% / 1,27% / 1,74% \u2014 dibayar perusahaan, sesuai kelas risiko");
            addRow(c, "JKM", "0,3% dari upah \u2014 dibayar perusahaan");
        }
        {
            LinearLayout c = card();
            p2.addView(c);
            c.addView(label("Peserta mandiri (PBPU) \u2014 per orang per bulan", GOLD, 14, true));
            addRow(c, "KRIS A (eks Kelas 1)", rp(150000));
            addRow(c, "KRIS B (eks Kelas 2)", rp(100000));
            addRow(c, "KRIS C (eks Kelas 3)", rp(42000) + " = peserta Rp35.000 + subsidi pemerintah Rp7.000");
        }
        {
            LinearLayout c = card();
            p2.addView(c);
            c.addView(label("Catatan", GOLD, 14, true));
            c.addView(label("\u2022 Perpres 117/2026: mulai 1 Desember 2026 kelas rawat inap 1/2/3 berganti nama menjadi KRIS A/B/C; besaran iuran PBPU tidak berubah.\n"
                    + "\u2022 Batas upah JP berubah tiap Maret. Angka di aplikasi ini memakai batas Rp11.086.300.\n"
                    + "\u2022 Hasil hitung adalah estimasi, bukan tagihan resmi. Tidak mencakup JKP (Jaminan Kehilangan Pekerjaan), BPU (bukan penerima upah), maupun denda pelayanan rawat inap.\n"
                    + "\u2022 Untuk tagihan resmi: cek aplikasi Mobile JKN atau kantor BPJS terdekat.", TEXT, 12, false));
        }

        for (int i = 0; i < 3; i++) root.addView(pages[i]);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF4E6795, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);

        refreshJkk();
        refreshKris();
        pilihTab(prefs.getInt("tab", 0));
        if (savedWage != null && savedWage.length() > 0) hitungKaryawan();
        hitungMandiri();
    }

    private void pilihTab(int idx) {
        if (idx < 0 || idx > 2) idx = 0;
        for (int i = 0; i < 3; i++) {
            pages[i].setVisibility(i == idx ? View.VISIBLE : View.GONE);
            tabBtns[i].setBackground(round(i == idx ? BLUE : ROW_BG, 0, 12));
            tabBtns[i].setTextColor(i == idx ? DARK : MUTED);
        }
        prefs.edit().putInt("tab", idx).apply();
    }

    private void refreshJkk() {
        for (int i = 0; i < 5; i++) {
            boolean sel = i == jkkIdx;
            jkkBtns[i].setBackground(round(sel ? BLUE : ROW_BG, 0, 10));
            jkkBtns[i].setTextColor(sel ? DARK : TEXT);
        }
        TextView jd = findViewById(android.R.id.text1);
        if (jd != null) jd.setText(JKK_DESC[jkkIdx] + " (" + JKK_LABEL[jkkIdx] + " dari upah)");
    }

    private void refreshKris() {
        for (int i = 0; i < 3; i++) {
            View row = (View) krisBtns[i].getParent();
            boolean sel = i == krisIdx;
            row.setBackground(round(sel ? 0xFF1E3F7A : ROW_BG, sel ? GOLD : 0, 12));
            krisBtns[i].setTextColor(sel ? GOLD : TEXT);
        }
    }

    private void setMembers(int v) {
        if (v < 1) v = 1;
        if (v > 20) v = 20;
        memCount = v;
        etMembers.setText("" + memCount);
        prefs.edit().putInt("mem", memCount).apply();
        hitungMandiri();
    }

    private void addRow(LinearLayout parent, String k, String v) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        parent.addView(r, lp);
        r.addView(label(k, TEXT, 14, true));
        r.addView(label(v, MUTED, 12, false));
    }

    // ---------- hitung ----------

    private void resultRow(LinearLayout box, String k, String v, int color, boolean bold, boolean isTotal) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setPadding(dp(12), dp(9), dp(12), dp(9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        box.addView(r, lp);
        if (isTotal) r.setBackground(round(0xFF1E3F7A, 0, 10)); else r.setBackground(round(0xFF0D1830, 0, 10));
        r.addView(label(k, bold ? TEXT : MUTED, 13, bold), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        r.addView(label(v, color, bold ? 15 : 14, bold));
    }

    private void sectionTitle(LinearLayout c, String s) {
        c.addView(label(s, GOLD, 15, true));
    }

    private void hitungKaryawan() {
        resKaryawan.removeAllViews();
        long wage = parseLong(etWage.getText().toString());
        if (wage < 0) {
            LinearLayout c = card();
            c.addView(label("Masukkan upah bulanan berupa angka, misalnya 6000000.", MUTED, 13, false));
            resKaryawan.addView(c);
            return;
        }
        prefs.edit().putString("wage", "" + wage).apply();
        if (wage == 0) {
            LinearLayout c = card();
            c.addView(label("Upah Rp0: tidak ada iuran yang terhitung.", MUTED, 13, false));
            resKaryawan.addView(c);
            return;
        }
        long baseKes = Math.min(wage, CAP_KES);
        long baseJp = Math.min(wage, CAP_JP);

        long kesEmp = roundR(baseKes * 0.01), kesCo = roundR(baseKes * 0.04);
        long jhtEmp = roundR(wage * 0.02), jhtCo = roundR(wage * 0.037);
        long jpEmp = roundR(baseJp * 0.01), jpCo = roundR(baseJp * 0.02);
        long jkk = roundR(wage * JKK_RATES[jkkIdx]);
        long jkm = roundR(wage * 0.003);

        long empTotal = kesEmp + jhtEmp + jpEmp;
        long coTotal = kesCo + jhtCo + jpCo + jkk + jkm;

        LinearLayout c = card();
        resKaryawan.addView(c);
        sectionTitle(c, "Potongan dari gaji karyawan");
        resultRow(c, "BPJS Kesehatan 1%", rp(kesEmp), PINK, false, false);
        resultRow(c, "JHT 2%", rp(jhtEmp), PINK, false, false);
        resultRow(c, "JP 1%", rp(jpEmp), PINK, false, false);
        resultRow(c, "Total potongan karyawan", rp(empTotal), PINK, true, true);

        sectionTitle2(c, "Beban perusahaan");
        resultRow(c, "BPJS Kesehatan 4%", rp(kesCo), GREEN, false, false);
        resultRow(c, "JHT 3,7%", rp(jhtCo), GREEN, false, false);
        resultRow(c, "JP 2%", rp(jpCo), GREEN, false, false);
        resultRow(c, "JKK " + JKK_LABEL[jkkIdx], rp(jkk), GREEN, false, false);
        resultRow(c, "JKM 0,3%", rp(jkm), GREEN, false, false);
        resultRow(c, "Total beban perusahaan", rp(coTotal), GREEN, true, true);

        sectionTitle2(c, "Ringkasan");
        resultRow(c, "Total iuran BPJS (karyawan + perusahaan)", rp(empTotal + coTotal), GOLD, true, true);
        resultRow(c, "Gaji bersih setelah potongan", rp(wage - empTotal), TEXT, true, false);
        resultRow(c, "Total biaya perusahaan (upah + iuran)", rp(wage + coTotal), TEXT, true, false);

        String note = "Dasar hitung: upah " + rp(wage);
        if (wage > CAP_KES) note += " \u2022 BPJS Kesehatan dibatasi upah " + rp(CAP_KES);
        if (wage > CAP_JP) note += " \u2022 JP dibatasi upah " + rp(CAP_JP);
        TextView n = label(note + ". Pembulatan ke rupiah terdekat. Estimasi, bukan tagihan resmi.", MUTED, 11, false);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(8);
        c.addView(n, nlp);
    }

    private void sectionTitle2(LinearLayout c, String s) {
        TextView t = label(s, GOLD, 15, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        c.addView(t, lp);
    }

    private void hitungMandiri() {
        resMandiri.removeAllViews();
        long fee = KRIS_IURAN[krisIdx];
        long monthly = fee * memCount;
        LinearLayout c = card();
        resMandiri.addView(c);
        sectionTitle(c, KRIS_NAME[krisIdx] + " " + KRIS_OLD[krisIdx] + " \u2022 " + memCount + " orang");
        resultRow(c, "Iuran per orang / bulan", rp(fee), TEXT, false, false);
        resultRow(c, "Total per bulan (" + memCount + " orang)", rp(monthly), GOLD, true, true);
        resultRow(c, "Total per tahun", rp(monthly * 12), TEXT, true, false);
        TextView n = label(KRIS_NOTE[krisIdx] + (memCount > 1 ? "\nJumlah orang hanya dipakai untuk mengalikan iuran per orang; pastikan sesuai data anggota keluarga yang terdaftar di BPJS." : "")
                + "\nEstimasi \u2014 iuran resmi mengikuti tagihan BPJS Kesehatan.", MUTED, 11, false);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(8);
        c.addView(n, nlp);
    }
}