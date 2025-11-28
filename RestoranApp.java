import java.util.Scanner;

public class RestoranApp {
    // Variabel Global
    static Scanner scanner = new Scanner(System.in);
    
    // Array untuk menyimpan Data Menu (Tipe data array adalah class 'Menu' yang ada di file sebelah)
    static Menu[] daftarMenu = new Menu[8]; 
    static int jumlahMenuSaatIni = 0; 

    // Array Parallel untuk keranjang
    static int[] keranjangPesanan; 

    public static void main(String[] args) {
        inisialisasiMenu();

        boolean isRunning = true;

        while (isRunning) {
            System.out.println("\n==================================");
            System.out.println("   APLIKASI RESTORAN SEDERHANA");
            System.out.println("==================================");
            System.out.println("1. Menu Pelanggan (Pesan Makanan)");
            System.out.println("2. Menu Manajemen (Admin)");
            System.out.println("3. Keluar");
            System.out.print("Pilih menu (1-3): ");
            
            String pilihan = scanner.nextLine();

            switch (pilihan) {
                case "1":
                    menuPelanggan();
                    break;
                case "2":
                    menuAdmin();
                    break;
                case "3":
                    System.out.println("Terima kasih.");
                    isRunning = false;
                    break;
                default:
                    System.out.println("Input tidak valid!");
            }
        }
    }

    // --- METHOD HELPER (INISIALISASI) ---
    static void inisialisasiMenu() {
        tambahKeArray(new Menu("Nasi Goreng", 25000, "Makanan"));
        tambahKeArray(new Menu("Ayam Bakar", 30000, "Makanan"));
        tambahKeArray(new Menu("Sate Ayam", 20000, "Makanan"));
        tambahKeArray(new Menu("Mie Goreng", 18000, "Makanan"));
        tambahKeArray(new Menu("Es Teh Manis", 5000, "Minuman"));
        tambahKeArray(new Menu("Jus Jeruk", 10000, "Minuman"));
        tambahKeArray(new Menu("Kopi Hitam", 8000, "Minuman"));
        tambahKeArray(new Menu("Air Mineral", 4000, "Minuman"));
    }

    static void tambahKeArray(Menu menuBaru) {
        if (jumlahMenuSaatIni >= daftarMenu.length) {
            Menu[] temp = new Menu[daftarMenu.length + 5];
            for (int i = 0; i < daftarMenu.length; i++) {
                temp[i] = daftarMenu[i];
            }
            daftarMenu = temp;
        }
        daftarMenu[jumlahMenuSaatIni] = menuBaru;
        jumlahMenuSaatIni++;
    }

    // --- METHOD MENAMPILKAN DAFTAR MENU ---
    static void tampilkanDaftarMenu() {
        System.out.println("\n--- DAFTAR MENU MAKANAN ---");
        for (int i = 0; i < jumlahMenuSaatIni; i++) {
            if (daftarMenu[i].kategori.equalsIgnoreCase("Makanan")) {
                System.out.printf("%d. %-20s : Rp %,d\n", (i + 1), daftarMenu[i].nama, daftarMenu[i].harga);
            }
        }

        System.out.println("\n--- DAFTAR MENU MINUMAN ---");
        for (int i = 0; i < jumlahMenuSaatIni; i++) {
            if (daftarMenu[i].kategori.equalsIgnoreCase("Minuman")) {
                System.out.printf("%d. %-20s : Rp %,d\n", (i + 1), daftarMenu[i].nama, daftarMenu[i].harga);
            }
        }
    }

