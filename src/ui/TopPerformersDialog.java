package ui;

import model.Student;
import services.MarksService;
import services.StudentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Dialog for viewing top performing students
 * Implements top performers display
 */
public class TopPerformersDialog extends JDialog {
    private MarksService marksService;
    private StudentService studentService;
    private DefaultTableModel tableModel;

    public TopPerformersDialog(JFrame parent) {
        super(parent, "Top Performers", true);
        this.marksService = new MarksService();
        this.studentService = new StudentService();
        initializeUI();
    }

    private void initializeUI() {
        setSize(700, 450);
        setLocationRelativeTo(getParent());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columnNames = {"Rank", "Student ID", "Name", "Department", "Overall Percentage"};
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Load top performers
        loadTopPerformers();

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadTopPerformers() {
        // Get top performers
        List<Map.Entry<Integer, Double>> performers = marksService.getTopPerformers(10);
        
        if (performers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No marks data available to determine top performers", "No Data", JOptionPane.INFORMATION_MESSAGE);
        } else {
            int rank = 1;
            for (Map.Entry<Integer, Double> entry : performers) {
                int studentId = entry.getKey();
                double percentage = entry.getValue();
                
                Student student = studentService.getStudentById(studentId);
                if (student != null) {
                    Object[] row = {
                        rank++,
                        student.getStudentId(),
                        student.getName(),
                        student.getDepartment(),
                        String.format("%.2f%%", percentage)
                    };
                    tableModel.addRow(row);
                }
            }
        }
    }
}
