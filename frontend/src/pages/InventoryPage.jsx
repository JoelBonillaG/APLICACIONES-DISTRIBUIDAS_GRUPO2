import { useState, useEffect } from 'react';
import { productService } from '../services/productService';
import { toast } from 'react-toastify';
import { FiPackage, FiSearch, FiEdit, FiTrash2, FiRefreshCw, FiCheck, FiX, FiAlertTriangle } from 'react-icons/fi';
import FormField from '../components/FormField';
import Button from '../components/Button';
import Modal from '../components/Modal';
import ConfirmModal from '../components/ConfirmModal';
import LoadingSpinner from '../components/LoadingSpinner';

const InventoryPage = () => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isConfirmModalOpen, setIsConfirmModalOpen] = useState(false);
  const [confirmAction, setConfirmAction] = useState(null);
  const [confirmMessage, setConfirmMessage] = useState('');
  const [confirmTitle, setConfirmTitle] = useState('');
  const [confirmVariant, setConfirmVariant] = useState('danger');
  const [editingProduct, setEditingProduct] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    stock: '',
    criticalLevel: '',
  });
  const [formErrors, setFormErrors] = useState({});
  const [filters, setFilters] = useState({
    name: '',
    active: null,
    minStock: '',
    maxStock: '',
    minPrice: '',
    maxPrice: '',
  });

  useEffect(() => {
    loadProducts();
  }, [filters]);

  const loadProducts = async () => {
    setLoading(true);
    const filterParams = {};
    
    if (filters.name) filterParams.name = filters.name;
    if (filters.active !== null && filters.active !== '') {
      filterParams.active = filters.active === 'true';
    }
    if (filters.minStock) filterParams.minStock = parseInt(filters.minStock);
    if (filters.maxStock) filterParams.maxStock = parseInt(filters.maxStock);
    if (filters.minPrice) filterParams.minPrice = parseFloat(filters.minPrice);
    if (filters.maxPrice) filterParams.maxPrice = parseFloat(filters.maxPrice);

    const { data, error } = await productService.getAll(filterParams);
    
    if (error) {
      toast.error(error.message || 'Error al cargar productos');
    } else {
      setProducts(data || []);
    }
    setLoading(false);
  };

  const validateForm = () => {
    const errors = {};

    if (!formData.name.trim()) {
      errors.name = 'El nombre es obligatorio';
    }
    if (!formData.description.trim()) {
      errors.description = 'La descripción es obligatoria';
    }
    if (!formData.price || parseFloat(formData.price) <= 0) {
      errors.price = 'El precio debe ser mayor a cero';
    }
    if (formData.stock === '' || parseInt(formData.stock) < 0) {
      errors.stock = 'El stock no puede ser negativo';
    }
    if (formData.criticalLevel === '' || parseInt(formData.criticalLevel) < 0) {
      errors.criticalLevel = 'El nivel crítico no puede ser negativo';
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    setLoading(true);
    const productData = {
      name: formData.name.trim(),
      description: formData.description.trim(),
      price: parseFloat(formData.price),
      stock: parseInt(formData.stock),
      criticalLevel: parseInt(formData.criticalLevel),
    };

    // Al crear, siempre se crea como activo
    if (!editingProduct) {
      productData.active = true;
    }

    let result;
    if (editingProduct) {
      result = await productService.update(editingProduct.id, productData);
    } else {
      result = await productService.create(productData);
    }

    if (result.error) {
      // Manejar errores de campo
      if (result.error.fieldErrors && Object.keys(result.error.fieldErrors).length > 0) {
        setFormErrors(result.error.fieldErrors);
      } else {
        toast.error(result.error.message || 'Error al guardar producto');
      }
    } else {
      toast.success(editingProduct ? 'Producto actualizado exitosamente' : 'Producto creado exitosamente');
      setIsModalOpen(false);
      resetForm();
      loadProducts();
    }
    setLoading(false);
  };

  const handleDelete = (productId) => {
    setConfirmTitle('Eliminar Producto');
    setConfirmMessage('¿Está seguro de eliminar este producto? Esta acción no se puede deshacer.');
    setConfirmVariant('danger');
    setConfirmAction(() => async () => {
      setLoading(true);
      const { error } = await productService.delete(productId);
      
      if (error) {
        toast.error(error.message || 'Error al eliminar producto');
      } else {
        toast.success('Producto eliminado exitosamente');
        loadProducts();
      }
      setLoading(false);
    });
    setIsConfirmModalOpen(true);
  };

  const handleEdit = (product) => {
    setEditingProduct(product);
    setFormData({
      name: product.name || '',
      description: product.description || '',
      price: product.price?.toString() || '',
      stock: product.stock?.toString() || '',
      criticalLevel: product.criticalLevel?.toString() || '',
    });
    setFormErrors({});
    setIsModalOpen(true);
  };

  const handleReactivate = (productId) => {
    setConfirmTitle('Reactivar Producto');
    setConfirmMessage('¿Está seguro de reactivar este producto? El producto volverá a estar disponible.');
    setConfirmVariant('success');
    setConfirmAction(() => async () => {
      setLoading(true);
      const { error } = await productService.update(productId, { active: true });
      
      if (error) {
        toast.error(error.message || 'Error al reactivar producto');
      } else {
        toast.success('Producto reactivado exitosamente');
        loadProducts();
      }
      setLoading(false);
    });
    setIsConfirmModalOpen(true);
  };

  const resetForm = () => {
    setFormData({
      name: '',
      description: '',
      price: '',
      stock: '',
      criticalLevel: '',
    });
    setFormErrors({});
    setEditingProduct(null);
  };

  const handleOpenModal = () => {
    resetForm();
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    resetForm();
  };

  const handleFilterChange = (field, value) => {
    setFilters((prev) => ({ ...prev, [field]: value }));
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('es-MX', {
      style: 'currency',
      currency: 'MXN',
    }).format(price);
  };

  const formatDate = (dateString) => {
    if (!dateString) return '-';
    return new Date(dateString).toLocaleString('es-MX');
  };

  return (
    <div style={{ padding: '2rem', maxWidth: '1400px', margin: '0 auto' }}>
      <div style={{ 
        display: 'flex', 
        justifyContent: 'space-between', 
        alignItems: 'center', 
        marginBottom: '2rem',
        backgroundColor: '#ffffff',
        padding: '1.5rem 2rem',
        borderRadius: '12px',
        boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1)',
      }}>
        <div>
          <h1 style={{ margin: 0, color: '#0f172a', fontSize: '2rem', fontWeight: '700', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <FiPackage /> Gestión de Inventario
          </h1>
          <p style={{ margin: '0.5rem 0 0 0', color: '#64748b', fontSize: '0.875rem' }}>
            Administra tus productos y controla el stock
          </p>
        </div>
        <Button onClick={handleOpenModal} size="large">+ Nuevo Producto</Button>
      </div>

      {/* Filtros */}
      <div style={{ 
        backgroundColor: '#ffffff', 
        padding: '1.5rem', 
        borderRadius: '12px', 
        marginBottom: '2rem',
        boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1)',
        border: '1px solid #e2e8f0',
      }}>
        <h3 style={{ margin: '0 0 1rem 0', color: '#0f172a', fontSize: '1.125rem', fontWeight: '600', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <FiSearch /> Filtros de Búsqueda
        </h3>
        <div style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
          gap: '1rem',
        }}>
          <FormField
            label="Nombre"
            id="filter-name"
            value={filters.name}
            onChange={(e) => handleFilterChange('name', e.target.value)}
            placeholder="Buscar por nombre..."
          />
          <div>
            <label style={{ 
              display: 'block', 
              marginBottom: '0.5rem', 
              fontWeight: '500',
              color: '#0f172a',
              fontSize: '0.875rem',
            }}>
              Estado
            </label>
            <select
              value={filters.active === null ? '' : filters.active.toString()}
              onChange={(e) => handleFilterChange('active', e.target.value === '' ? null : e.target.value)}
              style={{
                width: '100%',
                padding: '0.75rem 1rem',
                border: '2px solid #e2e8f0',
                borderRadius: '8px',
                fontSize: '1rem',
                backgroundColor: '#ffffff',
                color: '#0f172a',
                transition: 'all 0.2s ease',
                outline: 'none',
              }}
              onFocus={(e) => {
                e.target.style.borderColor = '#6366f1';
                e.target.style.boxShadow = '0 0 0 3px rgb(99 102 241 / 0.1)';
              }}
              onBlur={(e) => {
                e.target.style.borderColor = '#e2e8f0';
                e.target.style.boxShadow = 'none';
              }}
            >
              <option value="">Todos</option>
              <option value="true">Activo</option>
              <option value="false">Inactivo</option>
            </select>
          </div>
        <FormField
          label="Stock Mín."
          id="filter-min-stock"
          type="number"
          value={filters.minStock}
          onChange={(e) => handleFilterChange('minStock', e.target.value)}
        />
        <FormField
          label="Stock Máx."
          id="filter-max-stock"
          type="number"
          value={filters.maxStock}
          onChange={(e) => handleFilterChange('maxStock', e.target.value)}
        />
        <FormField
          label="Precio Mín."
          id="filter-min-price"
          type="number"
          step="0.01"
          value={filters.minPrice}
          onChange={(e) => handleFilterChange('minPrice', e.target.value)}
        />
        <FormField
          label="Precio Máx."
          id="filter-max-price"
          type="number"
          step="0.01"
          value={filters.maxPrice}
          onChange={(e) => handleFilterChange('maxPrice', e.target.value)}
        />
        </div>
      </div>

      {/* Tabla de productos */}
      <div style={{ 
        overflowX: 'auto',
        backgroundColor: '#ffffff',
        borderRadius: '12px',
        boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1)',
        border: '1px solid #e2e8f0',
      }}>
        <table style={{ 
          width: '100%', 
          borderCollapse: 'collapse',
        }}>
          <thead>
            <tr style={{ 
              backgroundColor: '#6366f1',
              color: 'white',
            }}>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'left', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Nombre</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'left', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Descripción</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'right', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Precio</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'right', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Stock</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'right', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Nivel Crítico</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'center', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Estado</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'center', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Creado</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'center', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {loading && products.length === 0 ? (
              <tr>
                <td colSpan="8" style={{ padding: '3rem', textAlign: 'center' }}>
                  <LoadingSpinner />
                </td>
              </tr>
            ) : products.length === 0 ? (
              <tr>
                <td colSpan="8" style={{ 
                  padding: '3rem', 
                  textAlign: 'center', 
                  color: '#64748b',
                  fontSize: '1rem',
                }}>
                  <FiPackage style={{ fontSize: '3rem', marginBottom: '1rem', color: '#64748b' }} />
                  <div>No hay productos disponibles</div>
                </td>
              </tr>
            ) : (
                products.map((product, index) => (
                  <tr 
                    key={product.id} 
                    style={{ 
                      borderBottom: '1px solid #f1f5f9',
                      transition: 'all 0.2s ease',
                      backgroundColor: index % 2 === 0 ? '#ffffff' : '#f8fafc',
                    }}
                    onMouseEnter={(e) => {
                      e.currentTarget.style.backgroundColor = '#f1f5f9';
                    }}
                    onMouseLeave={(e) => {
                      e.currentTarget.style.backgroundColor = index % 2 === 0 ? '#ffffff' : '#f8fafc';
                    }}
                  >
                    <td style={{ padding: '1rem', fontWeight: '500', color: '#0f172a' }}>{product.name}</td>
                    <td style={{ padding: '1rem', color: '#64748b', fontSize: '0.875rem' }}>{product.description}</td>
                    <td style={{ padding: '1rem', textAlign: 'right', fontWeight: '600', color: '#0f172a' }}>{formatPrice(product.price)}</td>
                    <td style={{ 
                      padding: '1rem', 
                      textAlign: 'right',
                      color: product.stock <= product.criticalLevel ? '#ef4444' : '#0f172a',
                      fontWeight: product.stock <= product.criticalLevel ? '700' : '500',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'flex-end',
                      gap: '0.25rem',
                    }}>
                      {product.stock <= product.criticalLevel && <FiAlertTriangle />}
                      {product.stock}
                    </td>
                    <td style={{ padding: '1rem', textAlign: 'right', color: '#64748b' }}>{product.criticalLevel}</td>
                    <td style={{ padding: '1rem', textAlign: 'center' }}>
                      <span style={{
                        padding: '0.375rem 0.75rem',
                        borderRadius: '6px',
                        backgroundColor: product.active ? '#10b981' : '#64748b',
                        color: 'white',
                        fontSize: '0.75rem',
                        fontWeight: '600',
                        textTransform: 'uppercase',
                        letterSpacing: '0.05em',
                        display: 'inline-flex',
                        alignItems: 'center',
                        gap: '0.25rem',
                      }}>
                        {product.active ? <><FiCheck /> Activo</> : <><FiX /> Inactivo</>}
                      </span>
                    </td>
                    <td style={{ padding: '1rem', textAlign: 'center', fontSize: '0.875rem', color: '#64748b' }}>
                      {formatDate(product.createdAt)}
                    </td>
                    <td style={{ padding: '1rem', textAlign: 'center' }}>
                      <div style={{ display: 'flex', gap: '0.5rem', justifyContent: 'center', flexWrap: 'wrap' }}>
                        {!product.active ? (
                          <Button variant="success" size="small" onClick={() => handleReactivate(product.id)}>
                            <FiRefreshCw style={{ marginRight: '0.25rem' }} /> Reactivar
                          </Button>
                        ) : (
                          <>
                            <Button variant="secondary" size="small" onClick={() => handleEdit(product)}>
                              <FiEdit style={{ marginRight: '0.25rem' }} /> Editar
                            </Button>
                            <Button variant="danger" size="small" onClick={() => handleDelete(product.id)}>
                              <FiTrash2 style={{ marginRight: '0.25rem' }} /> Eliminar
                            </Button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

      {/* Modal de confirmación */}
      <ConfirmModal
        isOpen={isConfirmModalOpen}
        onClose={() => setIsConfirmModalOpen(false)}
        onConfirm={() => {
          if (confirmAction) {
            confirmAction();
          }
        }}
        title={confirmTitle}
        message={confirmMessage}
        confirmText="Confirmar"
        cancelText="Cancelar"
        variant={confirmVariant}
      />

      {/* Modal de formulario */}
      <Modal
        isOpen={isModalOpen}
        onClose={handleCloseModal}
        title={editingProduct ? 'Editar Producto' : 'Nuevo Producto'}
      >
        <form onSubmit={handleSubmit}>
          <FormField
            label="Nombre"
            id="name"
            value={formData.name}
            onChange={(e) => {
              setFormData({ ...formData, name: e.target.value });
              if (formErrors.name) setFormErrors({ ...formErrors, name: '' });
            }}
            error={formErrors.name}
            required
          />
          <FormField
            label="Descripción"
            id="description"
            value={formData.description}
            onChange={(e) => {
              setFormData({ ...formData, description: e.target.value });
              if (formErrors.description) setFormErrors({ ...formErrors, description: '' });
            }}
            error={formErrors.description}
            required
          />
          <FormField
            label="Precio"
            id="price"
            type="number"
            step="0.01"
            min="0.01"
            value={formData.price}
            onChange={(e) => {
              setFormData({ ...formData, price: e.target.value });
              if (formErrors.price) setFormErrors({ ...formErrors, price: '' });
            }}
            error={formErrors.price}
            required
          />
          <FormField
            label="Stock"
            id="stock"
            type="number"
            min="0"
            value={formData.stock}
            onChange={(e) => {
              setFormData({ ...formData, stock: e.target.value });
              if (formErrors.stock) setFormErrors({ ...formErrors, stock: '' });
            }}
            error={formErrors.stock}
            required
          />
          <FormField
            label="Nivel Crítico"
            id="criticalLevel"
            type="number"
            min="0"
            value={formData.criticalLevel}
            onChange={(e) => {
              setFormData({ ...formData, criticalLevel: e.target.value });
              if (formErrors.criticalLevel) setFormErrors({ ...formErrors, criticalLevel: '' });
            }}
            error={formErrors.criticalLevel}
            required
          />
          <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
            <Button type="button" variant="secondary" onClick={handleCloseModal}>
              Cancelar
            </Button>
            <Button type="submit" disabled={loading}>
              {loading ? 'Guardando...' : editingProduct ? 'Actualizar' : 'Crear'}
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default InventoryPage;

