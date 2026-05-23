package ui;

import model.Marks;
import services.MarksService;
import services.StudentService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

/**
 * Dialog for adding student marks
 * Implements marks entry form
 */
public class AddMarksDialog extends JDialog {
    private JTextField studentIdField;
    private JTextField subjectField;
    private JTextField marksObtainedField;
    private JTextField totalMarksField;
    private JTextField examDateField;
    private MarksService marksService;
    private StudentService studentService;

    public AddMarksDialog(JFrame parent) {
        super(parent, "Add Marks", true);
        this.marksService = new MarksService();
        this.studentService = new StudentService();
        initializeUI();
    }

    private void initializeUI() {
        setSize(450, 350);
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

        // Subject
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Subject:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        subjectField = new JTextField(15);
        formPanel.add(subjectField, gbc);

        // Marks Obtained
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Marks Obtained:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        marksObtainedField = new JTextField(15);
        formPanel.add(marksObtainedField, gbc);

        // Total Marks
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Total Marks:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        totalMarksField = new JTextField(15);
        totalMarksField.setText("100");
        formPanel.add(totalMarksField, gbc);

        // Exam Date
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("Exam Date (YYYY-MM-DD):"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        examDateField = new JTextField(15);
        examDateField.setText(LocalDate.now().toString());
        formPanel.add(examDateField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton addButton = new JButton("Add Marks");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addMarks();
            }
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addMarks() {
        try {
            int studentId = Integer.parseInt(studentIdField.getText().trim());
            String subject = subjectField.getText().trim();
            double marksObtained = Double.parseDouble(marksObtainedField.getText().trim());
            double totalMarks = Double.parseDouble(totalMarksField.getText().trim());
            String dateStr = examDateField.getText().trim();

            if (subject.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter subject name", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate student exists
            if (studentService.getStudentById(studentId) == null) {
                JOptionPane.showMessageDialog(this, "Student not found with ID: " + studentId, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Parse date
            LocalDate examDate = LocalDate.parse(dateStr);

            // Create marks record
            Marks marks = new Marks(studentId, subject, marksObtained, totalMarks, examDate);
            
            if (marksService.addMarks(marks)) {
                JOptionPane.showMessageDialog(this, 
                    "Marks added successfully!\nPercentage: " + String.format("%.2f%%", marks.getPercentage()) + 
                    "\nGrade: " + marks.getGrade(), 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add marks", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values for ID and marks", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter date in YYYY-MM-DD format", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        studentIdField.setText("");
        subjectField.setText("");
        marksObtainedField.setText("");
        totalMarksField.setText("100");
        examDateField.setText(LocalDate.now().toString());
    }
}
