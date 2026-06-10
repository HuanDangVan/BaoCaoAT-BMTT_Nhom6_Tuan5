#include <iostream>
#include <cmath>
#include <string>
#include <vector>
#include <cstdlib>
#include <ctime>
#include <fstream> // Thư viện bắt buộc để đọc ghi file

using namespace std;

//Hàm kiểm tra số nguyên tố bằng phương pháp tối ưu căn bậc hai
bool isPrime(long long n) {
    if (n <= 1) return false;
    if (n <= 3) return true;
    if (n % 2 == 0 || n % 3 == 0) return false;
    for (long long i = 5; i * i <= n; i += 6) {
        if (n % i == 0 || n % (i + 2) == 0) return false;
    }
    return true;
}

// Hàm tính ước chung lớn nhất (ƯCLN) để tìm số e nguyên tố cùng nhau với phi(n)
long long gcd(long long a, long long b) {
    while (b != 0) {
        long long t = b;
        b = a % b;
        a = t;
    }
    return a;
}

// Thuật toán Euclid mở rộng để tính nghịch đảo mô-đun
long long extended_gcd(long long a, long long b, long long &x, long long &y) {
    if (b == 0) {
        x = 1;
        y = 0;
        return a;
    }
    long long x1, y1;
    long long d = extended_gcd(b, a % b, x1, y1);
    x = y1;
    y = x1 - y1 * (a / b);
    return d;
}

// Hàm tìm khóa bí mật d (d = e^(-1) mod phi)
long long mod_inverse(long long e, long long phi) {
    long long x, y;
    long long g = extended_gcd(e, phi, x, y);
    if (g != 1) return -1; // Không tồn tại nghịch đảo mô-đun
    return (x % phi + phi) % phi; // Đảm bảo d luôn là số dương
}

//Hàm tính lũy thừa lớn modulo (M^e mod n hoặc C^d mod n) bằng phương pháp bình phương và nhân
long long power(long long base, long long exp, long long mod) {
    long long res = 1;
    base = base % mod;
    while (exp > 0) {
        if (exp % 2 == 1) res = (res * base) % mod;
        base = (base * base) % mod;
        exp = exp / 2;
    }
    return res;
}

// Hàm sinh ngẫu nhiên một số nguyên tố trong khoảng [minVal, maxVal]
long long randomPrime(int minVal, int maxVal) {
    long long num;

    do {
        num = minVal + rand() % (maxVal - minVal + 1);
    } while (!isPrime(num));

    return num;
}

// Hàm băm đơn giản của thông điệp
long long simpleHash(const string& text, long long n) {
    long long hash = 0;

    for(char c : text) {
        hash = (hash + (unsigned char)c) % n;
    }

    return hash;
}

