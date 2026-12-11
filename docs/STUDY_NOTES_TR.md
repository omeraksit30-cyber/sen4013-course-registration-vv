# Çalışma notları – SEN4013 projesi (Ömer için)

Amaç: Test tasarımını ve sonuçları hocaya kendi cümlelerinle açıklayabilmek. Tüm sayılar son çalıştırmadan
(`docs/results/values.properties`, etiket `v1.1-after-vv`).

## Önemli sayılar

| Ne | Değer |
|---|---|
| Test çalıştırması (JUnit + jqwik, parametreli satırlar dahil) | **336**, hepsi geçti (0 failure, 0 error) |
| Tasarlanan test-case ID'si / test sınıfı | 153 / 19 |
| İlk tam çalıştırma (`v1.0-initial`) | 306 test, **9 failure + 2 error** |
| Satır / dal kapsamı (JaCoCo) | **%100.0 (424/424)** / **%99.6 (265/266)**; boşluk testlerinden önce %96.2 / %88.0 |
| MBT rastgele yürüyüş | 200 yürüyüş × 30 adım = **6.000 adım**, 370 otomatik terfi, model ile 0 fark |
| Sınırlı kapsamlı arama | derinlik 6, **55.986 dizi**, 324.726 işlem, 32 farklı durum, 0 ihlal |
| Pairwise | İlk dizi 26 satır, hepsi ilk 3 kuralda maskeli (INC-12) → **sadece geçerli değerlerle 16 satır** (118 çiftin hepsi) + **6 tek-hata (single-fault) testi** |
| Olaylar (incident) | 8 çözüldü (1 gerçek SUT hatası: INC-05; INC-01..05, 12, 13, 14), 7 açık (INC-06..11, INC-15) |
| Mutasyon (PIT) | 392 mutant. 1. çalıştırma: 378 öldü, 14 yaşadı (**%96**). 8 eşdeğer + 6 test boşluğu → 4 yeni test. 2. çalıştırma: 384 öldü, sadece 8 eşdeğer yaşadı (**%98**; eşdeğerler hariç %100). PIT'i sen kendi bilgisayarında çalıştırdın (INC-13) |

## Teknikler – bu projedeki örnekleriyle

- **Eşdeğerlik bölümleme (EP):** Girdiyi aynı davranan sınıflara ayır, her sınıftan bir temsilci seç. Örnek: öğrenci yılı
  1..4 geçerli; ≤0 ve ≥5 geçersiz (0, −3, 5, 9 denendi). 32 ID.
- **Sınır değer analizi (BVA):** Hatalar sınırlarda olur (< yerine ≤). Örnek: kredi sınırı tam limit → ENROLLED,
  limit+1 → CREDIT_LIMIT_EXCEEDED; ortalama 1.99 → 15, 2.00 → 21; 2.995 önce 3.00'e yuvarlanıyor → 24.
- **Karar tablosu:** Koşul kombinasyonları. Blokaj tablosu F, R, A, P → 2⁴ = 16 kural, hepsi çalıştırıldı. Ayrıca
  10 kuralın 45 çiftinin hepsi: iki kural birden bozuksa her zaman **önceki** kural dönüyor.
- **MC/DC:** Her koşul sonucu **tek başına** değiştirebilmeli. `F ∨ R ∨ (A ∧ ¬P)` için 16 yerine 5 test (n+1).
  Örnek çift: T4 (A=1,P=0 → blocked) ile T5 (A=1,P=1 → allowed) sadece P'de farklı → P'nin etkisi gösterildi.
- **Veri akışı (all-uses):** Bir değişkenin her tanımından (def) her kullanımına (use) giden yolu test et.
  `GpaCalculator`'da `latest`, `totalPoints`, `totalCredits` için DU çiftleri; DF-01..07.
- **Kapsam (JaCoCo):** Hangi satır/dal çalıştı. 14 ek test (TC-STR-BR) dal kapsamını %88.0'dan %99.6'ya çıkardı.
  Kalan 1 dal **ulaşılamaz** (terfi döngüsündeki savunma koşulu, INC-10).
- **Model tabanlı test (MBT):** Durum makinesi: NONE, ENROLLED, WAITLISTED, DROPPED, REMOVED_FROM_WAITLIST; 13 geçiş
  (T1..T13), hepsi test edildi + geçiş çiftleri + "sneak path". Rastgele yürüyüşte SUT her adımda bağımsız bir
  referans modelle karşılaştırıldı.
- **Sınırlı kapsamlı durum keşfi:** "Hafif model checking": 3 öğrenci, 1 şube (kapasite 1, bekleme 1), 6 eylem; 6
  uzunluğa kadar **tüm** diziler. Sınırı: sadece bu küçük yapılandırma ve derinlik için geçerli.
- **Pairwise (kombinatoryal):** 7 faktör (dönem, blokaj, ön koşul, not bandı, yük, çakışma, şube durumu). Her **değer
  çifti** en az bir satırda. Kısıt: yeni öğrencinin ön koşulu MET olamaz. İlk dizide 26 satırın hepsi ilk 3 kuralın
  birinde (19 "kayıt kapalı", 5 blokaj, 2 ön koşul) reddediliyordu → **girdi maskeleme** (input masking): geçersiz
  değer satırın geri kalanını gizliyor, çift "kapsanmış" sayılıyor ama hiç değerlendirilmiyor (INC-12). Düzeltme
  (PICT'teki `~` mantığı): dizide sadece geçerli değerler (dönem OPEN; blokaj NONE / ADVISOR_APPROVED; ön koşul
  NONE_REQUIRED / MET) → 16 satır; 6 geçersiz değerin her biri **tek başına**, diğer faktörler geçerli taban
  değerdeyken test ediliyor. Kalan sınır: zaman çakışması ve kredi limiti de ret olduğu için 16 satırın 12'sinde şube
  durumu hâlâ etkisiz (INC-15, açık).
