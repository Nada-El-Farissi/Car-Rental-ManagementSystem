import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RentPanel {

	public JFrame frame;

	private JTextField txtCarId;
	private JTextField txtCustId;
	private JTable customerTable;
	private JTable carTable;

	private final CustomerRepository customerRepository =
			new MySQLCustomerRepository();

	private final CarRepository carRepository =
			new MySQLCarRepository();

	private final RentalService rentalService =
			new RentalService(carRepository, customerRepository);

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			RentPanel window = new RentPanel();
			window.frame.setVisible(true);
		});
	}

	public RentPanel() {
		initialize();
		loadCustomers();
		loadAvailableCars();
	}

	private void loadCustomers() {
		try {
			String[] columns = {
					"custid", "name", "contact", "address"
			};

			DefaultTableModel model =
					new DefaultTableModel(columns, 0);

			for (Customer customer : customerRepository.findAll()) {
				model.addRow(new Object[]{
						customer.getId(),
						customer.getName(),
						customer.getContact(),
						customer.getAddress()
				});
			}

			customerTable.setModel(model);

		} catch (IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}

	private void loadAvailableCars() {
		try {
			String[] columns = {
					"Car ID", "Brand", "Model",
					"Status", "Cost Per Day"
			};

			DefaultTableModel model =
					new DefaultTableModel(columns, 0);

			for (Car car : carRepository.findAvailableCars()) {
				model.addRow(new Object[]{
						car.getId(),
						car.getBrand(),
						car.getModel(),
						car.getStatus(),
						car.getCostPerDay()
				});
			}

			carTable.setModel(model);

		} catch (IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}

	private void bookCar() {
		try {
			int carId = Integer.parseInt(txtCarId.getText());
			int customerId = Integer.parseInt(txtCustId.getText());

			rentalService.bookCar(carId, customerId);

			JOptionPane.showMessageDialog(
					frame, "Successfully Booked!");

			loadCustomers();
			loadAvailableCars();

			txtCarId.setText("");
			txtCustId.setText("");

		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(
					frame, "Please enter valid IDs.");

		} catch (IllegalArgumentException | IllegalStateException e) {
			JOptionPane.showMessageDialog(frame, e.getMessage());
		}
	}

	private void initialize() {
		frame = new JFrame("Rent A Car");
		frame.getContentPane().setBackground(Color.DARK_GRAY);
		frame.setBounds(100, 100, 828, 527);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);

		initializeTables();
		initializeBookingForm();
		initializeBackButton();
	}

	private void initializeTables() {
		customerTable = new JTable();
		JScrollPane customerScrollPane =
				new JScrollPane(customerTable);

		customerScrollPane.setBounds(10, 48, 365, 215);
		frame.getContentPane().add(customerScrollPane);

		carTable = new JTable();
		JScrollPane carScrollPane =
				new JScrollPane(carTable);

		carScrollPane.setBounds(405, 48, 397, 215);
		frame.getContentPane().add(carScrollPane);

		JLabel lblCustomers = new JLabel("Registered Customers");
		lblCustomers.setForeground(Color.WHITE);
		lblCustomers.setBounds(110, 28, 180, 14);
		frame.getContentPane().add(lblCustomers);

		JLabel lblAvailableCars = new JLabel("Available Cars");
		lblAvailableCars.setForeground(Color.WHITE);
		lblAvailableCars.setBounds(550, 28, 140, 14);
		frame.getContentPane().add(lblAvailableCars);
	}

	private void initializeBookingForm() {
		JPanel panel = new JPanel();

		panel.setBorder(new TitledBorder(
				null, "Rent A Car",
				TitledBorder.LEADING, TitledBorder.TOP,
				null, Color.WHITE));

		panel.setBackground(Color.DARK_GRAY);
		panel.setBounds(282, 288, 240, 156);
		panel.setLayout(null);

		frame.getContentPane().add(panel);

		JLabel lblCarId = new JLabel("Car ID");
		lblCarId.setForeground(Color.WHITE);
		lblCarId.setBounds(10, 32, 90, 20);
		panel.add(lblCarId);

		txtCarId = new JTextField();
		txtCarId.setBounds(110, 30, 110, 20);
		panel.add(txtCarId);

		JLabel lblCustomerId = new JLabel("Customer ID");
		lblCustomerId.setForeground(Color.WHITE);
		lblCustomerId.setBounds(10, 74, 95, 20);
		panel.add(lblCustomerId);

		txtCustId = new JTextField();
		txtCustId.setBounds(110, 72, 110, 20);
		panel.add(txtCustId);

		JButton btnBook = new JButton("Book now");
		btnBook.setForeground(Color.BLACK);
		btnBook.setBounds(65, 122, 110, 23);
		btnBook.addActionListener(e -> bookCar());
		panel.add(btnBook);
	}

	private void initializeBackButton() {
		JButton btnBack = new JButton("Back");
		btnBack.setForeground(Color.BLACK);
		btnBack.setBounds(10, 454, 89, 23);

		btnBack.addActionListener(e -> {
			dashboard window = new dashboard();
			window.frame.setVisible(true);
			frame.dispose();
		});

		frame.getContentPane().add(btnBack);
	}
}