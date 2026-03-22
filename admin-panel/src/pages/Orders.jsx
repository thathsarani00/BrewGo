import { useEffect, useState } from 'react'
import Layout from '../components/Layout.jsx'
import { getOrders, updateOrderStatus, getRiders, assignRiderToOrder } from '../api/api.js'

const STATUSES = ['PENDING', 'CONFIRMED', 'PREPARING', 'READY', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED']

export default function Orders() {
  const [orders,  setOrders]  = useState([])
  const [riders,  setRiders]  = useState([])
  const [loading, setLoading] = useState(true)
  const [detail,  setDetail]  = useState(null)

  const load = () => {
    setLoading(true)
    Promise.all([getOrders(), getRiders()])
      .then(([o, r]) => { setOrders(o); setRiders(r); setLoading(false) })
      .catch(() => setLoading(false))
  }

  useEffect(load, [])

  const handleStatus = async (id, status) => {
    try { await updateOrderStatus(id, status); load() } catch (err) { alert('Update failed: ' + err.message) }
  }

  const handleAssignRider = async (orderId, riderId) => {
    if (!riderId) return
    const rider = riders.find(r => r.id === parseInt(riderId))
    try {
      await assignRiderToOrder({
        orderId: orderId,
        riderId: parseInt(riderId),
        riderName: rider ? rider.riderName : '',
        latitude: 0,
        longitude: 0,
        deliveryStatus: 'ASSIGNED'
      })
      // Also update order status to OUT_FOR_DELIVERY
      await updateOrderStatus(orderId, 'OUT_FOR_DELIVERY')
      load()
    } catch (err) {
      alert('Assign failed: ' + err.message)
    }
  }

  return (
    <Layout title="Orders">
      <div className="card">
        <div className="card-header"><h2>All Orders</h2></div>

        {loading ? <p className="loading">Loading…</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>User</th>
                  <th>Amount</th>
                  <th>Payment</th>
                  <th>Delivery</th>
                  <th>Status</th>
                  <th>Update Status</th>
                  <th>Assign Rider</th>
                  <th>Date</th>
                </tr>
              </thead>
              <tbody>
                {orders.length === 0 && (
                  <tr><td colSpan={9} className="empty">No orders found</td></tr>
                )}
                {orders.map(o => (
                  <tr key={o.id}>
                    <td
                      style={{ color:'#1e88e5', cursor:'pointer', fontWeight:600 }}
                      onClick={() => setDetail(o)}
                    >#{o.id}</td>
                    <td style={{ fontSize:12, color:'#555' }}>{o.userId}</td>
                    <td>Rs. {(o.totalAmount || 0).toFixed(2)}</td>
                    <td>
                      <span className={`badge ${o.paymentStatus === 'PAID' ? 'badge-paid' : 'badge-pending'}`}>
                        {o.paymentMethod} / {o.paymentStatus}
                      </span>
                    </td>
                    <td style={{ fontSize:12 }}>{o.deliveryType}</td>
                    <td><StatusBadge status={o.orderStatus} /></td>
                    <td>
                      <select
                        value={o.orderStatus}
                        onChange={e => handleStatus(o.id, e.target.value)}
                        style={{ padding:'4px 8px', borderRadius:6, border:'1px solid #ddd', fontSize:12 }}
                      >
                        {STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
                      </select>
                    </td>
                    <td>
                      {o.deliveryType === 'DELIVERY' ? (
                        <select
                          defaultValue=""
                          onChange={e => handleAssignRider(o.id, e.target.value)}
                          style={{ padding:'4px 8px', borderRadius:6, border:'1px solid #ddd', fontSize:12 }}
                        >
                          <option value="">Select rider…</option>
                          {riders.filter(r => r.currentStatus === 'AVAILABLE').map(r => (
                            <option key={r.id} value={r.id}>{r.riderName}</option>
                          ))}
                        </select>
                      ) : (
                        <span style={{ fontSize:12, color:'#999' }}>Pickup</span>
                      )}
                    </td>
                    <td style={{ fontSize:12, color:'#888' }}>{o.createdAt}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Order detail modal */}
      {detail && (
        <div className="modal-overlay" onClick={e => e.target === e.currentTarget && setDetail(null)}>
          <div className="modal">
            <h3>Order #{detail.id} — Items</h3>
            <table style={{ width:'100%', borderCollapse:'collapse', fontSize:14 }}>
              <thead>
                <tr>
                  <th style={{ textAlign:'left', padding:'8px 0', borderBottom:'1px solid #eee' }}>Product</th>
                  <th style={{ textAlign:'right', padding:'8px 0', borderBottom:'1px solid #eee' }}>Qty</th>
                  <th style={{ textAlign:'right', padding:'8px 0', borderBottom:'1px solid #eee' }}>Subtotal</th>
                </tr>
              </thead>
              <tbody>
                {(detail.items || []).map((item, i) => (
                  <tr key={i}>
                    <td style={{ padding:'8px 0' }}>{item.productName}</td>
                    <td style={{ textAlign:'right' }}>{item.quantity}</td>
                    <td style={{ textAlign:'right' }}>Rs. {(item.subtotal || 0).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
              <tfoot>
                <tr>
                  <td colSpan={2} style={{ textAlign:'right', fontWeight:600, padding:'10px 0', borderTop:'2px solid #eee' }}>Total</td>
                  <td style={{ textAlign:'right', fontWeight:700, borderTop:'2px solid #eee' }}>Rs. {(detail.totalAmount || 0).toFixed(2)}</td>
                </tr>
              </tfoot>
            </table>
            {detail.deliveryAddress && (
              <p style={{ marginTop:14, fontSize:13, color:'#555' }}>
                📍 {detail.deliveryAddress}
              </p>
            )}
            <div className="modal-actions">
              <button className="btn" style={{ background:'#eee' }} onClick={() => setDetail(null)}>Close</button>
            </div>
          </div>
        </div>
      )}
    </Layout>
  )
}

function StatusBadge({ status }) {
  return <span className={`badge badge-${(status || '').toLowerCase()}`}>{status || '—'}</span>
}
