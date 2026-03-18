package exercise05;


import database.ConnectDatabase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.SQLException;

public class OrderManager {
    public void placeOrder(int customerId, BigDecimal totalAmount, int productId, int quantity) {
        Connection connection = null;
        CallableStatement callableStatement = null;

        try {
            connection = ConnectDatabase.getConnection();
            if (connection != null) {
                connection.setAutoCommit(false); // Bắt đầu transaction

                callableStatement = connection.prepareCall("{call place_order(?,?,?, ?, ?)}");
                callableStatement.setInt(1, customerId);
                callableStatement.setBigDecimal(2, totalAmount);
                callableStatement.setInt(3, productId);
                callableStatement.setInt(4, quantity);
                callableStatement.registerOutParameter(5, java.sql.Types.VARCHAR);

                callableStatement.executeUpdate();
                String result = callableStatement.getString(5); // Lấy kết quả

                System.out.println(result); // In thông báo

                connection.commit(); // Cam kết transaction
            }
        } catch (Exception e) {
            if (connection != null) {
                try {
                    connection.rollback(); // Rollback nếu có lỗi
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (callableStatement != null) {
                try {
                    callableStatement.close(); // Đóng CallableStatement
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            if (connection != null) {
                try {
                    connection.close(); // Đóng kết nối
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
