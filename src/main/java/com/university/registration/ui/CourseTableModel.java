package com.university.registration.ui;

import com.university.registration.model.Course;
import com.university.registration.model.OptimizationResult;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Table model backing the course catalog; also knows how to display an optimization result. */
public class CourseTableModel extends AbstractTableModel {

    public static final int COL_CODE = 0;
    public static final int COL_TITLE = 1;
    public static final int COL_CREDITS = 2;
    public static final int COL_PREREQ = 3;
    public static final int COL_SLOT = 4;
    public static final int COL_STATUS = 5;

    private static final String[] NAMES = {"Code", "Title", "Credits", "Prereq. met", "Slot", "Status"};
    private static final Class<?>[] TYPES = {
            String.class, String.class, Integer.class, Boolean.class, String.class, String.class};

    private final List<Course> courses = new ArrayList<>();
    private OptimizationResult result; // null = nothing optimized yet

    // ---------- data operations ----------

    public List<Course> courses() {
        return List.copyOf(courses);
    }

    public void setCourses(List<Course> newCourses) {
        courses.clear();
        courses.addAll(newCourses);
        result = null;
        fireTableDataChanged();
    }

    /** @throws IllegalArgumentException if the code already exists */
    public void addCourse(Course course) {
        if (indexOfCode(course.code(), -1) >= 0) {
            throw new IllegalArgumentException("A course with code \"" + course.code() + "\" already exists.");
        }
        courses.add(course);
        result = null;
        fireTableDataChanged();
    }

    public void removeRows(int[] modelRows) {
        int[] sorted = modelRows.clone();
        Arrays.sort(sorted);
        for (int i = sorted.length - 1; i >= 0; i--) {
            courses.remove(sorted[i]);
        }
        result = null;
        fireTableDataChanged();
    }

    public void applyResult(OptimizationResult newResult) {
        result = newResult;
        refreshRows();
    }

    public void clearResult() {
        result = null;
        refreshRows();
    }

    public boolean isSelected(int row) {
        return result != null && result.isSelected(courses.get(row));
    }

    public boolean isEligible(int row) {
        return courses.get(row).isEligible();
    }

    private String statusOf(int row) {
        if (result == null) {
            return "";
        }
        if (isSelected(row)) {
            return "Selected";
        }
        return isEligible(row) ? "Not chosen" : "Not eligible";
    }

    private int indexOfCode(String code, int ignoreRow) {
        for (int i = 0; i < courses.size(); i++) {
            if (i != ignoreRow && courses.get(i).code().equalsIgnoreCase(code)) {
                return i;
            }
        }
        return -1;
    }

    private void refreshRows() {
        if (!courses.isEmpty()) {
            fireTableRowsUpdated(0, courses.size() - 1);
        }
    }

    // ---------- TableModel ----------

    @Override
    public int getRowCount() {
        return courses.size();
    }

    @Override
    public int getColumnCount() {
        return NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return NAMES[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return TYPES[column];
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return column != COL_STATUS;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Course c = courses.get(row);
        return switch (column) {
            case COL_CODE -> c.code();
            case COL_TITLE -> c.title();
            case COL_CREDITS -> c.credits();
            case COL_PREREQ -> c.prerequisitesMet();
            case COL_SLOT -> c.slot();
            default -> statusOf(row);
        };
    }

    @Override
    public void setValueAt(Object value, int row, int column) {
        Course old = courses.get(row);
        try {
            Course updated = switch (column) {
                case COL_CODE -> new Course(String.valueOf(value), old.title(), old.credits(), old.prerequisitesMet(), old.slot());
                case COL_TITLE -> new Course(old.code(), String.valueOf(value), old.credits(), old.prerequisitesMet(), old.slot());
                case COL_CREDITS -> new Course(old.code(), old.title(), parseCredits(value), old.prerequisitesMet(), old.slot());
                case COL_PREREQ -> new Course(old.code(), old.title(), old.credits(), Boolean.TRUE.equals(value), old.slot());
                case COL_SLOT -> new Course(old.code(), old.title(), old.credits(), old.prerequisitesMet(), String.valueOf(value));
                default -> old;
            };
            if (column == COL_CODE && indexOfCode(updated.code(), row) >= 0) {
                return; // duplicate code: ignore the edit
            }
            courses.set(row, updated);
            result = null;
            refreshRows();
        } catch (IllegalArgumentException ignored) {
            // invalid edit (empty text, non-positive or non-numeric credits): keep the old value
        }
    }

    private static int parseCredits(Object value) {
        return value instanceof Number n ? n.intValue() : Integer.parseInt(String.valueOf(value).trim());
    }
}
