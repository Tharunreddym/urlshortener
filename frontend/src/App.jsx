import { useState, useEffect, useCallback } from 'react'
import axios from 'axios'
import {
  AreaChart, Area, BarChart, Bar,
  XAxis, YAxis, CartesianGrid, Tooltip,
  ResponsiveContainer, Cell
} from 'recharts'
import ShortenForm from './components/ShortenForm'
import './index.css'

const Tooltip_ = ({ active, payload, label, color }) => {
  if (!active || !payload?.length) return null
  return (
    <div style={{
      background: '#1c2128', border: `1px solid ${color}30`,
      borderRadius: 8, padding: '8px 13px',
      fontFamily: "'JetBrains Mono',monospace", fontSize: 11
    }}>
      <p style={{ color: '#7a8694', marginBottom: 3, fontSize: 10 }}>{label}</p>
      <p style={{ color, fontWeight: 600 }}>{payload[0].value} clicks</p>
    </div>
  )
}

const BAR_COLORS = ['#7eb8d4','#a99dd4','#e8a4a4','#e8c97a','#8fb89a']

export default function App() {
  const [analytics, setAnalytics] = useState(null)
  const [loading, setLoading]     = useState(true)
  const [error, setError]         = useState(null)

  const fetchAnalytics = useCallback(async () => {
    try {
      const { data } = await axios.get('/api/analytics/summary')
      setAnalytics(data)
      setError(null)
    } catch {
      setError('Cannot reach backend on :8080 — is Spring Boot running?')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchAnalytics()
    const t = setInterval(fetchAnalytics, 10000)
    return () => clearInterval(t)
  }, [fetchAnalytics])

  const chartData = analytics
    ? [...analytics.clicksOverTime].reverse().map(d => ({ ...d, day: d.day?.slice(5,10) }))
    : []

  return (
    <div className="app">
      <header className="header fade-1">
        <div className="header-brand">
          <div className="header-logo">🔗</div>
          <h1>Shortn</h1>
        </div>
        <div className="header-right">
          <span className="tag tag-sky">Base62</span>
          <span className="tag tag-lavender">Kafka</span>
          <span className="tag tag-live">Live</span>
        </div>
      </header>

      <main className="main">
        <div className="hero fade-2">
          <div className="hero-eyebrow">⚡ production-grade url shortener</div>
          <h2>Short links,<br/><em>deep insights.</em></h2>
          <p className="hero-sub">
            redis cache · kafka pipeline · base62 · react analytics
          </p>
        </div>

        <div className="fade-3">
          <ShortenForm onShorten={fetchAnalytics} />
        </div>

        {error && <div className="error-banner fade-3">{error}</div>}

        {loading && (
          <div className="loading">
            <div className="spinner" />
            loading analytics...
          </div>
        )}

        {analytics && (
          <>
            <div className="stat-row fade-4">
              {[
                { value: analytics.totalClicks,            label: 'Total Clicks',  icon: '✦' },
                { value: analytics.topUrls.length,         label: 'Active Links',  icon: '⬡' },
                { value: analytics.clicksOverTime.length,  label: 'Days Tracked',  icon: '◈' },
              ].map((s, i) => (
                <div className="stat-card" key={i}>
                  <div className="stat-glow" />
                  <span className="stat-icon">{s.icon}</span>
                  <div className="stat-value">{s.value ?? '—'}</div>
                  <div className="stat-label">{s.label}</div>
                </div>
              ))}
            </div>

            <div className="chart-card fade-5">
              <div className="chart-header">
                <span className="chart-title">Click Trend</span>
                <span className="chart-badge badge-sky">last 30 days</span>
              </div>
              <ResponsiveContainer width="100%" height={200}>
                <AreaChart data={chartData} margin={{ top:4, right:4, left:-22, bottom:0 }}>
                  <defs>
                    <linearGradient id="skyGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%"  stopColor="#7eb8d4" stopOpacity={0.2}/>
                      <stop offset="95%" stopColor="#7eb8d4" stopOpacity={0}/>
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="day" tick={{ fontSize:10 }} />
                  <YAxis allowDecimals={false} tick={{ fontSize:10 }} />
                  <Tooltip content={<Tooltip_ color="#7eb8d4" />} />
                  <Area type="monotone" dataKey="clicks"
                    stroke="#7eb8d4" strokeWidth={1.5}
                    fill="url(#skyGrad)"
                    dot={{ fill:'#7eb8d4', r:2.5, strokeWidth:0 }}
                    activeDot={{ r:4, fill:'#a99dd4', strokeWidth:0 }}
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>

            <div className="chart-card fade-5">
              <div className="chart-header">
                <span className="chart-title">Top Links</span>
                <span className="chart-badge badge-lavender">by clicks</span>
              </div>
              <ResponsiveContainer width="100%" height={200}>
                <BarChart data={analytics.topUrls} margin={{ top:4, right:4, left:-22, bottom:0 }}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="short_code" tick={{ fontSize:10 }} />
                  <YAxis allowDecimals={false} tick={{ fontSize:10 }} />
                  <Tooltip content={<Tooltip_ color="#a99dd4" />} />
                  <Bar dataKey="clicks" radius={[3,3,0,0]}>
                    {analytics.topUrls.map((_, i) => (
                      <Cell key={i} fill={BAR_COLORS[i % BAR_COLORS.length]} fillOpacity={0.85} />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>
          </>
        )}
      </main>
    </div>
  )
}
