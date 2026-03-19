package supermarket;

import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    // We bypass JDBC entirely as requested and standardly use memory list.
    private List<Product> productList;

    public DatabaseManager() {
        productList = new ArrayList<>();
        loadFallbackData();
    }

    private void loadFallbackData() {
        // 15 products for visual POS Grid
        productList.add(new Product("101", "Apple", 2.50, 50));
        productList.add(new Product("102", "Milk", 1.80, 20));
        productList.add(new Product("103", "Bread", 3.00, 30));
        productList.add(new Product("104", "Eggs (12)", 4.50, 40));
        productList.add(new Product("105", "Rice (1kg)", 5.00, 100));
        productList.add(new Product("106", "Banana", 1.20, 200));
        productList.add(new Product("107", "Organic Spinach", 2.80, 25));
        productList.add(new Product("108", "Almond Butter", 6.50, 15));
        productList.add(new Product("109", "Greek Yogurt", 1.50, 40));
        productList.add(new Product("110", "Dark Chocolate", 3.50, 60));
        productList.add(new Product("111", "Premium Coffee", 16.00, 50));
        productList.add(new Product("112", "Green Tea", 4.20, 30));
        productList.add(new Product("113", "Pasta", 2.10, 80));
        productList.add(new Product("114", "Olive Oil", 8.90, 45));
        productList.add(new Product("115", "Shampoo", 5.50, 70));
    }

    public Product getProduct(String id) {
        for (Product p : productList) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    public List<Product> getAllProducts() {
        return productList;
    }

    public void recordTransaction(double totalAmount) {
        System.out.println("[Memory Mode] Transaction recorded: $" + totalAmount);
    }
}
