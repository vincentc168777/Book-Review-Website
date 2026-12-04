import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api.js'
import ReviewForm from '../components/ReviewForm.jsx'
import Stars from '../components/Stars.jsx'

// Google descriptions sometimes contain HTML tags; show them as plain text.
function plainText(html) {
  return html ? html.replace(/<[^>]*>/g, ' ').replace(/\s+/g, ' ').trim() : ''
}

export default function BookDetail({ userId }) {
  const { id } = useParams()
  const [book, setBook] = useState(null)
  const [bookError, setBookError] = useState(null)
  const [reviews, setReviews] = useState(null)
  const [reviewPage, setReviewPage] = useState(0)
  const [editing, setEditing] = useState(null)
  const [imgFailed, setImgFailed] = useState(false)

  const loadBook = useCallback(() => {
    return api(`/api/books/${id}`)
      .then((b) => {
        setBook(b)
        setBookError(null)
      })
      .catch((e) => setBookError(e.status === 404 ? 'Book not found.' : e.message))
  }, [id])

  const loadReviews = useCallback(() => {
    return api(`/api/books/${id}/reviews?page=${reviewPage}&size=5`)
      .then(setReviews)
      .catch(() => setReviews({ content: [], page: 0, totalPages: 0, totalElements: 0 }))
  }, [id, reviewPage])

  useEffect(() => {
    loadBook()
  }, [loadBook])

  useEffect(() => {
    loadReviews()
  }, [loadReviews])

  function handleSaved() {
    setEditing(null)
    if (reviewPage !== 0) setReviewPage(0)
    else loadReviews()
    loadBook() // refresh the average and count
  }

  async function handleDelete(review) {
    if (!window.confirm('Delete your review?')) return
    try {
      await api(`/api/reviews/${review.id}?userId=${encodeURIComponent(userId)}`, {
        method: 'DELETE',
      })
      setEditing(null)
      loadReviews()
      loadBook()
    } catch (e) {
      alert(e.message)
    }
  }

  if (bookError) {
    return <p className="error">{bookError} <Link to="/">Back to books</Link></p>
  }
  if (!book) return <p>Loading...</p>

  const description = plainText(book.description)

  return (
    <>
      <Link to="/" className="back">← All books</Link>

      <section className="detail">
        {book.coverUrl && !imgFailed ? (
          <img
            className="detail-cover"
            src={book.coverUrl}
            alt={`Cover of ${book.title}`}
            onError={() => setImgFailed(true)}
          />
        ) : (
          <div className="cover-placeholder detail-cover">{book.title}</div>
        )}

        <div className="detail-info">
          <h2>{book.title}</h2>
          <p className="authors">{book.authors?.join(', ')}</p>
          <p className="year">{book.publishedYear}</p>
          <div className="genres">
            {book.genres?.map((g) => (
              <span key={g} className="tag">{g}</span>
            ))}
          </div>
          <p className="rating-line">
            {book.ratingCount === 0 ? (
              'No reviews yet'
            ) : (
              <>
                <Stars value={book.averageRating} /> {book.averageRating.toFixed(1)} ·{' '}
                {book.ratingCount} review{book.ratingCount === 1 ? '' : 's'}
              </>
            )}
          </p>
          {description && <p className="description">{description}</p>}
        </div>
      </section>

      <section className="reviews">
        <h3>{editing ? 'Edit your review' : 'Write a review'}</h3>
        <ReviewForm
          key={editing?.id ?? 'new'}
          bookId={book.id}
          userId={userId}
          editing={editing}
          onSaved={handleSaved}
          onCancel={() => setEditing(null)}
        />

        <h3>Reviews{reviews ? ` (${reviews.totalElements})` : ''}</h3>
        {!reviews && <p>Loading reviews...</p>}
        {reviews && reviews.content.length === 0 && <p>Be the first to review this book.</p>}

        {reviews?.content.map((r) => (
          <article key={r.id} className="review">
            <div className="review-head">
              <Stars value={r.rating} />
              <strong>{r.userId}</strong>
              <span className="date">{new Date(r.createdAt).toLocaleDateString()}</span>
            </div>
            {r.body && <p>{r.body}</p>}
            {r.userId === userId && (
              <div className="review-actions">
                <button onClick={() => setEditing(r)}>Edit</button>
                <button onClick={() => handleDelete(r)}>Delete</button>
              </div>
            )}
          </article>
        ))}

        {reviews && reviews.totalPages > 1 && (
          <nav className="pager">
            <button onClick={() => setReviewPage((p) => p - 1)} disabled={reviewPage === 0}>
              Previous
            </button>
            <span>Page {reviews.page + 1} of {reviews.totalPages}</span>
            <button
              onClick={() => setReviewPage((p) => p + 1)}
              disabled={reviewPage + 1 >= reviews.totalPages}
            >
              Next
            </button>
          </nav>
        )}
      </section>
    </>
  )
}