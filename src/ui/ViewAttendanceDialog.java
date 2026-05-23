package ui;

import model.Attendance;
import model.Student;
import services.AttendanceService;
import services.StudentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dialog for viewing attendance records
 * Implements attendance viewing with percentage calculation
 */
public class ViewAttendanceDialog extends JDialog {
    private JTextField studentIdField;
    private AttendanceService attendanceService;
    private StudentService studentService;
    private DefaultTableModel tableModel;

    public ViewAttendanceDialog(JFrame parent) {
        super(parent, "View Attendance", true);
        this.attendanceService = new AttendanceService();
        this.studentService = new StudentService();
        initializeUI();
    }

    private void initializeUI() {
        setSize(700, 500);
        setLocationRelativeTo(getParent());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Input panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JLabel label = new JLabel("Enter Student ID:");
        studentIdField = new JTextField(10);
        JButton viewButton = new JButton("View Attendance");
        viewButton.addActionListener(e -> viewAttendance());

        inputPanel.add(label);
        inputPanel.add(studentIdField);
        inputPanel.add(viewButton);

        mainPanel.add(inputPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"Date", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Percentage label
        JLabel percentageLabel = new JLabel("Attendance Percentage: N/A", SwingConstants.CENTER);
        percentageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(percentageLabel, BorderLayout.SOUTH);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(closeButton);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(percentageLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void viewAttendance() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            
            // Validate student exists
            Student student = studentService.getStudentById(studentId);
            if (student == null) {
                JOptionPane.showMessageDialog(this, "Student not found with ID: " + studentId, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Clear existing results
            tableModel.setRowCount(0);

            // Get attendance
            List<Attendance> attendanceList = attendanceService.getAttendanceByStudent(studentId);
            
            if (attendanceList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No attendance records found for student: " + student.getName(), "No Records", JOptionPane.INFORMATION_MESSAGE);
            } else {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                for (Attendance attendance : attendanceList) {
                    Object[] row = {
                        attendance.getDate().format(formatter),
                        attendance.getStatus()
                    };
                    tableModel.addRow(row);
                }

                // Calculate and display percentage
                double percentage = attendanceService.calculateAttendancePercentage(studentId);
                ((JLabel) ((JPanel) getContentPane().getComponent(0)).getComponent(2)).getComponent(0)
                    .setText("Attendance Percentage: " + String.format("%.2f%%", percentage));
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid student ID", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
