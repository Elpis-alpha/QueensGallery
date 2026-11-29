import { useState, type FormEvent } from "react";
import { Link, NavLink, Navigate, Outlet, useNavigate } from "react-router-dom";
import { useStore } from "../../store";

export function AdminLogin() {
  const { isAdmin, setAdmin } = useStore();
  const navigate = useNavigate();
  const [email, setEmail] = useState("owner@queensgallery.ng");
  const [password, setPassword] = useState("");

  if (isAdmin) return <Navigate to="/admin/orders" replace />;

  const submit = (e: FormEvent) => {
    e.preventDefault();
    setAdmin(true);
    navigate("/admin/orders");
  };

  return (
    <main className="admin-login">
      <form className="panel admin-login__box" onSubmit={submit}>
        <div className="brand brand--center">
          <span className="brand__mark">Q</span>
          <span><span className="brand__name">Queensgallery</span><span className="brand__tag">Shop admin</span></span>
        </div>
        <label className="field"><span>Email</span><input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} /></label>
        <label className="field"><span>Password</span><input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Any password works in the demo" /></label>
        <button className="btn btn--primary btn--block" type="submit">Sign in</button>
        <Link className="small center back" to="/">&larr; Back to the shop</Link>
      </form>
    </main>
  );
}

export function AdminLayout() {
  const { isAdmin, setAdmin, resetDemo, orders } = useStore();
  const navigate = useNavigate();
  if (!isAdmin) return <Navigate to="/admin" replace />;
  const toDeliver = orders.filter((o) => o.status === "Paid").length;

  return (
    <div className="admin">
      <header className="admin__bar">
        <div className="wrap admin__bar-inner">
          <Link to="/admin/orders" className="brand brand--small">
            <span className="brand__mark">Q</span>
            <span className="brand__name">Admin</span>
          </Link>
          <nav className="admin__nav">
            <NavLink to="/admin/orders">Orders{toDeliver > 0 && <span className="pill">{toDeliver}</span>}</NavLink>
            <NavLink to="/admin/products">Products</NavLink>
            <NavLink to="/admin/settings">Settings</NavLink>
            <Link to="/" target="_blank" rel="noreferrer">View shop &#8599;</Link>
          </nav>
          <div className="admin__actions">
            <button
              className="link-btn"
              onClick={() => { if (confirm("Reset the demo? Orders and product edits go back to the samples.")) resetDemo(); }}
            >Reset demo</button>
            <button className="link-btn" onClick={() => { setAdmin(false); navigate("/admin"); }}>Sign out</button>
          </div>
        </div>
      </header>
      <div className="wrap admin__main"><Outlet /></div>
    </div>
  );
}
