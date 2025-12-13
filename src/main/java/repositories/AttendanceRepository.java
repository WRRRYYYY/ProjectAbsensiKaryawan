//package repositories;
//
//import utils.Database;
//
//import java.sql.*;
//import java.time.LocalDate;
//import java.time.LocalDateTime;

package repositories;

import utils.Database;
import models.Attendance;

import java.sql.*;
import java.util.List;        // <--- WAJIB
import java.util.ArrayList;   // <--- WAJIB
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceRepository {

    public boolean hasCheckedInToday(int employeeId) {
        String sql = "SELECT id FROM attendances WHERE employee_id = ? AND date = CURDATE() AND check_in IS NOT NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);

            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (Exception e) {
            System.out.println("Error hasCheckedInToday: " + e.getMessage());
            return false;
        }
    }

    public boolean hasCheckedOutToday(int employeeId) {
        String sql = "SELECT id FROM attendances WHERE employee_id = ? AND date = CURDATE() AND check_out IS NOT NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (Exception e) {
            System.out.println("Error hasCheckedOutToday: " + e.getMessage());
            return false;
        }
    }

    public boolean checkIn(int employeeId) {
        String sql = "INSERT INTO attendances (employee_id, date, check_in) VALUES (?, CURDATE(), NOW())";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);
            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Error checkIn: " + e.getMessage());
            return false;
        }
    }

    public boolean checkOut(int employeeId) {
        String sql = "UPDATE attendances SET check_out = NOW() WHERE employee_id = ? AND date = CURDATE()";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);
            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Error checkOut: " + e.getMessage());
            return false;
        }
    }

    public List<Attendance> getAttendanceByDate(LocalDate date) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendances WHERE date = ? ORDER BY check_in ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Attendance a = new Attendance(
                        rs.getInt("id"),
                        rs.getInt("employee_id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getTimestamp("check_in") != null ? rs.getTimestamp("check_in").toLocalDateTime() : null,
                        rs.getTimestamp("check_out") != null ? rs.getTimestamp("check_out").toLocalDateTime() : null
                );
                list.add(a);
            }

        } catch (Exception e) {
            System.out.println("Error getAttendanceByDate: " + e.getMessage());
        }

        return list;
    }

    public List<Attendance> getMonthlyReport(int employeeId, int month, int year) {
        List<Attendance> list = new ArrayList<>();

        String sql = "SELECT * FROM attendances " +
                "WHERE employee_id = ? " +
                "AND MONTH(date) = ? AND YEAR(date) = ? " +
                "ORDER BY date ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);
            stmt.setInt(2, month);
            stmt.setInt(3, year);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Attendance a = new Attendance(
                        rs.getInt("id"),
                        rs.getInt("employee_id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getTimestamp("check_in") != null ? rs.getTimestamp("check_in").toLocalDateTime() : null,
                        rs.getTimestamp("check_out") != null ? rs.getTimestamp("check_out").toLocalDateTime() : null
                );
                list.add(a);
            }

        } catch (Exception e) {
            System.out.println("Error getMonthlyReport: " + e.getMessage());
        }

        return list;
    }

}
