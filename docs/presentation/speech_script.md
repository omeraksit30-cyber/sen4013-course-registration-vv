# Speech script – SEN4013 presentation (max 5:00)

**How to use this script**

- Read only the **English** paragraphs aloud. The 🇹🇷 lines tell you the meaning. The 🔊 lines help with hard words: stress is in CAPITALS.
- Speak slowly. Make a short pause at every full stop. The target is about 4:30, so you have 30 seconds of safety.
- Change the slide when you see **[→ next slide]**.
- Every number here comes from `docs/results/` (final run, tag `v1.1-after-vv`). All numbers come from real test runs.

---

## Slide 1 – Title (0:00–0:20)

Hello, my name is Ömer Akşit, and my student ID is 2104201. Today I will present the verification and validation of a university course registration system. I built the system and its tests with help from two AI tools, Claude and Claude Code.

> 🇹🇷 Merhaba, adım Ömer Akşit, öğrenci numaram 2104201. Bugün bir üniversite ders kayıt sisteminin doğrulama ve geçerlemesini sunacağım. Sistemi ve testlerini iki yapay zekâ aracının (Claude ve Claude Code) yardımıyla yaptım.

🔊 2104201 = "two-one-zero-four-two-zero-one" · verification /ˌverɪfɪˈkeɪʃən/ ver-i-fi-KEY-shın · validation /ˌvælɪˈdeɪʃən/ va-li-DEY-shın · registration /ˌredʒɪˈstreɪʃən/ re-ci-STREY-shın

**[→ next slide]**

## Slide 2 – The system under test (0:20–0:50)

First, the system under test. It is a Java library with a command-line demo. Students can register for a section and drop it. Every section has a capacity and a waitlist. When a student drops, the first student on the waitlist gets the seat automatically. The system also checks holds, prerequisites, time conflicts and a credit limit. Twelve registration rules are checked in a fixed order.

> 🇹🇷 Önce test edilen sistem. Komut satırı demosu olan bir Java kütüphanesi. Öğrenciler bir şubeye kayıt olup bırakabiliyor. Her şubenin kontenjanı ve bekleme listesi var. Biri dersi bırakınca listedeki ilk öğrenci otomatik olarak yeri alıyor. Sistem ayrıca blokajları, ön koşulları, saat çakışmalarını ve kredi sınırını kontrol ediyor. On iki kayıt kuralı sabit bir sırayla kontrol ediliyor.

🔊 capacity /kəˈpæsəti/ kı-PE-sı-ti · prerequisites /priːˈrekwəzɪts/ pri-REK-wı-zits · tuition /tuˈɪʃən/ tu-İ-shın · automatically /ˌɔːtəˈmætɪkli/ o-tı-ME-tik-li

**[→ next slide]**

## Slide 3 – Strategy (0:50–1:20)

Next, my strategy. Boundary values fit the many limits in the rules. Decision tables and MC/DC fit the hold rule, because it combines four conditions. Model-based testing fits the enrollment life cycle. Pairwise testing fits the seven input factors. Properties check rules that must be true for all inputs. For validation, I wrote nine user scenarios and a demo story with twenty steps.

> 🇹🇷 Sonra stratejim. Sınır değerleri kurallardaki birçok sınıra uyuyor. Karar tabloları ve MC/DC blokaj kuralına uyuyor, çünkü dört koşulu birleştiriyor. Model tabanlı test kayıt yaşam döngüsüne uyuyor. İkili (pairwise) test yedi girdi faktörüne uyuyor. Özellik testleri tüm girdiler için doğru olması gereken kuralları kontrol ediyor. Geçerleme için dokuz kullanıcı senaryosu ve 20 adımlı bir demo hikâyesi yazdım.

🔊 strategy /ˈstrætədʒi/ STRE-tı-ci · technique /tekˈniːk/ tek-NİİK · MC/DC = "em-see dee-see" · scenarios /səˈnɑːrioʊz/ sı-NAA-ri-oz

