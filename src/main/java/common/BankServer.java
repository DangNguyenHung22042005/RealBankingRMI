package common;

import database.DatabaseConnector;

import javax.swing.*;
import java.awt.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BankServer {
    private List<Integer> accountNumbers;
    private List<AccountImp> accountImps;
    private Registry registry;

    public BankServer() {
        System.out.println("Đang khởi động BankServer (kết nối CSDL)...");
        try {
            accountNumbers = getAccountNumbersFromDB();
        } catch (SQLException e) {
            System.err.println("Không thể lấy danh sách tài khoản từ CSDL. Server tắt.");
            e.printStackTrace();
            return;
        }

        try {
            registry = LocateRegistry.createRegistry(2204);
            System.out.println("Đã tạo RMI Registry trên cổng 2204.");
        } catch (RemoteException e1) {
            System.out.println("Không thể tạo RMI Registry: " + e1.getMessage());
            return;
        }

        try {
            NotificationServiceImp notificationService = new NotificationServiceImp();

            registry.rebind("notification", notificationService);
            AccountImp.setNotificationService(notificationService);
        } catch (Exception ex) {
            System.out.println("Lỗi khi đăng ký 'notification': " + ex.getMessage());
            ex.printStackTrace();
            return;
        }

        try {
            AccountListImp list = new AccountListImp();
            registry.rebind("accounts", list);
            System.out.println("Đã đăng ký 'accounts' (danh sách tài khoản).");
        } catch (Exception ex) {
            System.out.println("Lỗi khi đăng ký 'accounts': " + ex.getMessage());
            ex.printStackTrace();
            return;
        }

        int boundCount = 0;
        for (int accNum : accountNumbers) {
            try {
                AccountImp account = new AccountImp(accNum);
                registry.rebind("act" + accNum, account);
                accountImps.add(account);
                boundCount++;
            } catch (Exception e) {
                System.err.println("Lỗi khi tạo hoặc đăng ký tài khoản " + accNum);
                e.printStackTrace();
            }
        }

        System.out.println("==================================================");
        System.out.println("ĐÃ ĐĂNG KÝ THÀNH CÔNG " + boundCount + " TÀI KHOẢN.");
        System.out.println("BankServer đã sẵn sàng!");
        System.out.println("==================================================");

        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
    }

    private List<Integer> getAccountNumbersFromDB() throws SQLException {
        List<Integer> numbers = new ArrayList<>();
        String sql = "SELECT account_number FROM Account";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                numbers.add(rs.getInt("account_number"));
            }
        }
        return numbers;
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("BankServer Control");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 150);
        frame.setLocationRelativeTo(null); // Căn giữa màn hình
        frame.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 30));

        JButton actionButton = new JButton("Thực hiện kết nối");
        actionButton.setPreferredSize(new Dimension(200, 50));
        actionButton.setFont(new Font("Arial", Font.BOLD, 14));
        actionButton.addActionListener(e -> {
            try {
                for (AccountImp item : accountImps) {
                    item.setRegistryToCallOtherServer("192.168.1.49");
                }
            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        });

        panel.add(actionButton);
        frame.getContentPane().add(panel);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        BankServer server = new BankServer();
    }
}