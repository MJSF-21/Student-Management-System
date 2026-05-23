package ui;

import model.Student;
import services.StudentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Dialog for filtering students by department
 * Implements department-based filtering
 */
public class FilterStudentsDialog extends JDialog {
    private JComboBox<String> departmentCombo;
    private StudentService studentService;
    private DefaultTableModel tableModel;

    public FilterStudentsDialog(JFrame parent) {
        super(parent, "Filter Students by Department", true);
        this.studentService = new StudentService();
        initializeUI();
    }

    private void initializeUI() {
        setSize(700, 450);
        setLocationRelativeTo(getParent());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JLabel filterLabel = new JLabel("Select Department:");
        departmentCombo = new JComboBox<>();
        departmentCombo.addItem("All Departments");
        
        // Add common departments
        String[] departments = {"Computer Science", "Information Technology", "Electronics", "Mechanical", "Civil", "Electrical"};
        for (String dept : departments) {
            departmentCombo.addItem(dept);
        }
        
        departmentCombo.setEditable(true);
        
        JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performFilter();
            }
        });

        filterPanel.add(filterLabel);
        filterPanel.add(departmentCombo);
        filterPanel.add(filterButton);

        mainPanel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columnNames = {"ID", "Name", "Email", "Phone", "Department", "Semester"};
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void performFilter() {
        String selectedDept = (String) departmentCombo.getSelectedItem();
        
        if (selectedDept == null || selectedDept.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a department", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Clear existing results
        tableModel.setRowCount(0);

        List<Student> students;
        
        if (selectedDept.equals("All Departments")) {
            students = studentService.getAllStudents();
        } else {
            students = studentService.filterByDepartment(selectedDept);
        }
        
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students found in " + selectedDept, "No Results", JOptionPane.INFORMATION_MESSAGE);
        } else {
            for (Student student : students) {
                Object[] row = {
                    student.getStudentId(),
                    student.getName(),
                    student.getEmail(),
                    student.getPhone(),
                    student.getDepartment(),
                    student.getSemester()
                };
                tableModel.addRow(row);
            }
        }
    }
}
