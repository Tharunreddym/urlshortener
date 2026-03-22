import { useState } from 'react'
import axios from 'axios'

export default function ShortenForm({ onShorten }) {
  const [url,     setUrl]     = useState('')
  const [result,  setResult]  = useState(null)
  const [error,   setError]   = useState(null)
  const [loading, setLoading] = useState(false)
  const [copied,  setCopied]  = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!url.trim()) return
    setLoading(true); setError(null); setResult(null)
    try {
      const { data } = await axios.post('/api/shorten', { url })
      setResult(data); setUrl(''); onShorten?.()
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to shorten. Check the backend.')
    } finally {
      setLoading(false)
    }
  }

  const copy = () => {
    navigator.clipboard.writeText(result.shortUrl)
    setCopied(true)
    setTimeout(() => setCopied(false), 2000)
  }

  return (
    <div className="shorten-card">
      <form className="shorten-form" onSubmit={handleSubmit}>
        <input
          type="url" value={url}
          onChange={e => setUrl(e.target.value)}
          placeholder="https://paste-your-long-url-here.com/..."
          required className="url-input"
        />
        <button type="submit" className="btn-primary" disabled={loading}>
          {loading ? 'Shortening…' : 'Shorten →'}
        </button>
      </form>
      {error && <p className="form-error">{error}</p>}
      {result && (
        <div className="result-row">
          <div className="result-check">✓</div>
          <a href={result.shortUrl} target="_blank" rel="noreferrer" className="short-link">
            {result.shortUrl}
          </a>
          <button onClick={copy} className={`btn-copy ${copied ? 'copied' : ''}`}>
            {copied ? 'Copied!' : 'Copy'}
          </button>
        </div>
      )}
    </div>
  )
}
