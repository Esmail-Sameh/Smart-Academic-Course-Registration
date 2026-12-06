package com.university.registration.ui;

import com.university.registration.ui.components.RoundPanel;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.LineBorder;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

/** Center card: the editable table of candidate courses. */
public final class CourseTablePanel extends RoundPanel {

    private static final int[] COLUMN_WIDTHS = {90, 280, 70, 100, 110, 110};

    private final JTable table;

    public CourseTablePanel(CourseTableModel model) {
        super(new BorderLayout(0, 10));
        table = new JTable(model);
        configureTable();

        JLabel title = new JLabel("Candidate courses");
        title.setFont(Theme.font(Font.BOLD, 15));
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        scroll.getViewport().setBackground(java.awt.Color.WHITE);
        add(scroll, BorderLayout.CENTER);
    }

    public JTable table() {
        return table;
    }

    /** Converts the selected view rows to model rows. */
    public int[] selectedModelRows() {
        int[] rows = table.getSelectedRows();
        for (int i = 0; i < rows.length; i++) {
            rows[i] = table.convertRowIndexToModel(rows[i]);
        }
        return rows;
    }

    public void stopEditing() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
    }

    private void configureTable() {
        table.setRowHeight(34);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.ACCENT_SOFT_HOVER);
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.font(Font.BOLD, 12));
        header.setBackground(Theme.TABLE_HEADER);
        header.setForeground(Theme.MUTED);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        CourseTableRenderer renderer = new CourseTableRenderer();
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
        table.setDefaultRenderer(Boolean.class, new CourseTableRenderer.BooleanRenderer());

        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }
    }
}
