package services;

import model.Marks;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for marks and results management
 * Implements marks entry, grade calculation, and result viewing
 */
public class MarksService {
    /**
     * Add marks for a student
     * @param marks Marks object
     * @return true if successful, false otherwise
     */
    public boolean addMarks(Marks marks) {
        String query = "INSERT INTO marks (student_id, subject, marks_obtained, total_marks, exam_date) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, marks.getStudentId());
            stmt.setString(2, marks.getSubject());
            stmt.setDouble(3, marks.getMarksObtained());
            stmt.setDouble(4, marks.getTotalMarks());
            stmt.setDate(5, marks.getExamDate() != null ? Date.valueOf(marks.getExamDate()) : null);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    marks.setMarkId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding marks: " + e.getMessage());
        }
        return false;
    }

    /**
     * Update marks for a student
     * @param marks Marks object
     * @return true if successful, false otherwise
     */
    public boolean updateMarks(Marks marks) {
        String query = "UPDATE marks SET subject = ?, marks_obtained = ?, total_marks = ?, exam_date = ? WHERE mark_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, marks.getSubject());
            stmt.setDouble(2, marks.getMarksObtained());
            stmt.setDouble(3, marks.getTotalMarks());
            stmt.setDate(4, marks.getExamDate() != null ? Date.valueOf(marks.getExamDate()) : null);
            stmt.setInt(5, marks.getMarkId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating marks: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete marks record
     * @param markId Mark ID
     * @return true if successful, false otherwise
     */
    public boolean deleteMarks(int markId) {
        String query = "DELETE FROM marks WHERE mark_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, markId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting marks: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get marks for a student
     * @param studentId Student ID
     * @return List of marks records
     */
    public List<Marks> getMarksByStudent(int studentId) {
        List<Marks> marksList = new ArrayList<>();
        String query = "SELECT * FROM marks WHERE student_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, studentId);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                marksList.add(new Marks(
                    rs.getInt("mark_id"),
                    rs.getInt("student_id"),
                    rs.getString("subject"),
                    rs.getDouble("marks_obtained"),
                    rs.getDouble("total_marks"),
                    rs.getDate("exam_date") != null ? rs.getDate("exam_date").toLocalDate() : null
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching marks: " + e.getMessage());
        }
        return marksList;
    }

    /**
     * Get all marks
     * @return List of all marks records
     */
    public List<Marks> getAllMarks() {
        List<Marks> marksList = new ArrayList<>();
        String query = "SELECT * FROM marks";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                marksList.add(new Marks(
                    rs.getInt("mark_id"),
                    rs.getInt("student_id"),
                    rs.getString("subject"),
                    rs.getDouble("marks_obtained"),
                    rs.getDouble("total_marks"),
                    rs.getDate("exam_date") != null ? rs.getDate("exam_date").toLocalDate() : null
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all marks: " + e.getMessage());
        }
        return marksList;
    }

    /**
     * Calculate overall percentage for a student
     * @param studentId Student ID
     * @return Overall percentage
     */
    public double calculateOverallPercentage(int studentId) {
        String query = "SELECT SUM(marks_obtained) as total_obtained, SUM(total_marks) as total_marks " +
                       "FROM marks WHERE student_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, studentId);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                double totalObtained = rs.getDouble("total_obtained");
                double totalMarks = rs.getDouble("total_marks");
                
                if (totalMarks == 0) return 0;
                return (totalObtained / totalMarks) * 100;
            }
        } catch (SQLException e) {
            System.err.println("Error calculating percentage: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Get top performers based on overall percentage
     * @param limit Number of top performers to return
     * @return List of student IDs and their percentages
     */
    public List<java.util.Map.Entry<Integer, Double>> getTopPerformers(int limit) {
        List<java.util.Map.Entry<Integer, Double>> performers = new ArrayList<>();
        String query = "SELECT student_id, " +
                       "SUM(marks_obtained) as total_obtained, " +
                       "SUM(total_marks) as total_marks " +
                       "FROM marks GROUP BY student_id " +
                       "ORDER BY (SUM(marks_obtained) / SUM(total_marks)) DESC LIMIT ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, limit);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int studentId = rs.getInt("student_id");
                double totalObtained = rs.getDouble("total_obtained");
                double totalMarks = rs.getDouble("total_marks");
                
                double percentage = totalMarks > 0 ? (totalObtained / totalMarks) * 100 : 0;
                performers.add(new java.util.AbstractMap.SimpleEntry<>(studentId, percentage));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching top performers: " + e.getMessage());
        }
        return performers;
    }

    /**
     * Get marks by subject
     * @param subject Subject name
     * @return List of marks records for the subject
     */
    public List<Marks> getMarksBySubject(String subject) {
        List<Marks> marksList = new ArrayList<>();
        String query = "SELECT * FROM marks WHERE subject = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, subject);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                marksList.add(new Marks(
                    rs.getInt("mark_id"),
                    rs.getInt("student_id"),
                    rs.getString("subject"),
                    rs.getDouble("marks_obtained"),
                    rs.getDouble("total_marks"),
                    rs.getDate("exam_date") != null ? rs.getDate("exam_date").toLocalDate() : null
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching marks by subject: " + e.getMessage());
        }
        return marksList;
    }
}
