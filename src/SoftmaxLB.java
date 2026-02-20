import java.util.Random;

public class SoftmaxLB implements LoadBalancer {
    private int numServers;
    private double[] Q; // Her sunucunun Kalite Puanı (Tahmini Ödülü)
    private double tau; // Sıcaklık (Temperature) - Keşif ve Sömürü dengesi
    private double alpha; // Öğrenme Hızı (Step-size) - Zamanla değişen yapıya adaptasyon için
    private Random random;

    // Yapıcı Metot
    public SoftmaxLB(int numServers, double tau, double alpha) {
        this.numServers = numServers;
        this.Q = new double[numServers]; // Başlangıçta tüm Q değerleri 0.0 olur
        this.tau = tau;
        this.alpha = alpha;
        this.random = new Random();
    }

    @Override
    public int selectServer() {
        // --- 1. ADIM: NÜMERİK STABİLİTE İÇİN EN BÜYÜK Q DEĞERİNİ BUL (SOFTMAX TRICK) ---
        double maxQ = Q[0];
        for (int i = 1; i < numServers; i++) {
            if (Q[i] > maxQ) {
                maxQ = Q[i];
            }
        }

        // --- 2. ADIM: OLASILIKLARI HESAPLA ---
        double[] probabilities = new double[numServers];
        double sumProbabilities = 0.0;

        for (int i = 0; i < numServers; i++) {
            // İşte o sihirli formül! maxQ'yu çıkararak Java'nın çökmesini (Overflow) engelliyoruz.
            // tau'ya bölerek de farkları keskinleştiriyor veya yumuşatıyoruz.
            probabilities[i] = Math.exp((Q[i] - maxQ) / tau);
            sumProbabilities += probabilities[i]; // Toplamı buluyoruz ki yüzdelik dilim çıkaralım
        }

        // --- 3. ADIM: RULET TEKERLEĞİ SEÇİMİ (ROULETTE WHEEL SELECTION) ---
        // Rastgele bir sayı üretiyoruz (0.0 ile 1.0 arası)
        double rand = random.nextDouble();
        double cumulativeProbability = 0.0;

        for (int i = 0; i < numServers; i++) {
            // Olasılığı yüzdelik dilime çeviriyoruz (Örn: 0.37 / 1.37)
            double normalizedProb = probabilities[i] / sumProbabilities;

            cumulativeProbability += normalizedProb;

            // Ürettiğimiz rastgele sayı bu dilimin içindeyse o sunucuyu seç!
            if (rand <= cumulativeProbability) {
                return i;
            }
        }

        return numServers - 1; // Güvenlik ağı (Hata olursa son sunucuyu dön)
    }

    @Override
    public void updateReward(int serverIndex, double latency) {
        // --- ÇOK ÖNEMLİ DETAY: NEGATİF ÖDÜL MANTIĞI ---
        // Softmax yüksek "Q" değerini sever. Ama biz "Gecikmeyi (Latency)" düşürmek istiyoruz.
        // Gecikme ne kadar düşükse, ödül o kadar YÜKSEK olmalı.
        // Bu yüzden Gecikmeyi EKSİ (-) ile çarparak ödüle çeviriyoruz!
        // (Örn: 50ms gecikme = -50 ödül. 10ms gecikme = -10 ödül. -10 > -50 olduğu için algoritma 10ms'yi tercih eder!)
        double reward = -latency;

        // --- 4. ADIM: NON-STATIONARY (ZAMANLA DEĞİŞEN) GÜNCELLEME (ALPHA FORMÜLÜ) ---
        // Yeni Q = Eski Q + Alpha * (Gerçekleşen Ödül - Eski Q)
        Q[serverIndex] = Q[serverIndex] + alpha * (reward - Q[serverIndex]);
    }
}
