import { useState } from 'react'
import { Link, Route, Routes } from 'react-router-dom'
import './App.css'
import BookList from './pages/BookList.jsx'
import BookDetail from './pages/BookDetail.jsx'
import { getUserId, setUserId } from './user.js'

export default function App() {
  const [userId, setUser] = useState(getUserId())

  function changeUser(e) {
    setUser(e.target.value)
    setUserId(e.target.value)
  }

  return (
    <div className="container">
      <header className="topbar">
        <Link to="/" className="brand">Book Reviews</Link>
        <label className="whoami">
          Acting as (temporary)
          <input value={userId} onChange={changeUser} />
        </label>
      </header>

      <Routes>
        <Route path="/" element={<BookList />} />
        <Route path="/books/:id" element={<BookDetail userId={userId} />} />
        <Route
          path="*"
          element={<p>Page not found. <Link to="/">Back to books</Link></p>}
        />
      </Routes>
    </div>
  )
}