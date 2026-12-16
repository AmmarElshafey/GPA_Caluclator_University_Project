import java.awt.*;
import java.math.BigDecimal;
import java.util.Arrays;
import javax.swing.*;

/** Main window: inputs, course table, buttons and results. */
public class GpaCalculatorFrame extends JFrame {
    private final CourseTableModel model = new CourseTableModel();
    private final JTable table = new JTable(model);

    private final JSpinner semester = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
    private final JTextField name = new JTextField(16);
    private final JTextField hours = new JTextField(16);
    private final JComboBox<GradeScale> grade = new JComboBox<>();
    private final JCheckBox special = new JCheckBox("Special grades (IC, DN, W…)");
    private final JLabel semesterTitle = label("", 14, Theme.MUTED);
    private final JLabel semesterGpa = label("", 48, Theme.PRIMARY);
    private final JLabel cumulativeGpa = label("", 48, Theme.PRIMARY);
    private final JLabel semesterStatus = label("", 14, Theme.MUTED);
    private final JLabel cumulativeStatus = label("", 14, Theme.MUTED);
    private final JLabel[] stats = new JLabel[4]; // semester hours/points, total hours/points
    private final JLabel message = label(" ", 14, Theme.MUTED);

    public GpaCalculatorFrame() {
        super("GPA & CGPA Calculator - حاسبة المعدل");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = clear(new BorderLayout(6, 6));
        root.setOpaque(true);
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        root.add(buildResults(), BorderLayout.NORTH);
        root.add(buildInputs(), BorderLayout.WEST);
        JPanel tableCard = Theme.card(new BorderLayout(), 12);
        tableCard.add(Theme.style(table));
        root.add(tableCard, BorderLayout.CENTER);
        root.add(buildActions(), BorderLayout.SOUTH);
        JScrollPane page = new JScrollPane(root); // scrolls only when the window is small
        page.setBorder(null);
        page.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(page);
        showGrades();
        resetResults();
        semester.addChangeListener(e -> resetResults());
        setSize(1100, 820);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
    }

