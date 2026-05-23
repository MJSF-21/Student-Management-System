package ui;

import model.Marks;
import model.Student;
import services.MarksService;
import services.StudentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dialog for viewing student results
 * Implements results viewing with grades
 */
public class ViewResultsDialog extends JDialog {
    private JTextField studentIdField;
    private MarksService marksService;
    private StudentService studentService;
    private DefaultTableModel tableModel;

    public ViewResultsDialog(JFrame parent) {
        super(parent, "View Results", true);
        this.marksService = new MarksService();
        this.studentService = new StudentService();
        initializeUI();
    }

    private void initializeUI() {
        setSize(800, 500);
        setLocationRelativeTo(getParent());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Input panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JLabel label = new JLabel("Enter Student ID:");
        studentIdField = new JTextField(10);
        JButton viewButton = new JButton("View Results");
        viewButton.addActionListener(e -> viewResults());

        inputPanel.add(label);
        inputPanel.add(studentIdField);
        inputPanel.add(viewButton);

        mainPanel.add(inputPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"Subject", "Marks Obtained", "Total Marks", "Percentage", "Grade", "Exam Date"};
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Overall percentage label
        JLabel overallLabel = new JLabel("Overall Percentage: N/A", SwingConstants.CENTER);
        overallLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(overallLabel, BorderLayout.SOUTH);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(closeButton);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(overallLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void viewResults() {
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

            // Get marks
            List<Marks> marksList = marksService.getMarksByStudent(studentId);
            
            if (marksList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No marks found for student: " + student.getName(), "No Records", JOptionPane.INFORMATION_MESSAGE);
            } else {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                for (Marks marks : marksList) {
                    Object[] row = {
                        marks.getSubject(),
                        marks.getMarksObtained(),
                        marks.getTotalMarks(),
                        String.format("%.2f%%", marks.getPercentage()),
                        marks.getGrade(),
                        marks.getExamDate() != null ? marks.getExamDate().format(formatter) : "N/A"
                    };
                    tableModel.addRow(row);
                }

                // Calculate and display overall percentage
                double overallPercentage = marksService.calculateOverallPercentage(studentId);
                ((JLabel) ((JPanel) getContentPane().getComponent(0)).getComponent(2)).getComponent(0)
                    .setText("Overall Percentage: " + String.format("%.2f%%", overallPercentage));
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid student ID", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
