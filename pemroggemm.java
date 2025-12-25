import java.time.LocalDate;
import java.util.*;

// ================= CLASS PENDUKUNG =================

class Layanan {
    String nama;
    double harga;
    
    public Layanan(String nama, double harga) {
        this.nama = nama;
        this.harga = harga;
    }
}

class Periksa {
    String poli;
    String noAntrian;
    ArrayList<String> daftarTindakan; 
    String tanggal;
    String gejala;
    double totalBiaya;

    public Periksa(String poli, String noAntrian, ArrayList<String> daftarTindakan, String gejala, double totalBiaya) {
        this.poli = poli;
        this.noAntrian = noAntrian;
        this.daftarTindakan = daftarTindakan;
        this.gejala = gejala;
        this.tanggal = LocalDate.now().toString();
        this.totalBiaya = totalBiaya;
    }
}

class Pasien {
    String id;
    String nama;
    String alamat;
    int usia;
    boolean isBPJS;
    ArrayList<Periksa> riwayatMedis = new ArrayList<>();

    public Pasien(String id, String nama, String alamat, int usia, boolean isBPJS) {
        this.id = id;
        this.nama = nama;
        this.alamat = alamat;
        this.usia = usia;
        this.isBPJS = isBPJS;
    }
}

class Transaksi {
    Pasien pasien;
    String poliTujuan;
    String noAntrian;
    ArrayList<String> itemTindakan; 
    double tagihanAkhir;

    public Transaksi(Pasien pasien, String poliTujuan, String noAntrian, ArrayList<String> itemTindakan, double tagihanAkhir) {
        this.pasien = pasien;
        this.poliTujuan = poliTujuan;
        this.noAntrian = noAntrian;
        this.itemTindakan = itemTindakan;
        this.tagihanAkhir = tagihanAkhir;
    }
}

// ================= CLASS UTAMA =================

public class pemroggemm { 

    static Scanner sc = new Scanner(System.in);
    
    static int globalIdCounter = 1000; 
    static int antrianUmum = 0;
    static int antrianGigi = 0;
    static final double BIAYA_ADMIN = 10000;

    static HashMap<String, Pasien> masterPasien = new HashMap<>();
    static HashMap<String, ArrayList<Layanan>> dataPoli = new HashMap<>();
    static ArrayList<Transaksi> listTransaksiHarian = new ArrayList<>();

