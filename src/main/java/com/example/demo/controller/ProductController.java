package com.example.demo.controller;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.example.demo.entity.Customer;

@RestController
public class ProductController {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public ProductController(ProductRepository productRepository,
                             CustomerRepository customerRepository,
                             OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    private String getHeader(String title) {
        return "<html><head><meta charset='UTF-8'><style>" +
                "body { font-family: Arial, sans-serif; margin: 40px; background-color: #f4f4f9; }" +
                "nav { background: #333; padding: 15px; border-radius: 8px; margin-bottom: 20px; }" +
                "nav a { color: white; margin-right: 20px; text-decoration: none; font-weight: bold; }" +
                "table { border-collapse: collapse; width: 100%; background: white; margin-top: 10px; }" +
                "th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }" +
                "th { background-color: #007bff; color: white; }" +
                "fieldset { border: 1px solid #ccc; padding: 20px; border-radius: 8px; background: white; margin-bottom: 20px; }" +
                ".btn-del { color: red; text-decoration: none; }" +
                "select, input { padding: 8px; margin-right: 10px; }" +
                "</style></head><body>" +
                "<nav><a href='/products'>📦 Товари</a><a href='/customers'>👥 Клієнти</a><a href='/orders'>📜 Замовлення</a></nav>" +
                "<h1>" + title + "</h1>";
    }

    // --- ТОВАРИ ---
    @GetMapping("/products")
    public String listProducts() {
        List<Product> products = productRepository.findAll();
        StringBuilder html = new StringBuilder(getHeader("📦 Керування товарами (Варіант 8)"));
        html.append("<fieldset><legend>Додати товар</legend><form action='/addProduct' method='POST'>")
                .append("Назва: <input type='text' name='name' required> ")
                .append("Ціна: <input type='number' name='price' required> ")
                .append("<button type='submit'>Зберегти</button></form></fieldset>");
        html.append("<table><tr><th>ID</th><th>Назва</th><th>Ціна</th><th>Дії</th></tr>");
        for (Product p : products) {
            html.append("<tr><td>").append(p.getId()).append("</td><td>").append(p.getName()).append("</td>")
                    .append("<td>").append(p.getPrice()).append(" грн</td>")
                    .append("<td><a href='/deleteProduct/").append(p.getId()).append("' class='btn-del'>Видалити</a></td></tr>");
        }
        return html.append("</table></body></html>").toString();
    }

    @PostMapping("/addProduct")
    public String addProduct(@RequestParam String name, @RequestParam Double price) {
        productRepository.save(new Product(name, price, 1));
        return "<html><script>window.location.href='/products';</script></html>";
    }

    @GetMapping("/deleteProduct/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return "<html><script>window.location.href='/products';</script></html>";
    }

    // --- КЛІЄНТИ ---
    @GetMapping("/customers")
    public String listCustomers() {
        List<Customer> customers = customerRepository.findAll();
        StringBuilder html = new StringBuilder(getHeader("👥 Керування клієнтами"));
        html.append("<fieldset><legend>Реєстрація клієнта</legend><form action='/addCustomer' method='POST'>")
                .append("Ім'я: <input type='text' name='name' required> ")
                .append("Email: <input type='email' name='email' required> ")
                .append("<button type='submit'>Додати</button></form></fieldset>");
        html.append("<table><tr><th>ID</th><th>Ім'я</th><th>Email</th><th>Дії</th></tr>");
        for (Customer c : customers) {
            html.append("<tr><td>").append(c.getId()).append("</td><td>").append(c.getName()).append("</td>")
                    .append("<td>").append(c.getEmail()).append("</td>")
                    .append("<td><a href='/deleteCustomer/").append(c.getId()).append("' class='btn-del'>Видалити</a></td></tr>");
        }
        return html.append("</table></body></html>").toString();
    }

    @PostMapping("/addCustomer")
    public String addCustomer(@RequestParam String name, @RequestParam String email) {
        customerRepository.save(new Customer(name, email));
        return "<html><script>window.location.href='/customers';</script></html>";
    }

    @GetMapping("/deleteCustomer/{id}")
    public String deleteCustomer(@PathVariable Long id) {
        customerRepository.deleteById(id);
        return "<html><script>window.location.href='/customers';</script></html>";
    }

    // --- ЗАМОВЛЕННЯ ---
    @GetMapping("/orders")
    public String listOrders() {
        List<Order> orders = orderRepository.findAll();
        List<Customer> customers = customerRepository.findAll();
        List<Product> products = productRepository.findAll();

        StringBuilder html = new StringBuilder(getHeader("📜 Облік замовлень"));

        // форма создания заказа с выпадающими списками
        html.append("<fieldset><legend>Створити нове замовлення</legend><form action='/addOrder' method='POST'>");

        html.append("Клієнт: <select name='customerId'>");
        for(Customer c : customers) html.append("<option value='").append(c.getId()).append("'>").append(c.getName()).append("</option>");
        html.append("</select>");

        html.append("Товар: <select name='productId'>");
        for(Product p : products) html.append("<option value='").append(p.getId()).append("'>").append(p.getName()).append("</option>");
        html.append("</select>");

        html.append("Статус: <select name='status'>")
                .append("<option>Нове</option><option>Оплачено</option><option>Доставлено</option></select> ");

        html.append("<button type='submit'>Оформити замовлення</button></form></fieldset>");

        html.append("<table><tr><th>ID</th><th>Дата</th><th>Клієнт</th><th>Товар</th><th>Ціна</th><th>Статус</th></tr>");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (Order o : orders) {
            html.append("<tr><td>").append(o.getId()).append("</td>")
                    .append("<td>").append(o.getOrderDate().format(dtf)).append("</td>")
                    .append("<td>").append(o.getCustomer().getName()).append("</td>")
                    .append("<td>").append(o.getProduct().getName()).append("</td>")
                    .append("<td>").append(o.getProduct().getPrice()).append(" грн</td>")
                    .append("<td><b>").append(o.getStatus()).append("</b></td></tr>");
        }
        return html.append("</table></body></html>").toString();
    }

    @PostMapping("/addOrder")
    public String addOrder(@RequestParam Long customerId, @RequestParam Long productId, @RequestParam String status) {
        Customer c = customerRepository.findById(customerId).orElse(null);
        Product p = productRepository.findById(productId).orElse(null);
        if (c != null && p != null) {
            orderRepository.save(new Order(c, p, status));
        }
        return "<html><script>window.location.href='/orders';</script></html>";
    }
}