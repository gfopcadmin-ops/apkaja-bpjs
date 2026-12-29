# Kalkulator Iuran BPJS — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/kalkulator-bpjs/). Hasil adalah estimasi berdasarkan aturan 2026 dan bukan tagihan resmi. Tidak mencakup JKP, denda pelayanan rawat inap, atau program BPJS Ketenagakerjaan BPU (bukan penerima upah). Tanpa iklan, tanpa pelacakan.

## Fitur

- **Kalkulator iuran BPJS untuk karyawan (PPU)**: masukkan upah bulanan, pilih kelas risiko JKK (0,24%–1,74%), aplikasi memecah **potongan karyawan** dan **beban perusahaan** untuk BPJS Kesehatan, JHT, JP, JKK, dan JKM.
- **Beban mandiri (PBPU)**: iuran **KRIS A / KRIS B / KRIS C** (sebelumnya Kelas 1 / 2 / 3) — Rp150.000 / Rp100.000 / Rp42.000 per orang per bulan; KRIS C menunjukkan rincian Rp35.000 dibayar peserta + Rp7.000 subsidi pemerintah — lengkap dengan total per bulan dan per tahun.
- **Batas upah dihitung otomatis**: BPJS Kesehatan dibatasi upah Rp12.000.000 dan JP dibatasi Rp11.086.300 (sejak Maret 2026), sehingga gaji tinggi tidak salah hitung.
- **Tabel tarif lengkap** (Perpres 117/2026, PP 44/2015, PP 45/2015, PP 46/2015) beserta catatan perubahan istilah kelas menjadi KRIS sejak 1 Desember 2026.
- Isian tersimpan otomatis; **tanpa iklan, tanpa izin, tanpa internet**.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| BPJS Kesehatan (PPU) | 5% dari upah: karyawan 1% + perusahaan 4%; batas upah Rp12.000.000 |
| JHT | 5,7% dari upah: karyawan 2% + perusahaan 3,7%; tanpa batas upah |
| JP | 3% dari upah: karyawan 1% + perusahaan 2%; batas upah Rp11.086.300 (sejak Maret 2026) |
| JKK | 0,24% / 0,54% / 0,89% / 1,27% / 1,74% — dibayar perusahaan sesuai kelas risiko |
| JKM | 0,3% dari upah — dibayar perusahaan |
| PBPU / mandiri | KRIS A Rp150.000; KRIS B Rp100.000; KRIS C Rp42.000 (peserta Rp35.000 + subsidi Rp7.000) per orang per bulan |

## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-bpjs-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/kalkulator-bpjs/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-bpjs-1.0.0.apk
```

Bandingkan dengan isi `apkaja-bpjs-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.bpjs` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | lihat aset rilis |

## Privasi

Semua isian disimpan lokal memakai `SharedPreferences`. Aplikasi tidak punya izin apa pun (termasuk internet) dan tidak mengirim data ke mana pun.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/bpjs/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/bpjs-1.0.0.apk + dist/bpjs-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**BPJS Contribution Calculator** — offline Android app for Indonesian payroll: BPJS Kesehatan, JHT, JP (wage cap Rp11,086,300), JKK (5 risk classes), JKM; plus KRIS A/B/C (ex-Kelas 1/2/3) mandiri contributions. No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
