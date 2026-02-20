import java.util.Random;

public class Server {
    private int id; // Sunucunun kimliği (1. sunucu, 2. sunucu vb.)
    private double currentMeanLatency; // O anki ortalama gecikme süresi (milisaniye)
    private double noiseStdDev; // Dalgalanma (Gürültü) miktarı
    private Random random;

    // Yapıcı Metot (Constructor) - Sunucuyu ilk oluşturduğumuzda çalışır
    public Server(int id, double initialMeanLatency, double noiseStdDev) {
        this.id = id;
        this.currentMeanLatency = initialMeanLatency;
        this.noiseStdDev = noiseStdDev;
        this.random = new Random();
    }

    // İstemciden istek geldiğinde çalışacak ve yanıt süresini döndürecek metot
    public double getResponseTime() {
        // 1. Gürültülü yanıt süresi hesapla (Gaussian/Normal dağılım kullanarak)
        double noise = random.nextGaussian() * noiseStdDev;
        double actualLatency = currentMeanLatency + noise;

        // Yanıt süresi negatif olamaz (zaman geriye akmaz), sıfırın altına düşerse ufak bir değer yap
        if (actualLatency < 1.0) {
            actualLatency = 1.0;
        }

        // 2. Non-stationary (Zamanla değişen) etkiyi simüle et (Random Walk)
        // Her istekten sonra sunucunun genel performansı çok hafif değişsin
        fluctuateLatency();

        return actualLatency;
    }

    // Sunucunun ortalama hızını zamanla değiştiren metot (Non-stationary özellik)
    private void fluctuateLatency() {
        // -0.5 ile +0.5 arasında rastgele bir değişim (drift) ekliyoruz
        double drift = (random.nextDouble() - 0.5);
        currentMeanLatency += drift;

        // Sunucu çok aşırı hızlanmasın veya mantıksız yavaşlamasın diye sınırlar koyalım
        if (currentMeanLatency < 10.0) currentMeanLatency = 10.0; // En az 10ms
        if (currentMeanLatency > 500.0) currentMeanLatency = 500.0; // En fazla 500ms
    }

    // Sunucunun ID'sini almak için
    public int getId() {
        return id;
    }
}
