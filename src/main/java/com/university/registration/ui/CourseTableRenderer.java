package com.university.registration.ui;

import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/** Cell renderers that highlight selected courses and gray out ineligible ones. */
public final class CourseTableRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        CourseTableModel model = (CourseTableModel) table.getModel();
        int modelRow = table.convertRowIndexToModel(row);

        setBorder(new EmptyBorder(0, 10, 0, 10));
        setHorizontalAlignment(column == CourseTableModel.COL_CREDITS ? SwingConstants.CENTER : SwingConstants.LEFT);
        setBackground(background(model, modelRow, isSelected));
        setForeground(model.isEligible(modelRow) ? Theme.TEXT : Theme.DISABLED);
        setFont(Theme.font(Font.PLAIN, 13));
        if (column == CourseTableModel.COL_STATUS && model.isSelected(modelRow)) {
            setForeground(Theme.SUCCESS_TEXT);
            setFont(Theme.font(Font.BOLD, 13));
        }
        return this;
    }

    static Color background(CourseTableModel model, int modelRow, boolean rowSelected) {
        if (rowSelected) {
            return Theme.ACCENT_SOFT_HOVER;
        }
        return model.isSelected(modelRow) ? Theme.SUCCESS_BG : Color.WHITE;
    }

    /** Centered check box for the "Prereq. met" column. */
    public static final class BooleanRenderer extends JCheckBox implements TableCellRenderer {

        public BooleanRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
            setBorderPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            CourseTableModel model = (CourseTableModel) table.getModel();
            int modelRow = table.convertRowIndexToModel(row);
            setSelected(Boolean.TRUE.equals(value));
            setBackground(background(model, modelRow, isSelected));
            return this;
        }
    }
}
