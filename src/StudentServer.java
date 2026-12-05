

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.io.InputStream;

public class StudentServer {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        server.createContext("/students", exchange -> {
            System.out.println("Student API received a request!");

            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin", "*"
            );
            exchange.getResponseHeaders().set(
    "Access-Control-Allow-Methods",
    "GET, POST, PUT, DELETE, OPTIONS"
);
            exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type"
            );

            if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

if (exchange.getRequestMethod().equals("GET")) {

    StringBuilder json = new StringBuilder("[");
    boolean first = true;

    String sql = "SELECT rollno, name, age, department, email, phone FROM students";

    try (
        Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/student_db",
            "root",
            "Swathi2007"
        );
        PreparedStatement ps = con.prepareStatement(sql);
        java.sql.ResultSet rs = ps.executeQuery()
    ) {

        while (rs.next()) {

            if (!first) {
                json.append(",");
            }

            json.append("{")
                .append("\"rollNo\":").append(rs.getInt("rollno")).append(",")
                .append("\"name\":\"").append(escapeJson(rs.getString("name"))).append("\",")
                .append("\"age\":").append(rs.getInt("age")).append(",")
                .append("\"department\":\"").append(escapeJson(rs.getString("department"))).append("\",")
                .append("\"email\":\"").append(escapeJson(rs.getString("email"))).append("\",")
                .append("\"phone\":\"").append(escapeJson(rs.getString("phone"))).append("\"")
                .append("}");

            first = false;
        }

        json.append("]");

        byte[] result = json.toString().getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, result.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(result);
        }

    } catch (Exception e) {

        e.printStackTrace();

        byte[] error = "Database retrieval failed".getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(500, error.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(error);
        }
    }

    return;
}

if (exchange.getRequestMethod().equals("DELETE")) {

    String query = exchange.getRequestURI().getQuery();
    String rollNo = null;

    if (query != null && query.startsWith("rollNo=")) {
        rollNo = query.substring("rollNo=".length());
    }

    if (rollNo == null || !rollNo.matches("\\d+")) {
        String message = "Invalid roll number";
        byte[] result = message.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(400, result.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(result);
        }
        return;
    }

    String sql = "DELETE FROM students WHERE rollno = ?";

    try (
        Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/student_db",
            "root",
            "Swathi2007"
        );
        PreparedStatement ps = con.prepareStatement(sql)
    ) {
        ps.setInt(1, Integer.parseInt(rollNo));

        int deleted = ps.executeUpdate();

        String message = deleted == 1
            ? "Student deleted successfully!"
            : "Student not found";

        byte[] result = message.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(
            deleted == 1 ? 200 : 404,
            result.length
        );

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(result);
        }

    } catch (Exception e) {
        e.printStackTrace();

        byte[] result = "Database deletion failed"
            .getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(500, result.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(result);
        }
    }

    return;
}

if (exchange.getRequestMethod().equals("PUT")) {

    try {
        InputStream input = exchange.getRequestBody();

        String body = new String(
            input.readAllBytes(),
            StandardCharsets.UTF_8
        );

        String[] values = body.split("&", -1);
        String[] data = new String[6];

        for (String value : values) {
            String[] pair = value.split("=", 2);

            if (pair.length == 2) {
                int index = Integer.parseInt(pair[0]);

                if (index >= 0 && index < 6) {
                    data[index] = java.net.URLDecoder.decode(
                        pair[1], StandardCharsets.UTF_8
                    );
                }
            }
        }

        String sql = "UPDATE students SET name=?, age=?, "
                   + "department=?, email=?, phone=? "
                   + "WHERE rollno=?";

        try (
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/student_db",
                "root",
                "Swathi_2007"
            );
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, data[1]);
            ps.setInt(2, Integer.parseInt(data[2]));
            ps.setString(3, data[3]);
            ps.setString(4, data[4]);
            ps.setString(5, data[5]);
            ps.setInt(6, Integer.parseInt(data[0]));

            int updated = ps.executeUpdate();

            String message = updated == 1
                ? "Student updated successfully!"
                : "Student not found!";

            byte[] result = message.getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(
                updated == 1 ? 200 : 404,
                result.length
            );

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(result);
            }
        }

    } catch (Exception e) {
        e.printStackTrace();

        byte[] result = "Student update failed"
            .getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(500, result.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(result);
        }
    }

    return;
}



            if (!exchange.getRequestMethod().equals("POST")) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            String response;

            try {
                InputStream input = exchange.getRequestBody();
                String body = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
                );

                String[] values = body.split("&", -1);

                String[] data = new String[6];

                for (String value : values) {
                    String[] pair = value.split("=", 2);
                    if (pair.length == 2) {
                        int index = Integer.parseInt(pair[0]);
                        if (index >= 0 && index < 6) {
                            data[index] = java.net.URLDecoder.decode(
                                pair[1], StandardCharsets.UTF_8
                            );
                        }
                    }
                }

                String url = "jdbc:mysql://localhost:3306/student_db";
                String user = "root";
                String password = "Swathi2007";

                String sql = "INSERT INTO students "
                    + "(rollno, name, age, department, email, phone) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

                try (Connection con = DriverManager.getConnection(
                        url, user, password);
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, Integer.parseInt(data[0]));
                    ps.setString(2, data[1]);
                    ps.setInt(3, Integer.parseInt(data[2]));
                    ps.setString(4, data[3]);
                    ps.setString(5, data[4]);
                    ps.setString(6, data[5]);

                    ps.executeUpdate();
                    System.out.println("Rows inserted: " + ps.getUpdateCount());
                }

                response = "Student added successfully!";

                exchange.sendResponseHeaders(200,
                    response.getBytes(StandardCharsets.UTF_8).length);

            } catch (Exception e) {
                e.printStackTrace();
                response = "Error: " + e.getMessage();

                exchange.sendResponseHeaders(400,
                    response.getBytes(StandardCharsets.UTF_8).length);
            }

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes(StandardCharsets.UTF_8));
            }
        });

        server.start();

        System.out.println("Student Server running at port 8080");
    }

private static String escapeJson(String value) {
    if (value == null) return "";

    return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
}
}