// --- CHƯƠNG TRÌNH CHÍNH VÀ GIAO DIỆN ĐIỀU KHIỂN ---
int main() { 
// Khởi tạo các biến hệ thống RSA
	srand(time(NULL));
   
    long long p = 0, q = 0, n = 0, phi = 0, e = 0, d = 0;
    bool is_key_generated = false; // Biến kiểm tra xem đã tạo khóa chưa

    int choice;
    string text = "";
    vector<long long> encrypted_msg;

    while (true) {
        // Giao diện Menu trực quan tương tác
        cout << "\n=========================================================" << endl;
        cout << "       CHUONG TRINH MA HOA VA GIAI MA RSA NANG CAP (C++) " << endl;
        cout << "=========================================================" << endl;
        if (is_key_generated) {
            cout << "  [TRANG THAI] He thong da san sang!" << endl;
            cout << "  -> Cap khoa cong khai Public Key (e, n): (" << e << ", " << n << ")" << endl;
            cout << "  -> Cap khoa bi mat   Private Key (d, n): (" << d << ", " << n << ")" << endl;
        } else {
            cout << "  [TRANG THAI] Chua cau hinh he thong. Vui long chon buoc 1." << endl;
        }
        cout << "---------------------------------------------------------" << endl;
        cout << " 1. Nhap p, q va Tu dong phat sinh cap khoa (RSA KeyGen)" << endl;
        cout << " 2. Doc du lieu van ban can ma hoa tu file input.txt" << endl;
        cout << " 3. Ma hoa du lieu (Encryption) va xuat ra file cipher.txt" << endl;
        cout << " 4. Giai ma du lieu (Decryption) tu file cipher.txt" << endl;
        cout << " 5. Thoat chuong trinh" << endl;
        cout << "---------------------------------------------------------" << endl;
        cout << "Nhap lua chon cua ban (1-5): ";
        cin >> choice;
        cin.ignore(); // Xóa bộ nhớ đệm luồng nhập để tránh lỗi trôi lệnh

        if (choice == 1) {

    int keyChoice;

    cout << "\n=========== SINH KHOA RSA ===========" << endl;
    
    cout << "1. Nhap thu cong p, q" << endl;
    cout << "2. Sinh ngau nhien p, q" << endl;
    cout << "Lua chon cua ban: ";
    cin >> keyChoice;

    if (keyChoice == 1) {
    	cout<< "Ban nen nhap p & q la cac so nguyen to co so bit lon de tang do bao mat";

        cout << "\n[KHOI TAO] Nhap so nguyen to thu nhat (p): ";
        cin >> p;

        while (!isPrime(p)) {
            cout << "=> [LOI] " << p
                 << " khong phai so nguyen to! Nhap lai p: ";
            cin >> p;
        }

        cout << "[KHOI TAO] Nhap so nguyen to thu hai (q): ";
        cin >> q;

        while (!isPrime(q) || q == p) {

            if (q == p)
                cout << "=> [LOI] q phai khac p! Nhap lai q: ";
            else
                cout << "=> [LOI] " << q
                     << " khong phai so nguyen to! Nhap lai q: ";

            cin >> q;
        }
    }

    else if (keyChoice == 2) {

        p = randomPrime(100, 1000);

        do {
            q = randomPrime(100, 1000);
        } while (q == p);

        cout << "\n[SINH NGAU NHIEN]" << endl;
        cout << "p = " << p << endl;
        cout << "q = " << q << endl;
    }

    else {
        cout << "\n[LOI] Lua chon khong hop le!" << endl;
        continue;
    }

    // Tinh n va phi(n)
    n = p * q;
    phi = (p - 1) * (q - 1);

    // Tim e
    e = 2;
    while (e < phi) {
        if (gcd(e, phi) == 1)
            break;
        e++;
    }

    // Tim d
    d = mod_inverse(e, phi);

    if (d == -1) {
        cout << "=> [LOI] Khong tim thay khoa bi mat d!" << endl;
        is_key_generated = false;
    }
    else {

        cout << "\n===== THONG TIN KHOA RSA =====" << endl;
        cout << "p = " << p << endl;
        cout << "q = " << q << endl;
        cout << "n = " << n << endl;
        cout << "phi(n) = " << phi << endl;
        cout << "e = " << e << endl;
        cout << "d = " << d << endl;

        cout << "\nPublic Key  = (" << e << ", " << n << ")" << endl;
        cout << "Private Key = (" << d << ", " << n << ")" << endl;

        is_key_generated = true;
    }
		} else if (choice == 2) {
            // Mở luồng đọc file input.txt
            ifstream fileInput("input.txt");
            if (!fileInput.is_open()) {
                cout << "\n[LOI] Khong tim thay file \"input.txt\"! Hay tao file nay trong cung thu muc code." << endl;
                continue;
            }
            getline(fileInput, text);
            cout << "\n[DOC FILE] Noi dung thong diep trong file input.txt la: \"" << text << "\"" << endl;
            fileInput.close();

        } else if (choice == 3) {
            if (!is_key_generated) {
                cout << "\n[LOI] He thong chua co khoa! Vui long chon buoc 1 de sinh khoa." << endl;
                continue;
            }
            if (text.empty()) {
                cout << "\n[LOI] Chua co du lieu nguon! Vui long chon buoc 2 de doc tu file input.txt." << endl;
                continue;
            }

            encrypted_msg.clear();
            ofstream fileCipher("cipher.txt"); // Luồng ghi file cipher.txt
            
            long long hashValue = simpleHash(text, n);
            long long signature = power(hashValue, d, n);
            
            fileCipher << signature << endl;
            cout << "\n[CHU KY SO RSA]" << endl;
			cout << "Hash cua thong diep : " << hashValue << endl;
			cout << "Chu ky so           : " << signature << endl;

            cout << "\n[MA HOA] Dang tien hanh ma hoa RSA chuoi ki tu..." << endl;
            cout << "-> Cac khoi cipher sinh ra (C = M^e mod n): ";
            for (char c : text) {
                long long m = (long long)c; // Chuyển ký tự sang mã ASCII dạng số
                long long encrypted_char = power(m, e, n);
                encrypted_msg.push_back(encrypted_char);
                fileCipher << encrypted_char << " "; // Ghi số vào file cách nhau bang khoang trang
                cout << encrypted_char << " ";
            }
            fileCipher.close();
            cout << "\n=> Da xuat va luu ma mat ma vao file \"cipher.txt\" thanh cong!" << endl;

        } else if (choice == 4) {

    if (!is_key_generated) {
        cout << "\n[LOI] He thong chua co khoa Private Key d de tien hanh giai ma!" << endl;
        continue;
    }

    encrypted_msg.clear();

    ifstream fileCipher("cipher.txt");

    if (!fileCipher.is_open()) {
        cout << "\n[LOI] Khong mo duoc file cipher.txt!" << endl;
        continue;
    }

    // Doc chu ky so o dong dau
    long long signature;
    fileCipher >> signature;

    // Doc cac khoi cipher con lai
    long long temp_val;

    while (fileCipher >> temp_val) {
        encrypted_msg.push_back(temp_val);
    }

    fileCipher.close();

    if (encrypted_msg.empty()) {
        cout << "\n[LOI] File cipher.txt khong co du lieu!" << endl;
        continue;
    }

    cout << "\n[GIAI MA] Dang tien hanh thuc hien thuat toan giai ma RSA..." << endl;

    string decrypted_text = "";

    for (long long c : encrypted_msg) {

        long long decrypted_char = power(c, d, n);

        decrypted_text += (char)decrypted_char;
    }

    cout << "=> Van ban goc khoi phuc tu file cipher.txt: \""
         << decrypted_text << "\"" << endl;

    // ===== KIEM TRA CHU KY SO =====

    long long currentHash = simpleHash(decrypted_text, n);

    long long verifiedHash = power(signature, e, n);

    cout << "\n========== KIEM TRA CHU KY SO ==========" << endl;

    cout << "Hash tinh lai tu van ban : "
         << currentHash << endl;

    cout << "Hash giai ma tu chu ky   : "
         << verifiedHash << endl;

    if (currentHash == verifiedHash) {

        cout << "\n[XAC THUC THANH CONG]" << endl;
        cout << "Du lieu nguyen ven." << endl;
        cout << "Khong bi sua doi." << endl;
    }
    else {

        cout << "\n[CANH BAO BAO MAT]" << endl;
        cout << "Du lieu da bi sua doi!" << endl;
        cout << "Hoac chu ky khong hop le!" << endl;
    }
		} else if (choice == 5) {
            cout << "\nCam on ban da su dung chuong trinh. Tam biet!" << endl;
            break;
        } else {
            cout << "\n[LOI] Lua chon khong hop le, vui long nhap lai tu 1 den 5!" << endl;
        }
    }
    return 0;
}
