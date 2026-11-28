# Tazkir gizlilik politikası

_Son güncelleme 28 Kasım 2026. Android ve iOS'ta Tazkir 1.0.0 ve sonrası için geçerlidir._

Tazkir; hesabı, reklamı ve analizi olmayan ücretsiz bir İslami uygulamadır. Çevrimdışı çalışır.
İnterneti iki şey için kullanır: bir sorun olduğunda çökme raporu göndermek ve siz istediğinizde
Kur'an tilavetlerini indirmek.

## Telefonunuzda kalanlar

Uygulamanın bildiği her şey cihazınızda saklanır, başka hiçbir yerde değil:

- namaz vakitlerini ve kıbleyi hesaplamak için kullanılan konumunuz ya da seçtiğiniz şehir;
- ayarlarınız: vakit takvimi, bildirim tercihleri, ezan sesi, tema, kari;
- Kur'an yer imleriniz ve okuma konumunuz;
- tesbih sayaçlarınız;
- indirdiğiniz tilavetler.

Bunların hiçbiri bize ya da bir başkasına gönderilmez. Tazkir'nın arkasında bir sunucu yok,
açılacak bir hesap da yok. Uygulamayı silmek bunların hepsini siler.

## Çökme raporları

Bu bölüm yalnızca iPhone uygulaması için geçerlidir. Android uygulaması çökme raporu göndermez.

Tazkir, çökmeleri bulup düzeltmek için bir Google hizmeti olan Firebase Crashlytics'i kullanır.
Uygulama çöktüğünde, genellikle uygulamayı bir sonraki açışınızda, Google'a otomatik olarak bir
rapor gönderilir. Raporda hata ve kodda nerede oluştuğu, uygulama sürümü, telefonunuzun modeli
ve işletim sistemi, telefonun o anki durumu (boş bellek ve depolama, pil, ekran yönü gibi), saat
ve uygulamanın bu kurulumuna ait rastgele bir tanımlayıcı bulunur. Her internet isteği gibi,
IP adresinizi de Google'a gösterir. Konumunuzu, ayarlarınızı, yer imlerinizi veya sayaçlarınızı
içermez; raporu ilişkilendirecek bir hesap ya da ad da yoktur.

Bu raporları yalnızca uygulamayı düzeltmek için kullanırız. Google onları bizim adımıza işler ve
90 gün saklar. Firebase'in verileri nasıl işlediği firebase.google.com/support/privacy adresinde anlatılır.

Uygulama ayrıca son çökmenin kısa bir raporunu telefonunuza kaydeder; isterseniz bunu bize
e-postayla gönderebilirsiniz.

## Konum

Uygulama konumunuzu yalnızca namaz vakitlerini ve kıble yönünü hesaplamak için, yalnızca siz
izin verirseniz ister. Uygulamayla gelen listeden bir şehir seçmek de aynı işi görür ve hiçbir
izin gerektirmez. Konumunuz cihaz üzerinde kullanılır ve hiçbir zaman aktarılmaz.

## Tilavet indirmeleri

Tilavetler, Tazkir'nın GitHub'daki herkese açık veri deposundan
(github.com/MohamedAbulgasem/Taqwa-data) her seferinde bir sure olarak alınır; bu da yalnızca
İndir'e dokunduğunuzda, indirmediğiniz bir surede Dinle'ye dokunduğunuzda ya da "Kur'an'ın
tamamını indir" seçeneğini seçtiğinizde olur. Varsayılan olarak bu yalnızca Wi-Fi üzerinden
yapılır; Ayarlar › Kur'an › Tilavet altından mobil veriye izin verebilirsiniz.

Her indirme gibi bu istek de GitHub'a IP adresinizi ve hangi dosyayı istediğinizi gösterir; bu
da kariyi ve sureyi ele verir. İstek sizi tanımlayan hiçbir şey taşımaz: ne hesap, ne cihaz
tanımlayıcısı, ne de çerez. GitHub'ın bu tür istekler hakkında ne sakladığını kendi gizlilik
bildirimi anlatır: docs.github.com/site-policy/privacy-policies/github-general-privacy-statement.

Tilavetle ilgili herhangi bir şeyi bir kez açtıktan sonra — kari listesi, Tilavet ayarları ya da bir indirme — uygulama ayrıca günde bir kez, aynı depodan güncellenmiş bir kari listesi olup olmadığını kontrol eder. Bu istek herkes için aynıdır ve IP adresinizden başka hiçbir şeyi ele vermez. Tilaveti ilk kez kullanana kadar uygulama tilavet için hiçbir ağ isteği yapmaz.

İndirilen tilavetler, Ayarlar › Kur'an › Tilavet › İndirilenler altından her kari için ayrı
ayrı silinebilir.

## Sesli okuma

Mealin ya da tefsirin her ayetten sonra sesli okunmasını seçerseniz, onu telefonunuzun kendi
metin okuma sesi okur: iPhone'da Apple'ın seslerinden biri; Android'de ise telefonun konuşma
motorundan bir ses. Bu motor, kendi ayarları ve gizlilik koşulları olan ayrı bir uygulamadır
(çoğunlukla Google'ınki ya da Samsung'unki). Tazkir yalnızca çevrimdışı çalışan sesleri seçer ve
metni kendisi hiçbir yere göndermez. Android telefonda ses yoksa "Sesi indir", konuşma motorunun
kendi indirme ekranını açar; iPhone'da sesler Ayarlar uygulamasından eklenir.

## Yedeklemeler

Tazkir, Android'in uygulama yedeklemesinin dışında kalır; böylece konumunuz ve ayarlarınız
Google'a kopyalanmaz. iOS'ta ayarlarınız, yer imleriniz, sayaçlarınız ve indirdiğiniz tilavetler
iCloud yedeklemesinin dışında tutulur; Tazkir'ya ait olup yedeklenen tek şey widget'ların küçük
önbellekleri, yani yaklaşan namaz vakitleri ile günün ayeti widget'ının sırayla gösterdiği yüz ayettir.
Bunların hiçbiri konumunuzu içermez; o yedekleme de Apple tarafından şifrelenir ve bize hiçbir
zaman görünmez.

## Tazkir'nın asla yapmadıkları

- Hesap, oturum açma ya da profil yok.
- Reklam ve reklam tanımlayıcısı yok.
- Analiz ya da kullanım istatistiği yok.
- Firebase Crashlytics dışında internete bağlanan üçüncü taraf SDK yok.
- Veri satışı yok; çökme raporlarının bizim adımıza Google tarafından işlenmesi dışında paylaşım da yok.

Telefonunuz kendi ayarları uyarınca Google'a ya da Apple'a çökme raporu gönderebilir; bunlar
telefondan gelir, Tazkir'dan değil ve çökmenin teknik ayrıntılarının ötesinde size ait hiçbir şey
içermez.

## Çocuklar

Tazkir'nın, kaç yaşında olursa olsun herhangi birinden topladığı tek veri yukarıda anlatılan çökme raporlarıdır.

## Değişiklikler

İleride bir sürüm ağı yeni bir şey için kullanmaya başlarsa, o sürüm yayımlanmadan önce bu sayfa
bunu bildirecek ve yukarıdaki tarih güncellenecektir.

## İletişim

jmlkhon17@gmail.com adresine e-posta gönderin.
