package com.example.bookstore.seed;

import com.example.bookstore.entity.Book;
import com.example.bookstore.entity.Category;
import com.example.bookstore.entity.User;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.CategoryRepository;
import com.example.bookstore.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("dev")
public class BookStoreSeeder {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public BookStoreSeeder(CategoryRepository categoryRepository,
                           BookRepository bookRepository,
                           UserRepository userRepository,
                           BCryptPasswordEncoder passwordEncoder,
                           JdbcTemplate jdbcTemplate) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void reseedDatabase() {
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");
        jdbcTemplate.execute("TRUNCATE TABLE order_items");
        jdbcTemplate.execute("TRUNCATE TABLE orders");
        jdbcTemplate.execute("TRUNCATE TABLE cart_items");
        jdbcTemplate.execute("TRUNCATE TABLE cart");
        jdbcTemplate.execute("TRUNCATE TABLE books");
        jdbcTemplate.execute("TRUNCATE TABLE categories");
        jdbcTemplate.execute("TRUNCATE TABLE users");
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");
        seedDatabase();
    }

    private void seedDatabase() {

        // Admin User
        User admin = new User();
        admin.setFirstName("Bookstore");
        admin.setLastName("Admin");
        admin.setUsername("bookstoreadmin");
        admin.setPassword(passwordEncoder.encode("bookstoreadmin"));
        admin.setRole("admin");
        admin.setActive(true);
        userRepository.save(admin);

        // Categories
        List<Category> categories = new ArrayList<>();
        categories.add(new Category(null, "Classic Literature", null));
        categories.add(new Category(null, "Fantasy", null));
        categories.add(new Category(null, "Thriller", null));
        categories.add(new Category(null, "Science", null));
        categories.add(new Category(null, "History", null));
        categoryRepository.saveAll(categories);

        // ─── Books ─────────────────────────────────────────────────────────────
        // Constructor order: id, title, author, price, description, coverURL, category, orderItems, cartItems
        List<Book> books = new ArrayList<>();

        // Classic Literature
        books.add(new Book(null, "The Count of Monte Cristo", "Alexandre Dumas", 1616.00, "A classic adventure about Edmond Dantès, who seeks revenge after being wrongly imprisoned.", "https://covers.openlibrary.org/b/isbn/9780140449266-L.jpg", categories.get(0), null, null));
        books.add(new Book(null, "To Kill a Mockingbird", "Harper Lee", 500.00, "A story about racial injustice in the American South seen through the eyes of a young girl.", "https://covers.openlibrary.org/b/isbn/9780446310789-L.jpg", categories.get(0), null, null));
        books.add(new Book(null, "Pride and Prejudice", "Jane Austen", 450.00, "A romantic novel exploring love, class, and social expectations in 19th-century England.", "https://covers.openlibrary.org/b/isbn/9780141439518-L.jpg", categories.get(0), null, null));
        books.add(new Book(null, "Anne of Green Gables", "L. M. Montgomery", 600.00, "A heartwarming story about Anne Shirley, an imaginative orphan who finds a new home.", "https://covers.openlibrary.org/b/isbn/9780553213133-L.jpg", categories.get(0), null, null));
        books.add(new Book(null, "Jane Eyre", "Charlotte Brontë", 480.00, "An orphaned girl grows up to become a governess and falls in love with her brooding employer.", "https://covers.openlibrary.org/b/isbn/9780142437209-L.jpg", categories.get(0), null, null));
        books.add(new Book(null, "Great Expectations", "Charles Dickens", 520.00, "A young orphan named Pip dreams of becoming a gentleman in Victorian England.", "https://covers.openlibrary.org/b/isbn/9780141439563-L.jpg", categories.get(0), null, null));

        // Fantasy
        books.add(new Book(null, "The Lord of the Rings", "J. R. R. Tolkien", 2367.00, "An epic fantasy about a quest to destroy a powerful ring and defeat evil.", "https://covers.openlibrary.org/b/isbn/9780618640157-L.jpg", categories.get(1), null, null));
        books.add(new Book(null, "Harry Potter and the Sorcerer's Stone", "J. K. Rowling", 600.00, "A young boy discovers he is a wizard and begins studying magic at Hogwarts.", "https://covers.openlibrary.org/b/isbn/9780439708180-L.jpg", categories.get(1), null, null));
        books.add(new Book(null, "Howl's Moving Castle", "Diana Wynne Jones", 591.00, "A magical story about a girl cursed by a witch who seeks help from a mysterious wizard.", "https://covers.openlibrary.org/b/isbn/9780061478789-L.jpg", categories.get(1), null, null));
        books.add(new Book(null, "Eragon", "Christopher Paolini", 700.00, "A farm boy discovers a dragon egg and becomes part of a battle against an evil king.", "https://covers.openlibrary.org/b/isbn/9780375826696-L.jpg", categories.get(1), null, null));
        books.add(new Book(null, "The Name of the Wind", "Patrick Rothfuss", 850.00, "A legendary wizard recounts his extraordinary life story from humble beginnings.", "https://covers.openlibrary.org/b/isbn/9780756404079-L.jpg", categories.get(1), null, null));
        books.add(new Book(null, "A Wizard of Earthsea", "Ursula K. Le Guin", 520.00, "A young boy with great magical talent trains to become a wizard and faces a terrible shadow.", "https://covers.openlibrary.org/b/isbn/9780547773742-L.jpg", categories.get(1), null, null));

        // Thriller
        books.add(new Book(null, "Murder on the Orient Express", "Agatha Christie", 450.00, "Detective Hercule Poirot investigates a mysterious murder on a luxury train.", "https://covers.openlibrary.org/b/isbn/9780062693662-L.jpg", categories.get(2), null, null));
        books.add(new Book(null, "The Da Vinci Code", "Dan Brown", 550.00, "A professor uncovers a secret conspiracy linked to art, religion, and hidden symbols.", "https://covers.openlibrary.org/b/isbn/9780385504201-L.jpg", categories.get(2), null, null));
        books.add(new Book(null, "Gone Girl", "Gillian Flynn", 650.00, "A psychological thriller about a woman's disappearance and the secrets within her marriage.", "https://covers.openlibrary.org/b/isbn/9780307588371-L.jpg", categories.get(2), null, null));
        books.add(new Book(null, "Sherlock Holmes: The Hound of the Baskervilles", "Arthur Conan Doyle", 400.00, "Sherlock Holmes investigates a mysterious legend about a deadly supernatural hound.", "https://covers.openlibrary.org/b/isbn/9780140437867-L.jpg", categories.get(2), null, null));
        books.add(new Book(null, "The Girl with the Dragon Tattoo", "Stieg Larsson", 720.00, "A journalist and a hacker investigate a decades-old disappearance tied to a powerful family.", "https://covers.openlibrary.org/b/isbn/9780307454546-L.jpg", categories.get(2), null, null));
        books.add(new Book(null, "In the Woods", "Tana French", 680.00, "A detective investigates a murder near the woods where he lost his memory as a child.", "https://covers.openlibrary.org/b/isbn/9780143113492-L.jpg", categories.get(2), null, null));

        // Science
        books.add(new Book(null, "Sapiens: A Brief History of Humankind", "Yuval Noah Harari", 772.00, "Explores the development of human civilization from ancient times to modern society.", "https://covers.openlibrary.org/b/isbn/9780062316097-L.jpg", categories.get(3), null, null));
        books.add(new Book(null, "The Science Book", "DK Publishing", 785.00, "Explains important scientific discoveries and ideas in simple language.", "https://covers.openlibrary.org/b/isbn/9781465419651-L.jpg", categories.get(3), null, null));
        books.add(new Book(null, "The Physics Book", "DK Publishing", 1199.00, "Introduces major physics theories and concepts with visual explanations.", "https://covers.openlibrary.org/b/isbn/9780241412725-L.jpg", categories.get(3), null, null));
        books.add(new Book(null, "Anatomy & Physiology for Dummies", "Erin Odya & Maggie Norris", 1652.00, "A beginner-friendly guide to understanding the human body.", "https://covers.openlibrary.org/b/isbn/9781119345237-L.jpg", categories.get(3), null, null));
        books.add(new Book(null, "A Brief History of Time", "Stephen Hawking", 899.00, "A landmark exploration of cosmology, black holes, and the origins of the universe.", "https://covers.openlibrary.org/b/isbn/9780553380163-L.jpg", categories.get(3), null, null));
        books.add(new Book(null, "The Selfish Gene", "Richard Dawkins", 760.00, "Presents a gene-centered view of evolution and introduces the concept of the meme.", "https://covers.openlibrary.org/b/isbn/9780198788607-L.jpg", categories.get(3), null, null));

        // History
        books.add(new Book(null, "Guns, Germs, and Steel", "Jared Diamond", 176.00, "Explains how geography and environment shaped world history.", "https://covers.openlibrary.org/b/isbn/9780393317558-L.jpg", categories.get(4), null, null));
        books.add(new Book(null, "A Little History of the World", "E. H. Gombrich", 290.00, "A simplified overview of world history from ancient to modern times.", "https://covers.openlibrary.org/b/isbn/9780300143324-L.jpg", categories.get(4), null, null));
        books.add(new Book(null, "A People's History of the United States", "Howard Zinn", 1576.00, "Tells American history from the perspective of ordinary people.", "https://covers.openlibrary.org/b/isbn/9780060838652-L.jpg", categories.get(4), null, null));
        books.add(new Book(null, "1929: The Great Crash", "Andrew Ross Sorkin", 1768.00, "Describes the events leading to the stock market crash and the Great Depression.", "https://covers.openlibrary.org/b/isbn/9780385523332-L.jpg", categories.get(4), null, null));
        books.add(new Book(null, "The Silk Roads", "Peter Frankopan", 1250.00, "Reframes world history around the trade routes connecting East and West.", "https://covers.openlibrary.org/b/isbn/9781101912379-L.jpg", categories.get(4), null, null));
        books.add(new Book(null, "SPQR: A History of Ancient Rome", "Mary Beard", 980.00, "A fresh and authoritative look at the rise and fall of ancient Rome.", "https://covers.openlibrary.org/b/isbn/9780871404237-L.jpg", categories.get(4), null, null));

        bookRepository.saveAll(books);
    }
}