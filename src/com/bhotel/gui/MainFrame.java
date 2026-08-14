/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.bhotel.gui;

/**
 *
 * @author DeepinRyzen
 */
import java.util.List;
import com.bhotel.model.Room;
import com.bhotel.dao.RoomDAO;
import javax.swing.table.DefaultTableModel;
import java.awt.CardLayout;
import javax.swing.JOptionPane;
import com.bhotel.model.Guest;
import com.bhotel.dao.GuestDAO;
import com.bhotel.model.Reservation;
import com.bhotel.dao.ReservationDAO;
import com.bhotel.model.Maintenance;
import com.bhotel.dao.MaintenanceDAO;
import com.bhotel.dao.DBConnection;
import com.bhotel.dao.DashboardDAO;
import com.bhotel.dao.LoginDAO;

public class MainFrame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());

    /**
     * Creates new form MainFrame
     */
    public MainFrame() {
        initComponents();

        setLocationRelativeTo(null);
        contentPanel.add(pnlDashboard, "DASHBOARD_CARD");
        loadDashboardData();
        contentPanel.add(pnlRooms, "ROOMS_CARD");
        cmbRoomType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Single", "Double", "Suite"}));
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Available", "Occupied", "Maintenance"}));
        loadRoomTable();
        txtPrice.setEditable(false);
        contentPanel.add(pnlGuest, "GUEST_CARD");
        loadGuestTable();
        contentPanel.add(pnlReservation, "RESERVATION_CARD");
        loadReservationDropdowns();
        loadReservationTable();
        contentPanel.add(pnlAvailability, "AVAILABILITY_CARD");
        cmbAvailRoomType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"All Types", "Single", "Double", "Suite"}));
        contentPanel.add(pnlMaintenance, "MAINTENANCE_CARD");
        cmbMaintType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Cleaning", "AC Repair", "Electricity"}));
        cmbMaintStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Pending", "In Progress", "Completed"}));
        loadMaintenanceTable();
        loadMaintRoomDropdown();
        cmbStaffAssigned.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Joe Lack", "Pretty Safe", "Cris Brown", "Mary James", "Sandra Mesh"}));
    }

    private void recalculateReservation() {
        try {
            java.time.LocalDate checkIn = java.time.LocalDate.parse(txtCheckIn.getText());
            java.time.LocalDate checkOut = java.time.LocalDate.parse(txtCheckOut.getText());
            long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);

            if (nights <= 0) {
                txtNights.setText("0");
                txtTotalAmount.setText("R0");
                return;
            }

            txtNights.setText(String.valueOf(nights));

            String roomSelection = (String) cmbRoom.getSelectedItem();
            if (roomSelection != null) {
                int roomNo = Integer.parseInt(roomSelection.split(" - ")[0]);
                RoomDAO roomDao = new RoomDAO();
                for (Room r : roomDao.getAllRooms()) {
                    if (r.getRoomNo() == roomNo) {
                        double total = nights * r.getPrice();
                        txtTotalAmount.setText("R" + total);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            // dates not valid yet, ignore
        }
    }

    private void loadReservationTable() {
        ReservationDAO dao = new ReservationDAO();
        DefaultTableModel model = (DefaultTableModel) tblReservations.getModel();
        model.setRowCount(0);
        for (Reservation r : dao.getAllReservations()) {
            model.addRow(new Object[]{
                r.getResId(), r.getRoomType(), r.getRoomNo(),
                r.getCheckIn(), r.getCheckOut(), r.getStatus()
            });
        }
    }

    private void loadReservationDropdowns() {
        GuestDAO guestDao = new GuestDAO();
        javax.swing.DefaultComboBoxModel<String> guestModel = new javax.swing.DefaultComboBoxModel<>();
        for (Guest g : guestDao.getAllGuests()) {
            guestModel.addElement(g.getGuestId() + " - " + g.getFullName());
        }
        cmbGuest.setModel(guestModel);

        RoomDAO roomDao = new RoomDAO();
        javax.swing.DefaultComboBoxModel<String> roomModel = new javax.swing.DefaultComboBoxModel<>();
        for (Room r : roomDao.getAllRooms()) {
            roomModel.addElement(r.getRoomNo() + " - " + r.getRoomType());
        }
        cmbRoom.setModel(roomModel);
    }

    private void loadMaintenanceTable() {
        MaintenanceDAO dao = new MaintenanceDAO();
        DefaultTableModel model = (DefaultTableModel) tblMaintenance.getModel();
        model.setRowCount(0);
        for (Maintenance m : dao.getAllMaintenance()) {
            model.addRow(new Object[]{m.getMaintId(), m.getType(), m.getDescription(), m.getReportedDate(), m.getStaffAssigned(), m.getRoomNo(), m.getStatus()});
        }
    }

    private void loadMaintRoomDropdown() {
        RoomDAO roomDao = new RoomDAO();
        javax.swing.DefaultComboBoxModel<String> roomModel = new javax.swing.DefaultComboBoxModel<>();
        for (Room r : roomDao.getAllRooms()) {
            roomModel.addElement(String.valueOf(r.getRoomNo()));
        }
        cmbMaintRoomNo.setModel(roomModel);
    }

    private void loadGuestTable() {
        GuestDAO dao = new GuestDAO();
        DefaultTableModel model = (DefaultTableModel) tblGuests.getModel();
        model.setRowCount(0);
        for (Guest g : dao.getAllGuests()) {
            model.addRow(new Object[]{g.getGuestId(), g.getFullName(), g.getPhone(), g.getEmail(), g.getAddress()});
        }
    }

    private void loadRoomTable() {
        RoomDAO dao = new RoomDAO();
        DefaultTableModel model = (DefaultTableModel) tblRooms.getModel();
        model.setRowCount(0);
        for (Room r : dao.getAllRooms()) {
            model.addRow(new Object[]{r.getRoomNo(), r.getRoomType(), "R" + r.getPrice(), r.getStatus(), r.getDescription()});
        }
    }
    private String selectedMaintId = "";
    private int selectedResId = 0;
    private int selectedRoomNo = 0;
    private int selectedGuestId = 0;

    private void loadDashboardData() {
        DashboardDAO dashDao = new DashboardDAO();

        lblTotalRoomsValue.setText(String.valueOf(dashDao.getTotalRooms()));
        lblAvailableRoomsValue.setText(String.valueOf(dashDao.getAvailableRooms()));
        lblReservationsValue.setText(String.valueOf(dashDao.getTotalReservations()));
        lblRevenueValue.setText("R" + dashDao.getTotalRevenue());

        ReservationDAO resDao = new ReservationDAO();
        DefaultTableModel model = (DefaultTableModel) tblRecentReservations.getModel();
        model.setRowCount(0);
        List<Reservation> all = resDao.getAllReservations();
        int count = 0;
        for (Reservation r : all) {
            if (count >= 6) {
                break; // show a handful, most recent-ish
            }
            model.addRow(new Object[]{r.getResId(), r.getGuestName(), r.getRoomNo(), r.getCheckIn(), r.getCheckOut(), r.getStatus()});
            count++;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        btnGuest = new javax.swing.JButton();
        btnRooms = new javax.swing.JButton();
        btnReservation = new javax.swing.JButton();
        btnAvailability = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        btnMaintenance = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();
        pnlDashboard = new javax.swing.JPanel();
        pnlTotalRooms = new javax.swing.JPanel();
        lblTotalRoomsValue = new javax.swing.JLabel();
        lblTotalRoomsCaption = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        pnlAvailableRooms = new javax.swing.JPanel();
        lblAvailableRoomsValue = new javax.swing.JLabel();
        lblAvailableRoomsCaption = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        pnlReservationsValue = new javax.swing.JPanel();
        lblReservationsCaption = new javax.swing.JLabel();
        lblReservationsValue = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        pnlRevenue = new javax.swing.JPanel();
        lblRevenueValue = new javax.swing.JLabel();
        lblRevenueCaption = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        bntViewAll = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRecentReservations = new javax.swing.JTable();
        pnlGuest = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnAddGuest = new javax.swing.JButton();
        btnUpdateGuest = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        txtGuestId = new javax.swing.JTextField();
        jScrollPane4 = new javax.swing.JScrollPane();
        txtAddress = new javax.swing.JTextArea();
        jLabel22 = new javax.swing.JLabel();
        btnDeleteGuest = new javax.swing.JButton();
        btnClearGuest = new javax.swing.JButton();
        jLabel23 = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        jScrollPane7 = new javax.swing.JScrollPane();
        tblGuests = new javax.swing.JTable();
        btnSearchGuest = new javax.swing.JToggleButton();
        txtSearchGuest = new javax.swing.JTextField();
        pnlRooms = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        btnAddRoom = new javax.swing.JButton();
        btnUpdateRoom = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        cmbRoomType = new javax.swing.JComboBox<>();
        txtPrice = new javax.swing.JTextField();
        cmbStatus = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        jLabel15 = new javax.swing.JLabel();
        btnDeleteRoom = new javax.swing.JButton();
        btnClearRoom = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        txtRoomNo = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtSearchRoom = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblRooms = new javax.swing.JTable();
        btnSearchRoom = new javax.swing.JToggleButton();
        pnlReservation = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        btnBookReservation = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        txtCheckOut = new javax.swing.JTextField();
        cmbGuest = new javax.swing.JComboBox<>();
        txtCheckIn = new javax.swing.JTextField();
        cmbRoom = new javax.swing.JComboBox<>();
        jLabel25 = new javax.swing.JLabel();
        btnCancelReservation = new javax.swing.JButton();
        btnClearReservation = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        txtTotalAmount = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        txtNights = new javax.swing.JTextField();
        btnUpdateReservation = new javax.swing.JButton();
        jLabel30 = new javax.swing.JLabel();
        txtSearchReservation = new javax.swing.JTextField();
        btnSearchReservation = new javax.swing.JToggleButton();
        jLabel31 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tblReservations = new javax.swing.JTable();
        pnlAvailability = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        btnCheckAvailability = new javax.swing.JButton();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        txtAvailCheckOut = new javax.swing.JTextField();
        txtAvailCheckIn = new javax.swing.JTextField();
        cmbAvailRoomType = new javax.swing.JComboBox<>();
        jLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblAvailableRooms = new javax.swing.JTable();
        pnlMaintenance = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        btnAddMaintenance = new javax.swing.JButton();
        btnUpdateMaintenance = new javax.swing.JButton();
        jLabel36 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        txtMaintId = new javax.swing.JTextField();
        cmbMaintType = new javax.swing.JComboBox<>();
        txtReportedDate = new javax.swing.JTextField();
        cmbStaffAssigned = new javax.swing.JComboBox<>();
        jLabel42 = new javax.swing.JLabel();
        btnDeleteMaintenance = new javax.swing.JButton();
        btnClearMaintenance = new javax.swing.JButton();
        jLabel43 = new javax.swing.JLabel();
        jScrollPane8 = new javax.swing.JScrollPane();
        txtMaintDescription = new javax.swing.JTextArea();
        jLabel45 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        cmbMaintStatus = new javax.swing.JComboBox<>();
        cmbMaintRoomNo = new javax.swing.JComboBox<>();
        jLabel44 = new javax.swing.JLabel();
        jScrollPane9 = new javax.swing.JScrollPane();
        tblMaintenance = new javax.swing.JTable();
        btnSearchMaintenance = new javax.swing.JToggleButton();
        txtSearchMaintenance = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        sidebarPanel.setBackground(new java.awt.Color(13, 51, 74));

        jLabel1.setFont(new java.awt.Font("Z003", 1, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("B~HOTEL");

        jLabel2.setFont(new java.awt.Font("Abel", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("RESERVATION SYSTEM");

        btnDashboard.setBackground(new java.awt.Color(13, 51, 74));
        btnDashboard.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 14)); // NOI18N
        btnDashboard.setForeground(new java.awt.Color(255, 255, 255));
        btnDashboard.setText("DASHBOARD");
        btnDashboard.addActionListener(this::btnDashboardActionPerformed);

        btnGuest.setBackground(new java.awt.Color(13, 51, 74));
        btnGuest.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 14)); // NOI18N
        btnGuest.setForeground(new java.awt.Color(255, 255, 255));
        btnGuest.setText("GUEST");
        btnGuest.addActionListener(this::btnGuestActionPerformed);

        btnRooms.setBackground(new java.awt.Color(13, 51, 74));
        btnRooms.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 14)); // NOI18N
        btnRooms.setForeground(new java.awt.Color(255, 255, 255));
        btnRooms.setText("ROOMS");
        btnRooms.addActionListener(this::btnRoomsActionPerformed);

        btnReservation.setBackground(new java.awt.Color(13, 51, 74));
        btnReservation.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 14)); // NOI18N
        btnReservation.setForeground(new java.awt.Color(255, 255, 255));
        btnReservation.setText("RESERVATIONS");
        btnReservation.addActionListener(this::btnReservationActionPerformed);

        btnAvailability.setBackground(new java.awt.Color(13, 51, 74));
        btnAvailability.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 14)); // NOI18N
        btnAvailability.setForeground(new java.awt.Color(255, 255, 255));
        btnAvailability.setText("AVAILABILITY");
        btnAvailability.addActionListener(this::btnAvailabilityActionPerformed);

        btnLogout.setBackground(new java.awt.Color(13, 51, 74));
        btnLogout.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("LOGOUT");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        btnMaintenance.setBackground(new java.awt.Color(13, 51, 74));
        btnMaintenance.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 14)); // NOI18N
        btnMaintenance.setForeground(new java.awt.Color(255, 255, 255));
        btnMaintenance.setText("MAINTENANCE");
        btnMaintenance.addActionListener(this::btnMaintenanceActionPerformed);

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuest, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRooms, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReservation, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAvailability, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMaintenance, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(36, Short.MAX_VALUE))
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(102, 102, 102)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addGap(54, 54, 54)
                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnGuest, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnRooms, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnReservation, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnAvailability, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnMaintenance, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        contentPanel.setLayout(new java.awt.CardLayout());

        pnlDashboard.setBackground(new java.awt.Color(204, 204, 204));

        pnlTotalRooms.setBackground(new java.awt.Color(255, 255, 255));

        lblTotalRoomsValue.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 30)); // NOI18N
        lblTotalRoomsValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalRoomsValue.setText("20");

        lblTotalRoomsCaption.setFont(new java.awt.Font("Open Sans SemiBold", 0, 18)); // NOI18N
        lblTotalRoomsCaption.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalRoomsCaption.setText("TOTAL ROOMS");

        jLabel3.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("ALL ROOMS ON THE SYSTEM");

        javax.swing.GroupLayout pnlTotalRoomsLayout = new javax.swing.GroupLayout(pnlTotalRooms);
        pnlTotalRooms.setLayout(pnlTotalRoomsLayout);
        pnlTotalRoomsLayout.setHorizontalGroup(
            pnlTotalRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTotalRoomsValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblTotalRoomsCaption, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 217, Short.MAX_VALUE)
        );
        pnlTotalRoomsLayout.setVerticalGroup(
            pnlTotalRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalRoomsLayout.createSequentialGroup()
                .addComponent(lblTotalRoomsCaption, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalRoomsValue)
                .addGap(12, 12, 12)
                .addComponent(jLabel3)
                .addContainerGap())
        );

        pnlAvailableRooms.setBackground(new java.awt.Color(255, 255, 255));

        lblAvailableRoomsValue.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 30)); // NOI18N
        lblAvailableRoomsValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAvailableRoomsValue.setText("13");

        lblAvailableRoomsCaption.setFont(new java.awt.Font("Open Sans SemiBold", 0, 18)); // NOI18N
        lblAvailableRoomsCaption.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAvailableRoomsCaption.setText("AVAILABLE ROOMS");

        jLabel4.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("CURRENTLY UNOCCUPIED");

        javax.swing.GroupLayout pnlAvailableRoomsLayout = new javax.swing.GroupLayout(pnlAvailableRooms);
        pnlAvailableRooms.setLayout(pnlAvailableRoomsLayout);
        pnlAvailableRoomsLayout.setHorizontalGroup(
            pnlAvailableRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblAvailableRoomsValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblAvailableRoomsCaption, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlAvailableRoomsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 205, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlAvailableRoomsLayout.setVerticalGroup(
            pnlAvailableRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailableRoomsLayout.createSequentialGroup()
                .addComponent(lblAvailableRoomsCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAvailableRoomsValue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addGap(5, 5, 5))
        );

        pnlReservationsValue.setBackground(new java.awt.Color(255, 255, 255));

        lblReservationsCaption.setFont(new java.awt.Font("Open Sans SemiBold", 0, 18)); // NOI18N
        lblReservationsCaption.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblReservationsCaption.setText("RESERVATIONS");

        lblReservationsValue.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 30)); // NOI18N
        lblReservationsValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblReservationsValue.setText("20");

        jLabel5.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("ALL ROOMS ON THE SYSTEM");

        javax.swing.GroupLayout pnlReservationsValueLayout = new javax.swing.GroupLayout(pnlReservationsValue);
        pnlReservationsValue.setLayout(pnlReservationsValueLayout);
        pnlReservationsValueLayout.setHorizontalGroup(
            pnlReservationsValueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblReservationsCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlReservationsValueLayout.createSequentialGroup()
                .addGroup(pnlReservationsValueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblReservationsValue, javax.swing.GroupLayout.DEFAULT_SIZE, 223, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlReservationsValueLayout.setVerticalGroup(
            pnlReservationsValueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlReservationsValueLayout.createSequentialGroup()
                .addComponent(lblReservationsCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblReservationsValue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addGap(4, 4, 4))
        );

        pnlRevenue.setBackground(new java.awt.Color(255, 255, 255));

        lblRevenueValue.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 30)); // NOI18N
        lblRevenueValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRevenueValue.setText("R45 000");

        lblRevenueCaption.setFont(new java.awt.Font("Open Sans SemiBold", 0, 18)); // NOI18N
        lblRevenueCaption.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRevenueCaption.setText("REVENUE");

        jLabel6.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("ALL ROOMS ON THE SYSTEM");

        javax.swing.GroupLayout pnlRevenueLayout = new javax.swing.GroupLayout(pnlRevenue);
        pnlRevenue.setLayout(pnlRevenueLayout);
        pnlRevenueLayout.setHorizontalGroup(
            pnlRevenueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRevenueValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblRevenueCaption, javax.swing.GroupLayout.DEFAULT_SIZE, 235, Short.MAX_VALUE)
            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRevenueLayout.setVerticalGroup(
            pnlRevenueLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlRevenueLayout.createSequentialGroup()
                .addComponent(lblRevenueCaption, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblRevenueValue)
                .addGap(10, 10, 10)
                .addComponent(jLabel6)
                .addContainerGap())
        );

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("Open Sans Condensed ExtraBold", 0, 48)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel7.setText("DASHBOARD");
        jLabel7.setToolTipText("");

        jLabel8.setFont(new java.awt.Font("Open Sans SemiBold", 0, 16)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("OVERVIEW OF THE HOTEL OPERATION");

        jLabel9.setFont(new java.awt.Font("Open Sans SemiBold", 0, 16)); // NOI18N
        jLabel9.setText("Recent Reservations");

        bntViewAll.setBackground(new java.awt.Color(13, 96, 148));
        bntViewAll.setFont(new java.awt.Font("Open Sans SemiBold", 0, 14)); // NOI18N
        bntViewAll.setText("View All");

        tblRecentReservations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "RES.ID", "GUEST NAME", "ROOM.NO", "CHECK-IN", "CHECK-OUT", "STATUS"
            }
        ));
        jScrollPane1.setViewportView(tblRecentReservations);

        javax.swing.GroupLayout pnlDashboardLayout = new javax.swing.GroupLayout(pnlDashboard);
        pnlDashboard.setLayout(pnlDashboardLayout);
        pnlDashboardLayout.setHorizontalGroup(
            pnlDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDashboardLayout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 930, Short.MAX_VALUE)
                        .addComponent(bntViewAll)
                        .addGap(23, 23, 23))
                    .addGroup(pnlDashboardLayout.createSequentialGroup()
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 328, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(946, Short.MAX_VALUE))
                    .addGroup(pnlDashboardLayout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addGap(6, 6, 6))
                    .addGroup(pnlDashboardLayout.createSequentialGroup()
                        .addGroup(pnlDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(pnlTotalRooms, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8))
                        .addGap(84, 84, 84)
                        .addComponent(pnlAvailableRooms, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(77, 77, 77)
                        .addComponent(pnlReservationsValue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pnlRevenue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(67, 67, 67))))
        );
        pnlDashboardLayout.setVerticalGroup(
            pnlDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDashboardLayout.createSequentialGroup()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42)
                .addGroup(pnlDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlRevenue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlReservationsValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlAvailableRooms, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTotalRooms, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47)
                .addGroup(pnlDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(bntViewAll))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        contentPanel.add(pnlDashboard, "card2");

        pnlGuest.setBackground(new java.awt.Color(204, 204, 204));

        jLabel11.setBackground(new java.awt.Color(255, 255, 255));
        jLabel11.setFont(new java.awt.Font("Open Sans Condensed ExtraBold", 0, 48)); // NOI18N
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel11.setText("GUEST MANAGEMENT");
        jLabel11.setToolTipText("");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        btnAddGuest.setBackground(new java.awt.Color(13, 51, 72));
        btnAddGuest.setText("+ Add Guest");
        btnAddGuest.addActionListener(this::btnAddGuestActionPerformed);

        btnUpdateGuest.setBackground(new java.awt.Color(13, 80, 150));
        btnUpdateGuest.setText("Update");
        btnUpdateGuest.addActionListener(this::btnUpdateGuestActionPerformed);

        jLabel18.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel18.setText("Guest ID");

        txtGuestId.setBackground(new java.awt.Color(153, 153, 153));
        txtGuestId.setForeground(new java.awt.Color(255, 255, 255));
        txtGuestId.setText("(auto)");

        txtAddress.setBackground(new java.awt.Color(204, 204, 204));
        txtAddress.setColumns(20);
        txtAddress.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        txtAddress.setRows(5);
        jScrollPane4.setViewportView(txtAddress);

        jLabel22.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel22.setText("Address");

        btnDeleteGuest.setBackground(new java.awt.Color(204, 0, 51));
        btnDeleteGuest.setText("Delete");
        btnDeleteGuest.addActionListener(this::btnDeleteGuestActionPerformed);

        btnClearGuest.setText("X Clear");
        btnClearGuest.addActionListener(this::btnClearGuestActionPerformed);

        jLabel23.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel23.setText("Full Name");

        txtFullName.setBackground(new java.awt.Color(153, 153, 153));
        txtFullName.setForeground(new java.awt.Color(255, 255, 255));
        txtFullName.setText("Enter full names");
        txtFullName.addActionListener(this::txtFullNameActionPerformed);

        txtEmail.setBackground(new java.awt.Color(153, 153, 153));
        txtEmail.setForeground(new java.awt.Color(255, 255, 255));
        txtEmail.setText("Enter Email address");
        txtEmail.addActionListener(this::txtEmailActionPerformed);

        jLabel28.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel28.setText("Email");

        jLabel29.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel29.setText("Phone");

        txtPhone.setBackground(new java.awt.Color(153, 153, 153));
        txtPhone.setForeground(new java.awt.Color(255, 255, 255));
        txtPhone.setText("Enter Phone Number");
        txtPhone.addActionListener(this::txtPhoneActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtGuestId, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(201, 201, 201)
                                .addComponent(btnClearGuest)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnAddGuest)
                        .addGap(98, 98, 98)
                        .addComponent(btnUpdateGuest)
                        .addGap(126, 126, 126)
                        .addComponent(btnDeleteGuest)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel22)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtGuestId, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(4, 4, 4)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddGuest)
                    .addComponent(btnUpdateGuest)
                    .addComponent(btnDeleteGuest)
                    .addComponent(btnClearGuest))
                .addGap(81, 81, 81))
        );

        tblGuests.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "GUEST .ID", "GUEST NAME", "PHONE NO", "EMAIL", "ADDRESS"
            }
        ));
        tblGuests.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblGuestsMouseClicked(evt);
            }
        });
        jScrollPane7.setViewportView(tblGuests);

        btnSearchGuest.setBackground(new java.awt.Color(13, 80, 150));
        btnSearchGuest.setFont(new java.awt.Font("Open Sans Light", 0, 16)); // NOI18N
        btnSearchGuest.setText("Search");
        btnSearchGuest.addActionListener(this::btnSearchGuestActionPerformed);

        txtSearchGuest.setBackground(new java.awt.Color(153, 153, 153));
        txtSearchGuest.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        txtSearchGuest.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSearchGuest.setText("Search by Guest Name, Email or Phone number");
        txtSearchGuest.addActionListener(this::txtSearchGuestActionPerformed);

        javax.swing.GroupLayout pnlGuestLayout = new javax.swing.GroupLayout(pnlGuest);
        pnlGuest.setLayout(pnlGuestLayout);
        pnlGuestLayout.setHorizontalGroup(
            pnlGuestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGuestLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlGuestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane7)
                    .addGroup(pnlGuestLayout.createSequentialGroup()
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 594, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(pnlGuestLayout.createSequentialGroup()
                .addGap(210, 210, 210)
                .addComponent(txtSearchGuest, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSearchGuest)
                .addContainerGap(554, Short.MAX_VALUE))
        );
        pnlGuestLayout.setVerticalGroup(
            pnlGuestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGuestLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 292, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlGuestLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearchGuest, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchGuest))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        contentPanel.add(pnlGuest, "card4");

        pnlRooms.setBackground(new java.awt.Color(204, 204, 204));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        btnAddRoom.setBackground(new java.awt.Color(13, 51, 72));
        btnAddRoom.setText("+ Add Room");
        btnAddRoom.addActionListener(this::btnAddRoomActionPerformed);

        btnUpdateRoom.setBackground(new java.awt.Color(13, 80, 150));
        btnUpdateRoom.setText("Update");
        btnUpdateRoom.addActionListener(this::btnUpdateRoomActionPerformed);

        jLabel13.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel13.setText("ROOM TYPE");

        jLabel16.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel16.setText("PRICE(PER NIGHT)");

        jLabel14.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel14.setText("STATUS");

        cmbRoomType.setBackground(new java.awt.Color(204, 204, 204));
        cmbRoomType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtPrice.setBackground(new java.awt.Color(153, 153, 153));
        txtPrice.setForeground(new java.awt.Color(255, 255, 255));
        txtPrice.setHorizontalAlignment(javax.swing.JTextField.LEFT);

        cmbStatus.setBackground(new java.awt.Color(204, 204, 204));
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtDescription.setBackground(new java.awt.Color(204, 204, 204));
        txtDescription.setColumns(20);
        txtDescription.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        txtDescription.setRows(5);
        jScrollPane2.setViewportView(txtDescription);

        jLabel15.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("DESCRIPTION");

        btnDeleteRoom.setBackground(new java.awt.Color(204, 0, 51));
        btnDeleteRoom.setText("Delete");
        btnDeleteRoom.addActionListener(this::btnDeleteRoomActionPerformed);

        btnClearRoom.setText("X Clear");
        btnClearRoom.addActionListener(this::btnClearRoomActionPerformed);

        jLabel17.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel17.setText("ROOM NO.");

        txtRoomNo.setBackground(new java.awt.Color(153, 153, 153));
        txtRoomNo.setForeground(new java.awt.Color(255, 255, 255));
        txtRoomNo.setText("Room Number");
        txtRoomNo.addActionListener(this::txtRoomNoActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbRoomType, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtRoomNo, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(29, 29, 29)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 263, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 263, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(79, 79, 79)
                        .addComponent(btnAddRoom)
                        .addGap(50, 50, 50)
                        .addComponent(btnUpdateRoom)
                        .addGap(51, 51, 51)
                        .addComponent(btnDeleteRoom)
                        .addGap(152, 152, 152)
                        .addComponent(btnClearRoom)))
                .addContainerGap(558, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtRoomNo, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbRoomType, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnAddRoom)
                        .addComponent(btnUpdateRoom)
                        .addComponent(btnClearRoom))
                    .addComponent(btnDeleteRoom))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel10.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 48)); // NOI18N
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel10.setText("ROOMS");

        txtSearchRoom.setBackground(new java.awt.Color(153, 153, 153));
        txtSearchRoom.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        txtSearchRoom.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSearchRoom.setText("Search by Room No or Room Type");
        txtSearchRoom.addActionListener(this::txtSearchRoomActionPerformed);

        tblRooms.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ROOM NO.", "ROOM TYPE", "PRICE OF THE NIGHT", "STATUS", "DESCRIPTION"
            }
        ));
        tblRooms.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRoomsMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblRooms);

        btnSearchRoom.setBackground(new java.awt.Color(13, 80, 150));
        btnSearchRoom.setFont(new java.awt.Font("Open Sans Light", 0, 16)); // NOI18N
        btnSearchRoom.setText("Search");
        btnSearchRoom.addActionListener(this::btnSearchRoomActionPerformed);

        javax.swing.GroupLayout pnlRoomsLayout = new javax.swing.GroupLayout(pnlRooms);
        pnlRooms.setLayout(pnlRoomsLayout);
        pnlRoomsLayout.setHorizontalGroup(
            pnlRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRoomsLayout.createSequentialGroup()
                .addGroup(pnlRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRoomsLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 1268, Short.MAX_VALUE))
                    .addGroup(pnlRoomsLayout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(pnlRoomsLayout.createSequentialGroup()
                .addGap(261, 261, 261)
                .addComponent(txtSearchRoom, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSearchRoom)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlRoomsLayout.setVerticalGroup(
            pnlRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRoomsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlRoomsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearchRoom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchRoom))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        contentPanel.add(pnlRooms, "card3");

        pnlReservation.setBackground(new java.awt.Color(204, 204, 204));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        btnBookReservation.setBackground(new java.awt.Color(13, 80, 150));
        btnBookReservation.setText("BOOK RESERVATION");
        btnBookReservation.addActionListener(this::btnBookReservationActionPerformed);

        jLabel19.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel19.setText("Reservation Details");

        jLabel20.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel20.setText("ROOM");

        jLabel21.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel21.setText("CHECK-IN DATE");

        jLabel24.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel24.setText("CHECK-OUT DATE");

        txtCheckOut.setBackground(new java.awt.Color(153, 153, 153));
        txtCheckOut.setForeground(new java.awt.Color(255, 255, 255));
        txtCheckOut.setText("2026-05-23");
        txtCheckOut.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtCheckOutFocusLost(evt);
            }
        });

        cmbGuest.setBackground(new java.awt.Color(204, 204, 204));
        cmbGuest.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtCheckIn.setBackground(new java.awt.Color(153, 153, 153));
        txtCheckIn.setForeground(new java.awt.Color(255, 255, 255));
        txtCheckIn.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtCheckIn.setText("2026-05-22");
        txtCheckIn.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtCheckInFocusLost(evt);
            }
        });

        cmbRoom.setBackground(new java.awt.Color(204, 204, 204));
        cmbRoom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbRoom.addItemListener(this::cmbRoomItemStateChanged);

        jLabel25.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel25.setText("NIGHTS");

        btnCancelReservation.setBackground(new java.awt.Color(204, 0, 51));
        btnCancelReservation.setText("X CANCEL");
        btnCancelReservation.addActionListener(this::btnCancelReservationActionPerformed);

        btnClearReservation.setText("CLEAR");
        btnClearReservation.addActionListener(this::btnClearReservationActionPerformed);

        jLabel26.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel26.setText("GUEST");

        txtTotalAmount.setBackground(new java.awt.Color(153, 153, 153));
        txtTotalAmount.setForeground(new java.awt.Color(255, 255, 255));
        txtTotalAmount.setText("R1200");
        txtTotalAmount.addActionListener(this::txtTotalAmountActionPerformed);

        jLabel27.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel27.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel27.setText("TOTAL AMOUNT");

        txtNights.setBackground(new java.awt.Color(153, 153, 153));
        txtNights.setForeground(new java.awt.Color(255, 255, 255));
        txtNights.setText("1");
        txtNights.addActionListener(this::txtNightsActionPerformed);

        btnUpdateReservation.setBackground(new java.awt.Color(13, 51, 74));
        btnUpdateReservation.setText("Update");
        btnUpdateReservation.addActionListener(this::btnUpdateReservationActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbGuest, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabel27, javax.swing.GroupLayout.DEFAULT_SIZE, 167, Short.MAX_VALUE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTotalAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNights, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCheckIn, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(80, 80, 80)
                                .addComponent(btnBookReservation)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnUpdateReservation)))
                        .addGap(73, 73, 73)
                        .addComponent(btnCancelReservation)
                        .addGap(93, 93, 93)
                        .addComponent(btnClearReservation)))
                .addContainerGap(459, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel19)
                .addGap(35, 35, 35)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbGuest, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNights, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCheckIn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnBookReservation)
                    .addComponent(btnUpdateReservation)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnCancelReservation)
                        .addComponent(btnClearReservation)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel30.setFont(new java.awt.Font("Open Sans SemiBold", 0, 16)); // NOI18N
        jLabel30.setText("Reservation List");

        txtSearchReservation.setBackground(new java.awt.Color(153, 153, 153));
        txtSearchReservation.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        txtSearchReservation.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSearchReservation.setText("Search by Res ID or Room No");

        btnSearchReservation.setBackground(new java.awt.Color(13, 80, 150));
        btnSearchReservation.setFont(new java.awt.Font("Open Sans Light", 0, 16)); // NOI18N
        btnSearchReservation.setText("Search");
        btnSearchReservation.addActionListener(this::btnSearchReservationActionPerformed);

        jLabel31.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 48)); // NOI18N
        jLabel31.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel31.setText("RESERVATION");

        tblReservations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "RES ID", "ROOM TYPE", "ROOM NO", "CHECK-IN", "CHECK-OUT", "STATUS"
            }
        ));
        tblReservations.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblReservationsMouseClicked(evt);
            }
        });
        jScrollPane6.setViewportView(tblReservations);

        javax.swing.GroupLayout pnlReservationLayout = new javax.swing.GroupLayout(pnlReservation);
        pnlReservation.setLayout(pnlReservationLayout);
        pnlReservationLayout.setHorizontalGroup(
            pnlReservationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlReservationLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(txtSearchReservation, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSearchReservation)
                .addContainerGap(520, Short.MAX_VALUE))
            .addGroup(pnlReservationLayout.createSequentialGroup()
                .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jScrollPane6)
        );
        pnlReservationLayout.setVerticalGroup(
            pnlReservationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlReservationLayout.createSequentialGroup()
                .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlReservationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel30)
                    .addGroup(pnlReservationLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtSearchReservation, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnSearchReservation)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(24, Short.MAX_VALUE))
        );

        contentPanel.add(pnlReservation, "card5");

        pnlAvailability.setBackground(new java.awt.Color(204, 204, 204));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        btnCheckAvailability.setBackground(new java.awt.Color(13, 80, 150));
        btnCheckAvailability.setText("CHECK AVAILAILABILITY");
        btnCheckAvailability.addActionListener(this::btnCheckAvailabilityActionPerformed);

        jLabel33.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel33.setText("ROOM TYPE");

        jLabel34.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel34.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel34.setText("CHECK-IN DATE");

        jLabel35.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel35.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel35.setText("CHECK-OUT DATE");

        txtAvailCheckOut.setBackground(new java.awt.Color(153, 153, 153));
        txtAvailCheckOut.setForeground(new java.awt.Color(255, 255, 255));
        txtAvailCheckOut.setText("2026-05-23");
        txtAvailCheckOut.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtAvailCheckOutFocusLost(evt);
            }
        });

        txtAvailCheckIn.setBackground(new java.awt.Color(153, 153, 153));
        txtAvailCheckIn.setForeground(new java.awt.Color(255, 255, 255));
        txtAvailCheckIn.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtAvailCheckIn.setText("2026-05-22");
        txtAvailCheckIn.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtAvailCheckInFocusLost(evt);
            }
        });

        cmbAvailRoomType.setBackground(new java.awt.Color(204, 204, 204));
        cmbAvailRoomType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbAvailRoomType.addItemListener(this::cmbAvailRoomTypeItemStateChanged);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel34, javax.swing.GroupLayout.DEFAULT_SIZE, 204, Short.MAX_VALUE)
                    .addComponent(txtAvailCheckIn))
                .addGap(57, 57, 57)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAvailCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(77, 77, 77)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAvailRoomType, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(43, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCheckAvailability)
                .addGap(139, 139, 139))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap(14, Short.MAX_VALUE)
                        .addComponent(jLabel33)
                        .addGap(79, 79, 79))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel34)
                                    .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtAvailCheckIn, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGap(53, 53, 53)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtAvailCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbAvailRoomType, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addComponent(btnCheckAvailability)
                .addGap(22, 22, 22))
        );

        jLabel39.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 48)); // NOI18N
        jLabel39.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel39.setText("ROOM AVAILABILITY");

        jLabel40.setFont(new java.awt.Font("Open Sans SemiBold", 0, 16)); // NOI18N
        jLabel40.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel40.setText("CHECK & VIEW ROOM AVAILABILITY");

        jLabel32.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel32.setText("AVAILABLE ROOMS");

        tblAvailableRooms.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ROOM NO.", "ROOM TYPE", "PRICE OF NIGHT", "STATUS", "DESCRIPTION"
            }
        ));
        jScrollPane5.setViewportView(tblAvailableRooms);

        javax.swing.GroupLayout pnlAvailabilityLayout = new javax.swing.GroupLayout(pnlAvailability);
        pnlAvailability.setLayout(pnlAvailabilityLayout);
        pnlAvailabilityLayout.setHorizontalGroup(
            pnlAvailabilityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailabilityLayout.createSequentialGroup()
                .addComponent(jLabel40, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlAvailabilityLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlAvailabilityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane5)
                    .addGroup(pnlAvailabilityLayout.createSequentialGroup()
                        .addGroup(pnlAvailabilityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel39, javax.swing.GroupLayout.PREFERRED_SIZE, 531, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 462, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlAvailabilityLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(396, 396, 396))
        );
        pnlAvailabilityLayout.setVerticalGroup(
            pnlAvailabilityLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailabilityLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel39, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel40, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 333, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(100, 100, 100))
        );

        contentPanel.add(pnlAvailability, "card6");

        pnlMaintenance.setBackground(new java.awt.Color(204, 204, 204));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        btnAddMaintenance.setBackground(new java.awt.Color(13, 51, 72));
        btnAddMaintenance.setText("+ Add");
        btnAddMaintenance.addActionListener(this::btnAddMaintenanceActionPerformed);

        btnUpdateMaintenance.setBackground(new java.awt.Color(13, 80, 150));
        btnUpdateMaintenance.setText("Update");
        btnUpdateMaintenance.addActionListener(this::btnUpdateMaintenanceActionPerformed);

        jLabel36.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel36.setText("Main ID.");

        jLabel37.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel37.setText("Maintenance type");

        jLabel38.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel38.setText("Status");

        jLabel41.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel41.setText("Reported Date");

        txtMaintId.setBackground(new java.awt.Color(153, 153, 153));
        txtMaintId.setForeground(new java.awt.Color(255, 255, 255));
        txtMaintId.setText("(Auto)");
        txtMaintId.addActionListener(this::txtMaintIdActionPerformed);

        cmbMaintType.setBackground(new java.awt.Color(204, 204, 204));
        cmbMaintType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtReportedDate.setBackground(new java.awt.Color(153, 153, 153));
        txtReportedDate.setForeground(new java.awt.Color(255, 255, 255));
        txtReportedDate.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        txtReportedDate.setText("2026-05-23");

        cmbStaffAssigned.setBackground(new java.awt.Color(204, 204, 204));
        cmbStaffAssigned.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbStaffAssigned.addActionListener(this::cmbStaffAssignedActionPerformed);

        jLabel42.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel42.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel42.setText("Description");

        btnDeleteMaintenance.setBackground(new java.awt.Color(204, 0, 51));
        btnDeleteMaintenance.setText("Delete");
        btnDeleteMaintenance.addActionListener(this::btnDeleteMaintenanceActionPerformed);

        btnClearMaintenance.setText("X Clear");
        btnClearMaintenance.addActionListener(this::btnClearMaintenanceActionPerformed);

        jLabel43.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel43.setText("Staff Assigned");

        txtMaintDescription.setColumns(20);
        txtMaintDescription.setRows(5);
        txtMaintDescription.setText("Write description...");
        jScrollPane8.setViewportView(txtMaintDescription);

        jLabel45.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 18)); // NOI18N
        jLabel45.setText("Room NO.");

        jLabel46.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 15)); // NOI18N
        jLabel46.setText("Maintenance Details");

        cmbMaintStatus.setBackground(new java.awt.Color(204, 204, 204));
        cmbMaintStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbMaintRoomNo.setBackground(new java.awt.Color(204, 204, 204));
        cmbMaintRoomNo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbMaintRoomNo.setToolTipText("");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel37, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel36, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbMaintType, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtMaintId, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(50, 50, 50)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel5Layout.createSequentialGroup()
                                        .addComponent(jLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(cmbStaffAssigned, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jScrollPane8)))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel46, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel41, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtReportedDate, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(54, 54, 54)
                        .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(32, 32, 32)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbMaintStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbMaintRoomNo, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(136, 136, 136)
                        .addComponent(btnAddMaintenance)
                        .addGap(74, 74, 74)
                        .addComponent(btnUpdateMaintenance)
                        .addGap(95, 95, 95)
                        .addComponent(btnDeleteMaintenance)
                        .addGap(91, 91, 91)
                        .addComponent(btnClearMaintenance)))
                .addContainerGap(162, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel46)
                        .addGap(33, 33, 33)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtMaintId, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel36, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(11, 11, 11))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addComponent(cmbStaffAssigned, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(cmbMaintStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel37, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbMaintType, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel41, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtReportedDate, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbMaintRoomNo, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(28, 28, 28)))
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDeleteMaintenance)
                    .addComponent(btnClearMaintenance)
                    .addComponent(btnUpdateMaintenance)
                    .addComponent(btnAddMaintenance))
                .addContainerGap())
        );

        jLabel44.setFont(new java.awt.Font("Open Sans ExtraBold", 0, 48)); // NOI18N
        jLabel44.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel44.setText("MAINTENANCE");

        tblMaintenance.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "MAINT ID.", "TYPE", "DESCRIPTION", "DATE REPORTED", "STAFF ASSIGNED", "ROOM NO.", "STATUS"
            }
        ));
        tblMaintenance.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMaintenanceMouseClicked(evt);
            }
        });
        jScrollPane9.setViewportView(tblMaintenance);

        btnSearchMaintenance.setBackground(new java.awt.Color(13, 80, 150));
        btnSearchMaintenance.setFont(new java.awt.Font("Open Sans Light", 0, 16)); // NOI18N
        btnSearchMaintenance.setText("Search");
        btnSearchMaintenance.addActionListener(this::btnSearchMaintenanceActionPerformed);

        txtSearchMaintenance.setBackground(new java.awt.Color(153, 153, 153));
        txtSearchMaintenance.setFont(new java.awt.Font("Open Sans Light", 0, 14)); // NOI18N
        txtSearchMaintenance.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSearchMaintenance.setText("Search by Room No or Type");
        txtSearchMaintenance.addActionListener(this::txtSearchMaintenanceActionPerformed);

        jLabel47.setBackground(new java.awt.Color(255, 255, 255));
        jLabel47.setFont(new java.awt.Font("Open Sans SemiBold", 0, 18)); // NOI18N
        jLabel47.setText("Maintenance List");

        javax.swing.GroupLayout pnlMaintenanceLayout = new javax.swing.GroupLayout(pnlMaintenance);
        pnlMaintenance.setLayout(pnlMaintenanceLayout);
        pnlMaintenanceLayout.setHorizontalGroup(
            pnlMaintenanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMaintenanceLayout.createSequentialGroup()
                .addGroup(pnlMaintenanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlMaintenanceLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlMaintenanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 453, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlMaintenanceLayout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(pnlMaintenanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(pnlMaintenanceLayout.createSequentialGroup()
                                        .addComponent(jLabel47, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtSearchMaintenance, javax.swing.GroupLayout.PREFERRED_SIZE, 418, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnSearchMaintenance)))))
                        .addGap(145, 195, Short.MAX_VALUE))
                    .addComponent(jScrollPane9, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
        );
        pnlMaintenanceLayout.setVerticalGroup(
            pnlMaintenanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMaintenanceLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlMaintenanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearchMaintenance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchMaintenance)
                    .addComponent(jLabel47, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );

        contentPanel.add(pnlMaintenance, "card7");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(contentPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(sidebarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRoomsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRoomsActionPerformed
        // TODO add your handling code here:
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "ROOMS_CARD");
    }//GEN-LAST:event_btnRoomsActionPerformed

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
        // TODO add your handling code here:
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "DASHBOARD_CARD");
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnAddRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddRoomActionPerformed
        // TODO add your handling code here:
        String roomNoText = txtRoomNo.getText().trim();
        String priceText = txtPrice.getText().trim();

        // Check for empty fields
        StringBuilder missingFields = new StringBuilder();
        if (roomNoText.isEmpty() || roomNoText.equals("Room Number")) {
            missingFields.append("- Room Number\n");
        }
        if (priceText.isEmpty()) {
            missingFields.append("- Price\n");
        }

        if (missingFields.length() > 0) {
            JOptionPane.showMessageDialog(this, "The following fields cannot be empty:\n" + missingFields.toString(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int roomNo;
        double price;
        try {
            roomNo = Integer.parseInt(roomNoText);
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Room Number must be a whole number and Price must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (roomNo <= 0 || price < 0) {
            JOptionPane.showMessageDialog(this, "Room Number must be greater than 0 and Price cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Room r = new Room(roomNo, "Room " + roomNo, cmbRoomType.getSelectedItem().toString(),
                price, cmbStatus.getSelectedItem().toString(),
                txtDescription.getText());
        RoomDAO dao = new RoomDAO();
        dao.addRoom(r);
        JOptionPane.showMessageDialog(this, "Room added.");
        loadRoomTable();
        clearRoomFields();
    }//GEN-LAST:event_btnAddRoomActionPerformed

    private void txtRoomNoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRoomNoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRoomNoActionPerformed

    private void tblRoomsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRoomsMouseClicked
        // TODO add your handling code here:
        int row = tblRooms.getSelectedRow();
        if (row >= 0) {
            selectedRoomNo = Integer.parseInt(tblRooms.getValueAt(row, 0).toString());
            cmbRoomType.setSelectedItem(tblRooms.getValueAt(row, 1).toString());
            txtPrice.setText(tblRooms.getValueAt(row, 2).toString().replace("R", ""));
            cmbStatus.setSelectedItem(tblRooms.getValueAt(row, 3).toString());
            txtDescription.setText(tblRooms.getValueAt(row, 4).toString());
        }
    }//GEN-LAST:event_tblRoomsMouseClicked

    private void btnUpdateRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateRoomActionPerformed
        // TODO add your handling code here:
        if (selectedRoomNo == 0) {
            JOptionPane.showMessageDialog(this, "Please select a room first.");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (price < 0) {
            JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Room r = new Room(selectedRoomNo, "Room " + selectedRoomNo, cmbRoomType.getSelectedItem().toString(),
                price, cmbStatus.getSelectedItem().toString(),
                txtDescription.getText());
        RoomDAO dao = new RoomDAO();
        if (dao.updateRoom(r)) {
            JOptionPane.showMessageDialog(this, "Room updated.");
            loadRoomTable();
            clearRoomFields();
        }
    }//GEN-LAST:event_btnUpdateRoomActionPerformed

    private void btnDeleteRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteRoomActionPerformed
     if (selectedRoomNo == 0) {
            JOptionPane.showMessageDialog(this, "Please select a room first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this room?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            RoomDAO dao = new RoomDAO();
            if (dao.deleteRoom(selectedRoomNo)) {
                JOptionPane.showMessageDialog(this, "Room deleted.");
                loadRoomTable();
                selectedRoomNo = 0;
                clearRoomFields();
            } else {
                JOptionPane.showMessageDialog(this,
                        "This room cannot be deleted because it has reservations or maintenance records linked to it.",
                        "Delete failed", JOptionPane.WARNING_MESSAGE);
            }
        }  
    }//GEN-LAST:event_btnDeleteRoomActionPerformed

    private void btnClearRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearRoomActionPerformed
        // TODO add your handling code here:
        clearRoomFields();
    }

    private void clearRoomFields() {
        txtPrice.setText("");
        txtDescription.setText("");
        cmbRoomType.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        selectedRoomNo = 0;

    }//GEN-LAST:event_btnClearRoomActionPerformed

    private void btnSearchRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchRoomActionPerformed
        // TODO add your handling code here:
        RoomDAO dao = new RoomDAO();
        Room r = dao.searchRoom(txtSearchRoom.getText());
        DefaultTableModel model = (DefaultTableModel) tblRooms.getModel();
        model.setRowCount(0);
        if (r != null) {
            model.addRow(new Object[]{r.getRoomNo(), r.getRoomType(), "R" + r.getPrice(), r.getStatus(), r.getDescription()});
        } else {
            JOptionPane.showMessageDialog(this, "No room found.");
            loadRoomTable();
        }
    }//GEN-LAST:event_btnSearchRoomActionPerformed

    private void btnMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMaintenanceActionPerformed
        // TODO add your handling code here:
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "MAINTENANCE_CARD");
    }//GEN-LAST:event_btnMaintenanceActionPerformed

    private void btnAddGuestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddGuestActionPerformed
        // TODO add your handling code here:
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        // Check for empty fields using StringBuilder
        StringBuilder missingFields = new StringBuilder();
        if (fullName.isEmpty() || fullName.equals("Enter full names")) {
            missingFields.append("- Full Name\n");
        }
        if (email.isEmpty() || email.equals("Enter Email address")) {
            missingFields.append("- Email\n");
        }
        if (phone.isEmpty() || phone.equals("Enter Phone Number")) {
            missingFields.append("- Phone Number\n");
        }

        if (missingFields.length() > 0) {
            JOptionPane.showMessageDialog(this, "The following fields cannot be empty:\n" + missingFields.toString(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Basic Email check
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Basic Phone Number check (digits only)
        if (!phone.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Phone number must contain digits only.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Guest g = new Guest(0, fullName, email, phone, "", txtAddress.getText().trim());
        GuestDAO dao = new GuestDAO();
        dao.addGuest(g);
        JOptionPane.showMessageDialog(this, "Guest added.");
        loadGuestTable();
        clearGuestFields();
    }//GEN-LAST:event_btnAddGuestActionPerformed

    private void btnUpdateGuestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateGuestActionPerformed
        // TODO add your handling code here:
        if (selectedGuestId == 0) {
            JOptionPane.showMessageDialog(this, "Please select a guest first.");
            return;
        }
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        // Check for empty fields using StringBuilder
        StringBuilder missingFields = new StringBuilder();
        if (fullName.isEmpty() || fullName.equals("Enter full names")) {
            missingFields.append("- Full Name\n");
        }
        if (email.isEmpty() || email.equals("Enter Email address")) {
            missingFields.append("- Email\n");
        }
        if (phone.isEmpty() || phone.equals("Enter Phone Number")) {
            missingFields.append("- Phone Number\n");
        }

        if (missingFields.length() > 0) {
            JOptionPane.showMessageDialog(this, "The following fields cannot be empty:\n" + missingFields.toString(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Basic Email check
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Basic Phone Number check (digits only)
        if (!phone.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Phone number must contain digits only.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Guest g = new Guest(selectedGuestId, fullName, email, phone, "", txtAddress.getText().trim());
        GuestDAO dao = new GuestDAO();
        if (dao.updateGuest(g)) {
            JOptionPane.showMessageDialog(this, "Guest updated.");
            loadGuestTable();
            clearGuestFields();
        }
    }//GEN-LAST:event_btnUpdateGuestActionPerformed

    private void btnDeleteGuestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteGuestActionPerformed
    if (selectedGuestId == 0) {
            JOptionPane.showMessageDialog(this, "Please select a guest first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this guest?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            GuestDAO dao = new GuestDAO();
            if (dao.deleteGuest(selectedGuestId)) {
                JOptionPane.showMessageDialog(this, "Guest deleted.");
                loadGuestTable();
                clearGuestFields();
            } else {
                JOptionPane.showMessageDialog(this,
                        "This guest cannot be deleted because they have reservations on record.",
                        "Delete failed", JOptionPane.WARNING_MESSAGE);
            }
        }    
    }//GEN-LAST:event_btnDeleteGuestActionPerformed

    private void btnClearGuestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearGuestActionPerformed
        // TODO add your handling code here:
        clearGuestFields();
    }

    private void clearGuestFields() {
        txtGuestId.setText("");
        txtFullName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        selectedGuestId = 0;
    }//GEN-LAST:event_btnClearGuestActionPerformed

    private void txtFullNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFullNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFullNameActionPerformed

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEmailActionPerformed

    private void txtPhoneActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPhoneActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPhoneActionPerformed

    private void btnSearchGuestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchGuestActionPerformed
        // TODO add your handling code here:
        GuestDAO dao = new GuestDAO();
        Guest g = dao.searchGuest(txtSearchGuest.getText());
        DefaultTableModel model = (DefaultTableModel) tblGuests.getModel();
        model.setRowCount(0);
        if (g != null) {
            model.addRow(new Object[]{g.getGuestId(), g.getFullName(), g.getPhone(), g.getEmail(), g.getAddress()});
        } else {
            JOptionPane.showMessageDialog(this, "No guest found.");
            loadGuestTable();
        }
    }//GEN-LAST:event_btnSearchGuestActionPerformed

    private void btnGuestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuestActionPerformed
        // TODO add your handling code here:
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "GUEST_CARD");
    }//GEN-LAST:event_btnGuestActionPerformed

    private void btnBookReservationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookReservationActionPerformed
     
       try {
            String guestSelection = (String) cmbGuest.getSelectedItem();
            String roomSelection = (String) cmbRoom.getSelectedItem();
            if (guestSelection == null || roomSelection == null) {
                JOptionPane.showMessageDialog(this, "Please select a guest and room.");
                return;
            }

            int guestId = Integer.parseInt(guestSelection.split(" - ")[0]);
            String guestName = guestSelection.split(" - ")[1];
            int roomNo = Integer.parseInt(roomSelection.split(" - ")[0]);
            String roomType = roomSelection.split(" - ")[1];

            String checkIn = txtCheckIn.getText().trim();
            String checkOut = txtCheckOut.getText().trim();

            java.time.LocalDate inDate;
            java.time.LocalDate outDate;
            try {
                inDate = java.time.LocalDate.parse(checkIn);
                outDate = java.time.LocalDate.parse(checkOut);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Please enter valid dates in the format yyyy-MM-dd.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!outDate.isAfter(inDate)) {
                JOptionPane.showMessageDialog(this, "Check-out date must be after check-in date.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (inDate.isBefore(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Check-in date cannot be in the past.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int nights;
            try {
                nights = Integer.parseInt(txtNights.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Nights must be a whole number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (nights <= 0) {
                JOptionPane.showMessageDialog(this, "Nights must be greater than 0.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ReservationDAO dao = new ReservationDAO();

            if (dao.isRoomUnderMaintenance(roomNo)) {
                JOptionPane.showMessageDialog(this, "That room is under maintenance and cannot be booked.");
                return;
            }

            if (dao.hasOverlap(roomNo, checkIn, checkOut)) {
                JOptionPane.showMessageDialog(this, "This room is already booked for those dates.");
                return;
            }

            double total = Double.parseDouble(txtTotalAmount.getText().replace("R", ""));

            Reservation r = new Reservation(0, guestId, guestName, roomNo, roomType, checkIn, checkOut, nights, total, "Confirmed");
            dao.addReservation(r);
            JOptionPane.showMessageDialog(this, "Reservation booked.");
            loadReservationTable();
            clearReservationFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please fill all fields correctly.");
        }   
    }//GEN-LAST:event_btnBookReservationActionPerformed

    private void btnCancelReservationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelReservationActionPerformed
        // TODO add your handling code here:
        if (selectedResId == 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel this reservation?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            ReservationDAO dao = new ReservationDAO();
            if (dao.cancelReservation(selectedResId)) {
                JOptionPane.showMessageDialog(this, "Reservation cancelled.");
                loadReservationTable();
                selectedResId = 0;
            }
        }
    }//GEN-LAST:event_btnCancelReservationActionPerformed

    private void btnClearReservationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearReservationActionPerformed
        // TODO add your handling code here:
        clearReservationFields();
    }

    private void clearReservationFields() {
        txtCheckIn.setText("");
        txtCheckOut.setText("");
        txtNights.setText("1");
        txtTotalAmount.setText("R0");
    }//GEN-LAST:event_btnClearReservationActionPerformed

    private void txtTotalAmountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalAmountActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalAmountActionPerformed

    private void txtNightsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNightsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNightsActionPerformed

    private void btnSearchReservationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchReservationActionPerformed
        // TODO add your handling code here:
        ReservationDAO dao = new ReservationDAO();
        List<Reservation> results = dao.searchReservation(txtSearchReservation.getText());
        DefaultTableModel model = (DefaultTableModel) tblReservations.getModel();
        model.setRowCount(0);
        if (!results.isEmpty()) {
            for (Reservation r : results) {
                model.addRow(new Object[]{r.getResId(), r.getGuestName(), r.getRoomNo(), r.getCheckIn(), r.getCheckOut(), r.getStatus()});
            }
        } else {
            JOptionPane.showMessageDialog(this, "No reservations found.");
            loadReservationTable();
        }
    }//GEN-LAST:event_btnSearchReservationActionPerformed

    private void txtCheckInFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCheckInFocusLost
        // TODO add your handling code here:
        recalculateReservation();
    }//GEN-LAST:event_txtCheckInFocusLost

    private void txtCheckOutFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCheckOutFocusLost
        // TODO add your handling code here:
        recalculateReservation();
    }//GEN-LAST:event_txtCheckOutFocusLost

    private void cmbRoomItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbRoomItemStateChanged
        // TODO add your handling code here:
        recalculateReservation();
    }//GEN-LAST:event_cmbRoomItemStateChanged

    private void btnReservationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReservationActionPerformed
        // TODO add your handling code here:
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "RESERVATION_CARD");
    }//GEN-LAST:event_btnReservationActionPerformed

    private void tblReservationsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblReservationsMouseClicked
        // TODO add your handling code here:
        int row = tblReservations.getSelectedRow();
        if (row >= 0) {
            selectedResId = Integer.parseInt(tblReservations.getValueAt(row, 0).toString());
            String roomNoStr = tblReservations.getValueAt(row, 2).toString();
            txtCheckIn.setText(tblReservations.getValueAt(row, 3).toString());
            txtCheckOut.setText(tblReservations.getValueAt(row, 4).toString());

            // select matching room in dropdown
            for (int i = 0; i < cmbRoom.getItemCount(); i++) {
                if (cmbRoom.getItemAt(i).toString().startsWith(roomNoStr + " - ")) {
                    cmbRoom.setSelectedIndex(i);
                    break;
                }
            }
            recalculateReservation();
        }
    }//GEN-LAST:event_tblReservationsMouseClicked

    private void btnCheckAvailabilityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckAvailabilityActionPerformed
        
