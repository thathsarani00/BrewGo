import { useEffect, useState } from 'react'
import Layout from '../components/Layout.jsx'
import { getProducts, getOrders, getCategories } from '../api/api.js'

export default function Dashboard() {
  const [stats, setStats] = useState({ products: 0, categories: 0, orders: 0, revenue: 0 })
  const [recentOrders, setRecentOrders] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([getProducts(), getCategories(), getOrders()]).then(([products, cats, orders]) => {
      const revenue = orders.reduce((s, o) => s + (o.totalAmount || 0), 0)
      setStats({ products: products.length, categories: cats.length, orders: orders.length, revenue })
      setRecentOrders(orders.slice(0, 5))
      setLoading(false)
    }).catch(() => setLoading(false))
  }, [])

  return (
    <Layout title="Dashboard">
      <div className="stat-grid">
        <StatCard label="Total Orders"    value={stats.orders}                     />
        <StatCard label="Revenue (LKR)"   value={`Rs. ${stats.revenue.toFixed(2)}`} />
        <StatCard label="Products"        value={stats.products}                   />
        <StatCard label="Categories"      value={stats.categories}                 />
      </div>

      <div className="card">
        <div className="card-header"><h2>Recent Orders</h2></div>
        {loading ? <p className="loading">Loading…</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Order ID</th>
                  <th>User</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Date</th>
                </tr>
              </thead>
              <tbody>
                {recentOrders.length === 0 && (
                  <tr><td colSpan={5} style={{ textAlign: 'center', color: '#aaa', padding: '30px' }}>No orders yet</td></tr>
                )}
                {recentOrders.map(o => (
                  <tr key={o.id}>
                    <td>#{o.id}</td>
                    <td>{o.userId}</td>
                    <td>Rs. {(o.totalAmount || 0).toFixed(2)}</td>
                    <td><StatusBadge status={o.orderStatus} /></td>
                    <td style={{ color: '#888', fontSize: 13 }}>{o.createdAt}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </Layout>
  )
}

function StatCard({ label, value }) {
  return (
    <div className="stat-card">
      <div className="stat-label">{label}</div>
      <div className="stat-value">{value}</div>
    </div>
  )
}

function StatusBadge({ status }) {
  const cls = `badge badge-${(status || '').toLowerCase()}`
  return <span className={cls}>{status || '—'}</span>
}
