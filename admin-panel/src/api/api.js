import axios from 'axios'
import { auth } from '../firebase.js'

const BASE = '/api'   // Vite proxy → http://localhost:8080/api

/** Returns an axios instance with the Firebase Bearer token already attached. */
async function client() {
  let token = ''
  try {
    const user = auth.currentUser
    if (user) token = await user.getIdToken()
  } catch (_) {}

  return axios.create({
    baseURL: BASE,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    }
  })
}

// ── Categories ───────────────────────────────────────────────────────────────
export const getCategories    = async ()       => (await (await client()).get('/categories')).data
export const createCategory   = async (data)   => (await (await client()).post('/categories', data)).data
export const updateCategory   = async (id, data) => (await (await client()).put(`/categories/${id}`, data)).data
export const deleteCategory   = async (id)     => (await (await client()).delete(`/categories/${id}`)).data

// ── Products ─────────────────────────────────────────────────────────────────
export const getProducts   = async (catId) => (await (await client()).get('/products', { params: catId ? { categoryId: catId } : {} })).data
export const createProduct = async (data)  => (await (await client()).post('/products', data)).data
export const updateProduct = async (id, data) => (await (await client()).put(`/products/${id}`, data)).data
export const deleteProduct = async (id)    => (await (await client()).delete(`/products/${id}`)).data

// ── Orders ───────────────────────────────────────────────────────────────────
export const getOrders     = async ()      => (await (await client()).get('/orders')).data
export const getOrder      = async (id)    => (await (await client()).get(`/orders/${id}`)).data
export const updateOrderStatus = async (id, status) => (await (await client()).put(`/orders/${id}/status`, { status })).data

// ── Riders ───────────────────────────────────────────────────────────────────
export const getRiders     = async ()      => (await (await client()).get('/riders')).data
export const getRider      = async (id)    => (await (await client()).get(`/riders/${id}`)).data
export const createRider   = async (data)  => (await (await client()).post('/riders', data)).data
export const updateRider   = async (id, data) => (await (await client()).put(`/riders/${id}`, data)).data
export const deleteRider   = async (id)    => (await (await client()).delete(`/riders/${id}`)).data
export const updateRiderStatus = async (id, status) => (await (await client()).put(`/riders/${id}/status`, { status })).data

// ── Delivery (assign rider to order) ────────────────────────────────────────
export const assignRiderToOrder = async (data) => (await (await client()).post('/delivery', data)).data
export const getDeliveryByOrder = async (orderId) => (await (await client()).get(`/delivery/${orderId}`)).data
