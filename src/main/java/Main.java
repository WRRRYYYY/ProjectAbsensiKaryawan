import repositories.EmployeeRepository;
import repositories.AttendanceRepository;
import models.Employee;
import models.Attendance;

import utils.Database;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // Coba koneksi database
        if (Database.getConnection() != null) {
            System.out.println("Koneksi ke database berhasil!\n");
        }

        EmployeeRepository empRepo = new EmployeeRepository();
        AttendanceRepository attRepo = new AttendanceRepository();

        while (true) {
            System.out.println("========= SISTEM ABSENSI =========");
            System.out.println("1. Menu Admin");
            System.out.println("2. Menu Karyawan");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");
            int choice = sc.nextInt();
            sc.nextLine(); // clear enter

            switch (choice) {
                case 1 -> adminMenu(empRepo, attRepo);
                case 2 -> employeeMenu(empRepo, attRepo);
                case 0 -> {
                    System.out.println("Keluar...");
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!\n");
            }
        }
    }

    // =====================
    // MENU ADMIN
    // =====================
    private static void adminMenu(EmployeeRepository empRepo, AttendanceRepository attRepo) {
        while (true) {
            System.out.println("\n====== MENU ADMIN ======");
            System.out.println("1. Tambah karyawan");
            System.out.println("2. Lihat absensi per hari");
            System.out.println("3. Laporan absensi bulanan per karyawan");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            int c = sc.nextInt();
            sc.nextLine();

            switch (c) {
                case 1 -> addEmployee(empRepo);
                case 2 -> viewAttendanceByDate(attRepo);
                case 3 -> viewMonthlyReport(attRepo);
                case 0 -> {
                    return;
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
    }

    private static void addEmployee(EmployeeRepository repo) {
        System.out.print("Masukkan NIK: ");
        String nik = sc.nextLine();

        System.out.print("Masukkan Nama: ");
        String name = sc.nextLine();

        Employee emp = new Employee(0, nik, name);
        repo.create(emp);

        System.out.println("Karyawan berhasil ditambahkan!\n");
    }

    private static void viewAttendanceByDate(AttendanceRepository repo) {
        System.out.print("Masukkan tanggal (YYYY-MM-DD): ");
        String input = sc.nextLine();

        LocalDate date = LocalDate.parse(input);

        List<Attendance> list = repo.getAttendanceByDate(date);

        if (list.isEmpty()) {
            System.out.println("Tidak ada absensi pada tanggal tersebut.\n");
            return;
        }

        System.out.println("\n=== ABSENSI TANGGAL " + date + " ===");
        for (Attendance a : list) {
            System.out.println(
                    "EmpID: " + a.getEmployeeId() +
                            " | In: " + a.getCheckIn() +
                            " | Out: " + a.getCheckOut()
            );
        }
        System.out.println();
    }

    private static void viewMonthlyReport(AttendanceRepository repo) {
        System.out.print("Masukkan Employee ID: ");
        int empId = sc.nextInt();

        System.out.print("Masukkan bulan (1-12): ");
        int month = sc.nextInt();

        System.out.print("Masukkan tahun (YYYY): ");
        int year = sc.nextInt();
        sc.nextLine();

        List<Attendance> report = repo.getMonthlyReport(empId, month, year);

        if (report.isEmpty()) {
            System.out.println("Tidak ada data absensi.\n");
            return;
        }

        System.out.println("\n=== LAPORAN BULANAN ===");
        for (Attendance a : report) {
            System.out.println(
                    a.getDate() +
                            " | In: " + a.getCheckIn() +
                            " | Out: " + a.getCheckOut()
            );
        }
        System.out.println();
    }

    // =====================
    // MENU KARYAWAN
    // =====================
    private static void employeeMenu(EmployeeRepository empRepo, AttendanceRepository attRepo) {

        System.out.print("\nMasukkan NIK: ");
        String nik = sc.nextLine();

        Employee emp = empRepo.findByNik(nik);

        if (emp == null) {
            System.out.println("NIK tidak ditemukan!\n");
            return;
        }

        System.out.println("Selamat datang, " + emp.getName());
        System.out.println("1. Check-in");
        System.out.println("2. Check-out");
        System.out.print("Pilih: ");

        int c = sc.nextInt();
        sc.nextLine();

        switch (c) {
            case 1 -> {
                if (attRepo.hasCheckedInToday(emp.getId())) {
                    System.out.println("Anda sudah check-in hari ini!");
                } else {
                    attRepo.checkIn(emp.getId());
                    System.out.println("Check-in berhasil!");
                }
            }
            case 2 -> {
                if (!attRepo.hasCheckedInToday(emp.getId())) {
                    System.out.println("Anda belum check-in hari ini!");
                } else if (attRepo.hasCheckedOutToday(emp.getId())) {
                    System.out.println("Anda sudah check-out hari ini!");
                } else {
                    attRepo.checkOut(emp.getId());
                    System.out.println("Check-out berhasil!");
                }
            }
            default -> System.out.println("Pilihan tidak valid!");
        }

        System.out.println();
    }
}
