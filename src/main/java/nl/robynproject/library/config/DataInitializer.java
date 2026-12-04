package nl.robynproject.library.config;

import nl.robynproject.library.entity.*;
import nl.robynproject.library.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(
            AuthorRepository authorRepository,
            BookRepository bookRepository,
            BookCopyRepository bookCopyRepository,
            MemberRepository memberRepository,
            LoanRepository loanRepository) {

        return args -> {

            if (bookRepository.count() > 0) {
                return;
            }

            // Create authors
            Author tolkien = authorRepository.save(
                    new Author("J.R.R.", "Tolkien"));

            Author rowling = authorRepository.save(
                    new Author("J.K.", "Rowling"));

            // Create books
            Book hobbit = new Book("The Hobbit", "9780547928227");
            hobbit.addAuthor(tolkien);
            bookRepository.save(hobbit);

            Book harryPotter = new Book(
                    "Harry Potter and the Philosopher's Stone",
                    "9780747532699");
            harryPotter.addAuthor(rowling);
            bookRepository.save(harryPotter);

            // Create physical book copies
            BookCopy hobbitCopy1 = bookCopyRepository.save(
                    new BookCopy(hobbit));

            bookCopyRepository.save(new BookCopy(hobbit));

            bookCopyRepository.save(new BookCopy(harryPotter));

            // Create members
            Member member1 = memberRepository.save(
                    new Member("John", "Doe", "john@example.com"));

            memberRepository.save(
                    new Member("Jane", "Smith", "jane@example.com"));

            // Create a sample loan
            LocalDate loanDate = LocalDate.now();

            Loan loan = new Loan(
                    member1,
                    hobbitCopy1,
                    loanDate,
                    loanDate.plusDays(21));

            loanRepository.save(loan);

            // Update physical copy status
            hobbitCopy1.setStatus(CopyStatus.ON_LOAN);
            bookCopyRepository.save(hobbitCopy1);
        };
    }
}
