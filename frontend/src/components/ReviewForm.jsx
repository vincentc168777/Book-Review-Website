import { useState } from 'react'
import { api } from '../api.js'

export default function ReviewForm({ bookId, userId, editing, onSaved, onCancel }) {
  const [rating, setRating] = useState(editing?.rating ?? 0)
  const [body, setBody] = useState(editing?.body ?? '')
  const [error, setError] = useState(null)
  const [fieldErrors, setFieldErrors] = useState({})
  const [saving, setSaving] = useState(false)

  async function submit(e) {
    e.preventDefault()
    setSaving(true)
    setError(null)
    setFieldErrors({})

    const payload = JSON.stringify({ userId, rating, body })
    try {
      if (editing) {
        await api(`/api/reviews/${editing.id}`, { method: 'PUT', body: payload })
      } else {
        await api(`/api/books/${bookId}/reviews`, { method: 'POST', body: payload })
      }
      setRating(0)
      setBody('')
      onSaved()
    } catch (err) {
      setError(err.message)
      setFieldErrors(err.fields ?? {})
    } finally {
      setSaving(false)
    }
  }

  return (
    <form className="review-form" onSubmit={submit}>
      <div className="star-input" role="radiogroup" aria-label="Rating">
        {[1, 2, 3, 4, 5].map((n) => (
          <button
            key={n}
            type="button"
            className={n <= rating ? 'on' : ''}
            onClick={() => setRating(n)}
            aria-label={`${n} star${n > 1 ? 's' : ''}`}
          >
            {n <= rating ? '★' : '☆'}
          </button>
        ))}
      </div>
      {fieldErrors.rating && <p className="error">{fieldErrors.rating}</p>}

      <textarea
        rows={4}
        placeholder="What did you think? (optional)"
        value={body}
        onChange={(e) => setBody(e.target.value)}
        maxLength={2000}
      />
      {fieldErrors.body && <p className="error">{fieldErrors.body}</p>}
      {fieldErrors.userId && <p className="error">{fieldErrors.userId}</p>}
      {error && !Object.keys(fieldErrors).length && <p className="error">{error}</p>}

      <div className="form-actions">
        <button type="submit" disabled={saving}>
          {saving ? 'Saving...' : editing ? 'Save changes' : 'Post review'}
        </button>
        {editing && (
          <button type="button" onClick={onCancel}>Cancel</button>
        )}
      </div>
    </form>
  )
}