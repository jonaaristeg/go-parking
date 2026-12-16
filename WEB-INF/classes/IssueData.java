import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class IssueData {

    int Id_issue;
    int Id_user;
    int Id_parking;
    String Subject;
    String Description;
    String Report_Date;
    boolean Resolved;

    public IssueData(int Id_issue, int Id_user, int Id_parking, String Subject,
                     String Description, String Report_Date, boolean Resolved) {
        this.Id_issue = Id_issue;
        this.Id_user = Id_user;
        this.Id_parking = Id_parking;
        this.Subject = Subject;
        this.Description = Description;
        this.Report_Date = Report_Date;
        this.Resolved = Resolved;
    }

    public static Vector<IssueData> getIssuesByParking(Connection connection, String idParking, String sortOrder) {
        Vector<IssueData> vec = new Vector<IssueData>();

        String sql = "SELECT Id_issue, Id_user, Id_parking, Subject, Description, Report_Date, Resolved "
                   + "FROM Issues "
                   + "WHERE Id_parking = ? AND Resolved = false ";

        if ("oldest".equals(sortOrder)) {
            sql += "ORDER BY Report_Date ASC";
        } else {
            sql += "ORDER BY Report_Date DESC";
        }

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(idParking));

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                IssueData issue = new IssueData(
                    rs.getInt("Id_issue"),
                    rs.getInt("Id_user"),
                    rs.getInt("Id_parking"),
                    rs.getString("Subject"),
                    rs.getString("Description"),
                    rs.getString("Report_Date"),
                    rs.getBoolean("Resolved")
                );
                vec.addElement(issue);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return vec;
    }

    public static void resolveIssue(Connection connection, String idIssue) {
        String sql = "UPDATE Issues SET Resolved = true WHERE Id_issue = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(idIssue));
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}