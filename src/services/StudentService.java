package services;

import model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for student management
 * Implements CRUD operations for students
 */
public class StudentService {
    /**
     * Add a new student
     * @param student Student object
     * @return true if successful, false otherwise
     */
    public boolean addStudent(Student student) {
        String query = "INSERT INTO students (name, email, phone, department, semester, user_id) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setString(3, student.getPhone());
            stmt.setString(4, student.getDepartment());
            stmt.setInt(5, student.getSemester());
            stmt.setInt(6, student.getUserId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    student.setStudentId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
        }
        return false;
    }

    /**
     * Update student information
     * @param student Student object
     * @return true if successful, false otherwise
     */
    public boolean updateStudent(Student student) {
        String query = "UPDATE students SET name = ?, email = ?, phone = ?, department = ?, semester = ? WHERE student_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setString(3, student.getPhone());
            stmt.setString(4, student.getDepartment());
            stmt.setInt(5, student.getSemester());
            stmt.setInt(6, student.getStudentId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
        }
        return false;
    }

    /**
     * Delete a student
     * @param studentId Student ID
     * @return true if successful, false otherwise
     */
    public boolean deleteStudent(int studentId) {
        String query = "DELETE FROM students WHERE student_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, studentId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get student by ID
     * @param studentId Student ID
     * @return Student object
     */
    public Student getStudentById(int studentId) {
        String query = "SELECT * FROM students WHERE student_id = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, studentId);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("department"),
                    rs.getInt("semester"),
                    rs.getInt("user_id")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student: " + e.getMessage());
        }
        return null;
    }

    /**
     * Get all students
     * @return List of all students
     */
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM students";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("department"),
                    rs.getInt("semester"),
                    rs.getInt("user_id")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Search students by name
     * @param name Name to search
     * @return List of matching students
     */
    public List<Student> searchByName(String name) {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM students WHERE name LIKE ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, "%" + name + "%");
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("department"),
                    rs.getInt("semester"),
                    rs.getInt("user_id")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Filter students by department
     * @param department Department name
     * @return List of students in the department
     */
    public List<Student> filterByDepartment(String department) {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM students WHERE department = ?";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, department);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("department"),
                    rs.getInt("semester"),
                    rs.getInt("user_id")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error filtering students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Get total number of students
     * @return Total count
     */
    public int getTotalStudents() {
        String query = "SELECT COUNT(*) FROM students";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting students: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Get number of students per department
     * @return Map of department to count
     */
    public java.util.Map<String, Integer> getStudentsByDepartment() {
        java.util.Map<String, Integer> deptCount = new java.util.HashMap<>();
        String query = "SELECT department, COUNT(*) as count FROM students GROUP BY department";
        
        try (Connection conn = database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                deptCount.put(rs.getString("department"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting department stats: " + e.getMessage());
        }
        return deptCount;
    }
}
