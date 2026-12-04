import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import BookCard from '../components/BookCard.jsx'

export default function BookList() {
  const [params, setParams] = useSearchParams()
  const q = params.get('q') ?? ''
  const genre = params.get('genre') ?? ''
  const page = Number(params.get('page') ?? 0)

  const [searchText, setSearchText] = useState(q)
  const [genres, setGenres] = useState([])
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  function update(changes) {
    const next = new URLSearchParams(params)
    Object.entries(changes).forEach(([key, value]) => {
      if (value === '' || value == null || (key === 'page' && value === 0)) next.delete(key)
      else next.set(key, value)
    })
    setParams(next)
  }

  useEffect(() => {
    api('/api/books/genres').then(setGenres).catch(() => setGenres([]))
  }, [])

  useEffect(() => {
    let cancelled = false
    setLoading(true)

    const qs = new URLSearchParams({ page, size: 8 })
    if (q) qs.set('q', q)
    if (genre) qs.set('genre', genre)

    api(`/api/books?${qs}`)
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
  }, [q, genre, page])

  function onSearch(e) {
    e.preventDefault()
    update({ q: searchText.trim(), page: 0 })
  }

  function clearFilters() {
    setSearchText('')
    setParams(new URLSearchParams())
  }

  return (
    <>
      <form className="filters" onSubmit={onSearch}>
        <input
          type="search"
          placeholder="Search title or author"
          value={searchText}
          onChange={(e) => setSearchText(e.target.value)}
        />
        <select value={genre} onChange={(e) => update({ genre: e.target.value, page: 0 })}>
          <option value="">All genres</option>
          {genres.map((g) => (
            <option key={g} value={g}>{g}</option>
          ))}
        </select>
        <button type="submit">Search</button>
        {(q || genre) && (
          <button type="button" onClick={clearFilters}>Clear</button>
        )}
      </form>

      {error && <p className="error">Could not load books: {error}</p>}
      {loading && !data && <p>Loading...</p>}

      {data && data.content.length === 0 && <p>No books match your search.</p>}

      {data && data.content.length > 0 && (
        <>
          <div className="grid">
            {data.content.map((book) => (
              <BookCard key={book.id} book={book} />
            ))}
          </div>

          <nav className="pager">
            <button onClick={() => update({ page: page - 1 })} disabled={page === 0 || loading}>
              Previous
            </button>
            <span>Page {data.page + 1} of {data.totalPages}</span>
            <button
              onClick={() => update({ page: page + 1 })}
              disabled={page + 1 >= data.totalPages || loading}
            >
              Next
            </button>
          </nav>
        </>
      )}
    </>
  )
}