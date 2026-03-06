package com.example.bookstore.seed;

import com.example.bookstore.entity.Book;
import com.example.bookstore.entity.Category;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.CategoryRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("dev") // Only run in development
public class BookStoreSeeder {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final JdbcTemplate jdbcTemplate;

    public BookStoreSeeder(CategoryRepository categoryRepository, BookRepository bookRepository, JdbcTemplate jdbcTemplate) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void reseedDatabase() {
        // Delete existing data
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");

        // Reset tables (this resets auto increment IDs)
        jdbcTemplate.execute("TRUNCATE TABLE books");
        jdbcTemplate.execute("TRUNCATE TABLE categories");

        // Enable again
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");

        seedDatabase();
    }

    private void seedDatabase() {
        List<Category> categories = new ArrayList<>();

        categories.add(new Category(null, "Classic Literature", null));
        categories.add(new Category(null, "Fantasy", null));
        categories.add(new Category(null, "Thriller", null));
        categories.add(new Category(null, "Science", null));
        categories.add(new Category(null, "History", null));

        categoryRepository.saveAll(categories);

        List<Book> books = new ArrayList<>();
        books.add(new Book(null, "The Count of Monte Cristo", "Alexandre Dumas", 1616.00, "A classic adventure about Edmond Dantès, who seeks revenge after being wrongly imprisoned.", categories.get(0), null, null));
        books.add(new Book(null, "To Kill a Mockingbird", "Harper Lee", 500.00, "A story about racial injustice in the American South seen through the eyes of a young girl.", categories.get(0), null, null));
        books.add(new Book(null, "Pride and Prejudice", "Jane Austen", 450.00, "A romantic novel exploring love, class, and social expectations in 19th-century England.", categories.get(0), null, null));
        books.add(new Book(null, "Anne of Green Gables", "L. M. Montgomery", 600.00, "A heartwarming story about Anne Shirley, an imaginative orphan who finds a new home.", categories.get(0), null, null));

        books.add(new Book(null, "The Lord of the Rings", "J. R. R. Tolkien", 2367.00, "An epic fantasy about a quest to destroy a powerful ring and defeat evil.", categories.get(1), null, null));
        books.add(new Book(null, "Harry Potter and the Sorcerer’s Stone", "J. K. Rowling", 600.00, "A young boy discovers he is a wizard and begins studying magic at Hogwarts.", categories.get(1), null, null));
        books.add(new Book(null, "Howl’s Moving Castle", "Diana Wynne Jones", 591.00, "A magical story about a girl cursed by a witch who seeks help from a mysterious wizard.", categories.get(1), null, null));
        books.add(new Book(null, "Eragon", "Christopher Paolini", 700.00, "A farm boy discovers a dragon egg and becomes part of a battle against an evil king.", categories.get(1), null, null));

        books.add(new Book(null, "Murder on the Orient Express", "Agatha Christie", 450.00, "Detective Hercule Poirot investigates a mysterious murder on a luxury train.", categories.get(2), null, null));
        books.add(new Book(null, "The Da Vinci Code", "Dan Brown", 550.00, "A professor uncovers a secret conspiracy linked to art, religion, and hidden symbols.", categories.get(2), null, null));
        books.add(new Book(null, "Gone Girl", "Gillian Flynn", 650.00, "A psychological thriller about a woman’s disappearance and the secrets within her marriage.", categories.get(2), null, null));
        books.add(new Book(null, "Sherlock Holmes: The Hound of the Baskervilles", "Arthur Conan Doyle", 400.00, "Sherlock Holmes investigates a mysterious legend about a deadly supernatural hound.", categories.get(2), null, null));

        books.add(new Book(null, "Sapiens: A Brief History of Humankind", "Yuval Noah Harari", 772.00, "Explores the development of human civilization from ancient times to modern society.", categories.get(3), null, null));
        books.add(new Book(null, "The Science Book", "DK Publishing", 785.00, "Explains important scientific discoveries and ideas in simple language.", categories.get(3), null, null));
        books.add(new Book(null, "The Physics Book", "DK Publishing", 1199.00, "Introduces major physics theories and concepts with visual explanations.", categories.get(3), null, null));
        books.add(new Book(null, "Anatomy & Physiology for Dummies", "Erin Odya & Maggie Norris", 1652.00, "A beginner-friendly guide to understanding the human body.", categories.get(3), null, null));

        books.add(new Book(null, "Guns, Germs, and Steel", "Jared Diamond", 176.00, "Explains how geography and environment shaped world history.", categories.get(4), null, null));
        books.add(new Book(null, "A Little History of the World", "E. H. Gombrich", 290.00, "A simplified overview of world history from ancient to modern times.", categories.get(4), null, null));
        books.add(new Book(null, "A People’s History of the United States", "Howard Zinn", 1576.00, "Tells American history from the perspective of ordinary people.", categories.get(4), null, null));
        books.add(new Book(null, "1929: The Great Crash", "Andrew Ross Sorkin", 1768.00, "Describes the events leading to the stock market crash and the Great Depression.", categories.get(4), null, null));


        bookRepository.saveAll(books);

        System.out.println("Seeder completed: Categories and Books added!");

    }
}