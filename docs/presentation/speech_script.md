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

Combinatorial testing. My first pairwise array had twenty-six rows, and all of them passed. But every row was stopped by one of the first three rules, for example registration closed. So the later rules were never tested. This is called input masking. Now the array uses only valid values, and each invalid value gets its own single test.

> 🇹🇷 Kombinatoryal test. İlk pairwise dizim 26 satırdı ve hepsi geçti. Ama her satır ilk üç kuraldan birinde duruyordu, örneğin "kayıt kapalı". Yani sonraki kurallar hiç test edilmedi. Buna girdi maskeleme (input masking) denir. Şimdi dizi sadece geçerli değerleri kullanıyor ve her geçersiz değer kendi tek testini alıyor.

🔊 combinatorial /ˌkɒmbɪnəˈtɔːriəl/ kom-bi-nı-TO-ri-ıl · masking /ˈmɑːskɪŋ/ MAAS-king · invalid /ɪnˈvælɪd/ in-VE-lid

**[→ next slide]**

## Slide 8 – Mutation, regression and CI (3:10–3:45)

Mutation testing. The AI agent's sandbox blocked PIT, so I ran it myself. The first run killed ninety-six percent of three hundred ninety-two mutants. Eight survivors were equivalent, but six were real test gaps, like a missing boundary test at exactly the credit limit. After four new tests, the second run killed ninety-eight percent. All three hundred thirty-six tests pass.

> 🇹🇷 Mutasyon testi. Yapay zekâ ajanının sandbox'ı PIT'i engelledi, bu yüzden onu kendim çalıştırdım. İlk çalıştırma 392 mutantın %96'sını öldürdü. Hayatta kalanlardan sekizi eşdeğerdi (equivalent), ama altısı gerçek test boşluklarıydı; örneğin tam kredi limitinde eksik bir sınır testi (bekleme listesinden yükseltmede). Dört yeni testten sonra ikinci çalıştırma %98'ini öldürdü. 336 testin hepsi geçiyor.

🔊 mutation /mjuːˈteɪʃən/ myu-TEY-shın · equivalent /ɪˈkwɪvələnt/ i-KWİ-vı-lınt · mutants /ˈmjuːtənts/ MYUU-tınts · 392 = "three hundred ninety-two" · 336 = "three hundred thirty-six" · PIT = "pit" (one word)

**[→ next slide]**

## Slide 9 – Incidents (3:45–4:15)

The most interesting incident was a real defect, found by a property test. If a student had the same course with the same attempt number twice, the GPA depended on the order of the list: 4.00 or 3.50. I fixed it with a new validation rule. Most other incidents were in my test design, test code or build. Seven issues are still open.

> 🇹🇷 En ilginç olay, bir özellik testinin bulduğu gerçek bir hataydı. Bir öğrencinin aynı dersi aynı deneme numarasıyla iki kez varsa, ortalama listenin sırasına bağlıydı: 4.00 ya da 3.50. Yeni bir doğrulama kuralıyla düzelttim. Diğer olayların çoğu test tasarımımda, test kodumda veya build ayarındaydı. Yedi konu hâlâ açık.

🔊 defect /ˈdiːfekt/ Dİİ-fekt · attempt /əˈtempt/ ı-TEMPT · property /ˈprɒpərti/ PRO-pır-ti · 4.00 = "four point zero zero"

**[→ next slide]**

## Slide 10 – Recommendations and conclusion (4:15–4:40)

My recommendations. Add a database with seat locking and concurrency tests. Keep mutation testing in CI with a threshold. Ask the registrar two open questions. And use three-way arrays for the riskiest factors. In conclusion, all 336 tests pass, and I found and fixed one real defect. My main lesson is that test code also needs testing. Thank you for listening.

> 🇹🇷 Önerilerim. Koltuk kilitlemeli bir veritabanı ve eşzamanlılık testleri ekleyin. Mutasyon testini bir eşik değeriyle CI'da tutun. Öğrenci işlerine iki açık soruyu sorun. Ve en riskli faktörler için üçlü (three-way) diziler kullanın. Sonuç olarak 336 testin hepsi geçiyor ve gerçek bir hatayı bulup düzelttim. Ana dersim: test kodunun da test edilmesi gerekiyor. Dinlediğiniz için teşekkürler.

🔊 recommendations /ˌrekəmenˈdeɪʃənz/ re-kı-men-DEY-shınz · threshold /ˈθreʃhoʊld/ THRESH-hould · registrar /ˈredʒɪstrɑːr/ RE-cis-trar · 336 = "three hundred thirty-six"

