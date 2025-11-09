package com.busbooking.ui.components;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.function.Consumer;

public class SwingHelper {
    // Generic button renderer for tables
    public static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // Generic button editor for tables
    public static class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private Consumer<Integer> onClickAction;

        public ButtonEditor(JTextField textField, Consumer<Integer> onClickAction) {
            super(textField);
            this.onClickAction = onClickAction;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed && onClickAction != null) {
                onClickAction.accept(((JTable) button.getParent()).getSelectedRow());
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    // Utility method to create a standardized form panel
    public static JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }

    // Utility method to add a form field
    public static void addFormField(JPanel panel, String label, JComponent field,
            GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(field, gbc);
    }

    // Utility method to create a standardized button panel
    public static JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        return panel;
    }

    // Utility method to show an error dialog
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }

    // Utility method to show a success dialog
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
            message,
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // Utility method to show a confirmation dialog
    public static boolean showConfirmation(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent,
            message,
            "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // Utility method to create a standardized table model
    public static DefaultTableModel createTableModel(String[] columns, boolean[] editableColumns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return editableColumns[column];
            }
        };
    }

    // Utility method to create a standardized table
    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        return table;
    }

    // Utility method to add a button column to a table
    public static void addButtonColumn(JTable table, int column, Consumer<Integer> onClickAction) {
        table.getColumnModel().getColumn(column).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(column).setCellEditor(
            new ButtonEditor(new JTextField(), onClickAction));
    }
}