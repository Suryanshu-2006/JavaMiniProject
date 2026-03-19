package supermarket;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BillingSystemGUI extends JFrame {

    private DatabaseManager dbManager;
    private ArrayList<CartItem> cart;

    private JPanel cartItemsContainer;
    private JLabel lblSubtotalVal, lblTaxVal, lblTotalVal;
    
    private double currentSubtotal = 0.0;
    private final double TAX_RATE = 0.05;

    private final Color bgColor = Color.WHITE;
    private final Color tealColor = new Color(0, 128, 128);
    private final Color textBlack = new Color(40, 40, 40);
    private final Color textGray = new Color(140, 140, 140);

    private Image logoImg;
    private Map<String, Image> productImages;

    public BillingSystemGUI() {
        dbManager = new DatabaseManager();
        cart = new ArrayList<>();
        productImages = new HashMap<>();

        try {
            logoImg = new ImageIcon("images/pillai_logo.png").getImage();
        } catch (Exception e) {}
        
        preloadProductImages();

        setTitle("Pillai Supermarket POS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(bgColor);
        setLayout(new BorderLayout());

        UIManager.put("ScrollBar.thumb", new Color(220, 220, 220));

        // --- LEFT PANEL (Products Grid) ---
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(bgColor);

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        headerPanel.setBackground(bgColor);
        if (logoImg != null) {
            headerPanel.add(new JLabel(new ImageIcon(logoImg.getScaledInstance(60, 60, Image.SCALE_SMOOTH))));
        }
        JLabel lblHeader = new JLabel("Pillai Supermarket");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblHeader.setForeground(tealColor);
        headerPanel.add(lblHeader);
        leftPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 5, 15, 15));
        gridPanel.setBackground(bgColor);
        gridPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        List<Product> products = dbManager.getAllProducts();
        for (Product p : products) {
            gridPanel.add(createProductCard(p));
        }

        JScrollPane gridScroll = new JScrollPane(gridPanel);
        gridScroll.setBorder(null);
        gridScroll.getVerticalScrollBar().setUnitIncrement(16);
        leftPanel.add(gridScroll, BorderLayout.CENTER);

        // --- RIGHT PANEL (Cart Sidebar) ---
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(420, 0));
        rightPanel.setBackground(bgColor);
        rightPanel.setBorder(new MatteBorder(0, 1, 0, 0, new Color(230, 230, 230)));

        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setBackground(bgColor);
        cartHeader.setBorder(new EmptyBorder(25, 25, 15, 25));
        
        JLabel lblCartTitle = new JLabel("Shopping Cart");
        lblCartTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblCartTitle.setForeground(textBlack);
        cartHeader.add(lblCartTitle, BorderLayout.WEST);
        
        rightPanel.add(cartHeader, BorderLayout.NORTH);

        cartItemsContainer = new JPanel();
        cartItemsContainer.setLayout(new BoxLayout(cartItemsContainer, BoxLayout.Y_AXIS));
        cartItemsContainer.setBackground(bgColor);
        
        JScrollPane cartScroll = new JScrollPane(cartItemsContainer);
        cartScroll.setBorder(null);
        cartScroll.getVerticalScrollBar().setUnitIncrement(16);
        cartScroll.getViewport().setBackground(bgColor);
        rightPanel.add(cartScroll, BorderLayout.CENTER);

        // --- BOTTOM PANEL SUMMARY ---
        JPanel cartFooter = new JPanel(new BorderLayout());
        cartFooter.setBackground(bgColor);
        cartFooter.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(235, 235, 235)),
            new EmptyBorder(20, 25, 25, 25)
        ));

        JPanel summaryPanel = new JPanel(new GridLayout(3, 1, 0, 12));
        summaryPanel.setBackground(bgColor);

        Font summaryFont = new Font("Segoe UI", Font.PLAIN, 15);
        Font boldSummaryFont = new Font("Segoe UI", Font.BOLD, 15);

        lblSubtotalVal = new JLabel("$0.00", SwingConstants.RIGHT); lblSubtotalVal.setFont(boldSummaryFont);
        summaryPanel.add(createSummaryRow("Sub Total", lblSubtotalVal, summaryFont, textGray));
        
        lblTaxVal = new JLabel("$0.00", SwingConstants.RIGHT); lblTaxVal.setFont(boldSummaryFont);
        summaryPanel.add(createSummaryRow("Taxes (5%)", lblTaxVal, summaryFont, textGray));
        
        lblTotalVal = new JLabel("$0.00", SwingConstants.RIGHT); 
        lblTotalVal.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        lblTotalVal.setForeground(tealColor);
        summaryPanel.add(createSummaryRow("Total", lblTotalVal, new Font("Segoe UI", Font.BOLD, 18), textBlack));

        cartFooter.add(summaryPanel, BorderLayout.CENTER);

        JButton btnPlaceOrder = new JButton("CHECKOUT");
        btnPlaceOrder.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnPlaceOrder.setBackground(tealColor);
        btnPlaceOrder.setForeground(Color.WHITE);
        btnPlaceOrder.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnPlaceOrder.setPreferredSize(new Dimension(380, 50));
        btnPlaceOrder.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPlaceOrder.setBorder(new EmptyBorder(0, 0, 0, 0));
        btnPlaceOrder.addActionListener(e -> initiateCheckout());

        JPanel orderBtnWrapper = new JPanel(new BorderLayout());
        orderBtnWrapper.setBackground(bgColor);
        orderBtnWrapper.setBorder(new EmptyBorder(25, 0, 0, 0));
        orderBtnWrapper.add(btnPlaceOrder, BorderLayout.CENTER);

        cartFooter.add(orderBtnWrapper, BorderLayout.SOUTH);
        rightPanel.add(cartFooter, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        updateCartUI();
    }

    private JPanel createSummaryRow(String labelText, JLabel valueComponent, Font labelFont, Color labelColor) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(bgColor);
        
        JLabel lblLeft = new JLabel(labelText);
        lblLeft.setFont(labelFont);
        lblLeft.setForeground(labelColor);

        row.add(lblLeft, BorderLayout.WEST);
        row.add(valueComponent, BorderLayout.EAST);
        return row;
    }

    private void preloadProductImages() {
        String dirPath = "images";
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory()) return;

        File[] files = dir.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            String name = file.getName();
            String pid = "";
            if (name.startsWith("img_apple")) pid = "101";
            else if (name.startsWith("img_milk")) pid = "102";
            else if (name.startsWith("img_bread")) pid = "103";
            else if (name.startsWith("img_eggs")) pid = "104";
            else if (name.startsWith("img_rice")) pid = "105";
            else if (name.startsWith("img_banana")) pid = "106";
            else if (name.startsWith("img_spinach")) pid = "107";
            else if (name.startsWith("img_almond_butter")) pid = "108";
            else if (name.startsWith("img_yogurt")) pid = "109";
            else if (name.startsWith("img_chocolate")) pid = "110";
            else if (name.startsWith("img_coffee")) pid = "111";
            else if (name.startsWith("img_tea")) pid = "112";
            else if (name.startsWith("img_pasta")) pid = "113";
            else if (name.startsWith("img_olive_oil")) pid = "114";
            else if (name.startsWith("img_shampoo")) pid = "115";
            
            if (!pid.isEmpty()) {
                productImages.put(pid, new ImageIcon(file.getAbsolutePath()).getImage());
            }
        }
    }

    private JPanel createProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(240, 240, 240), 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel imgLabel;
        Image pImage = productImages.get(p.getId());
        if (pImage != null) {
            Image scaled = pImage.getScaledInstance(110, 110, Image.SCALE_SMOOTH);
            imgLabel = new JLabel(new ImageIcon(scaled), SwingConstants.CENTER);
        } else {
            imgLabel = new JLabel("NO IMAGE", SwingConstants.CENTER);
        }
        card.add(imgLabel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 3));
        infoPanel.setBackground(Color.WHITE);
        JLabel nameLbl = new JLabel(p.getName(), SwingConstants.CENTER);
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLbl.setForeground(textBlack);
        
        JLabel priceLbl = new JLabel("$" + String.format("%.2f", p.getPrice()), SwingConstants.CENTER);
        priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        priceLbl.setForeground(tealColor);
        
        infoPanel.add(nameLbl);
        infoPanel.add(priceLbl);
        card.add(infoPanel, BorderLayout.CENTER);

        JButton btnAdd = new JButton("ADD TO CART");
        btnAdd.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnAdd.setBackground(Color.WHITE);
        btnAdd.setForeground(tealColor);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setBorder(new LineBorder(tealColor, 1, true));
        btnAdd.setPreferredSize(new Dimension(0, 32));
        btnAdd.addActionListener(e -> addProductToCart(p));
        
        card.add(btnAdd, BorderLayout.SOUTH);

        return card;
    }

    private void addProductToCart(Product p) {
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getProduct().getId().equals(p.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                found = true;
                break;
            }
        }
        if (!found) {
            cart.add(new CartItem(p, 1));
        }
        updateCartUI();
    }

    private void updateCartUI() {
        cartItemsContainer.removeAll();
        currentSubtotal = 0.0;

        for (CartItem item : cart) {
            currentSubtotal += item.getSubtotal();
            
            // Minimalist horizontal row for each cart item
            JPanel itemPanel = new JPanel(new BorderLayout(15, 0));
            itemPanel.setBackground(bgColor);
            itemPanel.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(245, 245, 245)),
                new EmptyBorder(15, 25, 15, 25)
            ));

            Image pImage = productImages.get(item.getProduct().getId());
            if (pImage != null) {
                Image scaled = pImage.getScaledInstance(55, 55, Image.SCALE_SMOOTH);
                JLabel imgLbl = new JLabel(new ImageIcon(scaled));
                itemPanel.add(imgLbl, BorderLayout.WEST);
            }

            JPanel centerInfo = new JPanel(new GridLayout(2, 1, 0, 2));
            centerInfo.setBackground(bgColor);
            JLabel nameLbl = new JLabel(item.getProduct().getName());
            nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            nameLbl.setForeground(textBlack);
            
            JLabel priceLbl = new JLabel("$" + String.format("%.2f", item.getProduct().getPrice()));
            priceLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            priceLbl.setForeground(textGray);
            
            centerInfo.add(nameLbl);
            centerInfo.add(priceLbl);
            itemPanel.add(centerInfo, BorderLayout.CENTER);

            // Right side: minimalist qty controls and subtotal
            JPanel rightControls = new JPanel(new BorderLayout());
            rightControls.setBackground(bgColor);
            
            JPanel counterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            counterPanel.setBackground(bgColor);
            
            JButton btnMinus = createStepperButton("-");
            JLabel lblQty = new JLabel(String.valueOf(item.getQuantity()), SwingConstants.CENTER);
            lblQty.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblQty.setForeground(textBlack);
            lblQty.setPreferredSize(new Dimension(20, 25));
            
            JButton btnPlus = createStepperButton("+");
            
            btnMinus.addActionListener(e -> {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    cart.remove(item);
                }
                updateCartUI();
            });
            btnPlus.addActionListener(e -> {
                item.setQuantity(item.getQuantity() + 1);
                updateCartUI();
            });

            counterPanel.add(btnMinus);
            counterPanel.add(lblQty);
            counterPanel.add(btnPlus);

            JLabel subtotalLbl = new JLabel("$" + String.format("%.2f", item.getSubtotal()));
            subtotalLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
            subtotalLbl.setForeground(textBlack);
            subtotalLbl.setHorizontalAlignment(SwingConstants.RIGHT);
            subtotalLbl.setBorder(new EmptyBorder(5, 0, 0, 0));

            rightControls.add(counterPanel, BorderLayout.NORTH);
            rightControls.add(subtotalLbl, BorderLayout.SOUTH);

            itemPanel.add(rightControls, BorderLayout.EAST);
            cartItemsContainer.add(itemPanel);
        }

        if(cart.isEmpty()) {
            JPanel emptyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            emptyPanel.setBackground(bgColor);
            emptyPanel.setBorder(new EmptyBorder(40, 0, 0, 0));
            JLabel emptyLbl = new JLabel("Cart is currently empty.");
            emptyLbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            emptyLbl.setForeground(textGray);
            emptyPanel.add(emptyLbl);
            cartItemsContainer.add(emptyPanel);
        }

        double tax = currentSubtotal * TAX_RATE;
        double total = currentSubtotal + tax;

        lblSubtotalVal.setText("$" + String.format("%.2f", currentSubtotal));
        lblTaxVal.setText("+$" + String.format("%.2f", tax));
        lblTotalVal.setText("$" + String.format("%.2f", total));

        cartItemsContainer.revalidate();
        cartItemsContainer.repaint();
    }

    private JButton createStepperButton(String text) {
        JButton btn = new JButton(text);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(24, 24));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setBackground(bgColor);
        btn.setForeground(textGray);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new LineBorder(new Color(220, 220, 220)));
        return btn;
    }

    private void initiateCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "Cart Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog paymentDialog = new JDialog(this, "Payment Type", true);
        paymentDialog.setSize(400, 300);
        paymentDialog.setLocationRelativeTo(this);
        paymentDialog.getContentPane().setBackground(bgColor);
        paymentDialog.setLayout(new BorderLayout());

        JLabel title = new JLabel("Choose Payment Method", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(new EmptyBorder(30, 0, 20, 0));
        paymentDialog.add(title, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        btnPanel.setBackground(bgColor);
        btnPanel.setBorder(new EmptyBorder(10, 40, 40, 40));

        JButton btnCard = new JButton("Pay via Wallet / Card");
        styleDialogBtn(btnCard);
        
        JButton btnCash = new JButton("Pay via Cash");
        styleDialogBtn(btnCash);

        btnPanel.add(btnCard);
        btnPanel.add(btnCash);
        
        paymentDialog.add(btnPanel, BorderLayout.CENTER);

        ActionListener proceedAction = e -> {
            paymentDialog.dispose();
            showEReceipt();
        };

        btnCard.addActionListener(proceedAction);
        btnCash.addActionListener(proceedAction);

        paymentDialog.setVisible(true);
    }

    private void styleDialogBtn(JButton btn) {
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setBackground(tealColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void showEReceipt() {
        double tax = currentSubtotal * TAX_RATE;
        double total = currentSubtotal + tax;

        dbManager.recordTransaction(total);
        ReceiptGenerator.generateReceipt(cart, total);

        JDialog receiptDialog = new JDialog(this, "E-Receipt", true);
        receiptDialog.setSize(450, 680);
        receiptDialog.setLocationRelativeTo(this);
        receiptDialog.getContentPane().setBackground(bgColor);
        receiptDialog.setLayout(new BorderLayout());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(bgColor);
        wrapper.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 15));
        headerPanel.setBackground(bgColor);
        JLabel title = new JLabel("E-Receipt", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        JPanel barcodePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);
                int x = 10;
                while (x < getWidth() - 10) {
                    int w = (int)(Math.random() * 4) + 1;
                    g.fillRect(x, 0, w, 80);
                    x += w + (int)(Math.random() * 5) + 2;
                }
            }
        };
        barcodePanel.setPreferredSize(new Dimension(400, 80));
        barcodePanel.setBackground(bgColor);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(barcodePanel, BorderLayout.CENTER);
        wrapper.add(headerPanel, BorderLayout.NORTH);

        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(bgColor);
        detailsPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        String orderId = "POS-" + (int)(Math.random()*100000) + "-TX";
        String date = new SimpleDateFormat("MMM dd, yyyy | hh:mm a").format(new Date());

        detailsPanel.add(createDetailRow("Transaction ID", orderId));
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        detailsPanel.add(createDetailRow("Register No.", "Terminal 01"));
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        detailsPanel.add(createDetailRow("Date", date));
        
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(500, 1));
        detailsPanel.add(sep);
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        detailsPanel.add(createDetailRow("Sub Total", "$" + String.format("%.2f", currentSubtotal)));
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        detailsPanel.add(createDetailRow("Taxes", "+$" + String.format("%.2f", tax)));
        
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JSeparator sep2 = new JSeparator();
        sep2.setMaximumSize(new Dimension(500, 1));
        detailsPanel.add(sep2);
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JPanel totalRow = createDetailRow("TOTAL", "$" + String.format("%.2f", total));
        for(Component c : totalRow.getComponents()) {
            c.setFont(new Font("Segoe UI", Font.BOLD, 22));
            if(c instanceof JLabel && ((JLabel)c).getText().startsWith("$")) {
                c.setForeground(tealColor);
            }
        }
        detailsPanel.add(totalRow);

        wrapper.add(detailsPanel, BorderLayout.CENTER);

        JButton btnDownload = new JButton("Download E-Receipt");
        btnDownload.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnDownload.setBackground(tealColor);
        btnDownload.setForeground(Color.WHITE);
        btnDownload.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnDownload.setPreferredSize(new Dimension(400, 50));
        btnDownload.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDownload.addActionListener(e -> {
            JOptionPane.showMessageDialog(receiptDialog, "Receipt saved as TXT file in project directory!");
            receiptDialog.dispose();
            cart.clear();
            updateCartUI();
        });

        wrapper.add(btnDownload, BorderLayout.SOUTH);
        receiptDialog.add(wrapper);

        receiptDialog.setVisible(true);
    }

    private JPanel createDetailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(bgColor);
        row.setMaximumSize(new Dimension(500, 25));
        
        JLabel lblLeft = new JLabel(label);
        lblLeft.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblLeft.setForeground(textGray);

        JLabel lblRight = new JLabel(value);
        lblRight.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblRight.setForeground(textBlack);

        row.add(lblLeft, BorderLayout.WEST);
        row.add(lblRight, BorderLayout.EAST);
        return row;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> {
            new BillingSystemGUI().setVisible(true);
        });
    }
}
