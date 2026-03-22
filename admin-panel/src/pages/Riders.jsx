import { useEffect, useState } from 'react'
import Layout from '../components/Layout.jsx'
import { getRiders, createRider, updateRider, deleteRider, updateRiderStatus } from '../api/api.js'

const EMPTY = { riderName: '', phone: '', vehicleNumber: '' }
const STATUSES = ['AVAILABLE', 'BUSY', 'OFFLINE']

export default function Riders() {
  const [riders,  setRiders]  = useState([])
  const [loading, setLoading] = useState(true)
  const [modal,   setModal]   = useState(false)   // 'create' | 'edit' | false
  const [viewModal, setViewModal] = useState(false)
  const [form,    setForm]    = useState(EMPTY)
  const [editId,  setEditId]  = useState(null)
  const [viewRider, setViewRider] = useState(null)
  const [saving,  setSaving]  = useState(false)

  const load = () => {
    setLoading(true)
    getRiders()
      .then(data => { setRiders(data); setLoading(false) })
      .catch(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => { setForm(EMPTY); setEditId(null); setModal('create') }

  const openEdit = (r) => {
    setForm({ riderName: r.riderName, phone: r.phone || '', vehicleNumber: r.vehicleNumber || '' })
    setEditId(r.id)
    setModal('edit')
  }

  const openView = (r) => {
    setViewRider(r)
    setViewModal(true)
  }

  const handleSave = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      if (modal === 'edit' && editId) {
        await updateRider(editId, form)
      } else {
        await createRider(form)
      }
      setModal(false)
      load()
    } catch (err) {
      alert('Save failed: ' + err.message)
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this rider?')) return
    try { await deleteRider(id); load() }
    catch (err) { alert('Delete failed: ' + err.message) }
  }

  const handleStatus = async (id, status) => {
    try { await updateRiderStatus(id, status); load() }
    catch (err) { alert('Update failed: ' + err.message) }
  }

  return (
    <Layout title="Riders">
      <div className="card">
        <div className="card-header">
          <h2>All Riders</h2>
          <button className="btn btn-primary" onClick={openCreate}>+ Add Rider</button>
        </div>

        {loading ? <p className="loading">Loading…</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Phone</th>
                  <th>Vehicle</th>
                  <th>Status</th>
                  <th>Update Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {riders.length === 0 && (
                  <tr><td colSpan={7} className="empty">No riders found</td></tr>
                )}
                {riders.map(r => (
                  <tr key={r.id}>
                    <td>#{r.id}</td>
                    <td><strong>{r.riderName}</strong></td>
                    <td>{r.phone || '—'}</td>
                    <td>{r.vehicleNumber || '—'}</td>
                    <td>
                      <span className={`badge badge-${(r.currentStatus || '').toLowerCase()}`}>
                        {r.currentStatus || '—'}
                      </span>
                    </td>
                    <td>
                      <select
                        value={r.currentStatus}
                        onChange={e => handleStatus(r.id, e.target.value)}
                        style={{ padding:'4px 8px', borderRadius:6, border:'1px solid #ddd', fontSize:12 }}
                      >
                        {STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
                      </select>
                    </td>
                    <td style={{ display:'flex', gap:6 }}>
                      <button className="btn btn-sm" style={{ background:'#e3f2fd', color:'#1565c0' }} onClick={() => openView(r)}>View</button>
                      <button className="btn btn-sm" style={{ background:'#fff3e0', color:'#e65100' }} onClick={() => openEdit(r)}>Edit</button>
                      <button className="btn btn-sm btn-danger" onClick={() => handleDelete(r.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* View Modal */}
      {viewModal && viewRider && (
        <div className="modal-overlay" onClick={e => e.target === e.currentTarget && setViewModal(false)}>
          <div className="modal">
            <h3>Rider Details</h3>
            <div style={{ display:'flex', flexDirection:'column', gap:12, padding:'8px 0' }}>
              <div><strong>ID:</strong> #{viewRider.id}</div>
              <div><strong>Name:</strong> {viewRider.riderName}</div>
              <div><strong>Phone:</strong> {viewRider.phone || '—'}</div>
              <div><strong>Vehicle Number:</strong> {viewRider.vehicleNumber || '—'}</div>
              <div><strong>Status:</strong>{' '}
                <span className={`badge badge-${(viewRider.currentStatus || '').toLowerCase()}`}>
                  {viewRider.currentStatus || '—'}
                </span>
              </div>
            </div>
            <div className="modal-actions">
              <button className="btn" style={{ background:'#eee' }} onClick={() => setViewModal(false)}>Close</button>
              <button className="btn btn-primary" onClick={() => { setViewModal(false); openEdit(viewRider) }}>Edit</button>
            </div>
          </div>
        </div>
      )}

      {/* Create / Edit Modal */}
      {modal && (
        <div className="modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}>
          <div className="modal">
            <h3>{modal === 'edit' ? 'Edit Rider' : 'Add Rider'}</h3>
            <form onSubmit={handleSave}>
              <div className="form-group">
                <label>Rider Name</label>
                <input value={form.riderName} onChange={e => setForm(f => ({ ...f, riderName: e.target.value }))} required />
              </div>
              <div className="form-group">
                <label>Phone</label>
                <input value={form.phone} onChange={e => setForm(f => ({ ...f, phone: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>Vehicle Number</label>
                <input value={form.vehicleNumber} onChange={e => setForm(f => ({ ...f, vehicleNumber: e.target.value }))} />
              </div>
              <div className="modal-actions">
                <button type="button" className="btn" style={{ background:'#eee' }} onClick={() => setModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : (modal === 'edit' ? 'Update' : 'Save')}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </Layout>
  )
}
