import { useEffect, useState } from 'react'

export default function App() {
  const [status, setStatus] = useState('loading...')

  useEffect(() => {
    fetch('/api/health')
      .then(res => res.json())
      .then(data => setStatus(`${data.status} (db: ${data.database})`))
      .catch(err => setStatus('error: ' + err.message))
  }, [])

  return <h1>Backend: {status}</h1>
}