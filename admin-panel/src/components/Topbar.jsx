import { signOut } from 'firebase/auth'
import { auth } from '../firebase.js'

export default function Topbar({ title }) {
  const handleLogout = async () => {
    try { await signOut(auth) } catch (_) {}
  }

  return (
    <header className="topbar">
      <h1>{title}</h1>
      <div className="topbar-right">
        <button className="btn-logout" onClick={handleLogout}>Logout</button>
      </div>
    </header>
  )
}
