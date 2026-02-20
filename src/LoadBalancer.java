public interface LoadBalancer {

    /**
     * Gelen isteği yönlendirmek için en uygun sunucunun indeksini (ID'sini) seçer.
     * Restoran Analojisi: Şef garsonun siparişi kime vereceğine karar anı.
     * @return Seçilen sunucunun indeksi
     */
    int selectServer();

    /**
     * Seçilen sunucunun verdiği yanıta (gecikmeye) göre algoritmanın kendini güncellemesini sağlar.
     * Restoran Analojisi: Siparişin ne kadar sürede çıktığını not alıp aşçının puanını güncelleme.
     * (Round-Robin ve Random bu metodu umursamayacak ama Softmax Q değerlerini burada güncelleyecek)
     * * @param serverIndex İşlemi yapan sunucunun indeksi
     * @param latency Sunucunun isteği yanıtlama süresi (milisaniye)
     */
    void updateReward(int serverIndex, double latency);
}
