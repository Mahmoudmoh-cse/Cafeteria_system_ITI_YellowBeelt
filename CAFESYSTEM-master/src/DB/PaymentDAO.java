package DB;

import Core.Payment;
import Enums.PaymentMethod;
import Enums.Currency;
import Values.Money;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

public class PaymentDAO {
    private static final Logger logger = Logger.getLogger(PaymentDAO.class.getName());
    private final Connection conn;

    public PaymentDAO() {
        DBconnection db = new DBconnection();
        this.conn = db.getConnection();
    }

    public PaymentDAO(Connection connection) {
        this.conn = connection;
    }

    public void save(Payment payment) {
        String sql = "INSERT INTO payments (orderId, amount, currency, success, txId) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getOrderId());
            ps.setDouble(2, payment.getAmount().getAmount().doubleValue());
            ps.setString(3, payment.getAmount().getCurrency().name());
            ps.setBoolean(4, payment.isSuccessful());
            ps.setString(5, payment.getTransactionId());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    payment.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error saving payment", e);
            throw new RuntimeException("Failed to save payment", e);
        }
    }

}
