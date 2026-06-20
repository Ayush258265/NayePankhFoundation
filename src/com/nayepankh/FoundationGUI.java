package com.nayepankh;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class FoundationGUI extends JFrame {
	private DonationManager manager = new DonationManager();
	private JTable table;
	private DefaultTableModel model;
	private JTextField searchField;
	private JLabel statusLabel;

	public FoundationGUI() {
		setTitle("NayePankh Foundation – Donation Manager");
		setSize(900, 600);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// Load saved data
		manager.setDonors(DataStore.load());

		initUI();
		refreshTable();
	}

	private void initUI() {
		setLayout(new BorderLayout(10, 10));

		// --- Top Panel (Input) ---
		JPanel topPanel = new JPanel(new GridLayout(2, 5, 10, 5));
		topPanel.setBorder(BorderFactory.createTitledBorder("Add Donation"));

		JTextField nameField = new JTextField();
		JTextField projectField = new JTextField();
		JTextField amountField = new JTextField();
		JTextField dateField = new JTextField(LocalDate.now().toString());

		topPanel.add(new JLabel("Donor Name:"));
		topPanel.add(nameField);
		topPanel.add(new JLabel("Project:"));
		topPanel.add(projectField);
		topPanel.add(new JLabel("Amount (₹):"));
		topPanel.add(amountField);
		topPanel.add(new JLabel("Date (YYYY-MM-DD):"));
		topPanel.add(dateField);

		JButton addBtn = new JButton("Add Donation");
		JButton clearBtn = new JButton("Clear");
		topPanel.add(addBtn);
		topPanel.add(clearBtn);

		add(topPanel, BorderLayout.NORTH);

		// --- Center: Table ---
		String[] columns = { "Name", "Project", "Amount (₹)", "Date" };
		model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};
		table = new JTable(model);
		table.setRowHeight(25);
		JScrollPane scrollPane = new JScrollPane(table);
		add(scrollPane, BorderLayout.CENTER);

		// --- Bottom: Search + Report + Status ---
		JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
		bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		searchField = new JTextField(15);
		JButton searchBtn = new JButton("Search");
		JButton resetBtn = new JButton("Reset");
		searchPanel.add(new JLabel("Search:"));
		searchPanel.add(searchField);
		searchPanel.add(searchBtn);
		searchPanel.add(resetBtn);

		JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton reportBtn = new JButton("Generate Report");
		JButton saveBtn = new JButton("Save Data");
		actionPanel.add(reportBtn);
		actionPanel.add(saveBtn);

		bottomPanel.add(searchPanel, BorderLayout.WEST);
		bottomPanel.add(actionPanel, BorderLayout.EAST);

		statusLabel = new JLabel("Ready");
		bottomPanel.add(statusLabel, BorderLayout.SOUTH);

		add(bottomPanel, BorderLayout.SOUTH);

		// --- Event Handlers ---
		addBtn.addActionListener(e -> {
			String name = nameField.getText().trim();
			String project = projectField.getText().trim();
			String amountStr = amountField.getText().trim();
			String date = dateField.getText().trim();

			if (name.isEmpty() || project.isEmpty() || amountStr.isEmpty() || date.isEmpty()) {
				statusLabel.setText("⚠️ All fields are required!");
				return;
			}

			try {
				double amount = Double.parseDouble(amountStr);
				if (amount <= 0)
					throw new NumberFormatException();
				manager.addDonor(new Donor(name, project, amount, date));
				DataStore.save(manager.getAllDonors());
				refreshTable();
				clearFields(nameField, projectField, amountField, dateField);
				statusLabel.setText("✅ Donation added successfully!");
			} catch (NumberFormatException ex) {
				statusLabel.setText("⚠️ Amount must be a positive number!");
			}
		});

		clearBtn.addActionListener(e -> clearFields(nameField, projectField, amountField, dateField));

		searchBtn.addActionListener(e -> performSearch());
		searchField.addActionListener(e -> performSearch());

		resetBtn.addActionListener(e -> {
			searchField.setText("");
			refreshTable();
			statusLabel.setText("Showing all donors");
		});

		reportBtn.addActionListener(e -> {
			String report = manager.generateReport();
			JTextArea textArea = new JTextArea(report);
			textArea.setEditable(false);
			JScrollPane sp = new JScrollPane(textArea);
			sp.setPreferredSize(new Dimension(500, 400));
			JOptionPane.showMessageDialog(this, sp, "Foundation Report", JOptionPane.INFORMATION_MESSAGE);
		});

		saveBtn.addActionListener(e -> {
			DataStore.save(manager.getAllDonors());
			statusLabel.setText("💾 Data saved successfully!");
		});
	}

	private void performSearch() {
		String keyword = searchField.getText().trim();
		if (keyword.isEmpty()) {
			refreshTable();
			return;
		}

		var results = manager.searchByName(keyword);
		if (results.isEmpty())
			results = manager.searchByProject(keyword);

		model.setRowCount(0);
		for (Donor d : results) {
			model.addRow(new Object[] { d.getName(), d.getProject(), d.getAmount(), d.getDate() });
		}

		statusLabel.setText("🔍 Found " + results.size() + " result(s) for '" + keyword + "'");
	}

	private void refreshTable() {
		model.setRowCount(0);
		for (Donor d : manager.getAllDonors()) {
			model.addRow(new Object[] { d.getName(), d.getProject(), d.getAmount(), d.getDate() });
		}
		statusLabel.setText("📋 Total donors: " + manager.getAllDonors().size());
	}

	private void clearFields(JTextField... fields) {
		for (JTextField f : fields)
			f.setText("");
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new FoundationGUI().setVisible(true));
	}
}