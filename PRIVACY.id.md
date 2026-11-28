# Kebijakan privasi Tazkir

_Terakhir diperbarui 28 November 2026. Berlaku untuk Tazkir 1.0.0 dan versi setelahnya di Android dan iOS._

Tazkir adalah aplikasi Islami gratis tanpa akun, tanpa iklan, dan tanpa analitik. Aplikasi ini
berfungsi offline. Internet dipakai untuk dua hal: mengirim laporan kerusakan saat terjadi
masalah, dan mengunduh tilawah Al-Qur'an ketika Anda memintanya.

## Apa yang tetap di ponsel Anda

Semua yang diketahui aplikasi ini tersimpan di perangkat Anda dan tidak di tempat lain:

- lokasi Anda, atau kota yang Anda pilih, dipakai untuk menghitung waktu salat dan arah kiblat;
- pengaturan Anda: jadwal salat, pilihan notifikasi, suara azan, tema, qari;
- penanda Al-Qur'an dan posisi bacaan Anda;
- hitungan tasbih Anda;
- tilawah apa pun yang sudah Anda unduh.

Tidak satu pun dari semua itu dikirim kepada kami atau kepada siapa pun. Tidak ada server di balik
Tazkir dan tidak ada akun yang perlu dibuat. Menghapus aplikasinya menghapus semuanya.

## Laporan kerusakan

Bagian ini hanya berlaku untuk aplikasi iPhone. Aplikasi Android tidak mengirim laporan kerusakan.

Tazkir memakai Firebase Crashlytics, layanan milik Google, untuk menemukan dan memperbaiki
kerusakan. Saat aplikasi mengalami kerusakan, sebuah laporan dikirim otomatis ke Google, biasanya
ketika Anda membuka aplikasi lagi. Isinya kesalahan dan letaknya di dalam kode, versi aplikasi,
model ponsel dan sistem operasinya, keadaan ponsel saat itu (seperti sisa memori dan
penyimpanan, baterai, dan orientasi layar), waktunya, dan pengenal acak untuk pemasangan aplikasi
ini. Seperti permintaan internet lainnya, laporan itu juga memperlihatkan alamat IP Anda kepada
Google. Laporan itu tidak memuat lokasi, pengaturan, penanda, atau hitungan Anda, dan tidak ada
akun atau nama yang bisa dikaitkan dengannya.

Kami memakai laporan ini hanya untuk memperbaiki aplikasi. Google memprosesnya untuk kami dan
menyimpannya selama 90 hari. Cara Firebase menangani data dijelaskan di firebase.google.com/support/privacy.

Aplikasi juga menyimpan laporan singkat kerusakan terakhir di ponsel Anda, yang bisa Anda kirim
kepada kami lewat email jika mau.

## Lokasi

Aplikasi ini meminta lokasi Anda hanya untuk menghitung waktu salat dan arah kiblat, dan hanya jika
Anda mengizinkannya. Memilih kota dari daftar bawaan sama baiknya dan tidak memerlukan izin apa
pun. Lokasi Anda dipakai di perangkat dan tidak pernah dikirimkan.

## Unduhan tilawah

Tilawah diambil satu surah setiap kali dari repositori data publik Tazkir di GitHub
(github.com/MohamedAbulgasem/Taqwa-data), dan hanya ketika Anda menekan Unduh, menekan Putar pada
surah yang belum Anda unduh, atau memilih “Unduh seluruh Al-Qur'an”. Secara bawaan hal ini
berlangsung lewat Wi-Fi saja; Anda bisa mengizinkan data seluler di Pengaturan › Al-Qur'an ›
Tilawah.

Seperti unduhan mana pun, permintaan itu memperlihatkan alamat IP Anda dan berkas yang Anda minta
kepada GitHub, sehingga qari dan surahnya ikut terlihat. Permintaan itu tidak membawa apa pun yang
mengidentifikasi Anda: tanpa akun, tanpa pengenal perangkat, tanpa cookie. Pernyataan privasi
GitHub sendiri menjelaskan apa yang GitHub simpan tentang permintaan semacam itu:
docs.github.com/site-policy/privacy-policies/github-general-privacy-statement.

Setelah Anda membuka apa pun yang berkaitan dengan tilawah, baik daftar qari, pengaturan Tilawah, maupun sebuah unduhan, aplikasi juga memeriksa sekali sehari apakah ada daftar qari yang diperbarui, dari repositori yang sama. Permintaan itu sama untuk semua orang dan tidak mengungkapkan apa pun selain alamat IP Anda. Sampai Anda pertama kali memakai tilawah, aplikasi ini tidak melakukan permintaan jaringan untuk tilawah.

Tilawah yang sudah diunduh bisa dihapus per qari di Pengaturan › Al-Qur'an › Tilawah › Unduhan.

## Terjemahan dan tafsir yang dibacakan

Jika Anda memilih agar terjemahan atau tafsir dibacakan setelah setiap ayat, yang membacakannya
adalah suara teks-ke-ucapan milik ponsel Anda sendiri: salah satu suara Apple di iPhone; di
Android, suara dari mesin ucapan ponsel, yaitu aplikasi terpisah (biasanya milik Google atau
Samsung) yang punya pengaturan dan ketentuan privasinya sendiri. Tazkir hanya memilih suara yang
berfungsi offline, dan Tazkir sendiri tidak mengirim teks itu ke mana pun. Jika ponsel Android
belum punya suaranya, “Unduh suara” membuka unduhan milik mesin ucapan itu sendiri; di iPhone,
suara ditambahkan lewat app Pengaturan.

## Cadangan

Tazkir menolak ikut serta dalam pencadangan aplikasi Android, jadi lokasi dan pengaturan Anda tidak
disalin ke Google. Di iOS, pengaturan, penanda, hitungan, dan tilawah yang Anda unduh dikecualikan
dari cadangan iCloud; satu-satunya milik Tazkir yang dicadangkan adalah cache kecil milik widget,
yaitu waktu salat yang akan datang dan seratus ayat yang diputar bergiliran oleh widget ayat
harian, dan keduanya tidak memuat lokasi Anda; cadangan itu pun dienkripsi oleh Apple dan tidak
pernah terlihat oleh kami.

## Apa yang tidak pernah dilakukan Tazkir

- Tanpa akun, tanpa proses masuk, tanpa profil.
- Tanpa iklan dan tanpa pengenal iklan.
- Tanpa analitik atau statistik penggunaan.
- Tanpa SDK pihak ketiga yang berhubungan dengan internet, selain Firebase Crashlytics.
- Tanpa penjualan data, dan tanpa pembagian selain pemrosesan laporan kerusakan oleh Google untuk kami.

Ponsel Anda mungkin mengirim laporan kerusakan ke Google atau Apple menurut pengaturannya sendiri;
laporan itu datang dari ponsel, bukan dari Tazkir, dan tidak memuat apa pun milik Anda selain
rincian teknis kerusakan tersebut.

## Anak-anak

Satu-satunya data yang dikumpulkan Tazkir, dari siapa pun pada usia berapa pun, adalah laporan kerusakan yang dijelaskan di atas.

## Perubahan

Jika suatu versi mendatang memerlukan jaringan untuk sesuatu yang baru, halaman ini akan
menyatakannya sebelum versi itu dirilis, dengan tanggal di atas diperbarui.

## Kontak

Kirim email ke jmlkhon17@gmail.com.