**[→ next slide]**

## Slide 4 – Functional testing (1:20–1:50)

Here are two functional examples. First, boundary values for the credit limit. A GPA of 1.99 gives fifteen credits, but 2.00 gives twenty-one. A GPA of 2.995 is rounded to 3.00, so the limit is twenty-four. Second, the decision table for holds has sixteen rules, and I ran all of them. I also tested all forty-five pairs of failing rules. The earlier rule always wins.

> 🇹🇷 İşte iki fonksiyonel örnek. Birincisi kredi sınırı için sınır değerleri. 1.99 ortalama 15 kredi verir, 2.00 ise 21. 2.995 ortalama 3.00'e yuvarlanır, yani sınır 24. İkincisi, blokajlar için karar tablosunun 16 kuralı var ve hepsini çalıştırdım. Aynı anda başarısız olan kuralların 45 çiftinin hepsini de test ettim. Her zaman önceki kural kazanıyor.

🔊 1.99 = "one point nine nine" · 2.995 = "two point nine nine five" · boundary /ˈbaʊndri/ BAUN-dri · decision /dɪˈsɪʒən/ di-Sİ-jın

**[→ next slide]**

## Slide 5 – Structural testing (1:50–2:15)

Now structural testing. JaCoCo measured one hundred percent line coverage and 99.6 percent branch coverage. Before I added fourteen extra tests, branch coverage was eighty-eight percent. The last missed branch cannot be reached, so I documented it. On the right, you see MC/DC for the hold rule. Five tests are enough to show that each condition changes the result alone.

> 🇹🇷 Şimdi yapısal test. JaCoCo yüzde 100 satır kapsamı ve yüzde 99.6 dal kapsamı ölçtü. 14 ek test eklemeden önce dal kapsamı yüzde 88'di. Kalan tek dal hiçbir zaman çalıştırılamaz, bu yüzden belgeledim. Sağda blokaj kuralı için MC/DC var. Beş test, her koşulun sonucu tek başına değiştirdiğini göstermeye yetiyor.

🔊 JaCoCo = "ja-KO-ko" · coverage /ˈkʌvərɪdʒ/ KA-vı-ric · 99.6 = "ninety-nine point six" · structural /ˈstrʌktʃərəl/ STRAK-çı-rıl

**[→ next slide]**

## Slide 6 – Model-based testing (2:15–2:45)

This is the state machine of one enrollment. My tests cover all five states and thirteen transitions. I also ran two hundred random walks with six thousand steps. After every step, the system matched a simple reference model. Then I tried every action sequence up to length six. That is almost fifty-six thousand sequences, and no invariant was broken.

> 🇹🇷 Bu, bir kaydın durum makinesi. Testlerim beş durumun ve 13 geçişin hepsini kapsıyor. Ayrıca 6.000 adımlık 200 rastgele yürüyüş çalıştırdım. Her adımdan sonra sistem basit bir referans modelle aynıydı. Sonra altı uzunluğa kadar her eylem dizisini denedim. Bu yaklaşık 56 bin dizi ve hiçbir değişmez (invariant) bozulmadı.

🔊 transitions /trænˈzɪʃənz/ tren-Zİ-shınz · sequence /ˈsiːkwəns/ Sİİ-kwıns · invariant /ɪnˈveriənt/ in-VE-ri-ınt · enrollment /ɪnˈroʊlmənt/ in-ROL-mınt

**[→ next slide]**

## Slide 7 – Combinatorial testing (2:45–3:10)

Combinatorial testing. Seven factors give two thousand seven hundred combinations. A pairwise array covers every pair of values with only twenty-six tests. All twenty-six passed. But I also learned something. Nineteen rows stop at the first rule, registration closed. So the later rules are hidden. I recorded this as an incident.

