package com.mt.lms.service;

import com.mt.lms.dto.BookRequest;
import com.mt.lms.dto.BookResponse;
import com.mt.lms.entity.Author;
import com.mt.lms.entity.Book;
import com.mt.lms.entity.Category;
import com.mt.lms.entity.IssueStatus;
import com.mt.lms.entity.Publisher;
import com.mt.lms.exception.BusinessRuleException;
import com.mt.lms.exception.ResourceNotFoundException;
import com.mt.lms.repository.BookIssueRepository;
import com.mt.lms.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class
BookService {

    private final BookRepository bookRepository;
    private final BookIssueRepository bookIssueRepository;
    private final AuthorService authorService;
    private final CategoryService categoryService;
    private final PublisherService publisherService;

    public BookResponse create(BookRequest request) {
        Author author = authorService.getEntity(request.authorId());
        Category category = categoryService.getEntity(request.categoryId());
        Publisher publisher = publisherService.getEntity(request.publisherId());

        Book book = Book.builder()
                .title(request.title())
                .isbn(request.isbn())
                .author(author)
                .category(category)
                .publisher(publisher)
                .totalCopies(request.totalCopies())
                .availableCopies(request.totalCopies())
                .build();

        return toResponse(bookRepository.save(book));
    }

    public BookResponse update(Integer bookId, BookRequest request) {
        Book book = getEntity(bookId);

        int issuedCopies = book.getTotalCopies() - book.getAvailableCopies();
        if (request.totalCopies() < issuedCopies) {
            throw new BusinessRuleException(
                    "Total copies cannot be less than currently issued copies (" + issuedCopies + ")");
        }

        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setAuthor(authorService.getEntity(request.authorId()));
        book.setCategory(categoryService.getEntity(request.categoryId()));
        book.setPublisher(publisherService.getEntity(request.publisherId()));
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.totalCopies() - issuedCopies);

        return toResponse(bookRepository.save(book));
    }

    public void delete(Integer bookId) {
        Book book = getEntity(bookId);
        long activeLoans = bookIssueRepository.countByBook_BookIdAndStatus(bookId, IssueStatus.ISSUED);
        if (activeLoans > 0) {
            throw new BusinessRuleException("Cannot delete book with active loans");
        }
        bookRepository.delete(book);
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Integer bookId) {
        return toResponse(getEntity(bookId));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> search(String title, String author, String category, String isbn) {
        return bookRepository.search(blankToNull(title), blankToNull(author), blankToNull(category), blankToNull(isbn))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    Book getEntity(Integer bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getBookId(),
                book.getTitle(),
                book.getIsbn(),
                book.getAuthor() != null ? book.getAuthor().getName() : null,
                book.getCategory() != null ? book.getCategory().getCategoryName() : null,
                book.getPublisher() != null ? book.getPublisher().getPublisherName() : null,
                book.getTotalCopies(),
                book.getAvailableCopies()
        );
    }
}
