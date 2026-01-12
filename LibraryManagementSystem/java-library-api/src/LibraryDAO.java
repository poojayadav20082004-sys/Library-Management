import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibraryDAO {

    // ADD BOOK
    public static void addBook(String jsonData) throws Exception {
        String sql = "INSERT INTO library(data) VALUES (?::jsonb)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, jsonData);
            ps.executeUpdate();
        }
    }

    // GET ALL BOOKS
    public static List<String> getAllBooks() throws Exception {
        List<String> books = new ArrayList<>();
        String sql = "SELECT jsonb_build_object('id', id, 'data', data) FROM library";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                books.add(rs.getString(1));
            }
        }
        return books;
    }

    // UPDATE BOOK
    public static void updateBook(int id, String jsonData) throws Exception {
        String sql = "UPDATE library SET data=?::jsonb WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, jsonData);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    // DELETE BOOK
    public static void deleteBook(int id) throws Exception {
        String sql = "DELETE FROM library WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
