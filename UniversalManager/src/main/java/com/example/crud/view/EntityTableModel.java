package com.example.crud.view;

import com.example.crud.model.Entity;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class EntityTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"ID", "Название", "Описание", "Создано", "Изменено"};
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private List<Entity> rows = new ArrayList<>();

    public void setRows(List<Entity> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public Entity getEntityAt(int row) {
        return rows.get(row);
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int column) { return COLUMNS[column]; }

    @Override
    public Object getValueAt(int row, int column) {
        Entity entity = rows.get(row);
        return switch (column) {
            case 0 -> entity.getId().toString();
            case 1 -> entity.getName();
            case 2 -> entity.getDescription();
            case 3 -> FORMAT.format(entity.getCreatedAt());
            case 4 -> FORMAT.format(entity.getUpdatedAt());
            default -> "";
        };
    }
}
