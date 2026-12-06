package com.university.registration.ui;

import com.university.registration.model.Course;
import com.university.registration.model.OptimizationResult;
import com.university.registration.service.RegistrationService;
import com.university.registration.util.SampleData;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;

/** The whole application screen. Wires the panels to the model and the service. */
public final class MainPanel extends JPanel implements ControlPanel.Actions {

    private final CourseTableModel tableModel = new CourseTableModel();
    private final RegistrationService service = new RegistrationService();

    private final ControlPanel controls = new ControlPanel(this);
    private final CourseTablePanel tablePanel = new CourseTablePanel(tableModel);
    private final ResultsPanel results = new ResultsPanel();

    public MainPanel() {
        super(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(controls, BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);

        onLoadSample();
    }

    /** Right-hand column: the course table with the results underneath. */
    private JPanel buildContentArea() {
        JPanel area = new JPanel(new BorderLayout(0, 16));
        area.setOpaque(false);
        area.add(tablePanel, BorderLayout.CENTER);
        area.add(results, BorderLayout.SOUTH);
        return area;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Smart Course Registration");
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Pick the best course load using 0-1 Knapsack dynamic programming");
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);
        header.add(title);
        header.add(subtitle);
        return header;
    }

    // ---------- ControlPanel.Actions ----------

    @Override
    public void onAdd() {
        try {
            Course course = controls.readCourse();
            tableModel.addCourse(course);
            results.reset();
            controls.clearForm();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    @Override
    public void onRemove() {
        tablePanel.stopEditing();
        tableModel.removeRows(tablePanel.selectedModelRows());
        results.reset();
    }

    @Override
    public void onLoadSample() {
        tableModel.setCourses(SampleData.courses());
        results.reset();
    }

    @Override
    public void onOptimize() {
        tablePanel.stopEditing();
        try {
            OptimizationResult result = service.optimize(tableModel.courses(), controls.maxCredits());
            tableModel.applyResult(result);
            results.show(result);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.WARNING_MESSAGE);
    }
}
