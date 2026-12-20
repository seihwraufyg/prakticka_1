package com.example.crud.view;

import com.example.crud.model.Entity;

import javax.swing.*;
import java.awt.*;

public class EntityDialog extends JDialog {
    private final JTextField nameField = new JTextField(32);
    private final JTextArea descriptionArea = new JTextArea(5, 32);
    private boolean saved;

    public EntityDialog(Window owner, Entity existing) {
        super(owner, existing == null ? "Новая запись" : "Редактирование записи",
              ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 18, 8, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Название (3–50 символов):"), c);
        c.gridx = 1;
        form.add(nameField, c);

        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.NORTH;
        form.add(new JLabel("Описание (до 255 символов):"), c);
        c.gridx = 1;
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        form.add(new JScrollPane(descriptionArea), c);

        if (existing != null) {
            nameField.setText(existing.getName());
            descriptionArea.setText(existing.getDescription());
        }

        JButton cancel = new JButton("Отмена");
        JButton save = new JButton("Сохранить");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> {
            if (nameField.getText().trim().length() < 3 ||
                nameField.getText().trim().length() > 50) {
                JOptionPane.showMessageDialog(this,
                    "Название должно содержать от 3 до 50 символов.",
                    "Проверка данных", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (descriptionArea.getText().trim().length() > 255) {
                JOptionPane.showMessageDialog(this,
                    "Описание не должно превышать 255 символов.",
                    "Проверка данных", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saved = true;
            dispose();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        pack();
        setMinimumSize(new Dimension(520, 260));
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() { return saved; }
    public String getNameValue() { return nameField.getText().trim(); }
    public String getDescriptionValue() { return descriptionArea.getText().trim(); }
}
