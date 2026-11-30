import { useEffect, useState } from 'react'
import './App.css'

function BookCard({ book }) {
  const [imgFailed, setImgFailed] = useState(false)

  return (
    <article className="card">
      {book.coverUrl && !imgFailed ? (
        <img
          src={book.coverUrl}
          alt={`Cover of ${book.title}`}
          loading="lazy"
          onError={() => setImgFailed(true)}
        />
      ) : (
        <div className="cover-placeholder">{book.title}</div>
      )}
      <h3>{book.title}</h3>
      <p className="authors">{book.authors?.join(', ')}</p>
      <p className="year">{book.publishedYear}</p>
      <div className="genres">
        {book.genres?.map((g) => (
          <span key={g} className="tag">{g}</span>
        ))}
      </div>
      <p className="rating">
        {book.ratingCount === 0
          ? 'No reviews yet'
          : `★ ${book.averageRating.toFixed(1)} (${book.ratingCount})`}
      </p>
    </article>
  )
}

export default function App() {
  const [page, setPage] = useState(0)
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false
    setLoading(true)

    fetch(`/api/books?page=${page}&size=8`)
      .then((res) => {
        if (!res.ok) throw new Error(`HTTP ${res.status}`)
        return res.json()
      })
      .then((json) => {
        if (!cancelled) {
          setData(json)
          setError(null)
        }
      })
      .catch((err) => {
        if (!cancelled) setError(err.message)
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [page])

  return (
    <main className="container">
      <h1>Book Reviews</h1>

      {error && <p className="error">Could not load books: {error}</p>}
      {loading && !data && <p>Loading...</p>}

      {data && (
        <>
          <div className="grid">
            {data.content.map((book) => (
              <BookCard key={book.id} book={book} />
            ))}
          </div>

          <nav className="pager">
            <button onClick={() => setPage((p) => p - 1)} disabled={page === 0 || loading}>
              Previous
            </button>
            <span>Page {data.page + 1} of {data.totalPages}</span>
            <button
              onClick={() => setPage((p) => p + 1)}
              disabled={page + 1 >= data.totalPages || loading}
            >
              Next
            </button>
          </nav>
        </>
      )}
    </main>
  )
}