import Sidebar from './Sidebar.jsx'
import Topbar  from './Topbar.jsx'

export default function Layout({ title, children }) {
  return (
    <div className="layout">
      <Sidebar />
      <div className="main">
        <Topbar title={title} />
        <div className="content">{children}</div>
      </div>
    </div>
  )
}
