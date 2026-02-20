public class RoundRobinLB implements LoadBalancer {
    private int numServers; // Toplam sunucu sayısı
    private int currentIndex; // Sıranın kimde olduğunu tutan değişken

    // Yapıcı metot (Kaç sunucu olduğunu baştan bilmesi lazım)
    public RoundRobinLB(int numServers) {
        this.numServers = numServers;
        this.currentIndex = 0; // İlk istek 0. indeksteki (1.) sunucuya gidecek
    }

    @Override
    public int selectServer() {
        int selected = currentIndex;
        // Modülo (%) operatörü hayat kurtarır. Eğer 5 sunucu varsa (0,1,2,3,4),
        // 4'ten sonra 5'e geçmek yerine tekrar 0'a dönmesini sağlar.
        currentIndex = (currentIndex + 1) % numServers;
        return selected;
    }

    @Override
    public void updateReward(int serverIndex, double latency) {
        // İÇİ BOŞ! Neden? Çünkü Round-Robin geçmişten ders almaz.
        // Sunucu 10 saatte de cevap verse, umrunda değildir. Sırası gelince yine ona yollar.
    }
}
