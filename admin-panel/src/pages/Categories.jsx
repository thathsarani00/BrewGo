import { useEffect, useState } from 'react'
import Layout from '../components/Layout.jsx'
import { getCategories, createCategory, updateCategory, deleteCategory } from '../api/api.js'

const EMPTY = { name: '', description: '', active: true }

export default function Categories() {
  const [cats,    setCats]    = useState([])
  const [loading, setLoading] = useState(true)
  const [modal,   setModal]   = useState(false)
  const [editing, setEditing] = useState(null)
  const [form,    setForm]    = useState(EMPTY)
  const [saving,  setSaving]  = useState(false)

  const load = () => {
    setLoading(true)
    getCategories().then(data => { setCats(data); setLoading(false) }).catch(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => { setEditing(null); setForm(EMPTY); setModal(true) }
  const openEdit   = (c) => { setEditing(c); setForm({ name: c.name, description: c.description, active: c.active }); setModal(true) }

  const handleSave = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      if (editing) await updateCategory(editing.id, form)
      else         await createCategory(form)
      setModal(false); load()
    } catch (err) { alert('Save failed: ' + err.message) }
    finally { setSaving(false) }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this category?')) return
    try { await deleteCategory(id); load() } catch (err) { alert('Delete failed: ' + err.message) }
  }

  return (
    <Layout title="Categories">
      <div className="card">
        <div className="card-header">
          <h2>All Categories</h2>
          <button className="btn btn-primary" onClick={openCreate}>+ Add Category</button>
        </div>

        {loading ? <p className="loading">Loading…</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Description</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {cats.length === 0 && (
                  <tr><td colSpan={5} className="empty">No categories found</td></tr>
                )}
                {cats.map(c => (
                  <tr key={c.id}>
                    <td style={{ color: '#888' }}>#{c.id}</td>
                    <td><strong>{c.name}</strong></td>
                    <td style={{ color: '#666' }}>{c.description}</td>
                    <td>
                      <span className={`badge ${c.active ? 'badge-completed' : 'badge-cancelled'}`}>
                        {c.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td style={{ display: 'flex', gap: 6 }}>
                      <button className="btn btn-sm btn-primary" onClick={() => openEdit(c)}>Edit</button>
                      <button className="btn btn-sm btn-danger"  onClick={() => handleDelete(c.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {modal && (
        <div className="modal-overlay" onClick={e => e.target === e.currentTarget && setModal(false)}>
          <div className="modal">
            <h3>{editing ? 'Edit Category' : 'Add Category'}</h3>
            <form onSubmit={handleSave}>
              <div className="form-group">
                <label>Name</label>
                <input value={form.name} onChange={e => setForm(f => ({ ...f, name: e.target.value }))} required />
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea rows={3} value={form.description} onChange={e => setForm(f => ({ ...f, description: e.target.value }))} />
              </div>
              <div className="form-group">
                <label>
                  <input type="checkbox" checked={form.active} onChange={e => setForm(f => ({ ...f, active: e.target.checked }))} />
                  {' '}Active
                </label>
              </div>
              <div className="modal-actions">
                <button type="button" className="btn" onClick={() => setModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </Layout>
  )
}
