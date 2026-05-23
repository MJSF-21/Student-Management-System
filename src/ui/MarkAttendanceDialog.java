package ui;

import model.Attendance;
import services.AttendanceService;
import services.StudentService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

/**
 * Dialog for marking student attendance
 * Implements attendance marking form
 */
public class MarkAttendanceDialog extends JDialog {
    private JTextField studentIdField;
    private JComboBox<String> statusCombo;
    private JTextField dateField;
    private AttendanceService attendanceService;
    private StudentService studentService;

    public MarkAttendanceDialog(JFrame parent) {
        super(parent, "Mark Attendance", true);
        this.attendanceService = new AttendanceService();
        this.studentService = new StudentService();
        initializeUI();
    }

    private void initializeUI() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Student ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Student ID:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        studentIdField = new JTextField(15);
        formPanel.add(studentIdField, gbc);

        // Date
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        dateField = new JTextField(15);
        dateField.setText(LocalDate.now().toString());
        formPanel.add(dateField, gbc);

        // Status
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Status:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        statusCombo = new JComboBox<>(new String[]{"present", "absent"});
        formPanel.add(statusCombo, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton markButton = new JButton("Mark Attendance");
        markButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                markAttendance();
            }
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        buttonPanel.add(markButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void markAttendance() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            String dateStr = dateField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();

            // Validate student exists
            if (studentService.getStudentById(studentId) == null) {
                JOptionPane.showMessageDialog(this, "Student not found with ID: " + studentId, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Parse date
            LocalDate date = LocalDate.parse(dateStr);

            // Create attendance record
            Attendance attendance = new Attendance(studentId, date, status);
            
            if (attendanceService.markAttendance(attendance)) {
                JOptionPane.showMessageDialog(this, "Attendance marked successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to mark attendance", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid student ID", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter date in YYYY-MM-DD format", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        studentIdField.setText("");
        dateField.setText(LocalDate.now().toString());
        statusCombo.setSelectedIndex(0);
    }
}
