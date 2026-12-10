package kz.student.library.entity;
import jakarta.persistence.*;
@Entity @Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false , length = 250)
    private String title;

    private Integer publishYear;

    @Column(nullable = false)
    private Integer totalCopies;
    @Column(nullable = false)
    private Integer availableCopies;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;
    private String isbn;

    public Book(){}

    public Long getId(){
        return id;
    }
    public String getTitle(){
        return title;
    }
    public void setTitle(String title){
        this.title = title;
    }
    public String  getIsbn(){
        return isbn;
    }
    public void setIsbn(String isbn){
        this.isbn = isbn;
    }
    public Integer getPublishYear(){
        return publishYear;
    }
    public void setPublishYear(Integer publishYear){
        this.publishYear = publishYear;
    }
    public Integer getTotalCopies(){
        return totalCopies;
    }
    public void setTotalCopies(Integer totalCopies){
        this.totalCopies = totalCopies;
    }
    public Integer getAvailableCopies(){
        return availableCopies;
    }
    public void setAvailableCopies(Integer availableCopies){
        this.availableCopies = availableCopies;
    }
    public Author getAuthor(){
        return author;
    }
    public void setAuthor(Author author){
        this.author = author;
    }

}
