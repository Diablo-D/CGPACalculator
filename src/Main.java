import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class Main {
  private static ArrayList<DefaultTableModel> semesterModels = new ArrayList<>();
  private static JTabbedPane tabbedPane;
  private static JLabel cgpaLabel;

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> createAndShowGUI());
  }

  private static void createAndShowGUI() {
    JFrame frame = new JFrame("Advanced UMIS CGPA Calculator");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(950, 600);
    frame.setLayout(new BorderLayout());

    tabbedPane = new JTabbedPane();
    addSemesterTab("Semester 1");

    JPanel topPanel = new JPanel();
    JButton addSemesterBtn = new JButton("Add New Semester");
    addSemesterBtn.addActionListener(e -> {
      int count = tabbedPane.getTabCount() + 1;
      addSemesterTab("Semester " + count);
    });
    topPanel.add(addSemesterBtn);

    JPanel bottomPanel = new JPanel();
    cgpaLabel = new JLabel("Cumulative GPA (CGPA): 0.00  |  Total C. Hours: 0");
    cgpaLabel.setFont(new Font("Arial", Font.BOLD, 16));
    JButton calcCgpaBtn = new JButton("Calculate Overall CGPA");

    calcCgpaBtn.addActionListener(e -> calculateCGPA());

    bottomPanel.add(calcCgpaBtn);
    bottomPanel.add(Box.createHorizontalStrut(30));
    bottomPanel.add(cgpaLabel);

    frame.add(topPanel, BorderLayout.NORTH);
    frame.add(tabbedPane, BorderLayout.CENTER);
    frame.add(bottomPanel, BorderLayout.SOUTH);

    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

  private static void addSemesterTab(String title) {
    JPanel panel = new JPanel(new BorderLayout());

    // Display the Grading System
    JPanel scalePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel scaleLabel = new JLabel(" Grading System: A (80-100) | B (60-79) | C (50-59) | D (45-49) | E (40-44) | F (0-39)");
    scaleLabel.setFont(new Font("Arial", Font.BOLD, 12));
    scaleLabel.setForeground(new Color(50, 50, 50));
    scalePanel.add(scaleLabel);
    panel.add(scalePanel, BorderLayout.NORTH);

    // 1. Create the Table
    String[] columns = {"Course ID", "Course Title", "Score", "Credit", "Grade", "GP"};
    DefaultTableModel model = new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
    semesterModels.add(model);

    JTable table = new JTable(model);
    JScrollPane scrollPane = new JScrollPane(table);
    panel.add(scrollPane, BorderLayout.CENTER);

    // 2. Create the Input Area (Notice we completely removed the ID input field!)
    JPanel inputPanel = new JPanel(new FlowLayout());

    JTextField titleInput = new JTextField(15);
    JTextField scoreInput = new JTextField(4);
    JTextField creditInput = new JTextField(3);

    JButton addCourseBtn = new JButton("Add Course");
    JLabel semesterGpaLabel = new JLabel("  Semester GPA: 0.00  ");
    semesterGpaLabel.setFont(new Font("Arial", Font.BOLD, 14));
    semesterGpaLabel.setForeground(Color.BLUE);

    inputPanel.add(new JLabel("Title:"));
    inputPanel.add(titleInput);
    inputPanel.add(new JLabel("Score:"));
    inputPanel.add(scoreInput);
    inputPanel.add(new JLabel("Credit:"));
    inputPanel.add(creditInput);
    inputPanel.add(addCourseBtn);
    inputPanel.add(semesterGpaLabel);

    // 3. Define the logic
    addCourseBtn.addActionListener(e -> {
      try {
        String cTitle = titleInput.getText().trim();

        // --- Validation Check for Empty Title ---
        if (cTitle.isEmpty()) {
          JOptionPane.showMessageDialog(panel, "Course Title cannot be empty.", "Input Error", JOptionPane.WARNING_MESSAGE);
          return;
        }

        // --- Validation Check for Duplicate Title ONLY ---
        boolean isDuplicate = false;
        for (int i = 0; i < model.getRowCount(); i++) {
          if (model.getValueAt(i, 1).toString().equalsIgnoreCase(cTitle)) {
            isDuplicate = true;
            break;
          }
        }

        if (isDuplicate) {
          JOptionPane.showMessageDialog(panel, "Course Title '" + cTitle + "' already exists in this semester!", "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
          return;
        }

        // --- NEW: System Auto-Generates the Course ID ---
        // It counts the existing rows, adds 1, and formats it with a leading zero (e.g., CRS-01, CRS-02)
        String cId = "CRS-" + String.format("%02d", model.getRowCount() + 1);

        int scoreInt = Integer.parseInt(scoreInput.getText().trim());
        int credit = Integer.parseInt(creditInput.getText().trim());

        String grade = "";
        int gradePoint = 0;

        // Automated Grade calculation
        if (scoreInt >= 80) {
          grade = "A"; gradePoint = 5;
        } else if (scoreInt >= 60) {
          grade = "B"; gradePoint = 4;
        } else if (scoreInt >= 50) {
          grade = "C"; gradePoint = 3;
        } else if (scoreInt >= 45) {
          grade = "D"; gradePoint = 2;
        } else if (scoreInt >= 40) {
          grade = "E"; gradePoint = 1;
        } else {
          grade = "F"; gradePoint = 0;
        }

        int gp = credit * gradePoint;

        // Add to table with the system-generated ID
        model.addRow(new Object[]{cId, cTitle, scoreInt, credit, grade, gp});
        calculateSemesterGPA(model, semesterGpaLabel);

        // Clear inputs
        titleInput.setText("");
        scoreInput.setText("");
        creditInput.setText("");

      } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(panel, "Please ensure 'Score' and 'Credit' are valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
      }
    });

    panel.add(inputPanel, BorderLayout.SOUTH);
    tabbedPane.addTab(title, panel);
  }

  private static void calculateSemesterGPA(DefaultTableModel model, JLabel gpaLabel) {
    int totalCredits = 0;
    int totalGP = 0;

    for (int i = 0; i < model.getRowCount(); i++) {
      int credit = (int) model.getValueAt(i, 3);
      int gp = (int) model.getValueAt(i, 5);
      totalCredits += credit;
      totalGP += gp;
    }

    if (totalCredits > 0) {
      double gpa = (double) totalGP / totalCredits;
      gpaLabel.setText(String.format("  Semester GPA: %.2f  ", gpa));
    }
  }


  private static void calculateCGPA() {
    int grandTotalCredits = 0;
    int grandTotalGP = 0;

    for (DefaultTableModel model : semesterModels) {
      for (int i = 0; i < model.getRowCount(); i++) {
        int credit = (int) model.getValueAt(i, 3);
        int gp = (int) model.getValueAt(i, 5);
        grandTotalCredits += credit;
        grandTotalGP += gp;
      }
    }

    if (grandTotalCredits > 0) {
      double cgpa = (double) grandTotalGP / grandTotalCredits;
      cgpaLabel.setText(String.format("Cumulative GPA (CGPA): %.2f  |  Total C. Hours: %d", cgpa, grandTotalCredits));
    } else {
      cgpaLabel.setText("Cumulative GPA (CGPA): 0.00  |  Total C. Hours: 0");
    }
  }
}