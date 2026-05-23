package services;

import model.Attendance;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for attendance management
 * Implements attendance tracking and percentage calculation
 */
public class AttendanceService {
    /**
     * Mark attendance for a student
     * @param attendance Attendance object
     * @return true if successful, false otherwise
     */
    public boolean markAttendance(Attendance attendance) {
        String query = "INSERT INTO attendance (student_id, date, status) VALUES (?, ?, ?) " +
                       "ON DUPLICATE KEY UPDATE status = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, attendance.getStudentId());
            stmt.setDate(2, Date.valueOf(attendance.getDate()));
            stmt.setString(3, attendance.getStatus());
            stmt.setString(4, attendance.getStatus());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error marking attendance: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get attendance for a student
     * @param studentId Student ID
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceByStudent(int studentId) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT * FROM attendance WHERE student_id = ? ORDER BY date DESC";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, studentId);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(new Attendance(
                    rs.getInt("attendance_id"),
                    rs.getInt("student_id"),
                    rs.getDate("date").toLocalDate(),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching attendance: " + e.getMessage());
        }
        return attendanceList;
    }

    /**
     * Get attendance for a specific date
     * @param date Date
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceByDate(LocalDate date) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT * FROM attendance WHERE date = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setDate(1, Date.valueOf(date));
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(new Attendance(
                    rs.getInt("attendance_id"),
                    rs.getInt("student_id"),
                    rs.getDate("date").toLocalDate(),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching attendance by date: " + e.getMessage());
        }
        return attendanceList;
    }

    /**
     * Calculate attendance percentage for a student
     * @param studentId Student ID
     * @return Attendance percentage
     */
    public double calculateAttendancePercentage(int studentId) {
        String query = "SELECT " +
                       "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) as present, " +
                       "COUNT(*) as total " +
                       "FROM attendance WHERE student_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, studentId);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int present = rs.getInt("present");
                int total = rs.getInt("total");
                
                if (total == 0) return 0;
                return (double) present / total * 100;
            }
        } catch (SQLException e) {
            System.err.println("Error calculating attendance: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Get attendance statistics for all students
     * @return List of student attendance percentages
     */
    public List<java.util.Map.Entry<Integer, Double>> getAllAttendanceStats() {
        List<java.util.Map.Entry<Integer, Double>> stats = new ArrayList<>();
        String query = "SELECT student_id, " +
                       "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) as present, " +
                       "COUNT(*) as total " +
                       "FROM attendance GROUP BY student_id";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int studentId = rs.getInt("student_id");
                int present = rs.getInt("present");
                int total = rs.getInt("total");
                
                double percentage = total > 0 ? (double) present / total * 100 : 0;
                stats.add(new java.util.AbstractMap.SimpleEntry<>(studentId, percentage));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching attendance stats: " + e.getMessage());
        }
        return stats;
    }

    /**
     * Delete attendance record
     * @param attendanceId Attendance ID
     * @return true if successful, false otherwise
     */
    public boolean deleteAttendance(int attendanceId) {
        String query = "DELETE FROM attendance WHERE attendance_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, attendanceId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting attendance: " + e.getMessage());
        }
        return false;
    }
}
