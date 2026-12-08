# Tını Android uygulaması

Bu klasör Android Studio ile açılabilecek yerel Android proje kaynağıdır.

## APK oluşturma
1. Android Studio'yu açın.
2. `TiniAndroid` klasörünü **Open** ile seçin.
3. Gradle senkronizasyonunun tamamlanmasını bekleyin.
4. Menüden **Build > Build Bundle(s) / APK(s) > Build APK(s)** seçin.
5. APK, `app/build/outputs/apk/debug/app-debug.apk` konumunda oluşur.
6. APK'yı Android telefona aktarın ve yükleyin.

## Özellikler
- Cihazın yerel müzik kütüphanesini MediaStore üzerinden tarar.
- Android'in ses erişim iznini ister.
- Parça ve sanatçı adlarını listeler.
- Parça seçme, çalma ve duraklatma.
- Koyu yeşil, krem, bordo ve altın tonlarıyla; klasik Türk/Osmanlı sanatlarından esinlenen görsel dil.

## Notlar
Bu sürüm temel bir ilk prototiptir. İnternet üzerinden müzik indirme veya yayınlama yapmaz; yalnızca telefondaki müzik dosyalarını listeler ve çalar. APK bu çalışma ortamında Android SDK/Gradle bulunmadığı için derlenemedi; Android Studio üzerinden yukarıdaki adımlarla oluşturulmalıdır.
