package org.example;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/employees")
public class EmployeeServlet extends HttpServlet {

    // --- H2 Database Settings ---
    // 'mem:employeedb' means an in-memory database named 'employeedb'
    // 'DB_CLOSE_DELAY=-1' keeps the DB alive as long as the app is running
    private static final String DB_URL = "jdbc:h2:mem:employeedb;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa"; // Default H2 user
    private static final String DB_PASS = "";   // Default H2 password (empty)

    /**
     * This method runs ONCE when the servlet is first loaded.
     * We use it to create our database and tables in memory.
     */
    @Override
    public void init() throws ServletException {
        try {
            // 1. Load the H2 JDBC Driver
            Class.forName("org.h2.Driver");

            // 2. Connect to the in-memory database
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 Statement stmt = conn.createStatement()) {

                // 3. Create the Employee table
                String createSql = "CREATE TABLE Employee (" +
                        " EmpID INT PRIMARY KEY," +
                        " Name VARCHAR(100)," +
                        " Salary DOUBLE" +
                        ")";
                stmt.execute(createSql);

                // 4. Insert sample data
                stmt.execute("INSERT INTO Employee (EmpID, Name, Salary) VALUES (101, 'Alice Smith', 70000)");
                stmt.execute("INSERT INTO Employee (EmpID, Name, Salary) VALUES (102, 'Bob Johnson', 85000)");
                stmt.execute("INSERT INTO Employee (EmpID, Name, Salary) VALUES (103, 'Charlie Brown', 60000)");

            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new ServletException("Failed to initialize database", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String empIdStr = request.getParameter("empId");

        out.println("<html><head><title>Employee Records (H2)</title>");
        out.println("<style> body { font-family: sans-serif; } table { border-collapse: collapse; } th, td { border: 1px solid #ddd; padding: 8px; } th { background-color: #f2f2f2; } </style>");
        out.println("</head><body>");
        out.println("<h2>Employee Database (H2 In-Memory)</h2>");

        // 1. Display the Search Form
        out.println("<form action='employees' method='get'>");
        out.println("Enter Employee ID: <input type='text' name='empId' placeholder='e.g., 101'>");
        out.println("<input type='submit' value='Search'>");
        out.println("</form>");
        out.println("<a href='employees'>Show All Employees</a>");
        out.println("<hr>");

        String sql;

        // Use try-with-resources to automatically close the connection
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            // 2. Check if we are searching or showing all
            if (empIdStr != null && !empIdStr.isEmpty()) {
                // --- SEARCH for one employee ---
                sql = "SELECT * FROM Employee WHERE EmpID = ?";

                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, Integer.parseInt(empIdStr));
                    try (ResultSet rs = pstmt.executeQuery()) {
                        printEmployeeTable(out, rs);
                    }
                } catch (NumberFormatException e) {
                    out.println("<p style='color:red;'>Error: Invalid Employee ID. Please enter a number.</p>");
                }

            } else {
                // --- SHOW ALL employees ---
                sql = "SELECT * FROM Employee";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    printEmployeeTable(out, rs);
                }
            }

        } catch (SQLException e) {
            throw new ServletException("Database access error", e);
        }

        out.println("</body></html>");
    }

    /**
     * Helper method to print the ResultSet as an HTML table.
     */
    private void printEmployeeTable(PrintWriter out, ResultSet rs) throws SQLException {
        out.println("<table>");
        out.println("<tr><th>Employee ID</th><th>Name</th><th>Salary</th></tr>");

        boolean found = false;
        while (rs.next()) {
            found = true;
            int id = rs.getInt("EmpID");
            String name = rs.getString("Name");
            double salary = rs.getDouble("Salary");
            out.println("<tr><td>" + id + "</td><td>" + name + "</td><td>" + salary + "</td></tr>");
        }
        out.println("</table>");

        if (!found) {
            out.println("<p>No employees found.</p>");
        }
    }
}