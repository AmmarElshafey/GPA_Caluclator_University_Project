import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Holds the courses and presents them to the JTable. */
public class CourseTableModel extends AbstractTableModel {
    private static final String[] COLUMNS =
            {"Semester", "Course Name", "Credit Hours", "Grade", "Point Value", "Course Points"};
    private final List<Course> courses = new ArrayList<>();

    public List<Course> all() { return List.copyOf(courses); }

    public List<Course> semester(int number) {
        return courses.stream().filter(c -> c.semester() == number).toList();
    }

    public void add(Course course) {
        courses.add(course);
        fireTableRowsInserted(courses.size() - 1, courses.size() - 1);
    }

    public void remove(int[] rows) {
        int[] sorted = rows.clone();
        Arrays.sort(sorted);
        for (int i = sorted.length - 1; i >= 0; i--) courses.remove(sorted[i]);
        fireTableDataChanged();
    }

    public void clear() {
        courses.clear();
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return courses.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int column) { return COLUMNS[column]; }

    @Override
    public Object getValueAt(int row, int column) {
        Course c = courses.get(row);
        return switch (column) {
            case 0 -> c.semester();
            case 1 -> c.name();
            case 2 -> c.creditHours().toPlainString();
            case 3 -> c.grade().symbol();
            case 4 -> c.grade().countsInGpa() ? c.grade().points().toPlainString() : "------";
            default -> c.grade().countsInGpa() ? c.totalPoints().toPlainString() : "------";
        };
    }
}