> 🇹🇷 Kombinatoryal test. Yedi faktör 2.700 kombinasyon veriyor. İkili bir dizi, her değer çiftini sadece 26 testle kapsıyor. 26'sı da geçti. Ama bir şey de öğrendim. 19 satır ilk kuralda, "kayıt kapalı"da duruyor. Yani sonraki kurallar gizleniyor. Bunu bir olay (incident) olarak kaydettim.

🔊 combinatorial /ˌkɒmbɪnəˈtɔːriəl/ kom-bi-nı-TO-ri-ıl · combinations /ˌkɒmbɪˈneɪʃənz/ kom-bi-NEY-shınz · incident /ˈɪnsɪdənt/ İN-si-dınt

**[→ next slide]**

## Slide 8 – Mutation, regression and CI (3:10–3:45)

Mutation testing was configured with PIT. But it could not run in the AI agent's environment, because the sandbox blocked a local network socket. So I report no mutation score. This is the most important open task. For regression, my first full run had nine failures and two errors. In the final run, all three hundred thirty-five tests pass. GitHub Actions runs them on every push.

> 🇹🇷 Mutasyon testi PIT ile yapılandırıldı. Ama yapay zekâ ajanının ortamında çalışamadı, çünkü sandbox yerel bir ağ soketini engelledi. Bu yüzden mutasyon skoru vermiyorum. Bu en önemli açık görev. Regresyon için: ilk tam çalıştırmada 9 hata (failure) ve 2 error vardı. Son çalıştırmada 335 testin hepsi geçiyor. GitHub Actions her push'ta onları çalıştırıyor.

🔊 mutation /mjuːˈteɪʃən/ myu-TEY-shın · configured /kənˈfɪɡjərd/ kın-Fİ-gyırd · environment /ɪnˈvaɪrənmənt/ in-VAY-rın-mınt · regression /rɪˈɡreʃən/ ri-GRE-shın · PIT = "pit" (one word)

**[→ next slide]**

## Slide 9 – Incidents (3:45–4:15)

The most interesting incident was a real defect, found by a property test. If a student had the same course with the same attempt number twice, the GPA depended on the order of the list: 4.00 or 3.50. I fixed it with a new validation rule. The other four incidents were in my test code or build. Eight issues are still open.

> 🇹🇷 En ilginç olay, bir özellik testinin bulduğu gerçek bir hataydı. Bir öğrencinin aynı dersi aynı deneme numarasıyla iki kez varsa, ortalama listenin sırasına bağlıydı: 4.00 ya da 3.50. Yeni bir doğrulama kuralıyla düzelttim. Diğer dört olay test kodumda veya build ayarındaydı. Sekiz konu hâlâ açık.

🔊 defect /ˈdiːfekt/ Dİİ-fekt · attempt /əˈtempt/ ı-TEMPT · property /ˈprɒpərti/ PRO-pır-ti · 4.00 = "four point zero zero"

**[→ next slide]**

## Slide 10 – Recommendations and conclusion (4:15–4:40)

To finish, my recommendations. Add a database with seat locking and concurrency tests. Run mutation testing in CI. Ask the registrar two open questions. And use a second pairwise array. In conclusion, all 335 tests pass, coverage is very high, and I found and fixed one real defect. My main lesson is that test code also needs testing. Thank you for listening.

> 🇹🇷 Bitirirken önerilerim. Koltuk kilitlemeli bir veritabanı ve eşzamanlılık testleri ekleyin. Mutasyon testini CI'da çalıştırın. Öğrenci işlerine iki açık soruyu sorun. Ve ikinci bir pairwise dizi kullanın. Sonuç olarak 335 testin hepsi geçiyor, kapsam çok yüksek ve gerçek bir hatayı bulup düzelttim. Ana dersim: test kodunun da test edilmesi gerekiyor. Dinlediğiniz için teşekkürler.

🔊 recommendations /ˌrekəmenˈdeɪʃənz/ re-kı-men-DEY-shınz · registrar /ˈredʒɪstrɑːr/ RE-cis-trar · conclusion /kənˈkluːʒən/ kın-KLUU-jın · 335 = "three hundred thirty-five"
