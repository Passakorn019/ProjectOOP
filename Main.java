import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

// --- [เพิ่มหลักการ Abstraction] ---
// สร้าง Abstract Class เพื่อเป็นต้นแบบของเครื่องคำนวณภาษี
abstract class AbstractTaxCalculator {
    // บังคับให้คลาสลูกทุกคนต้องไปเขียนสูตรคำนวณเอาเอง
    public abstract double calculateTax(double netIncome);
}

// --- [เพิ่มหลักการ Polymorphism] ---
// คลาสลูกที่ 1: คำนวณภาษีแบบขั้นบันไดปกติ (พฤติกรรมแบบที่ 1)
class ProgressiveTaxCalculator extends AbstractTaxCalculator {
    @Override
    public double calculateTax(double netIncome) {
        double tax = 0;
        if (netIncome > 150000) {
            if (netIncome <= 300000) {
                tax += (netIncome - 150000) * 0.05;
            } else {
                tax += 150000 * 0.05;
                if (netIncome <= 500000) {
                    tax += (netIncome - 300000) * 0.10;
                } else {
                    tax += 200000 * 0.10;
                    tax += (netIncome - 500000) * 0.15;
                }
            }
        }
        return tax;
    }
}

// คลาสลูกที่ 2: คำนวณแบบเหมาจ่าย 5% ทุกช่วงรายได้ (พฤติกรรมแบบที่ 2 - เอาไว้โชว์ Polymorphism)
class FlatTaxCalculator extends AbstractTaxCalculator {
    @Override
    public double calculateTax(double netIncome) {
        return netIncome * 0.05; // คิด 5% เท่ากันหมด
    }
}

// คลาสหน้าต่างโปรแกรม EasyTax
public class Main extends JFrame {

