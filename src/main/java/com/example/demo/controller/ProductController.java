package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ТЕСТОВЫЙ МЕТОД (теперь он ВНЕ конструктора)
    @ResponseBody
    @GetMapping("/ping")
    public String ping() {
        return "Братуха, сервер работает, контроллер жив!";
    }

    @GetMapping("/products")
    public String listProducts(Model model) {
        List<Product> products = productRepository.findAll();
        model.addAttribute("products", products);
        return "products";
    }

    @PostMapping("/addProduct")
    public String addProduct(@RequestParam String name, @RequestParam Double price) {
        Product product = new Product(name, price, 10);
        productRepository.save(product);
        return "redirect:/products";
    }
}