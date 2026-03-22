import { useEffect, useState } from 'react'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { onAuthStateChanged } from 'firebase/auth'
import { auth } from './firebase.js'

import Login      from './pages/Login.jsx'
import Dashboard  from './pages/Dashboard.jsx'
import Products   from './pages/Products.jsx'
import Categories from './pages/Categories.jsx'
import Orders     from './pages/Orders.jsx'
import Riders     from './pages/Riders.jsx'

export default function App() {
  const [user,    setUser]    = useState(undefined)  // undefined = loading

  useEffect(() => {
    const unsub = onAuthStateChanged(auth, u => setUser(u))
    return unsub
  }, [])

  // Still checking auth state
  if (user === undefined) return null

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={user ? <Navigate to="/" replace /> : <Login />} />

        {/* Protected routes */}
        <Route path="/"            element={user ? <Dashboard  /> : <Navigate to="/login" replace />} />
        <Route path="/orders"      element={user ? <Orders     /> : <Navigate to="/login" replace />} />
        <Route path="/riders"      element={user ? <Riders     /> : <Navigate to="/login" replace />} />
        <Route path="/products"    element={user ? <Products   /> : <Navigate to="/login" replace />} />
        <Route path="/categories"  element={user ? <Categories /> : <Navigate to="/login" replace />} />

        {/* Fallback */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