    // --- MENU PELANGGAN ---
    static void menuPelanggan() {
        keranjangPesanan = new int[100]; 
        
        boolean memesan = true;
        while (memesan) {
            tampilkanDaftarMenu();
            System.out.println("\nKetik nama menu untuk memesan atau 'selesai' untuk bayar.");
            System.out.print("Input Pesanan: ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("selesai")) {
                memesan = false;
            } else {
                boolean ditemukan = false;
                for (int i = 0; i < jumlahMenuSaatIni; i++) {
                    if (daftarMenu[i].nama.equalsIgnoreCase(input)) {
                        System.out.print("Masukkan jumlah " + daftarMenu[i].nama + ": ");
                        try {
                            int qty = Integer.parseInt(scanner.nextLine());
                            if(qty > 0) {
                                keranjangPesanan[i] += qty;
                                System.out.println("Masuk keranjang.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Jumlah harus angka!");
                        }
                        ditemukan = true;
                        break;
                    }
                }
                if (!ditemukan) {
                    System.out.println("Menu tidak ditemukan!");
                }
            }
        }
        hitungTotalDanCetakStruk();
    }

    // --- HITUNG & CETAK STRUK ---
    static void hitungTotalDanCetakStruk() {
        int subTotal = 0;
        boolean adaMinuman = false;
        int hargaMinumanTermurah = Integer.MAX_VALUE;

        System.out.println("\n========== STRUK PESANAN ==========");
        boolean adaPesanan = false;
        for (int i = 0; i < jumlahMenuSaatIni; i++) {
            if (keranjangPesanan[i] > 0) {
                adaPesanan = true;
                int totalPerItem = daftarMenu[i].harga * keranjangPesanan[i];
                subTotal += totalPerItem;
                
                System.out.printf("%-18s x %d : Rp %,d\n", daftarMenu[i].nama, keranjangPesanan[i], totalPerItem);

                if (daftarMenu[i].kategori.equalsIgnoreCase("Minuman")) {
                    adaMinuman = true;
                    if (daftarMenu[i].harga < hargaMinumanTermurah) {
                        hargaMinumanTermurah = daftarMenu[i].harga;
                    }
                }
            }
        }

        if (!adaPesanan) {
            System.out.println("Belum ada pesanan.");
            return;
        }

        System.out.println("-----------------------------------");
        System.out.printf("Subtotal              : Rp %,d\n", subTotal);

        double diskonNominal = 0;
        String infoPromo = "";

        if (subTotal > 100000) {
            diskonNominal = subTotal * 0.10;
            infoPromo += "Diskon 10%";
        } 
        
        double potonganMinuman = 0;
        if (subTotal > 50000 && adaMinuman) {
            potonganMinuman = hargaMinumanTermurah;
            if (!infoPromo.isEmpty()) infoPromo += " & ";
            infoPromo += "Beli 1 Gratis 1 Minuman";
        }

        double totalSetelahDiskon = subTotal - diskonNominal - potonganMinuman;
        double pajak = totalSetelahDiskon * 0.10;
        int biayaLayanan = 20000;
        double grandTotal = totalSetelahDiskon + pajak + biayaLayanan;

        if (diskonNominal > 0) System.out.printf("Diskon (10%%)          : -Rp %,.0f\n", diskonNominal);
        if (potonganMinuman > 0) System.out.printf("Potongan Minuman      : -Rp %,.0f\n", potonganMinuman);
        if (!infoPromo.isEmpty()) System.out.println("Info Promo            : " + infoPromo);
        
        System.out.printf("Biaya Layanan         : Rp %,d\n", biayaLayanan);
        System.out.printf("Pajak (10%%)           : Rp %,.0f\n", pajak);
        System.out.println("-----------------------------------");
        System.out.printf("TOTAL BAYAR           : Rp %,.0f\n", grandTotal);
        System.out.println("===================================");
    }

    // --- MANAJEMEN MENU (ADMIN) ---
    static void menuAdmin() {
        boolean adminRunning = true;
        while (adminRunning) {
            System.out.println("\n--- MENU ADMIN ---");
            System.out.println("1. Tambah Menu");
            System.out.println("2. Ubah Harga");
            System.out.println("3. Hapus Menu");
            System.out.println("4. Kembali");
            System.out.print("Pilih: ");
            String pil = scanner.nextLine();

            if (pil.equals("1")) tambahMenuBaru();
            else if (pil.equals("2")) ubahHargaMenu();
            else if (pil.equals("3")) hapusMenuRestoran();
            else if (pil.equals("4")) adminRunning = false;
            else System.out.println("Input salah.");
        }
    }

    static void tambahMenuBaru() {
        System.out.print("Nama: ");
        String nama = scanner.nextLine();
        System.out.print("Harga: ");
        int harga = Integer.parseInt(scanner.nextLine());
        System.out.print("Kategori (Makanan/Minuman): ");
        String kat = scanner.nextLine();

        System.out.print("Simpan? (Ya/Tidak): ");
        if (scanner.nextLine().equalsIgnoreCase("Ya")) {
            tambahKeArray(new Menu(nama, harga, kat));
            System.out.println("Tersimpan.");
        }
    }

    static void ubahHargaMenu() {
        tampilkanDaftarMenu();
        System.out.print("No Menu yg diubah: ");
        int index = Integer.parseInt(scanner.nextLine()) - 1;
        
        if (index >= 0 && index < jumlahMenuSaatIni) {
            System.out.print("Harga Baru: ");
            int hargaBaru = Integer.parseInt(scanner.nextLine());
            System.out.print("Yakin? (Ya/Tidak): ");
            if (scanner.nextLine().equalsIgnoreCase("Ya")) {
                daftarMenu[index].harga = hargaBaru;
                System.out.println("Harga berubah.");
            }
        }
    }

    static void hapusMenuRestoran() {
        tampilkanDaftarMenu();
        System.out.print("No Menu dihapus: ");
        int index = Integer.parseInt(scanner.nextLine()) - 1;

        if (index >= 0 && index < jumlahMenuSaatIni) {
            System.out.print("Yakin HAPUS? (Ya/Tidak): ");
            if (scanner.nextLine().equalsIgnoreCase("Ya")) {
                for (int i = index; i < jumlahMenuSaatIni - 1; i++) {
                    daftarMenu[i] = daftarMenu[i + 1];
                }
                daftarMenu[jumlahMenuSaatIni - 1] = null;
                jumlahMenuSaatIni--;
                System.out.println("Terhapus.");
            }
        }
    }
}