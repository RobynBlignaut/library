package nl.robynproject.library.repository;

import nl.robynproject.library.entity.BookCopy;
import nl.robynproject.library.entity.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    List<BookCopy> findByStatus(CopyStatus status);

    List<BookCopy> findByBookId(Long bookId);

}
