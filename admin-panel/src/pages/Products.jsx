import { useEffect, useState, useRef } from 'react'
import Layout from '../components/Layout.jsx'
import { getProducts, getCategories, createProduct, updateProduct, deleteProduct } from '../api/api.js'
import { storage } from '../firebase.js'
import { ref, uploadBytesResumable, getDownloadURL } from 'firebase/storage'

const EMPTY = { name: '', description: '', price: '', imageUrl: '', categoryId: '', stockQty: 99, available: true }

export default function Products() {
  const [products,   setProducts]   = useState([])
  const [categories, setCategories] = useState([])
  const [loading,    setLoading]    = useState(true)
  const [modal,      setModal]      = useState(false)
  const [editing,    setEditing]    = useState(null)   // null = create, object = edit
  const [form,       setForm]       = useState(EMPTY)
  const [saving,     setSaving]     = useState(false)
  const [imageFile,  setImageFile]  = useState(null)   // File to upload
  const [preview,    setPreview]    = useState(null)   // Object URL for preview
  const [uploadPct,  setUploadPct]  = useState(0)      // 0-100
  const fileInputRef = useRef()

  const load = () => {
    setLoading(true)
    Promise.all([getProducts(), getCategories()]).then(([p, c]) => {
      setProducts(p); setCategories(c); setLoading(false)
    }).catch(() => setLoading(false))
  }

  useEffect(load, [])

  const openCreate = () => {
    setEditing(null); setForm(EMPTY)
    setImageFile(null); setPreview(null); setUploadPct(0)
    setModal(true)
  }
  const openEdit = (p) => {
    setEditing(p)
    setForm({ name: p.name, description: p.description, price: p.price,
      imageUrl: p.imageUrl, categoryId: p.categoryId,
      stockQty: p.stockQty, available: p.available })
    setImageFile(null); setPreview(p.imageUrl || null); setUploadPct(0)
    setModal(true)
  }

  const handleFileChange = (e) => {
    const file = e.target.files?.[0]
    if (!file) return
    setImageFile(file)
    setPreview(URL.createObjectURL(file))
  }

  const uploadImage = (file) => new Promise((resolve, reject) => {
    const path = `products/${Date.now()}_${file.name}`
    const storageRef = ref(storage, path)
    const task = uploadBytesResumable(storageRef, file)
    task.on('state_changed',
      snap => setUploadPct(Math.round(snap.bytesTransferred / snap.totalBytes * 100)),
      reject,
      () => getDownloadURL(task.snapshot.ref).then(resolve).catch(reject)
    )
  })

  const handleSave = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      let imageUrl = form.imageUrl
      if (imageFile) {
        imageUrl = await uploadImage(imageFile)
      }
      const payload = { ...form, imageUrl, price: parseFloat(form.price), stockQty: parseInt(form.stockQty), categoryId: parseInt(form.categoryId) }
      if (editing) await updateProduct(editing.id, payload)
      else         await createProduct(payload)
      setModal(false); load()
    } catch (err) {
      const msg = err?.code === 'storage/unauthorized'
        ? 'Upload failed: Firebase Storage rules not published yet.\nGo to Firebase Console → Storage → Rules → Publish.'
        : err?.code
          ? `Upload failed (${err.code}): ${err.message}`
          : `Save failed: ${err.message}`
      alert(msg)
    }
    finally { setSaving(false) }
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this product?')) return
    try { await deleteProduct(id); load() } catch (err) { alert('Delete failed: ' + err.message) }
  }

  const catName = (id) => categories.find(c => c.id === id)?.name || id

  return (
    <Layout title="Products">
      <div className="card">
        <div className="card-header">
          <h2>All Products</h2>
          <button className="btn btn-primary" onClick={openCreate}>+ Add Product</button>
        </div>

        {loading ? <p className="loading">Loading…</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Image</th>
                  <th>Name</th>
                  <th>Category</th>
                  <th>Price</th>
                  <th>Stock</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {products.length === 0 && (
                  <tr><td colSpan={7} className="empty">No products found</td></tr>
                )}
                {products.map(p => (
                  <tr key={p.id}>
                    <td>
                      {p.imageUrl
                        ? <img src={p.imageUrl} alt={p.name} className="img-thumb" />
                        : <span className="no-img">☕</span>}
                    </td>
                    <td><strong>{p.name}</strong><br /><span style={{ color:'#888', fontSize:12 }}>{p.description}</span></td>
                    <td>{catName(p.categoryId)}</td>
                    <td>Rs. {(p.price || 0).toFixed(2)}</td>
                    <td>{p.stockQty}</td>
                    <td>
                      <span className={`badge ${p.available ? 'badge-completed' : 'badge-cancelled'}`}>
                        {p.available ? 'Available' : 'Unavailable'}
                      </span>
                    </td>
                    <td style={{ display:'flex', gap:6 }}>
                      <button className="btn btn-sm btn-primary" onClick={() => openEdit(p)}>Edit</button>
                      <button className="btn btn-sm btn-danger"  onClick={() => handleDelete(p.id)}>Delete</button>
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
            <h3>{editing ? 'Edit Product' : 'Add Product'}</h3>
            <form onSubmit={handleSave}>
              <div className="form-row">
                <div className="form-group">
                  <label>Name</label>
                  <input value={form.name} onChange={e => setForm(f => ({ ...f, name: e.target.value }))} required />
                </div>
                <div className="form-group">
                  <label>Category</label>
                  <select value={form.categoryId} onChange={e => setForm(f => ({ ...f, categoryId: e.target.value }))} required>
                    <option value="">Select…</option>
                    {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                </div>
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea rows={2} value={form.description} onChange={e => setForm(f => ({ ...f, description: e.target.value }))} />
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label>Price (LKR)</label>
                  <input type="number" step="0.01" value={form.price} onChange={e => setForm(f => ({ ...f, price: e.target.value }))} required />
                </div>
                <div className="form-group">
                  <label>Stock Qty</label>
                  <input type="number" value={form.stockQty} onChange={e => setForm(f => ({ ...f, stockQty: e.target.value }))} required />
                </div>
              </div>
              <div className="form-group">
                <label>Product Image</label>
                <div style={{ display:'flex', alignItems:'center', gap:12, marginTop:4 }}>
                  {preview && (
                    <img src={preview} alt="preview" style={{ width:64, height:64, objectFit:'cover', borderRadius:8, border:'1px solid #ddd' }} />
                  )}
                  <div style={{ flex:1 }}>
                    <input
                      type="file"
                      accept="image/*"
                      ref={fileInputRef}
                      style={{ display:'none' }}
                      onChange={handleFileChange}
                    />
                    <button type="button" className="btn btn-sm" style={{ background:'#eee' }}
                      onClick={() => fileInputRef.current.click()}>
                      {preview ? 'Change Image' : 'Upload Image'}
                    </button>
                    {imageFile && (
                      <div style={{ fontSize:11, color:'#888', marginTop:4 }}>
                        {saving && uploadPct > 0 && uploadPct < 100
                          ? `Uploading… ${uploadPct}%`
                          : imageFile.name}
                      </div>
                    )}
                  </div>
                </div>
              </div>
              <div className="form-group">
                <label>
                  <input type="checkbox" checked={form.isAvailable} onChange={e => setForm(f => ({ ...f, isAvailable: e.target.checked }))} />
                  {' '}Available
                </label>
              </div>
              <div className="modal-actions">
                <button type="button" className="btn" style={{ background:'#eee' }} onClick={() => setModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </Layout>
  )
}
