package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainFrame extends JFrame {
    private final Library library;
    private String editingItemId = null;

    // Form fields (NORTH)
    private JComboBox<String> typeComboBox;
    private JTextField idField;
    private JTextField titleField;
    private JTextField yearField;
    private JTextField extra1Field; // Author (Book) or Issue # (Magazine)
    private JTextField extra2Field; // Genre (Book)
    private JLabel extra1Label;
    private JLabel extra2Label;

    // Table (CENTER)
    private DefaultTableModel tableModel;
    private JTable itemTable;

    // Action & Search controls (SOUTH)
    private JTextField searchField;
    private JButton searchButton;
    private JButton clearSearchButton;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton borrowButton;
    private JButton returnButton;

    public MainFrame(Library library) {
        this.library = library;
        initFrame();
        initComponents();
        bindEvents();
        updateExtraFieldsForType();
        refreshTable();
        setVisible(true);
    }

    private void initFrame() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setMinimumSize(new Dimension(800, 480));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void initComponents() {
        add(createNorthPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createSouthPanel(), BorderLayout.SOUTH);
    }

    private void bindEvents() {
        typeComboBox.addActionListener(e -> updateExtraFieldsForType());
        addButton.addActionListener(e -> handleAdd());
        editButton.addActionListener(e -> handleEdit());
        deleteButton.addActionListener(e -> handleDelete());
        searchButton.addActionListener(e -> handleSearch());
        searchField.addActionListener(e -> handleSearch());
        clearSearchButton.addActionListener(e -> handleClearSearch());
        borrowButton.addActionListener(e -> handleBorrow());
        returnButton.addActionListener(e -> handleReturn());

        itemTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    handleRowDoubleClick();
                }
            }
        });
    }

    private JPanel createNorthPanel() {
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.setBorder(BorderFactory.createTitledBorder("Item Details"));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        typeComboBox = new JComboBox<>(new String[]{"Book", "Magazine"});
        idField = new JTextField();
        titleField = new JTextField();
        yearField = new JTextField();
        extra1Field = new JTextField();
        extra2Field = new JTextField();

        extra1Label = new JLabel("Author:");
        extra2Label = new JLabel("Genre:");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeComboBox);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);

        formPanel.add(extra1Label);
        formPanel.add(extra1Field);
        formPanel.add(extra2Label);
        formPanel.add(extra2Field);

        northWrapper.add(formPanel, BorderLayout.CENTER);
        return northWrapper;
    }

    private JScrollPane createCenterPanel() {
        String[] columns = {"ID", "Type", "Title", "Year", "Status", "Details"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemTable.setRowHeight(24);

        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Library Collection"));
        return scrollPane;
    }

    private JPanel createSouthPanel() {
        JPanel southPanel = new JPanel(new BorderLayout(8, 8));
        southPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchField = new JTextField(22);
        searchButton = new JButton("Search");
        clearSearchButton = new JButton("Clear");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        addButton = new JButton("Add");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");

        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        actionPanel.add(borrowButton);
        actionPanel.add(returnButton);

        southPanel.add(searchPanel, BorderLayout.WEST);
        southPanel.add(actionPanel, BorderLayout.EAST);
        return southPanel;
    }

    private void updateExtraFieldsForType() {
        String selectedType = (String) typeComboBox.getSelectedItem();
        boolean isBook = "Book".equals(selectedType);

        extra1Label.setText(isBook ? "Author:" : "Issue #:");
        extra2Label.setVisible(isBook);
        extra2Field.setVisible(isBook);
        if (!isBook) {
            extra2Field.setText("");
        }
        revalidate();
        repaint();
    }

    private LibraryItem getSelectedLibraryItem() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a row in the table first.");
            return null;
        }
        String id = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        LibraryItem item = library.findById(id);
        if (item == null) {
            showError("Selected item could not be found in the library.");
        }
        return item;
    }

    private void populateForm(LibraryItem item) {
        if (item instanceof Book book) {
            typeComboBox.setSelectedItem("Book");
            updateExtraFieldsForType();
            extra1Field.setText(book.getAuthor());
            extra2Field.setText(book.getGenre());
        } else if (item instanceof Magazine magazine) {
            typeComboBox.setSelectedItem("Magazine");
            updateExtraFieldsForType();
            extra1Field.setText(String.valueOf(magazine.getIssueNumber()));
            extra2Field.setText("");
        }
        idField.setText(item.getId());
        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));
    }

    private LibraryItem buildItemFromForm() {
        String selectedType = (String) typeComboBox.getSelectedItem();
        String id = idField.getText().trim();
        String title = titleField.getText().trim();
        String yearText = yearField.getText().trim();
        String extra1Text = extra1Field.getText().trim();
        String extra2Text = extra2Field.getText().trim();

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            yearField.requestFocus();
            throw new IllegalArgumentException("Year must be a valid whole number (e.g., 2024).");
        }

        if ("Book".equals(selectedType)) {
            return new Book(id, title, year, extra1Text, extra2Text);
        } else {
            int issueNumber;
            try {
                issueNumber = Integer.parseInt(extra1Text);
            } catch (NumberFormatException ex) {
                extra1Field.requestFocus();
                throw new IllegalArgumentException("Issue # must be a valid whole number (e.g., 12).");
            }
            return new Magazine(id, title, year, issueNumber);
        }
    }

    private void handleAdd() {
        try {
            LibraryItem newItem = buildItemFromForm();
            library.add(newItem);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Item added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleEdit() {
        LibraryItem selected = getSelectedLibraryItem();
        if (selected == null) {
            return;
        }

        if (editingItemId == null || !editingItemId.equalsIgnoreCase(selected.getId())) {
            populateForm(selected);
            editingItemId = selected.getId();
            JOptionPane.showMessageDialog(
                    this,
                    "Loaded '" + selected.getTitle() + "' into the form. Modify the fields and click Edit again to save.",
                    "Edit Mode",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            LibraryItem updatedItem = buildItemFromForm();

            if (selected instanceof Borrowable oldBorrowable && oldBorrowable.isBorrowed() && updatedItem instanceof Borrowable newBorrowable) {
                String borrower = selected instanceof Book b ? b.getBorrowerName()
                        : selected instanceof Magazine m ? m.getBorrowerName()
                        : null;
                if (borrower != null) {
                    newBorrowable.borrow(borrower);
                }
            }

            boolean updated = library.update(editingItemId, updatedItem);
            if (!updated) {
                showError("Could not update item with ID '" + editingItemId + "'.");
                return;
            }

            editingItemId = null;
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Item updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDelete() {
        LibraryItem selected = getSelectedLibraryItem();
        if (selected == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete '" + selected.getTitle() + "' (" + selected.getId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            library.remove(selected.getId());
            if (editingItemId != null && editingItemId.equalsIgnoreCase(selected.getId())) {
                editingItemId = null;
                clearForm();
            }
            refreshTable();
            JOptionPane.showMessageDialog(this, "Item deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleSearch() {
        String keyword = searchField.getText();
        List<LibraryItem> results = library.search(keyword);
        refreshTable(results);
    }

    private void handleClearSearch() {
        searchField.setText("");
        refreshTable();
        searchField.requestFocus();
    }

    private void handleBorrow() {
        LibraryItem selected = getSelectedLibraryItem();
        if (selected == null) {
            return;
        }

        if (!(selected instanceof Borrowable borrowable)) {
            showError("This item cannot be borrowed.");
            return;
        }

        if (borrowable.isBorrowed()) {
            showError("'" + selected.getTitle() + "' is already borrowed.");
            return;
        }

        String borrowerName = JOptionPane.showInputDialog(
                this,
                "Enter borrower's name for '" + selected.getTitle() + "':",
                "Borrow Item",
                JOptionPane.PLAIN_MESSAGE
        );


        if (borrowerName == null) {
            return;
        }

        try {
            borrowable.borrow(borrowerName);
            refreshTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Borrowed '" + selected.getTitle() + "' to " + borrowerName.trim() + ".",
                    "Borrowed",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleReturn() {
        LibraryItem selected = getSelectedLibraryItem();
        if (selected == null) {
            return;
        }

        if (!(selected instanceof Borrowable borrowable)) {
            showError("This item cannot be returned.");
            return;
        }

        if (!borrowable.isBorrowed()) {
            showError("'" + selected.getTitle() + "' is not currently borrowed.");
            return;
        }

        try {
            borrowable.returnItem();
            refreshTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Returned '" + selected.getTitle() + "'.",
                    "Returned",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleRowDoubleClick() {
        LibraryItem selected = getSelectedLibraryItem();
        if (selected != null) {
            JOptionPane.showMessageDialog(
                    this,
                    selected.getDetails(),
                    "Item Details",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void clearForm() {
        editingItemId = null;
        idField.setText("");
        titleField.setText("");
        yearField.setText("");
        extra1Field.setText("");
        extra2Field.setText("");
        idField.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    public void refreshTable() {
        refreshTable(library.getAll());
    }

    public void refreshTable(List<LibraryItem> itemsToDisplay) {
        tableModel.setRowCount(0);

        for (LibraryItem item : itemsToDisplay) {
            String type = item instanceof Book ? "Book"
                    : item instanceof Magazine ? "Magazine"
                    : item.getClass().getSimpleName();

            String status = "N/A";
            if (item instanceof Borrowable borrowable) {
                status = borrowable.isBorrowed() ? "Borrowed" : "Available";
            }

            Object[] row = {
                    item.getId(),
                    type,
                    item.getTitle(),
                    item.getYear(),
                    status,
                    item.getDetails()
            };
            tableModel.addRow(row);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            Library sampleLibrary = new Library();
            sampleLibrary.add(new Book("B01", "Clean Code", 2008, "Robert C. Martin", "Programming"));
            sampleLibrary.add(new Magazine("M01", "National Geographic", 2025, 412));

            new MainFrame(sampleLibrary);
        });
    }
}
