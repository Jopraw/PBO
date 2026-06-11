package id.ac.kampus.tiket.entity;

public class Tiket {
    private String kodeTiket;
    private String tujuan;
    private double harga;
    private int stokKursi;

    public Tiket() {}

    public Tiket(String kodeTiket, String tujuan, double harga, int stokKursi) {
        this.kodeTiket = kodeTiket;
        this.tujuan = tujuan;
        this.harga = harga;
        this.stokKursi = stokKursi;
    }

    // Getters and Setters
    public String getKodeTiket() { return kodeTiket; }
    public void setKodeTiket(String kodeTiket) { this.kodeTiket = kodeTiket; }

    public String getTujuan() { return tujuan; }
    public void setTujuan(String tujuan) { this.tujuan = tujuan; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public int getStokKursi() { return stokKursi; }
    public void setStokKursi(int stokKursi) { this.stokKursi = stokKursi; }
}