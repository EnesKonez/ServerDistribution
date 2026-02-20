public class Main {
    public static void main(String[] args) {
        int numServers = 5; // Kümemizdeki (Cluster) toplam sunucu sayısı
        int numRequests = 10000; // Göndereceğimiz toplam istek sayısı

        System.out.println("--- Dağıtık Sistem Yük Dengeleme Simülasyonu ---");
        System.out.println("Toplam İstek Sayısı: " + numRequests);
        System.out.println("Sunucu Sayısı: " + numServers + "\n");
        System.out.println("Testler Başlıyor...\n");

        // --- 1. TEST: ROUND-ROBIN ---
        // Adil olması için her teste sıfır, yepyeni sunucularla başlıyoruz
        Server[] serversRR = createServers(numServers);
        LoadBalancer rrLB = new RoundRobinLB(numServers);
        runTest("Round-Robin", rrLB, serversRR, numRequests);

        // --- 2. TEST: RANDOM ---
        Server[] serversRandom = createServers(numServers);
        LoadBalancer randomLB = new RandomLB(numServers);
        runTest("Random", randomLB, serversRandom, numRequests);

        // --- 3. TEST: SOFTMAX (ANA BOSS) ---
        Server[] serversSoftmax = createServers(numServers);
        // tau (sıcaklık) = 1.0, alpha (öğrenme hızı) = 0.1 verdik
        LoadBalancer softmaxLB = new SoftmaxLB(numServers, 1.0, 0.1);
        runTest("Softmax", softmaxLB, serversSoftmax, numRequests);
    }

    /**
     * Her testin adil olması için, aynı hızlara ve gürültüye sahip
     * sunucuları baştan üreten fabrika metodu (Factory Method).
     */
    private static Server[] createServers(int numServers) {
        Server[] servers = new Server[numServers];

        // Kasıtlı olarak farklı kalitelerde sunucular oluşturuyoruz ki
        // Softmax'in zekası ortaya çıksın!
        // Parametreler: (ID, Başlangıç Hızı ms, Gürültü/Dalgalanma ms)
        servers[0] = new Server(0, 20.0, 2.0);  // Çok Hızlı, stabil
        servers[1] = new Server(1, 50.0, 5.0);  // Orta
        servers[2] = new Server(2, 120.0, 15.0); // Çok Yavaş, çok dalgalı
        servers[3] = new Server(3, 40.0, 4.0);  // Hızlı
        servers[4] = new Server(4, 85.0, 8.0);  // Yavaş

        return servers;
    }

    /**
     * İstenilen algoritmayı çalıştıran, gecikmeleri toplayan ve
     * çalışma zamanını (runtime) analiz eden ana test motoru.
     */
    private static void runTest(String algorithmName, LoadBalancer lb, Server[] servers, int numRequests) {
        // Çalışma zamanı (Runtime) analizi için kronometreyi başlat
        long startTime = System.currentTimeMillis();

        double totalLatency = 0.0;

        // Müşteriler (İstekler) gelmeye başlıyor!
        for (int i = 0; i < numRequests; i++) {

            // 1. Adım: Şef Garsona sor (Kimi seçelim?)
            int selectedServerIndex = lb.selectServer();

            // 2. Adım: İsteği seçilen sunucuya yolla ve işin ne kadar sürdüğünü (gecikmeyi) al
            double latency = servers[selectedServerIndex].getResponseTime();

            // 3. Adım: Toplam bekleme süresine ekle
            totalLatency += latency;

            // 4. Adım: Garsona geri bildirim ver (Sadece Softmax bunu ciddiye alıp kendini güncelleyecek)
            lb.updateReward(selectedServerIndex, latency);
        }

        // Kronometreyi durdur
        long endTime = System.currentTimeMillis();
        long runtime = (endTime - startTime);

        // Sonuçları Ekrana Yazdır
        System.out.println(">>> Algoritma: " + algorithmName);
        System.out.printf("Toplam Gecikme (Latency): %,.2f ms\n", totalLatency);
        System.out.printf("Ortalama Gecikme: %.2f ms/istek\n", (totalLatency / numRequests));
        System.out.println("Çalışma Zamanı (Code Runtime): " + runtime + " ms");
        System.out.println("--------------------------------------------------");
    }
}