- **Özellik tabanlı test (jqwik):** Rastgele girdi + genel kural + küçültme (shrinking). Örnek: "transkriptin sırası
  ortalamayı değiştirmemeli" → **gerçek hatayı buldu (INC-05)**: aynı ders + aynı deneme numarası iki kez →
  ortalama 4.00 veya 3.50. Düzeltme: yeni kural DV-08 (aynı (ders, deneme) iki kez olamaz).
- **Mutasyon testi:** Koda küçük hata koy (ör. `<` → `<=`); testler yakalarsa mutant "öldü". Skor = yakalanan /
  üretilen. Kapsamın gösteremediğini (assertion'lar güçlü mü?) ölçer. Bu projede: 1. çalıştırma %96 (14 hayatta
  kalan). Her birini inceledik: **8 eşdeğer** (ör. eşit deneme numarası DV-08 yüzünden imkânsız; `SectionRoster`
  dönüş değeri hiç kullanılmıyor) ve **6 test boşluğu**. En önemlisi `RegistrationService:164`: kredi limiti BR-17
  terfisinde tam sınırda (18 + 3 = 21 = limit) hiç test edilmemişti → **BVA boşluğu**, çünkü sınır değerleri kural
  başına tasarlanmış, kuralın kontrol edildiği her yer için değil (INC-14). TC-STR-BR-15..18 eklendi → 2. çalıştırma
  %98, yaşayan 8 mutant tam olarak eşdeğer işaretlenenler.
- **Regresyon + CI:** Her çözülen olay için kalıcı test (`@Tag("regression")`, TC-REG-INC-01..05 ve TC-REG-INC-12). GitHub Actions
  her push'ta `mvn clean verify` + kapsam kapısı (satır ≥ %90, dal ≥ %85) çalıştırır.
- **Geçerleme (validation):** 9 paydaş senaryosu (UC-01..09) + 20 adımlı demo. Doğrulama "ürünü doğru mu yapıyoruz",
  geçerleme "doğru ürünü mü yapıyoruz".

## Hocanın sorabileceği 8 soru

1. **Doğrulama ile geçerleme farkı?** Doğrulama: kod spesifikasyona uyuyor mu (test, kapsam, model). Geçerleme:
   paydaşın ihtiyacını karşılıyor mu (UC senaryoları, demo, açık sorular INC-07/09).
2. **Kapsam %100 ise neden mutasyon testi gerekli?** Kapsam sadece kodun *çalıştığını* gösterir, hatanın
   *yakalanacağını* değil. Assertion'sız bir test de %100 kapsam verebilir. Mutasyon skoru bunu ölçer.
3. **Hayatta kalan 8 mutant neden sorun değil?** Hepsi eşdeğer: programın davranışını değiştirmiyorlar, yani hiçbir
   test onları öldüremez. Örnek: `attempt > previous` yerine `>=` sadece aynı ders + aynı deneme numarası iki kez
   olursa fark eder, bu girdi DV-08 ile döngüden önce reddediliyor. Gerekçeler `pit-survivor-analysis.tsv`'de.
   (PIT neden AI ajanında çalışmadı? Sandbox, PIT'in alt JVM'lerle konuştuğu yerel soketi engelledi → INC-13; iki
   çalıştırmayı sen kendi bilgisayarında yaptın.)
4. **Bulduğun gerçek hata ne?** INC-05: aynı ders aynı deneme numarasıyla iki kez → ortalama sıraya bağlı. Bir
   özellik testi (PBT-08) buldu; elle kimse bu girdiyi yazmazdı. DV-08 ile düzeltildi + 3 regresyon testi.
5. **MC/DC neden 5 test?** 4 koşul için n+1 = 5. Her koşul için sadece o koşulda farklı olan ve sonucu değiştiren bir
   test çifti var (tablo 4.5).
6. **Pairwise neden yeterli, sınırı ne?** Hataların çoğu 1–2 faktörün etkileşiminden çıkar (Kuhn vd., 2004). 2.700
   yerine 16 + 6 test. Dikkat: geçersiz değerler diziye karışırsa maskeleme olur (INC-12), bu yüzden ayrı test
   edildiler. Sınır: 3'lü etkileşim garanti değil; çakışma/kredi limiti hâlâ şube durumunu maskeliyor (INC-15).
7. **Kapsanmayan tek dal neden?** `promoteFromWaitlist` döngüsündeki `enrolledCount < capacity`: terfi sadece kayıtlı
   biri çıktıktan sonra çağrılıyor, yani koşul hep doğru. False dalı ulaşılamaz (INC-10).
8. **Testin doğru olduğunu nasıl bildin? (oracle)** Beklenen değerler spesifikasyondan: parametreli testlerde açık
   değerler (ör. 12 kredi, %1 burs → 28.220,00), MBT'de bağımsız referans model, pairwise'da SUT'u çağırmayan bir
   öncelik oracle'ı, PBT'de genel özellikler. İlk çalıştırmadaki 11 failure/error'un hepsi test kodundaydı (INC-01, INC-02);
   çözülen olayların çoğu test kodu, test tasarımı veya build ayarıydı – test kodu da test edilmeli.