    public static void main(String[] args) {
        setupKlinik(); 
        
        while (true) {
            System.out.println("\n===== KLINIK SEHAT TERPADU =====");
            System.out.println("1. Pendaftaran Pasien Baru");
            System.out.println("2. Pasien Lama (Check-in)");
            System.out.println("3. Pusat Data & Laporan");
            System.out.println("4. Admin (Tambah Layanan Baru)"); // FITUR BARU
            System.out.println("5. Keluar");
            System.out.print("Pilih Menu: ");
            
            int menu = inputAngka();

            switch (menu) {
                case 1 -> alurPasienBaru();
                case 2 -> alurPasienLama();
                case 3 -> subMenuLaporan();
                case 4 -> menuAdminTambahLayanan(); // Method Baru
                case 5 -> { System.out.println("Terima kasih."); return; }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    // ================= FITUR ADMIN (DINAMIS PENUH) =================
    static void menuAdminTambahLayanan() {
        System.out.println("\n--- MENU ADMIN: TAMBAH LAYANAN ---");
        System.out.println("Ingin menambah layanan di poli mana?");
        System.out.println("1. Poli Umum");
        System.out.println("2. Poli Gigi");
        System.out.print("Pilih: ");
        int pil = inputAngka();
        
        String poliTarget = "";
        if (pil == 1) poliTarget = "Poli Umum";
        else if (pil == 2) poliTarget = "Poli Gigi";
        else {
            System.out.println("Poli tidak valid.");
            return;
        }

        System.out.print("Masukkan Nama Tindakan Baru: ");
        String namaBaru = sc.nextLine();
        
        System.out.print("Masukkan Harga Tindakan: ");
        int hargaBaru = inputAngka();

        // LOGIKA MENAMBAHKAN DATA SECARA DINAMIS
        // Kita ambil list layanan yang ada, lalu kita .add() layanan baru
        ArrayList<Layanan> listLayanan = dataPoli.get(poliTarget);
        listLayanan.add(new Layanan(namaBaru, hargaBaru));

        System.out.println("[SUKSES] Layanan '" + namaBaru + "' berhasil ditambahkan ke " + poliTarget);
    }

    // ================= FITUR 3: SUB-MENU LAPORAN =================
    static void subMenuLaporan() {
        while (true) {
            System.out.println("\n--- PUSAT DATA & LAPORAN ---");
            System.out.println("1. Laporan Transaksi Harian");
            System.out.println("2. Cari Rekam Medis Pasien");
            System.out.println("3. Kembali");
            System.out.print("Pilih: ");
            
            int sub = inputAngka();
            if (sub == 1) lihatTransaksiHarian();
            else if (sub == 2) cariHistoriPasien();
            else if (sub == 3) return;
            else System.out.println("Pilihan salah.");
        }
    }

    static void cariHistoriPasien() {
        System.out.print("\nMasukkan ID Pasien: ");
        String cariId = sc.nextLine();

        if (masterPasien.containsKey(cariId)) {
            Pasien p = masterPasien.get(cariId);
            System.out.println("\n=== REKAM MEDIS: " + p.nama + " (" + p.id + ") ===");
            if (p.riwayatMedis.isEmpty()) {
                System.out.println("(Belum ada riwayat)");
            } else {
                for (Periksa r : p.riwayatMedis) {
                    System.out.println("---------------------------------");
                    System.out.println("Tgl: " + r.tanggal + " | Poli: " + r.poli + " | Antrian: " + r.noAntrian);
                    System.out.println("Keluhan: " + r.gejala);
                    System.out.println("Tindakan: " + r.daftarTindakan);
                    System.out.println("Biaya: Rp" + (int)r.totalBiaya);
                }
            }
        } else {
            System.out.println("Data tidak ditemukan.");
        }
    }

    static void lihatTransaksiHarian() {
        System.out.println("\n=== LAPORAN TRANSAKSI HARI INI ===");
        if (listTransaksiHarian.isEmpty()) {
            System.out.println("Belum ada transaksi.");
            return;
        }

        double totalOmset = 0;
        System.out.printf("%-10s %-15s %-10s %-10s %-15s\n", "No Antri", "Pasien", "Tipe", "Poli", "Total");
        System.out.println("---------------------------------------------------------------");
        
        for (Transaksi t : listTransaksiHarian) {
            System.out.printf("%-10s %-15s %-10s %-10s Rp%,.0f\n", 
                t.noAntrian, 
                t.pasien.nama, 
                (t.pasien.isBPJS ? "BPJS" : "Umum"),
                t.poliTujuan, 
                t.tagihanAkhir);
            totalOmset += t.tagihanAkhir;
        }
        System.out.println("---------------------------------------------------------------");
        System.out.printf("TOTAL PENDAPATAN HARI INI: Rp%,.0f\n", totalOmset);
    }

    // ================= ALUR 1: PASIEN BARU =================
    static void alurPasienBaru() {
        System.out.println("\n--- REGISTRASI PASIEN BARU ---");
        System.out.print("Nama Lengkap : ");
        String nama = sc.nextLine();
        System.out.print("Alamat       : ");
        String alamat = sc.nextLine();
        System.out.print("Usia         : ");
        int usia = inputAngka();
        
        System.out.println("Tipe Pasien: (1) Umum / (2) BPJS");
        System.out.print("Pilih: ");
        boolean isBPJS = (inputAngka() == 2);

        globalIdCounter++;
        String idBaru = (isBPJS ? "B" : "") + globalIdCounter;

        Pasien p = new Pasien(idBaru, nama, alamat, usia, isBPJS);
        masterPasien.put(idBaru, p);

        System.out.println("\n[SUKSES] ID KARTU ANDA: " + idBaru);
        
        System.out.print("\nMasukkan Keluhan/Gejala Awal: ");
        String gejala = sc.nextLine();

        prosesPoliDanTindakan(p, gejala);
    }

    // ================= ALUR 2: PASIEN LAMA =================
    static void alurPasienLama() {
        System.out.println("\n--- PASIEN LAMA (CHECK-IN) ---");
        System.out.print("Masukkan ID Pasien: ");
        String id = sc.nextLine();

        if (!masterPasien.containsKey(id)) {
            System.out.println("[ERROR] Data pasien tidak ditemukan!");
            return;
        }

        Pasien p = masterPasien.get(id);
        System.out.println("Selamat Datang kembali, " + p.nama);

        System.out.print("\nKeluhan/Gejala hari ini? ");
        String gejala = sc.nextLine();

        prosesPoliDanTindakan(p, gejala);
    }

    // ================= PROSES INTI =================
    static void prosesPoliDanTindakan(Pasien p, String gejala) {
        System.out.println("\n=== PILIH POLI TUJUAN ===");
        System.out.println("1. Poli Umum");
        System.out.println("2. Poli Gigi");
        System.out.print("Pilih: ");
        int pil = inputAngka();

        String poli = "";
        String kodeAntrian = "";

        if (pil == 1) {
            poli = "Poli Umum";
            antrianUmum++;
            kodeAntrian = String.format("U-%02d", antrianUmum);
        } else if (pil == 2) {
            poli = "Poli Gigi";
            antrianGigi++;
            kodeAntrian = String.format("G-%02d", antrianGigi);
        } else {
            System.out.println("Poli tidak valid.");
            return;
        }

        System.out.println("\n--- TIKET: " + kodeAntrian + " (" + poli + ") ---");
        
        ArrayList<Layanan> listLayanan = dataPoli.get(poli);
        ArrayList<String> keranjangTindakan = new ArrayList<>();
        double totalHargaTindakan = 0;
        boolean tambahLagi = true;

        while (tambahLagi) {
            System.out.println("\n--- Daftar Tindakan di " + poli + " ---");
            for (int i = 0; i < listLayanan.size(); i++) {
                Layanan l = listLayanan.get(i);
                System.out.printf("%d. %-20s (Rp%,.0f)\n", (i + 1), l.nama, l.harga);
            }

            System.out.print("Pilih Tindakan (Nomor): ");
            int idx = inputAngka();

            if (idx >= 1 && idx <= listLayanan.size()) {
                Layanan dipilih = listLayanan.get(idx - 1);
                keranjangTindakan.add(dipilih.nama);
                totalHargaTindakan += dipilih.harga;
                System.out.println("-> [OK] " + dipilih.nama + " ditambahkan.");
            } else {
                System.out.println("Pilihan salah.");
            }

            System.out.print("Tambah tindakan lain? (y/n): ");
            String jawab = sc.nextLine();
            if (!jawab.equalsIgnoreCase("y")) tambahLagi = false;
        }

        if (keranjangTindakan.isEmpty()) {
            System.out.println("Batal.");
            return; 
        }

        double admin = BIAYA_ADMIN;
        if (p.isBPJS) {
            totalHargaTindakan = 0;
            admin = 0;
            System.out.println("\n[INFO BPJS] Biaya GRATIS.");
        }
        double totalBayar = totalHargaTindakan + admin;

        p.riwayatMedis.add(new Periksa(poli, kodeAntrian, new ArrayList<>(keranjangTindakan), gejala, totalBayar));
        
        Transaksi trx = new Transaksi(p, poli, kodeAntrian, new ArrayList<>(keranjangTindakan), totalBayar);
        listTransaksiHarian.add(trx);

        cetakStruk(trx);
    }

    static void cetakStruk(Transaksi t) {
        System.out.println("\n=== STRUK PEMBAYARAN ===");
        System.out.println("No Antri    : " + t.noAntrian);
        System.out.println("Pasien      : " + t.pasien.nama);
        System.out.println("Rincian     : " + t.itemTindakan);
        System.out.printf("TOTAL BAYAR : Rp%,.0f\n", t.tagihanAkhir);
        System.out.println("========================");
    }

    // ================= HELPER & SETUP =================
    static int inputAngka() {
        try { return Integer.parseInt(sc.nextLine()); } 
        catch (NumberFormatException e) { return -1; }
    }

    static void setupKlinik() {
        dataPoli.put("Poli Umum", new ArrayList<>(Arrays.asList(
            new Layanan("Konsultasi Dokter", 40000),
            new Layanan("Cek Darah", 120000),
            new Layanan("Suntik Vaksin", 200000),
            new Layanan("Suntik Vitamin", 30000)
        )));

        dataPoli.put("Poli Gigi", new ArrayList<>(Arrays.asList(
            new Layanan("Cabut Gigi", 150000),
            new Layanan("Pemasangan Behel", 125000),
            new Layanan("Tambal Gigi", 800000),
            new Layanan("Pembersihan Karang Gigi", 200000)
        )));
    }
}