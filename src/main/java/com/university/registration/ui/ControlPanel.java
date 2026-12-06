package com.university.registration.ui;

import com.university.registration.model.Course;
import com.university.registration.ui.components.FormFactory;
import com.university.registration.ui.components.RoundButton;
import com.university.registration.ui.components.RoundPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

/** Left-hand card: credit limit W, "add course" form and action buttons. */
public final class ControlPanel extends RoundPanel {

    /** Callbacks triggered by the buttons. */
    public interface Actions {
        void onAdd();

        void onRemove();

        void onLoadSample();

        void onOptimize();
    }

    private final JSpinner maxCreditsSpinner = new JSpinner(new SpinnerNumberModel(18, 1, 60, 1));
    private final JTextField codeField = FormFactory.textField("e.g. CS301");
    private final JTextField titleField = FormFactory.textField("Course title");
    private final JTextField creditsField = FormFactory.textField("Credit hours");
    private final JTextField slotField = FormFactory.textField("e.g. Sun 10:00 (optional)");
    private final JCheckBox prereqCheck = new JCheckBox("Prerequisites satisfied", true);

    public ControlPanel(Actions actions) {
        super(new BorderLayout());
        setPreferredSize(new Dimension(280, 0));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        box.add(FormFactory.caption("MAX CREDIT HOURS (W)"));
        maxCreditsSpinner.setFont(Theme.font(Font.PLAIN, 14));
        box.add(FormFactory.fullWidth(maxCreditsSpinner, 36));

        box.add(Box.createVerticalStrut(10));
        JLabel heading = new JLabel("Add a course");
        heading.setFont(Theme.font(Font.BOLD, 15));
        heading.setForeground(Theme.TEXT);
        heading.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        box.add(heading);

        addField(box, "CODE", codeField);
        addField(box, "TITLE", titleField);
        addField(box, "CREDIT HOURS", creditsField);
        addField(box, "LECTURE SLOT", slotField);

        prereqCheck.setOpaque(false);
        prereqCheck.setFont(Theme.font(Font.PLAIN, 13));
        box.add(Box.createVerticalStrut(8));
        box.add(FormFactory.fullWidth(prereqCheck, 28));
        box.add(Box.createVerticalStrut(10));

        addButton(box, RoundButton.soft("+  Add course"), 38, actions::onAdd);
        addButton(box, RoundButton.danger("Remove selected"), 38, actions::onRemove);
        addButton(box, RoundButton.neutral("Load sample data"), 38, actions::onLoadSample);
        box.add(Box.createVerticalGlue());
        addButton(box, RoundButton.primary("Optimize registration"), 44, actions::onOptimize);

        add(box, BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    }

    public int maxCredits() {
        return (Integer) maxCreditsSpinner.getValue();
    }

    /** Builds a course from the form. @throws IllegalArgumentException on invalid input */
    public Course readCourse() {
        int credits;
        try {
            credits = Integer.parseInt(creditsField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Credit hours must be a whole number.");
        }
        return new Course(codeField.getText(), titleField.getText(), credits,
                prereqCheck.isSelected(), slotField.getText());
    }

    public void clearForm() {
        codeField.setText("");
        titleField.setText("");
        creditsField.setText("");
        slotField.setText("");
        prereqCheck.setSelected(true);
        codeField.requestFocusInWindow();
    }

    private static void addField(JPanel box, String caption, JTextField field) {
        box.add(FormFactory.caption(caption));
        box.add(FormFactory.fullWidth(field, 36));
    }

    private static void addButton(JPanel box, RoundButton button, int height, Runnable action) {
        button.addActionListener(e -> action.run());
        box.add(FormFactory.fullWidth(button, height));
        box.add(Box.createVerticalStrut(8));
    }
}