    // กำหนดโทนสี
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219); // สีฟ้าสดใส
    private static final Color TEXT_COLOR = new Color(44, 62, 80); // สีน้ำเงินเข้มเกือบดำ
    private static final Font LABEL_FONT = new Font("Tahoma", Font.PLAIN, 14);
    private static final Font RESULT_FONT = new Font("Tahoma", Font.BOLD, 16);
    private static final Font TITLE_FONT = new Font("Tahoma", Font.BOLD, 22);
    private JTextField txtName, txtIncome, txtDeduction;
    private JLabel lblResult;
    private JButton btnCalculate;
    private AbstractTaxCalculator calculator;
    private DecimalFormat moneyFormat;

    public Main() {
        calculator = new ProgressiveTaxCalculator();
        moneyFormat = new DecimalFormat("#,##0.00");

        setTitle("EasyTax - โปรแกรมคำนวณภาษี");
        setSize(450, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // กลางจอ
        getContentPane().setBackground(Color.WHITE); // พื้นหลังขาว

        // ัดวางหน้าต่างแบบ BorderLayout แบ่งโซน บน, กลาง, ล่าง
        setLayout(new BorderLayout());

        // Header
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        pnlHeader.setBackground(PRIMARY_COLOR); // สีพื้นหลังส่วนหัว

        // เพิ่มไอคอน (สมมติใช้ไอคอนพื้นฐานเป็นรูปสกุลเงิน)
        Icon moneyIcon = UIManager.getIcon("FileView.hardDriveIcon");
        JLabel lblIcon = new JLabel(moneyIcon);
        pnlHeader.add(lblIcon);

        JLabel lblTitle = new JLabel("EasyTax");
        lblTitle.setFont(TITLE_FONT);
        lblTitle.setForeground(Color.WHITE); // สีตัวอักษรส่วนหัว
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        // ช่องกรอกข้อมูล
        JPanel pnlBody = new JPanel(new GridBagLayout());
        pnlBody.setBackground(Color.WHITE);
        pnlBody.setBorder(new EmptyBorder(30, 40, 30, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; // ยืดตามแนวนอน
        gbc.insets = new Insets(10, 5, 10, 5); // ระยะห่างซ้ายขวา

        // ชื่อ
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.0; // ข้อความป้ายชื่อไม่ต้องขยาย
        pnlBody.add(createLabel("ชื่อผู้เสียภาษี:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0; // <<< กุญแจสำคัญ! สั่งให้ช่องกรอกนี้ขยายเต็มพื้นที่ที่เหลือ
        txtName = createTextField(20);
        pnlBody.add(txtName, gbc);

        //รายได้
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0.0;
        pnlBody.add(createLabel("รายได้ต่อปี (บาท):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0; // <<< สั่งให้ช่องกรอกขยาย
        txtIncome = createTextField(20);
        pnlBody.add(txtIncome, gbc);

        //ค่าลดหย่อน
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0.0;
        pnlBody.add(createLabel("ค่าลดหย่อน (บาท):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0; // <<< สั่งให้ช่องกรอกขยาย
        txtDeduction = createTextField(20);
        pnlBody.add(txtDeduction, gbc);

        add(pnlBody, BorderLayout.CENTER);
        // Footer
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(new EmptyBorder(0, 40, 40, 40)); // Padding

        // ปุ่มคำนวณ
        btnCalculate = new JButton("คำนวณภาษีของคุณ");
        btnCalculate.setFont(new Font("Tahoma", Font.BOLD, 16));
        btnCalculate.setForeground(Color.WHITE);
        btnCalculate.setBackground(PRIMARY_COLOR);
        btnCalculate.setFocusPainted(false); // เอาเส้นประตอนกดออก
        btnCalculate.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0)); // Padding ปุ่ม
        pnlFooter.add(btnCalculate, BorderLayout.NORTH);

        // พื้นที่แสดงผลลัพธ์
        JPanel pnlResult = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        pnlResult.setBackground(new Color(236, 240, 241)); // สีพื้นหลังอ่อนๆ สำหรับผลลัพธ์
        pnlResult.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1)); // เส้นขอบสีเทา
        lblResult = new JLabel("ผลลัพธ์จะแสดงตรงนี้", SwingConstants.CENTER);
        lblResult.setFont(RESULT_FONT);
        lblResult.setForeground(TEXT_COLOR);
        pnlResult.add(lblResult);
        pnlFooter.add(pnlResult, BorderLayout.CENTER);

        add(pnlFooter, BorderLayout.SOUTH);

        // Event Handling (เหมือนเดิม)
        btnCalculate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actionCalculate();
            }
        });
    }

    // Helper method สำหรับสร้าง Label
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_COLOR);
        return label;
    }

    // Helper method สำหรับสร้าง TextField พร้อมตกแต่ง
    private JTextField createTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(LABEL_FONT);
        textField.setBorder(BorderFactory.createCompoundBorder(
                textField.getBorder(),
                BorderFactory.createEmptyBorder(5, 5, 5, 5) // เพิ่ม Padding ข้างในช่องกรอก
        ));
        return textField;
    }

    // เมธอดทำงานเมื่อกดปุ่ม (ปรับปรุงการแสดงผล)
    private void actionCalculate() {
        try {
            String name = txtName.getText();
            // ตรวจสอบว่ากรอกข้อมูลครบไหม
            if (name.isEmpty() || txtIncome.getText().isEmpty() || txtDeduction.getText().isEmpty()) {
                throw new Exception("กรุณากรอกข้อมูลให้ครบทุกช่อง");
            }

            double income = Double.parseDouble(txtIncome.getText());
            double deduction = Double.parseDouble(txtDeduction.getText());

            double netIncome = Math.max(income - deduction, 0);
            double tax = calculator.calculateTax(netIncome);

            // แสดงผลลัพธ์แบบจัดรูปแบบสวยงาม
            lblResult.setText(String.format("คุณ %s ต้องจ่ายภาษี: %s บาท", name, moneyFormat.format(tax)));
            lblResult.setForeground(tax > 0 ? Color.RED : new Color(39, 174, 96)); // สีแดงถ้ามีภาษี สีเขียวถ้าไม่มี

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "กรุณากรอกตัวเลขให้ถูกต้องในช่องรายได้และค่าลดหย่อน!", "ข้อมูลไม่ถูกต้อง", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "ข้อผิดพลาด", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- 3. จุดเริ่มต้นรันโปรแกรม ---
    public static void main(String[] args) {
        // [สำคัญ!] โหลด FlatLaf Look and Feel
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf"); // เลือกใช้ธีมสว่าง
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Main().setVisible(true);
            }
        });
    }
}