package baitapatbmtt;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Scanner;
import java.io.*;
import java.util.Arrays;
import java.security.MessageDigest;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.PrintWriter;
public class BaiTapATBMTT {
    static Scanner sc = new Scanner(System.in);
    static SecureRandom random = new SecureRandom(); 
    static BigInteger p, q, n, phi, e, d;
    static boolean cheDoThuCong = true;
    static ArrayList<BigInteger> banMaThuCong = new ArrayList<>();
    static String banMaTuDong = "";

    // =====================================
    // KIEM TRA SO NGUYEN TO
    // =====================================
    static boolean KiemTraSoNguyenTo(BigInteger n) {
        return n.isProbablePrime(100);
    }

    // =====================================
    // EUCLID
    // =====================================
    static BigInteger gcd(BigInteger a, BigInteger b) {
        while (!b.equals(BigInteger.ZERO)) {
            BigInteger r = a.mod(b);
            a = b;
            b = r;
        }
        return a;
    }

    // =====================================
    // EUCLID MO RONG
    // =====================================
    static BigInteger EuclidMR(BigInteger a,BigInteger b, BigInteger[] xy) {
        if (b.equals(BigInteger.ZERO)) {
            xy[0] = BigInteger.ONE;
            xy[1] = BigInteger.ZERO;
            return a;
        }
        BigInteger[] temp = new BigInteger[2];
        BigInteger d = EuclidMR(b,a.mod(b),temp);
        xy[0] = temp[1];
        xy[1] = temp[0].subtract(a.divide(b).multiply(temp[1]));
        return d;
    }

    // =====================================
    // TIM NGHICH DAO MODULO
    // =====================================
    static BigInteger TimNghichDaoModulo(BigInteger e, BigInteger phi) {
        BigInteger[] xy = new BigInteger[2];
        BigInteger g = EuclidMR(e,phi,xy);
        if (!g.equals(BigInteger.ONE))
            return BigInteger.valueOf(-1);
        return xy[0].mod(phi);
    }

    // =====================================
    // LUY THUA MODULO NHANH
    // =====================================
    static BigInteger LuyThuaModulo(BigInteger a, BigInteger b, BigInteger mod) {
        BigInteger result = BigInteger.ONE;
        a = a.mod(mod);
        while (b.compareTo(BigInteger.ZERO) > 0) {
            if (b.testBit(0)) {
                result = result.multiply(a).mod(mod);
            }
            a = a.multiply(a).mod(mod);
            b = b.shiftRight(1);
        }
        return result;
    }

    // =====================================
    // HIEN THI THONG TIN KHOA
    // =====================================
    static void HienThiThongTinKhoa() {
        System.out.println("\n===== THONG TIN KHOA =====");
        System.out.println("\np = ");
        System.out.println(p);
        System.out.println("So chu so cua p = "+ p.toString().length());
        System.out.println("So bit cua p = "+ p.bitLength());
        System.out.println("\nq = ");
        System.out.println(q);
        System.out.println("So chu so cua q = "+ q.toString().length());
        System.out.println("So bit cua q = "+ q.bitLength());
        System.out.println("\nn = ");
        System.out.println(n);
        System.out.println("So chu so cua n = "+ n.toString().length());
        System.out.println("So bit cua n = "+ n.bitLength());

        System.out.println("\n===== PUBLIC KEY =====");
        System.out.println("e = " + e);
        System.out.println("n = " + n);

        System.out.println("\n===== PRIVATE KEY =====");
        System.out.println("d = " + d);
        System.out.println("n = " + n);
    }

    // =====================================
    // SINH KHOA THU CONG
    // =====================================
    static void SinhKhoaThuCong() {
        cheDoThuCong = true;
        do {
            System.out.print("Nhap so nguyen to p = ");
            p = new BigInteger(sc.nextLine());
        } while (!KiemTraSoNguyenTo(p));
        do {
            System.out.print("Nhap so nguyen to q (q!=p) = ");
            q = new BigInteger(sc.nextLine());
        }while (!KiemTraSoNguyenTo(q) || q.equals(p));
        n = p.multiply(q);
        phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        do {
            System.out.print("Nhap e = ");
            e = new BigInteger(sc.nextLine());
        } while (e.compareTo(BigInteger.ONE) <= 0 || e.compareTo(phi) >= 0 ||!gcd(e, phi).equals(BigInteger.ONE));
        d = TimNghichDaoModulo(e,phi);
        HienThiThongTinKhoa();
    }

    // =====================================
    // SINH KHOA TU DONG
    // =====================================
    static void SinhKhoaTuDong() {
        cheDoThuCong = false;
        p = BigInteger.probablePrime(1024,random);
        do {
            q = BigInteger.probablePrime(1024,random);
        } while (p.equals(q));
        n = p.multiply(q);
        phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        e = BigInteger.valueOf(65537);
        d = TimNghichDaoModulo(e,phi);
        HienThiThongTinKhoa();
    }

    // =====================================
    // MA HOA RSA
    // =====================================
    static BigInteger MaHoa(BigInteger M) {
        return LuyThuaModulo(M, e, n);
    }

