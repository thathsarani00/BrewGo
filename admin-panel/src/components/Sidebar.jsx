import { NavLink } from 'react-router-dom'

const links = [
  { to: '/',           icon: '📊', label: 'Dashboard'  },
  { to: '/orders',     icon: '🛒', label: 'Orders'     },
  { to: '/riders',     icon: '🚴', label: 'Riders'     },
  { to: '/products',   icon: '☕', label: 'Products'   },
  { to: '/categories', icon: '🗂️', label: 'Categories' },
]

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-logo">Brew<span>Go</span> Admin</div>
      <nav>
        {links.map(({ to, icon, label }) => (
          <NavLink
            key={to}
            to={to}
            end={to === '/'}
            className={({ isActive }) => 'nav-item' + (isActive ? ' active' : '')}
          >
            <span className="nav-icon">{icon}</span>
            {label}
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-footer">BrewGo v1.0</div>
    </aside>
  )
}
