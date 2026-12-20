package com.example.crud.view;

import com.example.crud.controller.EntityController;
import com.example.crud.model.Entity;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private static final int PAGE_SIZE = 10;

    private final EntityController controller;
    private final EntityTableModel tableModel = new EntityTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(22);
    private final JLabel pageLabel = new JLabel("Страница 1");
    private final JLabel countLabel = new JLabel("Записей: 0");
    private final JButton previousButton = new JButton("← Назад");
    private final JButton nextButton = new JButton("Вперёд →");
    private final JComboBox<String> sortBox = new JComboBox<>(
        new String[]{"Дата создания", "Название", "Дата изменения"});
    private final JComboBox<String> directionBox = new JComboBox<>(
        new String[]{"По убыванию", "По возрастанию"});

    private int page = 0;
    private long total = 0;

    public MainFrame(EntityController controller) {
        super("Universal Manager");
        this.controller = controller;
        buildUi();
        refresh();
    }

    private void buildUi() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 580));
        setSize(1120, 680);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(20, 24, 18, 24));
        root.setBackground(new Color(246, 248, 251));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Менеджер записей");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        JLabel subtitle = new JLabel("Создавайте, редактируйте и управляйте своими данными");
        subtitle.setForeground(new Color(105, 115, 130));
        subtitle.setBorder(new EmptyBorder(5, 0, 0, 0));
        titles.add(title);
        titles.add(subtitle);
        countLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        countLabel.setForeground(new Color(65, 85, 110));
        header.add(titles, BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 237)),
            new EmptyBorder(5, 8, 5, 8)));
        searchField.setToolTipText("Поиск по названию");
        JButton searchButton = new JButton("Найти");
        JButton resetButton = new JButton("Сбросить");
        JButton addButton = new JButton("+ Добавить");
        JButton editButton = new JButton("Редактировать");
        JButton deleteButton = new JButton("Удалить");
        toolbar.add(new JLabel("Поиск:"));
        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(resetButton);
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        toolbar.add(new JLabel("Сортировка:"));
        toolbar.add(sortBox);
        toolbar.add(directionBox);
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);

        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setGridColor(new Color(235, 238, 243));
        table.setShowVerticalLines(false);
        TableColumnModel columns = table.getColumnModel();
        columns.getColumn(0).setPreferredWidth(230);
        columns.getColumn(1).setPreferredWidth(170);
        columns.getColumn(2).setPreferredWidth(330);
        columns.getColumn(3).setPreferredWidth(140);
        columns.getColumn(4).setPreferredWidth(140);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 237)));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JPanel paging = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        paging.setOpaque(false);
        paging.add(previousButton);
        paging.add(pageLabel);
        paging.add(nextButton);
        bottom.add(new JLabel("Данные сохраняются локально на этом компьютере."), BorderLayout.WEST);
        bottom.add(paging, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        searchButton.addActionListener(e -> { page = 0; refresh(); });
        searchField.addActionListener(e -> { page = 0; refresh(); });
        resetButton.addActionListener(e -> {
            searchField.setText("");
            page = 0;
            refresh();
        });
        sortBox.addActionListener(e -> { page = 0; refresh(); });
        directionBox.addActionListener(e -> { page = 0; refresh(); });
        previousButton.addActionListener(e -> {
            if (page > 0) { page--; refresh(); }
        });
        nextButton.addActionListener(e -> {
            if ((page + 1L) * PAGE_SIZE < total) { page++; refresh(); }
        });
        addButton.addActionListener(e -> createEntity());
        editButton.addActionListener(e -> editEntity());
        deleteButton.addActionListener(e -> deleteEntity());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editEntity();
            }
        });
    }

    private void refresh() {
        try {
            String query = searchField.getText().trim();
            total = controller.count(query);
            if (page > 0 && page * PAGE_SIZE >= total) page = Math.max(0, (int) ((total - 1) / PAGE_SIZE));
            String sortBy = switch (sortBox.getSelectedIndex()) {
                case 1 -> "name";
                case 2 -> "updated_at";
                default -> "created_at";
            };
            boolean ascending = directionBox.getSelectedIndex() == 1;
            List<Entity> rows = controller.search(query, page, PAGE_SIZE, sortBy, ascending);
            tableModel.setRows(rows);
            countLabel.setText("Записей: " + total);
            pageLabel.setText("Страница " + (page + 1) + " из " +
                Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE)));
            previousButton.setEnabled(page > 0);
            nextButton.setEnabled((page + 1L) * PAGE_SIZE < total);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private Entity selectedEntity() {
        int row = table.getSelectedRow();
        return row < 0 ? null : tableModel.getEntityAt(row);
    }

    private void createEntity() {
        EntityDialog dialog = new EntityDialog(this, null);
        dialog.setVisible(true);
        if (!dialog.isSaved()) return;
        try {
            controller.create(dialog.getNameValue(), dialog.getDescriptionValue());
            page = 0;
            refresh();
            JOptionPane.showMessageDialog(this, "Запись успешно добавлена.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void editEntity() {
        Entity selected = selectedEntity();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Сначала выберите запись.");
            return;
        }
        EntityDialog dialog = new EntityDialog(this, selected);
        dialog.setVisible(true);
        if (!dialog.isSaved()) return;
        try {
            controller.update(selected.getId(), dialog.getNameValue(), dialog.getDescriptionValue());
            refresh();
            JOptionPane.showMessageDialog(this, "Запись успешно обновлена.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteEntity() {
        Entity selected = selectedEntity();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Сначала выберите запись.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Удалить запись «" + selected.getName() + "»?",
            "Подтверждение удаления", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            controller.delete(selected.getId());
            refresh();
            JOptionPane.showMessageDialog(this, "Запись удалена.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        String message = ex.getMessage() == null ? "Неизвестная ошибка" : ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