String checkIn = txtAvailCheckIn.getText().trim();
        String checkOut = txtAvailCheckOut.getText().trim();
        String selectedType = (String) cmbAvailRoomType.getSelectedItem();

        java.time.LocalDate inDate;
        java.time.LocalDate outDate;
        try {
            inDate = java.time.LocalDate.parse(checkIn);
            outDate = java.time.LocalDate.parse(checkOut);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter valid dates in the format yyyy-MM-dd.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!outDate.isAfter(inDate)) {
            JOptionPane.showMessageDialog(this, "Check-out date must be after check-in date.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        RoomDAO roomDao = new RoomDAO();
        ReservationDAO resDao = new ReservationDAO();

        DefaultTableModel model = (DefaultTableModel) tblAvailableRooms.getModel();
        model.setRowCount(0);

        for (Room r : roomDao.getAllRooms()) {
            boolean typeMatches = selectedType.equals("All Types") || r.getRoomType().equalsIgnoreCase(selectedType);
            boolean inService = !"Maintenance".equalsIgnoreCase(r.getStatus());
            boolean isFree = !resDao.hasOverlap(r.getRoomNo(), checkIn, checkOut);

            if (typeMatches && inService && isFree) {
                model.addRow(new Object[]{r.getRoomNo(), r.getRoomType(), "R" + r.getPrice(), "Available", r.getDescription()});
            }
        }

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No rooms available for these dates.");
        }
    }//GEN-LAST:event_btnCheckAvailabilityActionPerformed

    private void txtAvailCheckOutFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtAvailCheckOutFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAvailCheckOutFocusLost

    private void txtAvailCheckInFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtAvailCheckInFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAvailCheckInFocusLost

    private void cmbAvailRoomTypeItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbAvailRoomTypeItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAvailRoomTypeItemStateChanged

    private void btnAddMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddMaintenanceActionPerformed
        // TODO add your handling code here:
        String description = txtMaintDescription.getText().trim();
        String reportedDate = txtReportedDate.getText().trim();

        // Check for empty fields using StringBuilder
        StringBuilder missingFields = new StringBuilder();
        if (description.isEmpty() || description.equals("Write description...")) {
            missingFields.append("- Description\n");
        }
        if (reportedDate.isEmpty()) {
            missingFields.append("- Reported Date\n");
        }

        if (missingFields.length() > 0) {
            JOptionPane.showMessageDialog(this, "The following fields cannot be empty:\n" + missingFields.toString(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check date format
        try {
            java.time.LocalDate.parse(reportedDate);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter the reported date in the format yyyy-MM-dd.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int roomNo = Integer.parseInt((String) cmbMaintRoomNo.getSelectedItem());
        Maintenance m = new Maintenance("", cmbMaintType.getSelectedItem().toString(), description,
                reportedDate, cmbStaffAssigned.getSelectedItem().toString(),
                roomNo, cmbMaintStatus.getSelectedItem().toString());
        MaintenanceDAO dao = new MaintenanceDAO();
        dao.addMaintenance(m);
        JOptionPane.showMessageDialog(this, "Maintenance record added.");
        loadMaintenanceTable();
        clearMaintenanceFields();
    }//GEN-LAST:event_btnAddMaintenanceActionPerformed

    private void btnUpdateMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateMaintenanceActionPerformed
        // TODO add your handling code here:
        if (selectedMaintId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a record first.");
            return;
        }
        String description = txtMaintDescription.getText().trim();
        String reportedDate = txtReportedDate.getText().trim();

        // Check for empty fields using StringBuilder
        StringBuilder missingFields = new StringBuilder();
        if (description.isEmpty() || description.equals("Write description...")) {
            missingFields.append("- Description\n");
        }
        if (reportedDate.isEmpty()) {
            missingFields.append("- Reported Date\n");
        }

        if (missingFields.length() > 0) {
            JOptionPane.showMessageDialog(this, "The following fields cannot be empty:\n" + missingFields.toString(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check date format
        try {
            java.time.LocalDate.parse(reportedDate);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter the reported date in the format yyyy-MM-dd.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int roomNo = Integer.parseInt((String) cmbMaintRoomNo.getSelectedItem());
        Maintenance m = new Maintenance(selectedMaintId, cmbMaintType.getSelectedItem().toString(), description,
                reportedDate, cmbStaffAssigned.getSelectedItem().toString(),
                roomNo, cmbMaintStatus.getSelectedItem().toString());
        MaintenanceDAO dao = new MaintenanceDAO();
        if (dao.updateMaintenance(m)) {
            JOptionPane.showMessageDialog(this, "Record updated.");
            loadMaintenanceTable();
            clearMaintenanceFields();
        }
    }//GEN-LAST:event_btnUpdateMaintenanceActionPerformed

    private void btnDeleteMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteMaintenanceActionPerformed
        // TODO add your handling code here:
        if (selectedMaintId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a record first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            MaintenanceDAO dao = new MaintenanceDAO();
            if (dao.deleteMaintenance(selectedMaintId)) {
                JOptionPane.showMessageDialog(this, "Record deleted.");
                loadMaintenanceTable();
                clearMaintenanceFields();
            }
        }
    }//GEN-LAST:event_btnDeleteMaintenanceActionPerformed

    private void btnClearMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearMaintenanceActionPerformed
        // TODO add your handling code here:
        clearMaintenanceFields();
    }

    private void clearMaintenanceFields() {
        txtMaintId.setText("");
        txtMaintDescription.setText("");
        txtReportedDate.setText("");
        selectedMaintId = "";

    }//GEN-LAST:event_btnClearMaintenanceActionPerformed

    private void txtMaintIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaintIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaintIdActionPerformed

    private void cmbStaffAssignedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStaffAssignedActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStaffAssignedActionPerformed

    private void btnSearchMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchMaintenanceActionPerformed
        // TODO add your handling code here:
        MaintenanceDAO dao = new MaintenanceDAO();
        Maintenance m = dao.searchMaintenance(txtSearchMaintenance.getText());
        DefaultTableModel model = (DefaultTableModel) tblMaintenance.getModel();
        model.setRowCount(0);
        if (m != null) {
            model.addRow(new Object[]{m.getMaintId(), m.getType(), m.getDescription(), m.getReportedDate(), m.getStaffAssigned(), m.getRoomNo(), m.getStatus()});
        } else {
            JOptionPane.showMessageDialog(this, "No maintenance record found.");
            loadMaintenanceTable();
        }
    }//GEN-LAST:event_btnSearchMaintenanceActionPerformed

    private void btnAvailabilityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvailabilityActionPerformed
        // TODO add your handling code here:
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "AVAILABILITY_CARD");
    }//GEN-LAST:event_btnAvailabilityActionPerformed

    private void tblMaintenanceMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblMaintenanceMouseClicked
        // TODO add your handling code here:
        int row = tblMaintenance.getSelectedRow();
        if (row >= 0) {
            selectedMaintId = tblMaintenance.getValueAt(row, 0).toString();
            txtMaintId.setText(selectedMaintId);
            cmbMaintType.setSelectedItem(tblMaintenance.getValueAt(row, 1).toString());
            txtMaintDescription.setText(tblMaintenance.getValueAt(row, 2).toString());
            txtReportedDate.setText(tblMaintenance.getValueAt(row, 3).toString());
            cmbStaffAssigned.setSelectedItem(tblMaintenance.getValueAt(row, 4).toString());
            cmbMaintRoomNo.setSelectedItem(tblMaintenance.getValueAt(row, 5).toString());
            cmbMaintStatus.setSelectedItem(tblMaintenance.getValueAt(row, 6).toString());
        }
    }//GEN-LAST:event_tblMaintenanceMouseClicked

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Login login = new Login();
            login.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void txtSearchGuestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchGuestActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchGuestActionPerformed

    private void txtSearchRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchRoomActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchRoomActionPerformed

    private void txtSearchMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchMaintenanceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchMaintenanceActionPerformed

    private void tblGuestsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblGuestsMouseClicked
        // TODO add your handling code here:
        int row = tblGuests.getSelectedRow();
        if (row >= 0) {
            selectedGuestId = Integer.parseInt(tblGuests.getValueAt(row, 0).toString());
            txtGuestId.setText(String.valueOf(selectedGuestId));
            txtFullName.setText(tblGuests.getValueAt(row, 1).toString());
            txtPhone.setText(tblGuests.getValueAt(row, 2).toString());
            txtEmail.setText(tblGuests.getValueAt(row, 3).toString());
            txtAddress.setText(tblGuests.getValueAt(row, 4).toString());
        }
    }//GEN-LAST:event_tblGuestsMouseClicked

    private void btnUpdateReservationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateReservationActionPerformed
        
        if (selectedResId == 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first.");
            return;
        }
        try {
            String roomSelection = (String) cmbRoom.getSelectedItem();
            int roomNo = Integer.parseInt(roomSelection.split(" - ")[0]);
            String checkIn = txtCheckIn.getText().trim();
            String checkOut = txtCheckOut.getText().trim();

            java.time.LocalDate inDate;
            java.time.LocalDate outDate;
            try {
                inDate = java.time.LocalDate.parse(checkIn);
                outDate = java.time.LocalDate.parse(checkOut);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Please enter valid dates in the format yyyy-MM-dd.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!outDate.isAfter(inDate)) {
                JOptionPane.showMessageDialog(this, "Check-out date must be after check-in date.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double total = Double.parseDouble(txtTotalAmount.getText().replace("R", ""));

            ReservationDAO dao = new ReservationDAO();

            if (dao.hasOverlapExcluding(selectedResId, roomNo, checkIn, checkOut)) {
                JOptionPane.showMessageDialog(this, "Those dates clash with another reservation for that room.");
                return;
            }

            if (dao.updateReservation(selectedResId, roomNo, checkIn, checkOut, total)) {
                JOptionPane.showMessageDialog(this, "Reservation updated.");
                loadReservationTable();
                selectedResId = 0;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please fill all fields correctly.");
        }
         
    }//GEN-LAST:event_btnUpdateReservationActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bntViewAll;
    private javax.swing.JButton btnAddGuest;
    private javax.swing.JButton btnAddMaintenance;
    private javax.swing.JButton btnAddRoom;
    private javax.swing.JButton btnAvailability;
    private javax.swing.JButton btnBookReservation;
    private javax.swing.JButton btnCancelReservation;
    private javax.swing.JButton btnCheckAvailability;
    private javax.swing.JButton btnClearGuest;
    private javax.swing.JButton btnClearMaintenance;
    private javax.swing.JButton btnClearReservation;
    private javax.swing.JButton btnClearRoom;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnDeleteGuest;
    private javax.swing.JButton btnDeleteMaintenance;
    private javax.swing.JButton btnDeleteRoom;
    private javax.swing.JButton btnGuest;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnMaintenance;
    private javax.swing.JButton btnReservation;
    private javax.swing.JButton btnRooms;
    private javax.swing.JToggleButton btnSearchGuest;
    private javax.swing.JToggleButton btnSearchMaintenance;
    private javax.swing.JToggleButton btnSearchReservation;
    private javax.swing.JToggleButton btnSearchRoom;
    private javax.swing.JButton btnUpdateGuest;
    private javax.swing.JButton btnUpdateMaintenance;
    private javax.swing.JButton btnUpdateReservation;
    private javax.swing.JButton btnUpdateRoom;
    private javax.swing.JComboBox<String> cmbAvailRoomType;
    private javax.swing.JComboBox<String> cmbGuest;
    private javax.swing.JComboBox<String> cmbMaintRoomNo;
    private javax.swing.JComboBox<String> cmbMaintStatus;
    private javax.swing.JComboBox<String> cmbMaintType;
    private javax.swing.JComboBox<String> cmbRoom;
    private javax.swing.JComboBox<String> cmbRoomType;
    private javax.swing.JComboBox<String> cmbStaffAssigned;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JLabel lblAvailableRoomsCaption;
    private javax.swing.JLabel lblAvailableRoomsValue;
    private javax.swing.JLabel lblReservationsCaption;
    private javax.swing.JLabel lblReservationsValue;
    private javax.swing.JLabel lblRevenueCaption;
    private javax.swing.JLabel lblRevenueValue;
    private javax.swing.JLabel lblTotalRoomsCaption;
    private javax.swing.JLabel lblTotalRoomsValue;
    private javax.swing.JPanel pnlAvailability;
    private javax.swing.JPanel pnlAvailableRooms;
    private javax.swing.JPanel pnlDashboard;
    private javax.swing.JPanel pnlGuest;
    private javax.swing.JPanel pnlMaintenance;
    private javax.swing.JPanel pnlReservation;
    private javax.swing.JPanel pnlReservationsValue;
    private javax.swing.JPanel pnlRevenue;
    private javax.swing.JPanel pnlRooms;
    private javax.swing.JPanel pnlTotalRooms;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JTable tblAvailableRooms;
    private javax.swing.JTable tblGuests;
    private javax.swing.JTable tblMaintenance;
    private javax.swing.JTable tblRecentReservations;
    private javax.swing.JTable tblReservations;
    private javax.swing.JTable tblRooms;
    private javax.swing.JTextArea txtAddress;
    private javax.swing.JTextField txtAvailCheckIn;
    private javax.swing.JTextField txtAvailCheckOut;
    private javax.swing.JTextField txtCheckIn;
    private javax.swing.JTextField txtCheckOut;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtGuestId;
    private javax.swing.JTextArea txtMaintDescription;
    private javax.swing.JTextField txtMaintId;
    private javax.swing.JTextField txtNights;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtReportedDate;
    private javax.swing.JTextField txtRoomNo;
    private javax.swing.JTextField txtSearchGuest;
    private javax.swing.JTextField txtSearchMaintenance;
    private javax.swing.JTextField txtSearchReservation;
    private javax.swing.JTextField txtSearchRoom;
    private javax.swing.JTextField txtTotalAmount;
    // End of variables declaration//GEN-END:variables
}
