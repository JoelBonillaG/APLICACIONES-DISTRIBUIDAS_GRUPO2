import { BrowserRouter as Router, Routes, Route, Link, useLocation } from 'react-router-dom';
import { ToastContainer } from 'react-toastify';
import { FiPackage, FiShoppingCart } from 'react-icons/fi';
import 'react-toastify/dist/ReactToastify.css';
import InventoryPage from './pages/InventoryPage';
import OrdersPage from './pages/OrdersPage';
import './App.css';

const Navigation = () => {
  const location = useLocation();

  const navStyle = {
    backgroundColor: '#1e293b',
    padding: '1.25rem 2rem',
    marginBottom: '2rem',
    boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1)',
    borderBottom: '3px solid #6366f1',
  };

  const navListStyle = {
    display: 'flex',
    listStyle: 'none',
    margin: 0,
    padding: 0,
    gap: '0.5rem',
    maxWidth: '1400px',
    marginLeft: 'auto',
    marginRight: 'auto',
  };

  const linkStyle = (isActive) => ({
    color: isActive ? '#ffffff' : 'rgba(255, 255, 255, 0.8)',
    textDecoration: 'none',
    fontSize: '1rem',
    fontWeight: isActive ? '600' : '400',
    padding: '0.75rem 1.5rem',
    borderRadius: '8px',
    transition: 'all 0.2s ease',
    backgroundColor: isActive ? '#6366f1' : 'transparent',
    position: 'relative',
    display: 'inline-block',
  });

  return (
    <nav style={navStyle}>
      <ul style={navListStyle}>
        <li>
          <Link 
            to="/" 
            style={linkStyle(location.pathname === '/')}
            onMouseEnter={(e) => {
              if (location.pathname !== '/') {
                e.target.style.backgroundColor = 'rgba(99, 102, 241, 0.1)';
                e.target.style.color = '#ffffff';
              }
            }}
            onMouseLeave={(e) => {
              if (location.pathname !== '/') {
                e.target.style.backgroundColor = 'transparent';
                e.target.style.color = 'rgba(255, 255, 255, 0.8)';
              }
            }}
          >
            <FiPackage style={{ marginRight: '0.5rem' }} /> Inventario
          </Link>
        </li>
        <li>
          <Link 
            to="/orders" 
            style={linkStyle(location.pathname === '/orders')}
            onMouseEnter={(e) => {
              if (location.pathname !== '/orders') {
                e.target.style.backgroundColor = 'rgba(99, 102, 241, 0.1)';
                e.target.style.color = '#ffffff';
              }
            }}
            onMouseLeave={(e) => {
              if (location.pathname !== '/orders') {
                e.target.style.backgroundColor = 'transparent';
                e.target.style.color = 'rgba(255, 255, 255, 0.8)';
              }
            }}
          >
            <FiShoppingCart style={{ marginRight: '0.5rem' }} /> Pedidos
          </Link>
        </li>
      </ul>
    </nav>
  );
};

function App() {
  return (
    <Router>
      <div style={{ minHeight: '100vh', backgroundColor: '#f8fafc' }}>
        <Navigation />
        <Routes>
          <Route path="/" element={<InventoryPage />} />
          <Route path="/orders" element={<OrdersPage />} />
        </Routes>
        <ToastContainer
          position="top-right"
          autoClose={3000}
          hideProgressBar={false}
          newestOnTop={false}
          closeOnClick
          rtl={false}
          pauseOnFocusLoss
          draggable
          pauseOnHover
          theme="light"
          style={{ marginTop: '80px' }}
        />
      </div>
    </Router>
  );
}

export default App;
