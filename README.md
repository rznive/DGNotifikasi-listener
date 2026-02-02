(The file `c:\RZNIVE\Coding Area\BE-DanaListener\README.md` exists, but is empty)
# BE-Dana-Listener

Proyek ini menangkap notifikasi di Android (mobile) dan mengirimkannya ke backend.

**Gambar Contoh**

- ![Response JSON](responseJson.png)
- ![Mobile UI](mobileImage.png)

**Ringkasan**:
- **Frontend (Mobile):** listener notifikasi Android di folder MOBILE-APP/DGListener
- **Backend:** simple API di root project menerima payload notifikasi di `src/controllers/notificationController.js`

**Menambah / Menghapus whitelist aplikasi yang notifikasinya ingin ditangkap**

- **Lokasi file whitelist:** [MOBILE-APP/DGListener/app/src/main/java/com/dglistener/beta/Constants.kt](MOBILE-APP/DGListener/app/src/main/java/com/dglistener/beta/Constants.kt#L1-L50)
- Whitelist disimpan di konstanta `NOTIFICATION_WHITELIST` sebagai `setOf(...)` di file tersebut.

Contoh isi (saat ini):

```kotlin
val NOTIFICATION_WHITELIST = setOf(
	"id.dana",
	"com.gojek.gopay",
)
```

Cara menambah aplikasi (package name) ke whitelist:

1. Temukan `package name` aplikasi.
   - Dengan ADB: jalankan `adb shell pm list packages | grep <nama-app>`
   - Atau lihat Play Store / informasi aplikasi untuk package (mis. `com.whatsapp`)
2. Tambahkan package name tersebut ke `setOf(...)` di file Constants.kt.
3. Rebuild & install ulang aplikasi mobile (Android) agar perubahan diterapkan.

Contoh menambahkan `com.whatsapp`:

```kotlin
val NOTIFICATION_WHITELIST = setOf(
	"id.dana",
	"com.gojek.gopay",
	"com.whatsapp",
)
```

Cara menghapus aplikasi dari whitelist:

1. Buka file [MOBILE-APP/DGListener/app/src/main/java/com/dglistener/beta/Constants.kt](MOBILE-APP/DGListener/app/src/main/java/com/dglistener/beta/Constants.kt#L1-L50)
2. Hapus baris package yang ingin dihapus dari `setOf(...)`.
3. Rebuild & install ulang aplikasi mobile.

Kode yang melakukan pengecekan whitelist ada di service notifikasi:

- [MOBILE-APP/DGListener/app/src/main/java/com/dglistener/beta/service/NotificationCaptureService.kt](MOBILE-APP/DGListener/app/src/main/java/com/dglistener/beta/service/NotificationCaptureService.kt#L1-L140)

Di sana ada pemeriksaan:

```kotlin
if (!Constants.NOTIFICATION_WHITELIST.contains(packageName)) return
```

Artinya hanya notifikasi dari package yang ada di `NOTIFICATION_WHITELIST` yang akan diproses dan dikirim ke backend.

Jika Anda ingin saya menambahkan skrip atau fitur untuk mengubah whitelist secara dinamis (mis. via UI atau remote config), beri tahu saya dan saya akan bantu implementasinya.

---
Generated on: 2026-02-02