    // =====================================
    // GIAI MA RSA
    // =====================================
    static BigInteger GiaiMa(BigInteger C) {
        return LuyThuaModulo(C, d, n);
    }
    
    // =====================================
    // TINH SHA-256
    // =====================================
    static String TinhSHA256(String duongDan) {
        try {
            byte[] data = Files.readAllBytes(Paths.get(duongDan));
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x",b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }       
    }
    
    // =====================================
    // MA HOA FILE
    // =====================================
    static void MaHoaFile() {
        try {
            System.out.print("Nhap duong dan file .txt: ");
            String tenFile = sc.nextLine();
            FileInputStream fis = new FileInputStream(tenFile);
           PrintWriter pw = new PrintWriter(new FileWriter(tenFile + ".enc"));
            int blockSize = 100;
            byte[] buffer = new byte[blockSize];
            int bytesRead;
            while ((bytesRead =fis.read(buffer)) != -1) {
                byte[] block = Arrays.copyOf(buffer,bytesRead);
                BigInteger M = new BigInteger(1,block);
                BigInteger C = MaHoa(M);
                    pw.println(C);
            }
            fis.close();
            pw.close();
            String hash = TinhSHA256(tenFile);
            PrintWriter pwHash = new PrintWriter(new FileWriter(tenFile + ".hash"));
            pwHash.println(hash);
            pwHash.close();
            System.out.println("Da luu SHA-256 tai: " + tenFile + ".hash");
            System.out.println("Da ma hoa file!");
            System.out.println("File tao ra: " + tenFile + ".enc");
        } catch (Exception ex) {
            System.out.println("Loi: " + ex.getMessage());
        }
    }

    // =====================================
    // GIAI MA FILE
    // =====================================
    static void GiaiMaFile() {
        try {
            System.out.print("Nhap file .enc: ");
            String tenFile = sc.nextLine();
            BufferedReader br = new BufferedReader(new FileReader(tenFile));
            FileOutputStream fos = new FileOutputStream(tenFile + ".restore");
            try {
                String line;
                while ((line = br.readLine()) != null) {
                    BigInteger C = new BigInteger(line);
                    BigInteger M = GiaiMa(C);
                    byte[] block = M.toByteArray();
                    if (block.length > 1 && block[0] == 0) {
                        block = Arrays.copyOfRange(block,1,block.length);
                    }
                    fos.write(block);
                }
            } catch (EOFException ex) {
            }
            br.close();
            fos.close();
            System.out.println("Da giai ma file!");
            System.out.println("File tao ra: " + tenFile + ".restore");
            try {
                String hashMoi = TinhSHA256(tenFile + ".restore");
                BufferedReader brHash = new BufferedReader(new FileReader(tenFile.replace(".enc", "")+ ".hash"));
                String hashGoc =brHash.readLine();
                brHash.close();
                if (hashMoi.equals(hashGoc)) {
                    System.out.println("File KHONG bi chinh sua.");
                } 
                else {
                System.out.println("CANH BAO: File da bi thay doi!");
                }
            } catch (Exception ex) {
                System.out.println("Khong tim thay file hash!");
            }
        } catch (Exception ex) {
            System.out.println("Loi: " + ex.getMessage());
        }
    }
    
    // =====================================
    // LUU KHOA
    // =====================================
    static void LuuKhoa() {
    try {
        PrintWriter pub = new PrintWriter(new FileWriter("public.key"));
        pub.println(e);
        pub.println(n);
        pub.close();
        PrintWriter pri = new PrintWriter(new FileWriter("private.key"));
        pri.println(p);
        pri.println(q);
        pri.println(d);
        pri.println(n);
        pri.close();
        System.out.println("Da luu khoa!");
    } catch (Exception ex) {
        System.out.println(ex.getMessage());
    }
}
    static void LuuHashKhoa() {
    try {
        String hashPub = TinhSHA256("public.key");
        PrintWriter pw1 = new PrintWriter(new FileWriter("public.key.hash"));
        pw1.println(hashPub);
        pw1.close();
        String hashPri = TinhSHA256("private.key");
        PrintWriter pw2 = new PrintWriter(new FileWriter("private.key.hash"));
        pw2.println(hashPri);
        pw2.close();
    } catch (Exception ex) {
        System.out.println(ex.getMessage());
    }
    }
    
    // =====================================
    // KIEM TRA KHOA
    // =====================================
    static boolean KiemTraToanVenKhoa() {
    try {
        String hashPubMoi = TinhSHA256("public.key");
        String hashPriMoi = TinhSHA256("private.key");
        BufferedReader br1 = new BufferedReader(new FileReader("public.key.hash"));
        BufferedReader br2 = new BufferedReader(new FileReader("private.key.hash"));
        String hashPubCu = br1.readLine();
        String hashPriCu = br2.readLine();
        br1.close();
        br2.close();
        return hashPubMoi.equals(hashPubCu) && hashPriMoi.equals(hashPriCu);
    } catch (Exception ex) {
        return false;
        }
}
    
    // =====================================
    // DOC KHOA
    // =====================================
    static void DocKhoa() {
        if (!KiemTraToanVenKhoa()) {
        System.out.println("CANH BAO: Khoa da bi thay doi!");
        return;
    }
    try {
        BufferedReader pub = new BufferedReader(new FileReader("public.key"));
        e = new BigInteger(pub.readLine());
        n = new BigInteger(pub.readLine());
        pub.close();
        BufferedReader pri = new BufferedReader(new FileReader("private.key"));
        p = new BigInteger(pri.readLine());
        q = new BigInteger(pri.readLine());
        d = new BigInteger(pri.readLine());
        n = new BigInteger(pri.readLine());
        phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        pri.close();
        if (!e.multiply(d).mod(phi).equals(BigInteger.ONE)) {
            System.out.println("Khoa khong hop le!");
            return;
        }
            System.out.println("Doc khoa thanh cong!");
            HienThiThongTinKhoa();
        } catch (Exception ex) {
            System.out.println("Khong tim thay file khoa!");
        }
}
    static boolean DaCoKhoa() {
        return e != null && d != null && n != null;
}

    // =====================================
    // MAIN
    // =====================================
    public static void main(String[] args) {
        int lc;
        do {
            System.out.println("\n===== MENU RSA =====");
            System.out.println("|1. Sinh khoa moi     |");
            System.out.println("|2. Luu khoa ra file  |");
            System.out.println("|3. Doc khoa tu file  |");
            System.out.println("|4. Ma hoa chuoi      |");
            System.out.println("|5. Giai ma chuoi     |");
            System.out.println("|6. Ma hoa file       |");
            System.out.println("|7. Giai ma file      |");
            System.out.println("|8. Thoat             |");
            System.out.println("-----------------------");
            System.out.print("Moi chon: ");
            lc = Integer.parseInt(sc.nextLine());
            switch (lc) {
                case 1:
                    System.out.println("===== Lua chon khoa RSA =====");
                    System.out.println("1. Sinh khoa thu cong");
                    System.out.println("2. Sinh khoa tu dong 2048 bit");
                    System.out.print("Moi chon: ");
                    int k = Integer.parseInt(sc.nextLine());
                    if (k == 1)
                        SinhKhoaThuCong();
                    else
                        SinhKhoaTuDong();
                    break;
                case 2:
                    if (!DaCoKhoa()) {
                        System.out.println("Chua co khoa!");
                        break;
                    }
                    LuuKhoa();
                    LuuHashKhoa();
                    break;
                case 3:
                    DocKhoa();
                    break;
                case 4:
                    if (!DaCoKhoa()) {
                        System.out.println("Hay sinh hoac doc khoa!");
                    break;
                    }
                    System.out.print("Nhap chuoi: ");
                    String banRo = sc.nextLine();
                    if (cheDoThuCong) {
                        banMaThuCong.clear();
                        System.out.println("\nBan ma:");
                        for (char c : banRo.toCharArray()) {
                            BigInteger M = BigInteger.valueOf((int) c);
                            BigInteger C = MaHoa(M);
                            banMaThuCong.add(C);
                            System.out.print(C + " ");
                        }
                        System.out.println();
                    }
                    else {
                        BigInteger M = new BigInteger(1,banRo.getBytes());
                        if (M.compareTo(n)>= 0) {
                            System.out.println("Thong diep qua dai!");
                            break;
                        }
                        BigInteger C = MaHoa(M);
                        banMaTuDong = Base64.getEncoder().encodeToString(C.toByteArray());
                        System.out.println("\nGia tri BigInteger sau ma hoa:");
                        System.out.println(C);
                        System.out.println("\nBan ma Base64:");
                        System.out.println(banMaTuDong);
                    }
                    break;
                case 5:
                    if (!DaCoKhoa()) {
                    System.out.println("Hay sinh hoac doc khoa!");
                    break;
                    }
                    if (cheDoThuCong) {
                        if (banMaThuCong.isEmpty()) {
                            System.out.println("Chua co ban ma!");
                            break;
                        }
                        String giaiMa = "";
                        for (BigInteger C : banMaThuCong) {
                            BigInteger M = GiaiMa(C);
                            giaiMa += (char)M.intValue();
                        }
                        System.out.println("\nBan ro:");
                        System.out.println(giaiMa);
                    }
                    else {
                        if (banMaTuDong.isEmpty()) {
                            System.out.println("Chua co ban ma!");
                            break;
                        }
                        BigInteger C = new BigInteger(Base64.getDecoder().decode(banMaTuDong));
                        BigInteger M =GiaiMa(C);
                        System.out.println("\nBan ro:");
                        System.out.println(new String(M.toByteArray()));
                    }
                    break;
                case 6:
                    if (!DaCoKhoa()) {
                        System.out.println("Hay sinh hoac doc khoa!");
                        break;
                    }
                    MaHoaFile();
                    break;
                case 7:
                    if (!DaCoKhoa()) {
                        System.out.println("Hay sinh hoac doc khoa!");
                        break;
                    }
                    GiaiMaFile();
                    break;
                case 8:
                    System.out.println("Ket thuc!");
                    break;
                default:
                    System.out.println("Lua chon khong hop le!");
                }
        } while (lc != 8);
    }
}