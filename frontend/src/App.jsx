import { useEffect, useState } from "react";

function App() {
  const [books, setBooks] = useState([]);
  const [authors, setAuthors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const loadData = async () => {
      try {
        const [booksRes, authorsRes] = await Promise.all([
          fetch("/api/books"),
          fetch("/api/authors"),
        ]);

        if (!booksRes.ok || !authorsRes.ok) {
          throw new Error("Unable to load data from the backend API.");
        }

        const [booksData, authorsData] = await Promise.all([
          booksRes.json(),
          authorsRes.json(),
        ]);

        setBooks(booksData);
        setAuthors(authorsData);
      } catch (err) {
        setError(err.message || "Something went wrong.");
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, []);

  return (
    <div className="app-shell">
      <header>
        <h1>Library Management System</h1>
        <p>React frontend connected to the Spring Boot backend.</p>
      </header>

      {loading && <p>Loading library data…</p>}
      {error && <p className="error">{error}</p>}

      <section className="panel">
        <h2>Books</h2>
        {books.length === 0 && !loading ? <p>No books found.</p> : null}
        <ul>
          {books.map((book) => (
            <li key={book.bookId || book.id}>
              <strong>{book.title || "Untitled"}</strong>
              <span>{book.isbn || ""}</span>
            </li>
          ))}
        </ul>
      </section>

      <section className="panel">
        <h2>Authors</h2>
        {authors.length === 0 && !loading ? <p>No authors found.</p> : null}
        <ul>
          {authors.map((author) => (
            <li key={author.authorId || author.id}>
              <strong>{author.name || "Unknown author"}</strong>
              <span>{author.bio || ""}</span>
            </li>
          ))}
        </ul>
      </section>
    </div>
  );
}

export default App;
