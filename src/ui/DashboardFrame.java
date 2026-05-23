package ui;

import model.User;
import services.StudentService;
import services.AttendanceService;
import services.MarksService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;

/**
 * Dashboard UI showing statistics and navigation
 * Implements dashboard with statistics and module navigation
 */
public class DashboardFrame extends JFrame {
    private User currentUser;
    private StudentService studentService;
    private AttendanceService attendanceService;
    private MarksService marksService;

    public DashboardFrame(User user) {
        this.currentUser = user;
        this.studentService = new StudentService();
        this.attendanceService = new AttendanceService();
        this.marksService = new MarksService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Student Management System - Dashboard (" + currentUser.getRole() + ")");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Overview Tab
        JPanel overviewPanel = createOverviewPanel();
        tabbedPane.addTab("Overview", overviewPanel);

        // Student Management Tab (Admin only)
        if (currentUser.getRole().equals("admin")) {
            JPanel studentPanel = createStudentManagementPanel();
            tabbedPane.addTab("Student Management", studentPanel);

            JPanel attendancePanel = createAttendancePanel();
            tabbedPane.addTab("Attendance", attendancePanel);

            JPanel marksPanel = createMarksPanel();
            tabbedPane.addTab("Marks/Results", marksPanel);
        }

        add(tabbedPane);
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Welcome message
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getUsername() + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(welcomeLabel, BorderLayout.NORTH);

        // Statistics panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        
        int totalStudents = studentService.getTotalStudents();
        Map<String, Integer> deptStats = studentService.getStudentsByDepartment();
        int totalDepartments = deptStats.size();

        statsPanel.add(createStatCard("Total Students", String.valueOf(totalStudents), Color.BLUE));
        statsPanel.add(createStatCard("Total Departments", String.valueOf(totalDepartments), Color.GREEN));
        statsPanel.add(createStatCard("Your Role", currentUser.getRole().toUpperCase(), Color.ORANGE));
        statsPanel.add(createStatCard("System Status", "Active", Color.MAGENTA));

        panel.add(statsPanel, BorderLayout.CENTER);

        // Department breakdown
        if (!deptStats.isEmpty()) {
            JPanel deptPanel = new JPanel(new GridLayout(0, 1, 5, 5));
            deptPanel.setBorder(BorderFactory.createTitledBorder("Students by Department"));
            
            for (Map.Entry<String, Integer> entry : deptStats.entrySet()) {
                JLabel deptLabel = new JLabel(entry.getKey() + ": " + entry.getValue() + " students");
                deptPanel.add(deptLabel);
            }
            
            panel.add(deptPanel, BorderLayout.SOUTH);
        }

        return panel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        card.add(titleLabel, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createStudentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton addButton = new JButton("Add Student");
        addButton.addActionListener(e -> openAddStudentDialog());
        
        JButton viewButton = new JButton("View All Students");
        viewButton.addActionListener(e -> openViewStudentsDialog());
        
        JButton searchButton = new JButton("Search Student");
        searchButton.addActionListener(e -> openSearchStudentDialog());
        
        JButton filterButton = new JButton("Filter by Department");
        filterButton.addActionListener(e -> openFilterDialog());

        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(filterButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        // Instructions
        JTextArea instructions = new JTextArea();
        instructions.setText("Student Management Module:\n\n" +
                "- Add Student: Register a new student\n" +
                "- View All Students: See all registered students\n" +
                "- Search Student: Find students by name\n" +
                "- Filter by Department: View students by department");
        instructions.setEditable(false);
        instructions.setBackground(panel.getBackground());
        panel.add(instructions, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton markButton = new JButton("Mark Attendance");
        markButton.addActionListener(e -> openMarkAttendanceDialog());
        
        JButton viewButton = new JButton("View Attendance");
        viewButton.addActionListener(e -> openViewAttendanceDialog());

        buttonPanel.add(markButton);
        buttonPanel.add(viewButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        JTextArea instructions = new JTextArea();
        instructions.setText("Attendance Module:\n\n" +
                "- Mark Attendance: Record student attendance for a date\n" +
                "- View Attendance: Check attendance records and percentages");
        instructions.setEditable(false);
        instructions.setBackground(panel.getBackground());
        panel.add(instructions, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMarksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton addButton = new JButton("Add Marks");
        addButton.addActionListener(e -> openAddMarksDialog());
        
        JButton viewButton = new JButton("View Results");
        viewButton.addActionListener(e -> openViewResultsDialog());
        
        JButton topButton = new JButton("Top Performers");
        topButton.addActionListener(e -> openTopPerformersDialog());

        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(topButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        JTextArea instructions = new JTextArea();
        instructions.setText("Marks/Results Module:\n\n" +
                "- Add Marks: Enter marks for students\n" +
                "- View Results: See student results and grades\n" +
                "- Top Performers: View highest scoring students");
        instructions.setEditable(false);
        instructions.setBackground(panel.getBackground());
        panel.add(instructions, BorderLayout.CENTER);

        return panel;
    }

    private void openAddStudentDialog() {
        new AddStudentDialog(this).setVisible(true);
    }

    private void openViewStudentsDialog() {
        new ViewStudentsDialog(this).setVisible(true);
    }

    private void openSearchStudentDialog() {
        new SearchStudentDialog(this).setVisible(true);
    }

    private void openFilterDialog() {
        new FilterStudentsDialog(this).setVisible(true);
    }

    private void openMarkAttendanceDialog() {
        new MarkAttendanceDialog(this).setVisible(true);
    }

    private void openViewAttendanceDialog() {
        new ViewAttendanceDialog(this).setVisible(true);
    }

    private void openAddMarksDialog() {
        new AddMarksDialog(this).setVisible(true);
    }

    private void openViewResultsDialog() {
        new ViewResultsDialog(this).setVisible(true);
    }

    private void openTopPerformersDialog() {
        new TopPerformersDialog(this).setVisible(true);
    }
}
