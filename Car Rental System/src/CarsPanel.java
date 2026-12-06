import java.awt.EventQueue;
import java.util.Optional;

import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import java.awt.Color;
import javax.swing.border.EtchedBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import java.awt.Font;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class CarsPanel {

	public JFrame frame;
	private JTable table;
	private JTextField txtBrand;
	private JTextField txtModel;
	private JTextField txtStatus;
	private JTextField txtCost;
	private JPanel searchPanel;
	private JTextField txtId;
	private JLabel lblCarId;
	private final CarRepository carRepository = new MySQLCarRepository();

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					CarsPanel window = new CarsPanel();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public CarsPanel() {
		initialize();
		loadCars();
	}

	public void loadCars() {
		try {
			List<Car> cars = carRepository.findAll();

			String[] columns = {
					"carid", "brand", "model", "status",
					"costperday", "custid", "lastrentdate",
					"Renter's Name"
			};
			DefaultTableModel tableModel =new DefaultTableModel(columns, 0);
			for (Car car : cars) {
				tableModel.addRow(new Object[]{
						car.getId(),
						car.getBrand(),
						car.getModel(),
						car.getStatus(),
						car.getCostPerDay(),
						car.getCustomerId(),
						car.getLastRentDate(),
						car.getRenterName()
				});
			}

			table.setModel(tableModel);

		} catch (IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}
	private void searchCar() {
		try {
			int id = Integer.parseInt(txtId.getText());

			Optional<Car> result = carRepository.findById(id);

			if (result.isPresent()) {
				Car car = result.get();

				txtBrand.setText(car.getBrand());
				txtModel.setText(car.getModel());
				txtStatus.setText(car.getStatus());
				txtCost.setText(car.getCostPerDay() == null
						? "" : car.getCostPerDay().toString());
			} else {
				clearCarFields();
			}

		} catch (NumberFormatException e) {
			clearCarFields();
		} catch (IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}
	private void clearCarFields() {
		txtBrand.setText("");
		txtModel.setText("");
		txtStatus.setText("");
		txtCost.setText("");
	}
	private void saveCar() {
		try {
			Car car = new Car(
					0,
					txtBrand.getText(),
					txtModel.getText(),
					"available",
					Integer.parseInt(txtCost.getText()),
					null,
					null
			);

			carRepository.save(car);

			JOptionPane.showMessageDialog(frame, "Record Added!");

			refreshAndResetForm();

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(frame,
					"Please enter a valid cost per day.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}
	private void updateCar() {
		try {
			int id = Integer.parseInt(txtId.getText());

			Optional<Car> result = carRepository.findById(id);

			if (result.isEmpty()) {
				JOptionPane.showMessageDialog(frame, "Car not found.");
				return;
			}

			Car car = result.get();

			car.setBrand(txtBrand.getText());
			car.setModel(txtModel.getText());
			car.setCostPerDay(Integer.parseInt(txtCost.getText()));

			carRepository.update(car);

			JOptionPane.showMessageDialog(frame, "Record Updated!");

			refreshAndResetForm();

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(frame,
					"Please enter a valid car ID and cost per day.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}
	private void deleteCar() {
		try {
			int id = Integer.parseInt(txtId.getText());

			if (carRepository.findById(id).isEmpty()) {
				JOptionPane.showMessageDialog(frame, "Car not found.");
				return;
			}

			carRepository.delete(id);

			JOptionPane.showMessageDialog(frame, "Record Deleted!");

			refreshAndResetForm();

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(frame,
					"Please enter a valid car ID.");
		} catch (IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}
	private void markCarAsAvailable() {
		try {
			int id = Integer.parseInt(txtId.getText());

			if (carRepository.findById(id).isEmpty()) {
				JOptionPane.showMessageDialog(frame, "Car not found.");
				return;
			}

			carRepository.markAsAvailable(id);

			JOptionPane.showMessageDialog(frame,
					"The car has been successfully marked as available!");

			refreshAndResetForm();

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(frame,
					"Please enter a valid car ID.");
		} catch (IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}
	private void refreshAndResetForm() {
		loadCars();
		clearCarFields();
		txtId.setText("");
		txtBrand.requestFocus();
	}
	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.getContentPane().setBackground(Color.DARK_GRAY);
		frame.setBounds(100, 100, 849, 549);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(10, 57, 813, 268);
		frame.getContentPane().add(scrollPane);

		table = new JTable();
		scrollPane.setViewportView(table);

		JPanel panel = new JPanel();
		panel.setBackground(Color.DARK_GRAY);
		panel.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Car Information", TitledBorder.LEADING, TitledBorder.TOP, null, Color.WHITE));
		panel.setBounds(370, 336, 453, 163);
		frame.getContentPane().add(panel);
		panel.setLayout(null);
		
		JLabel lblBrand = new JLabel("Brand");
		lblBrand.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblBrand.setForeground(Color.WHITE);
		lblBrand.setBounds(10, 29, 47, 14);
		panel.add(lblBrand);
		
		txtBrand = new JTextField();
		txtBrand.setBounds(67, 27, 126, 20);
		panel.add(txtBrand);
		txtBrand.setColumns(10);
		
		JLabel lblModel = new JLabel("Model");
		lblModel.setForeground(Color.WHITE);
		lblModel.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblModel.setBounds(10, 58, 47, 14);
		panel.add(lblModel);

		txtModel = new JTextField();
		txtModel.setColumns(10);
		txtModel.setBounds(67, 56, 126, 20);
		panel.add(txtModel);

		JLabel lblStatus = new JLabel("Status");
		lblStatus.setForeground(Color.WHITE);
		lblStatus.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblStatus.setBounds(252, 54, 47, 14);
		panel.add(lblStatus);

		txtStatus = new JTextField();
		txtStatus.setEditable(false);
		txtStatus.setColumns(10);
		txtStatus.setBounds(309, 52, 126, 20);
		panel.add(txtStatus);
		
		JLabel lblCostPerDay = new JLabel("Cost Per Day");
		lblCostPerDay.setForeground(Color.WHITE);
		lblCostPerDay.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblCostPerDay.setBounds(211, 31, 85, 14);
		panel.add(lblCostPerDay);
		
		txtCost = new JTextField();
		txtCost.setColumns(10);
		txtCost.setBounds(309, 27, 126, 20);
		panel.add(txtCost);
		
		searchPanel = new JPanel();
		searchPanel.setBorder(new TitledBorder(null, "Search", TitledBorder.LEADING, TitledBorder.TOP, null, Color.WHITE));
		searchPanel.setBackground(Color.DARK_GRAY);
		searchPanel.setBounds(10, 83, 224, 71);
		panel.add(searchPanel);
		searchPanel.setLayout(null);
		
		txtId = new JTextField();
		txtId.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				searchCar();
			}
		});

		txtId.setColumns(10);
		txtId.setBounds(67, 29, 126, 20);
		searchPanel.add(txtId);
		
		lblCarId = new JLabel("Car ID");
		lblCarId.setForeground(Color.WHITE);
		lblCarId.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblCarId.setBounds(10, 31, 47, 14);
		searchPanel.add(lblCarId);
		
		JButton btnSave = new JButton("Save");
		btnSave.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				saveCar();
			}
		});


		btnSave.setBackground(new Color(30, 144, 255));
		btnSave.setForeground(Color.WHITE);
		btnSave.setBounds(244, 92, 89, 23);
		panel.add(btnSave);
		
		JButton btnUpdate = new JButton("Update");
		btnUpdate.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				updateCar();
			}
		});
		btnUpdate.setForeground(Color.WHITE);
		btnUpdate.setBackground(new Color(30, 144, 255));
		btnUpdate.setBounds(244, 126, 89, 23);
		panel.add(btnUpdate);
		
		JButton btnDelete = new JButton("Delete");
		btnDelete.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				deleteCar();
			}
		});

		btnDelete.setForeground(Color.BLACK);
		btnDelete.setBackground(Color.WHITE);
		btnDelete.setBounds(343, 92, 89, 23);
		panel.add(btnDelete);
		
		JButton btnBack = new JButton("Back");
		btnBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				dashboard dashb = new dashboard();
				
				dashb.frame.setVisible(true);
				frame.dispose();
				
			}
		});
		btnBack.setForeground(Color.BLACK);
		btnBack.setBackground(Color.WHITE);
		btnBack.setBounds(10, 476, 89, 23);
		frame.getContentPane().add(btnBack);
		
		JLabel lblManageCars = new JLabel("Manage Cars");
		lblManageCars.setForeground(Color.WHITE);
		lblManageCars.setFont(new Font("Tahoma", Font.PLAIN, 20));
		lblManageCars.setBackground(Color.BLACK);
		lblManageCars.setBounds(354, 23, 132, 23);
		frame.getContentPane().add(lblManageCars);
		
		JButton btnNewButton = new JButton("Mark As Available");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				markCarAsAvailable();
			}
		});
		btnNewButton.setForeground(new Color(255, 255, 255));
		btnNewButton.setBackground(new Color(30, 144, 255));
		btnNewButton.setBounds(194, 476, 166, 23);
		frame.getContentPane().add(btnNewButton);
	}
}
