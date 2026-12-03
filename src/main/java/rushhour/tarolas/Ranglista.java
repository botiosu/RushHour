package rushhour.tarolas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Ranglista {
    private Connection kapcsolodas() throws SQLException {
        Connection kapcsolat = DriverManager.getConnection("jdbc:sqlite:ranglista.db");
        try (Statement utasitas = kapcsolat.createStatement()) {
            utasitas.executeUpdate("CREATE TABLE IF NOT EXISTS jatekos (nev TEXT PRIMARY KEY, gyozelmek INTEGER NOT NULL)");
            return kapcsolat;
        } catch (SQLException hiba) {
            kapcsolat.close();
            throw hiba;
        }
    }

    public void regisztral(String nev) throws SQLException {
        try (Connection kapcsolat = kapcsolodas(); PreparedStatement utasitas = kapcsolat.prepareStatement(
                "INSERT INTO jatekos VALUES (?, 0) ON CONFLICT(nev) DO NOTHING")) {
            utasitas.setString(1, nev);
            utasitas.executeUpdate();
        }
    }

    public void rogzit(String nev) throws SQLException {
        try (Connection kapcsolat = kapcsolodas(); PreparedStatement utasitas = kapcsolat.prepareStatement(
                "INSERT INTO jatekos VALUES (?, 1) ON CONFLICT(nev) DO UPDATE SET gyozelmek = gyozelmek + 1")) {
            utasitas.setString(1, nev);
            utasitas.executeUpdate();
        }
    }

    public void kiir() throws SQLException {
        try (Connection kapcsolat = kapcsolodas(); Statement utasitas = kapcsolat.createStatement();
                ResultSet eredmeny = utasitas.executeQuery("SELECT * FROM jatekos ORDER BY gyozelmek DESC, nev")) {
            System.out.println("Név | Győzelmek");
            while (eredmeny.next()) {
                System.out.println(eredmeny.getString("nev") + " | " + eredmeny.getInt("gyozelmek"));
            }
        }
    }
}
