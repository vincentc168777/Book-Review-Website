export default function Stars({ value }) {
  const n = Math.max(0, Math.min(5, Math.round(value)))
  return (
    <span className="stars" aria-label={`${n} out of 5 stars`}>
      {'★'.repeat(n)}{'☆'.repeat(5 - n)}
    </span>
  )
}