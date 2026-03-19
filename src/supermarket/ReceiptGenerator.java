package supermarket;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ReceiptGenerator {
    
    // File I/O (Unit 1 Syllabus) Requirement
    public static void generateReceipt(ArrayList<CartItem> cart, double total) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = "Receipt_" + timestamp + ".txt";
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("======================================\n");
            writer.write("         SUPERMARKET RECEIPT\n");
            writer.write("======================================\n");
            writer.write("Date: " + new Date() + "\n");
            writer.write("--------------------------------------\n");
            writer.write(String.format("%-20s %-10s %-10s\n", "Item", "Qty", "Subtotal"));
            writer.write("--------------------------------------\n");
            
            for (CartItem item : cart) {
                writer.write(String.format("%-20s %-10d $%.2f\n", 
                        item.getProduct().getName(), 
                        item.getQuantity(), 
                        item.getSubtotal()));
            }
            
            writer.write("--------------------------------------\n");
            writer.write(String.format("TOTAL: %29s\n", "$" + String.format("%.2f", total)));
            writer.write("======================================\n");
            writer.write("       Thank you for shopping!\n");
            writer.write("======================================\n");
            
            System.out.println("Receipt generated successfully: " + fileName);
        } catch (IOException e) {
            System.out.println("Error generating receipt (File I/O Error): " + e.getMessage());
        }
    }
}
