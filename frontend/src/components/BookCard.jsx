import { useState } from 'react'
import { Link } from 'react-router-dom'
import Stars from './Stars.jsx'

export default function BookCard({ book }) {
  const [imgFailed, setImgFailed] = useState(false)

  return (
    <Link to={`/books/${book.id}`} className="card-link">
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
          {book.ratingCount === 0 ? (
            'No reviews yet'
          ) : (
            <>
              <Stars value={book.averageRating} /> {book.averageRating.toFixed(1)} ({book.ratingCount})
            </>
          )}
        </p>
      </article>
    </Link>
  )
}