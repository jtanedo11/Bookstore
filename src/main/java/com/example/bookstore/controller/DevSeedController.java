package com.example.bookstore.controller;


import com.example.bookstore.seed.BookStoreSeeder;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dev")
@Profile("dev")
public class DevSeedController {

    private final BookStoreSeeder seeder;

    public DevSeedController(BookStoreSeeder seeder){
        this.seeder = seeder;
    }

    @PostMapping("/reseed")
    public String resetDatabase(){
        seeder.reseedDatabase();
        return "Database reset complete!";
    }
}