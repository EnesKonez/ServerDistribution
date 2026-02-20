import java.util.Random;

public class RandomLB implements LoadBalancer {
    private int numServers; // Toplam sunucu sayısı
    private Random random;

    // Yapıcı metot
    public RandomLB(int numServers) {
        this.numServers = numServers;
        this.random = new Random();
    }

    @Override
    public int selectServer() {
        // 0 ile (numServers - 1) arasında rastgele bir sayı (indeks) seçer
        return random.nextInt(numServers);
    }

    @Override
    public void updateReward(int serverIndex, double latency) {
        // İÇİ BOŞ! Tıpkı Round-Robin gibi, Random algoritması da
        // sunucuların gecikme sürelerinden (latency) hiçbir şey öğrenmez.
    }
}
