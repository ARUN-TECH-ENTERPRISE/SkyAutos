package dbms;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.regex.Pattern;

// ================= LOGIN PAGE =================
class LoginPage {

    static final String DB_URL = "jdbc:mysql://localhost:3306/SkyAutos";
    static final String USER = "root";
    static final String PASS = "dbms";

    JFrame frame;

    public LoginPage() {

        frame = new JFrame("Login - SkyAutos");
        frame.setSize(400, 300);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new GridBagLayout());

        JLabel title = new JLabel("Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");

        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);

        JButton loginBtn = new JButton("Login");

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10,10,10,10);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        frame.add(title, g);

        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 1;
        frame.add(userLabel, g);

        g.gridx = 1;
        frame.add(userField, g);

        g.gridx = 0; g.gridy = 2;
        frame.add(passLabel, g);

        g.gridx = 1;
        frame.add(passField, g);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        frame.add(loginBtn, g);

        // ===== LOGIN ACTION =====
        loginBtn.addActionListener(e -> {

            String username = userField.getText();
            String password = new String(passField.getPassword());

            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement ps = c.prepareStatement(
                         "SELECT * FROM login WHERE username=? AND password=?")) {

                ps.setString(1, username);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(frame, "Login Success");

                    frame.dispose(); // close login
                    new AutomobileGUI(); // open your old GUI

                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid Login");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}

// ================= AUTOMOBILE GUI =================
public class AutomobileGUI {

    static final String DB_URL = "jdbc:mysql://localhost:3306/SkyAutos";
    static final String USER = "root";
    static final String PASS = "dbms";

    JFrame frame;

    // ===== COMMON DB =====
    void runQuery(String sql, Object[] data, JButton loadBtn) {
        try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < data.length; i++) {
                ps.setObject(i + 1, data[i]);
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Success");
            loadBtn.doClick();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    // ===== SEARCH =====
    void addSearch(JTable table, DefaultTableModel model, JPanel panel) {

        JTextField search = new JTextField(20);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }

            void filter() {
                String text = search.getText();
                if (text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
                }
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setBackground(Color.WHITE);
        top.add(new JLabel("Search: "));
        top.add(search);

        panel.add(top, BorderLayout.NORTH);
    }

    // ===== STYLE =====
    void styleButton(JButton b) {
        b.setBackground(new Color(52,152,219));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    JTable styledTable(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(25);
        t.getTableHeader().setBackground(new Color(44,62,80));
        t.getTableHeader().setForeground(Color.WHITE);
        return t;
    }

    // ===== CONSTRUCTOR =====
    public AutomobileGUI() {

        frame = new JFrame("SkyAutos");
        frame.setSize(1000,550);
        frame.setLocationRelativeTo(null);

        JLabel title = new JLabel("SkyAutos", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41,128,185));
        header.add(title);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Customer", customerPanel());
        tabs.add("Vehicle", vehiclePanel());
        tabs.add("Service", servicePanel());

        frame.add(header, BorderLayout.NORTH);
        frame.add(tabs);

        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // ===== CUSTOMER =====
    JPanel customerPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"cus_id","Name","Phone","Place","Vehicle Count"},0);

        JTable table = styledTable(model);
        addSearch(table, model, panel);

        JPanel btn = new JPanel();

        JButton load=new JButton("Load");
        JButton add=new JButton("Add");
        JButton del=new JButton("Delete");
        JButton upd=new JButton("Update");

        styleButton(load);styleButton(add);
        styleButton(del);styleButton(upd);

        btn.add(load);btn.add(add);btn.add(del);btn.add(upd);

        load.addActionListener(e->{
            model.setRowCount(0);
            try(Connection c=DriverManager.getConnection(DB_URL,USER,PASS);
                Statement s=c.createStatement()){

                ResultSet rs=s.executeQuery("SELECT * FROM customer");
                while(rs.next()){
                    model.addRow(new Object[]{
                            rs.getString("customer_id"),
                            rs.getString("name"),
                            rs.getString("phone_no"),
                            rs.getString("place"),
                            rs.getInt("vehicle_buy")
                    });
                }
            }catch(Exception ex){ex.printStackTrace();}
        });

        add.addActionListener(e->{
            runQuery("INSERT INTO customer VALUES(?,?,?,?,?)",
                    new Object[]{
                            JOptionPane.showInputDialog("Customer ID"),
                            JOptionPane.showInputDialog("Name"),
                            JOptionPane.showInputDialog("Phone"),
                            JOptionPane.showInputDialog("Place"),
                            Integer.parseInt(JOptionPane.showInputDialog("Vehicle Count"))
                    },load);
        });

        del.addActionListener(e->{
            int v = table.getSelectedRow();
            if(v==-1) return;
            int r = table.convertRowIndexToModel(v);

            runQuery("DELETE FROM customer WHERE customer_id=?",
                    new Object[]{model.getValueAt(r,0)},load);
        });

        upd.addActionListener(e->{
            int v = table.getSelectedRow();
            if(v==-1) return;
            int r = table.convertRowIndexToModel(v);

            String id=model.getValueAt(r,0).toString();

            JTextField name=new JTextField(model.getValueAt(r,1).toString());
            JTextField phone=new JTextField(model.getValueAt(r,2).toString());
            JTextField place=new JTextField(model.getValueAt(r,3).toString());
            JTextField count=new JTextField(model.getValueAt(r,4).toString());

            JPanel f=new JPanel(new GridLayout(4,2));
            f.add(new JLabel("Name"));f.add(name);
            f.add(new JLabel("Phone"));f.add(phone);
            f.add(new JLabel("Place"));f.add(place);
            f.add(new JLabel("Vehicle Count"));f.add(count);

            if(JOptionPane.showConfirmDialog(null,f)==0){
                runQuery("UPDATE customer SET name=?,phone_no=?,place=?,vehicle_buy=? WHERE customer_id=?",
                        new Object[]{name.getText(),phone.getText(),place.getText(),
                                Integer.parseInt(count.getText()),id},load);
            }
        });

        panel.add(new JScrollPane(table));
        panel.add(btn,BorderLayout.SOUTH);
        return panel;
    }

    // ===== VEHICLE =====
    JPanel vehiclePanel() {

        JPanel panel=new JPanel(new BorderLayout());
        DefaultTableModel model=new DefaultTableModel(
                new String[]{"veh_id","cus_id","Type","Company","Name","Price"},0);

        JTable table=styledTable(model);
        addSearch(table,model,panel);

        JPanel btn=new JPanel();

        JButton load=new JButton("Load");
        JButton add=new JButton("Add");
        JButton del=new JButton("Delete");
        JButton upd=new JButton("Update");

        styleButton(load);styleButton(add);
        styleButton(del);styleButton(upd);

        btn.add(load);btn.add(add);btn.add(del);btn.add(upd);

        load.addActionListener(e->{
            model.setRowCount(0);
            try(Connection c=DriverManager.getConnection(DB_URL,USER,PASS);
                Statement s=c.createStatement()){

                ResultSet rs=s.executeQuery("SELECT * FROM vehicle");
                while(rs.next()){
                    model.addRow(new Object[]{
                            rs.getInt("vehicle_id"),
                            rs.getString("customer_id"),
                            rs.getString("vehicle_type"),
                            rs.getString("company_name"),
                            rs.getString("vehicle_name"),
                            rs.getInt("price")
                    });
                }
            }catch(Exception ex){ex.printStackTrace();}
        });

        add.addActionListener(e->{
            runQuery("INSERT INTO vehicle(customer_id,vehicle_type,company_name,vehicle_name,price) VALUES(?,?,?,?,?)",
                    new Object[]{
                            JOptionPane.showInputDialog("Customer ID"),
                            JOptionPane.showInputDialog("Type"),
                            JOptionPane.showInputDialog("Company"),
                            JOptionPane.showInputDialog("Vehicle Name"),
                            Integer.parseInt(JOptionPane.showInputDialog("Price"))
                    },load);
        });

        del.addActionListener(e->{
            int v = table.getSelectedRow();
            if(v==-1) return;
            int r = table.convertRowIndexToModel(v);

            runQuery("DELETE FROM vehicle WHERE vehicle_id=?",
                    new Object[]{model.getValueAt(r,0)},load);
        });

        upd.addActionListener(e->{
            int v = table.getSelectedRow();
            if(v==-1) return;
            int r = table.convertRowIndexToModel(v);

            int id=Integer.parseInt(model.getValueAt(r,0).toString());

            JTextField type=new JTextField(model.getValueAt(r,2).toString());
            JTextField comp=new JTextField(model.getValueAt(r,3).toString());
            JTextField name=new JTextField(model.getValueAt(r,4).toString());
            JTextField price=new JTextField(model.getValueAt(r,5).toString());

            JPanel f=new JPanel(new GridLayout(4,2));
            f.add(new JLabel("Type"));f.add(type);
            f.add(new JLabel("Company"));f.add(comp);
            f.add(new JLabel("Name"));f.add(name);
            f.add(new JLabel("Price"));f.add(price);

            if(JOptionPane.showConfirmDialog(null,f)==0){
                runQuery("UPDATE vehicle SET vehicle_type=?,company_name=?,vehicle_name=?,price=? WHERE vehicle_id=?",
                        new Object[]{type.getText(),comp.getText(),name.getText(),
                                Integer.parseInt(price.getText()),id},load);
            }
        });

        panel.add(new JScrollPane(table));
        panel.add(btn,BorderLayout.SOUTH);
        return panel;
    }

    // ===== SERVICE =====
    JPanel servicePanel() {

        JPanel panel=new JPanel(new BorderLayout());
        DefaultTableModel model=new DefaultTableModel(
                new String[]{"ser_id","veh_id","Date","Count"},0);

        JTable table=styledTable(model);
        addSearch(table,model,panel);

        JPanel btn=new JPanel();

        JButton load=new JButton("Load");
        JButton add=new JButton("Add");
        JButton del=new JButton("Delete");
        JButton upd=new JButton("Update");

        styleButton(load);styleButton(add);
        styleButton(del);styleButton(upd);

        btn.add(load);btn.add(add);btn.add(del);btn.add(upd);

        load.addActionListener(e->{
            model.setRowCount(0);
            try(Connection c=DriverManager.getConnection(DB_URL,USER,PASS);
                Statement s=c.createStatement()){

                ResultSet rs=s.executeQuery("SELECT * FROM service");
                while(rs.next()){
                    model.addRow(new Object[]{
                            rs.getInt("service_id"),
                            rs.getInt("vehicle_id"),
                            rs.getDate("service_date"),
                            rs.getInt("service_count")
                    });
                }
            }catch(Exception ex){ex.printStackTrace();}
        });

        add.addActionListener(e->{
            runQuery("INSERT INTO service(vehicle_id,service_date,service_count) VALUES(?,?,?)",
                    new Object[]{
                            Integer.parseInt(JOptionPane.showInputDialog("Vehicle ID")),
                            JOptionPane.showInputDialog("Date"),
                            Integer.parseInt(JOptionPane.showInputDialog("Count"))
                    },load);
        });

        del.addActionListener(e->{
            int v = table.getSelectedRow();
            if(v==-1) return;
            int r = table.convertRowIndexToModel(v);

            runQuery("DELETE FROM service WHERE service_id=?",
                    new Object[]{model.getValueAt(r,0)},load);
        });

        upd.addActionListener(e->{
            int v = table.getSelectedRow();
            if(v==-1) return;
            int r = table.convertRowIndexToModel(v);

            int id=Integer.parseInt(model.getValueAt(r,0).toString());

            JTextField date=new JTextField(model.getValueAt(r,2).toString());
            JTextField count=new JTextField(model.getValueAt(r,3).toString());

            JPanel f=new JPanel(new GridLayout(2,2));
            f.add(new JLabel("Date"));f.add(date);
            f.add(new JLabel("Count"));f.add(count);

            if(JOptionPane.showConfirmDialog(null,f)==0){
                runQuery("UPDATE service SET service_date=?,service_count=? WHERE service_id=?",
                        new Object[]{date.getText(),
                                Integer.parseInt(count.getText()),id},load);
            }
        });

        panel.add(new JScrollPane(table));
        panel.add(btn,BorderLayout.SOUTH);
        return panel;
    }

    // ===== MAIN =====
    public static void main(String[] args) {
        new LoginPage(); // start with login page
    }
}