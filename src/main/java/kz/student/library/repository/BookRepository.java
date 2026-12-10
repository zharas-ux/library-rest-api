package kz.student.library.repository;
import kz.student.library.entity.Book;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.util.Optional;
public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);
    boolean existsByAuthorId(Long authorId);

    @EntityGraph(attributePaths = "author")
    @Query("select b from Book b where(:title is null or lower(b.title) like lower(concat('%' , :title, '%'))) and (:authorId is null or b.author.id = :authorId)")
    Page<Book> search(@Param("title") String title, @Param("authorId") Long authorId, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findDetailById(@Param("id") Long id);
}