    private JPanel buildResults() {
        JPanel big = clear(new GridLayout(1, 2, 6, 0));
        big.add(gpaCard(semesterTitle, semesterGpa, semesterStatus));
        big.add(gpaCard(label("CUMULATIVE GPA", 14, Theme.MUTED), cumulativeGpa, cumulativeStatus));
        JPanel small = clear(new GridLayout(1, 4, 6, 0));
        String[] titles = {"Semester Hours", "Semester Points", "Total Hours", "Total Points"};
        for (int i = 0; i < 4; i++) {
            stats[i] = label("", 20, Theme.TEXT);
            JPanel card = Theme.card(new GridLayout(2, 1), 6);
            card.add(label(titles[i], 12, Theme.MUTED));
            card.add(stats[i]);
            small.add(card);
        }
        JPanel panel = clear(new BorderLayout(0, 4));
        panel.add(big);
        panel.add(small, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel gpaCard(JLabel title, JLabel value, JLabel status) {
        JPanel card = Theme.card(new BorderLayout(), 8);
        card.add(title, BorderLayout.NORTH);
        card.add(value);
        card.add(status, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildInputs() {
        Theme.style(semester);
        Theme.style(grade);
        JPanel form = Theme.card(new GridBagLayout(), 14);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        String[] labels = {"Semester (الفصل)", "Course Name (المادة)", "Credit Hours (الساعات)", "Grade (التقدير)"};
        JComponent[] fields = {semester, name, hours, grade};
        for (int i = 0; i < 4; i++) {
            c.insets = new Insets(5, 0, 2, 0);
            form.add(label(labels[i], 12, Theme.MUTED), c);
            c.insets = new Insets(0, 0, 0, 0);
            form.add(Theme.well(fields[i]), c);
        }
        special.setOpaque(false);
        special.setForeground(Theme.MUTED);
        special.addActionListener(e -> showGrades());
        form.add(special, c);
        JButton addButton = Theme.button("Add Course (إضافة)", Theme.PRIMARY, Theme.SECONDARY, Color.WHITE, this::addCourse);
        form.add(addButton, c);
        getRootPane().setDefaultButton(addButton);
        return form;
    }

    /** A+ to F by default; the special grades are added when ticked. */
    private void showGrades() {
        grade.setModel(new DefaultComboBoxModel<>(Arrays.stream(GradeScale.values())
                .filter(g -> special.isSelected() || g.compareTo(GradeScale.F) <= 0)
                .toArray(GradeScale[]::new)));
        grade.setSelectedIndex(-1);
    }

    private JPanel buildActions() {
        JPanel buttons = clear(new FlowLayout());
        buttons.add(Theme.button("Calculate GPA (احسب المعدل)", new Color(0x23917F), Theme.SUCCESS, Color.WHITE, this::calculate));
        buttons.add(Theme.button("Delete Selected (حذف مادة)", Theme.BG, Theme.BG, Theme.DANGER, this::deleteSelected));
        buttons.add(Theme.button("Clear All (مسح الكل)", Theme.BG, Theme.BG, Theme.TEXT, this::clearAll));
        JPanel panel = clear(new BorderLayout());
        panel.add(buttons);
        panel.add(message, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel clear(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JLabel label(String text, int size, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(Theme.font(Font.BOLD, size));
        l.setForeground(color);
        return l;
    }

    private void addCourse() {
        String courseName = name.getText().trim();
        String hoursText = hours.getText().trim();
        GradeScale selected = (GradeScale) grade.getSelectedItem();

        if (courseName.isEmpty()) {
            error("Please enter the course name.", name);
        } else if (!hoursText.matches("\\d{1,2}(\\.\\d)?") || new BigDecimal(hoursText).signum() <= 0) {
            error("Credit hours must be a positive number, e.g. 3.", hours);
        } else if (selected == null) {
            error("Please choose a grade.", grade);
        } else {
            model.add(new Course((int) semester.getValue(), courseName,
                    new BigDecimal(hoursText), selected));
            name.setText("");
            hours.setText("");
                grade.setSelectedIndex(-1);
            resetResults();
            info("Added: " + courseName);
            name.requestFocusInWindow();
        }
    }

    private void calculate() {
        if (model.getRowCount() == 0) {
            resetResults();
            error("Add at least one course first.", name);
            return;
        }
        int number = (int) semester.getValue();
        var term = GpaCalculator.summarize(model.semester(number), 3);
        var total = GpaCalculator.summarize(model.all(), 3);
        show(term, semesterGpa, semesterStatus, 0);
        show(total, cumulativeGpa, cumulativeStatus, 2);
        info(model.semester(number).isEmpty()
                ? "No courses in semester " + number + "."
                : "Calculated. Passing minimum is " + GpaCalculator.PASSING_GPA + " (D / 60%).");
    }

    private void deleteSelected() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            error("Select a course in the table to delete.", table);
            return;
        }
        model.remove(rows);
        resetResults();
        info("Deleted " + rows.length + " course(s).");
    }

    private void clearAll() {
        if (model.getRowCount() > 0 && JOptionPane.showConfirmDialog(this, "Remove all courses?",
                "Clear All", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        model.clear();
        name.setText("");
        hours.setText("");
        grade.setSelectedIndex(-1);
        semester.setValue(1);
        resetResults();
        info("All courses cleared.");
    }

    private void show(GpaCalculator.Summary s, JLabel gpa, JLabel status, int stat) {
        gpa.setText(s.gpa() == null ? "—" : s.gpa().toPlainString());
        status.setText(s.gpa() == null ? "No GPA hours" : s.status());
        status.setForeground(s.gpa() == null ? Theme.MUTED
                : s.gpa().compareTo(GpaCalculator.PASSING_GPA) >= 0 ? Theme.SUCCESS : Theme.DANGER);
        stats[stat].setText(s.hours().toPlainString());
        stats[stat + 1].setText(s.points().toPlainString());
    }

    /** Old results are hidden whenever the data changes. */
    private void resetResults() {
        semesterTitle.setText("SEMESTER " + semester.getValue() + " GPA");
        for (JLabel l : new JLabel[] {semesterGpa, cumulativeGpa}) l.setText("—");
        for (JLabel l : new JLabel[] {semesterStatus, cumulativeStatus}) {
            l.setText("Press Calculate GPA");
            l.setForeground(Theme.MUTED);
        }
        for (JLabel l : stats) l.setText("—");
        message.setText(" ");
    }

    private void info(String text) {
        message.setForeground(Theme.TEXT);
        message.setText(text);
    }

    private void error(String text, JComponent focus) {
        message.setForeground(Theme.DANGER);
        message.setText(text);
        if (focus != null) focus.requestFocusInWindow();
    }
}
