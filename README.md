# 🚀 Akıllı İstemci Taraflı Yük Dengeleyici (RL-Based Load Balancer)

Bu proje, Dağıtık Sistemler (Distributed Systems) mimarilerinde karşılaşılan performans sorunlarını çözmek amacıyla geliştirilmiş, **Pekiştirmeli Öğrenme (Reinforcement Learning)** tabanlı bir İstemci Taraflı Yük Dengeleyici simülasyonudur.

Klasik durum tutmayan (stateless) algoritmaların aksine, bu sistem sunucuların geçmiş performanslarından ders çıkararak dinamik bir yönlendirme yapar.

## 🎯 Proje Amacı ve Problem Tanımı

Gerçek dünya ağ ortamlarında sunucuların yanıt süreleri (latency) sabit değildir. Ağ gürültüleri (noise) ve donanımsal yorgunluklar sebebiyle sunucu performansları zamanla değişir (Non-Stationary Environment). Bu proje, sistemi bir **Çok Kollu Canavar (Multi-Armed Bandit)** problemi olarak modelleyerek toplam bekleme süresini (latency) minimize etmeyi hedefler.

Projede üç farklı yük dengeleme algoritması karşılaştırmalı olarak analiz edilmiştir:
1. **Round-Robin:** Gelen istekleri sırayla dağıtır (Referans noktası).
2. **Random:** İstekleri rastgele sunuculara yönlendirir.
3. **Softmax Action Selection (Ana Algoritma):** Geçmiş performans verisine (Q değerleri) dayanarak olasılıksal bir seçim yapar. Keşif (Exploration) ve Sömürü (Exploitation) dengesini optimize eder.

## ⚙️ Teknik Çözümler ve Mühendislik Yaklaşımları

Bu projede literatürdeki matematiksel algoritmalar doğrudan koda dökülmemiş, donanım limitleri göz önüne alınarak optimize edilmiştir:

* **Nümerik Stabilite (Softmax Trick):** Softmax algoritmasındaki üstel fonksiyonların ($e^x$) bellekte 'Overflow' (Taşma) hatası yaratmasını engellemek için, üstel işlem öncesi tüm değerlerden maksimum Q değeri çıkartılmıştır ($e^{Q_i - Q_{max}}$). Bu sayede oranlar korunurken sistemin %100 stabil çalışması sağlanmıştır.
* **Zamanla Değişen (Non-Stationary) Ortamlara Adaptasyon:** Geçmiş verilerin aritmetik ortalamasını almak yerine, sabit adım boyu (Constant Step-Size, $\alpha$) ile üstel hareketli ortalama kullanılmıştır: $Q_{n+1} = Q_n + \alpha (R_n - Q_n)$. Böylece sistem, aniden yavaşlayan sunucuları hızla fark edip güncel duruma adapte olabilmektedir.
* **Negatif Ödül Mimarisi:** Algoritmanın düşük gecikme sürelerini "daha iyi" olarak algılayabilmesi için, ölçülen gecikme süreleri (latency) eksi ile çarpılarak ödül (reward) fonksiyonuna dönüştürülmüştür.

## 📂 Proje Yapısı

* `Server.java`: Gürültülü (Gaussian noise) ve zamanla değişen gecikme süreleri üreten simülasyon sunucuları.
* `LoadBalancer.java`: Tüm algoritmaların türetildiği ortak arayüz (Interface).
* `RoundRobinLB.java` & `RandomLB.java`: Durum tutmayan referans algoritmalar.
* `SoftmaxLB.java`: Pekiştirmeli öğrenme tabanlı akıllı yük dengeleyici.
* `Simulation.java`: 10.000 istek göndererek algoritmaların gecikme ve çalışma zamanı (runtime) analizlerini yapan test sınıfı.

## 🚀 Kurulum ve Çalıştırma

Projeyi yerel makinenizde çalıştırmak için:

1. Repoyu klonlayın:
   ```bash
   git clone [https://github.com/KULLANICI_ADIN/load-balancer-simulation.git](https://github.com/KULLANICI_ADIN/load-balancer-simulation.git)
