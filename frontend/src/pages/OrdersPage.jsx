import { useState, useEffect } from 'react';
import { orderService, productLocalService } from '../services/orderService';
import { toast } from 'react-toastify';
import { FiShoppingCart, FiSearch, FiCheck, FiX, FiAlertCircle } from 'react-icons/fi';
import FormField from '../components/FormField';
import Button from '../components/Button';
import Modal from '../components/Modal';
import ConfirmModal from '../components/ConfirmModal';
import LoadingSpinner from '../components/LoadingSpinner';

const OrdersPage = () => {
  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isCancelModalOpen, setIsCancelModalOpen] = useState(false);
  const [isConfirmModalOpen, setIsConfirmModalOpen] = useState(false);
  const [confirmAction, setConfirmAction] = useState(null);
  const [confirmMessage, setConfirmMessage] = useState('');
  const [confirmTitle, setConfirmTitle] = useState('');
  const [confirmVariant, setConfirmVariant] = useState('danger');
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [formData, setFormData] = useState({
    customerName: '',
    items: [{ productId: '', quantity: '' }],
  });
  const [cancelReason, setCancelReason] = useState('');
  const [formErrors, setFormErrors] = useState({});
  const [filters, setFilters] = useState({
    customerName: '',
    status: '',
    createdFrom: '',
    createdTo: '',
  });

  useEffect(() => {
    loadOrders();
  }, [filters]);

  useEffect(() => {
    loadProducts();
  }, []);

  const loadOrders = async () => {
    setLoading(true);
    const filterParams = {};
    
    if (filters.customerName) filterParams.customerName = filters.customerName;
    if (filters.status) filterParams.status = filters.status;
    if (filters.createdFrom) {
      // Convertir formato datetime-local a ISO 8601
      const date = new Date(filters.createdFrom);
      filterParams.createdFrom = date.toISOString();
    }
    if (filters.createdTo) {
      // Convertir formato datetime-local a ISO 8601
      const date = new Date(filters.createdTo);
      filterParams.createdTo = date.toISOString();
    }

    const { data, error } = await orderService.getAll(filterParams);
    
    if (error) {
      toast.error(error.message || 'Error al cargar pedidos');
    } else {
      setOrders(data || []);
    }
    setLoading(false);
  };

  const loadProducts = async () => {
    const { data, error } = await productLocalService.getAll();
    
    if (error) {
      console.error('Error al cargar productos:', error);
      toast.error(error.message || 'Error al cargar productos. Por favor, recargue la página.');
      setProducts([]);
    } else {
      // Validar que los productos tengan IDs válidos
      const validProducts = (data || []).filter(p => {
        if (!p.id) {
          console.warn('Producto sin ID:', p);
          return false;
        }
        // Validar que el ID sea un UUID válido
        const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
        if (!uuidRegex.test(p.id)) {
          console.warn('Producto con ID inválido:', p.id, p);
          return false;
        }
        // Solo incluir productos activos
        if (!p.active) {
          return false;
        }
        return true;
      });
      
      console.log('Productos cargados:', validProducts.length, 'de', (data || []).length);
      if (validProducts.length === 0 && (data || []).length > 0) {
        console.warn('Todos los productos fueron filtrados. Productos originales:', data);
      }
      setProducts(validProducts);
      
      if (validProducts.length === 0) {
        toast.warning('No hay productos disponibles para crear pedidos. Verifique que existan productos activos en el sistema.');
      }
    }
  };

  const validateForm = () => {
    const errors = {};

    if (!formData.customerName.trim()) {
      errors.customerName = 'El nombre del cliente es obligatorio';
    }

    if (!formData.items || formData.items.length === 0) {
      errors.items = 'Debe agregar al menos un producto al pedido';
    } else {
      formData.items.forEach((item, index) => {
        if (!item.productId || item.productId.trim() === '') {
          errors[`items.${index}.productId`] = 'Debe seleccionar un producto';
        } else {
          // Validar que sea un UUID válido
          const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
          if (!uuidRegex.test(item.productId)) {
            errors[`items.${index}.productId`] = 'ID de producto inválido';
          }
        }
        if (!item.quantity || parseInt(item.quantity) < 1) {
          errors[`items.${index}.quantity`] = 'La cantidad debe ser al menos 1';
        }
      });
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
    
    // Validar que los productos cargados estén disponibles
    if (products.length === 0) {
      toast.error('No hay productos disponibles. Por favor, recargue la página.');
      setLoading(false);
      return;
    }
    
    // Filtrar y validar items antes de enviar
    const validItems = formData.items
      .filter(item => item.productId && item.productId.trim() !== '' && item.quantity)
      .map(item => {
        // Asegurar que productId sea un UUID válido (sin espacios, como string)
        let productId = item.productId;
        
        // Si es string, limpiarlo
        if (typeof productId === 'string') {
          productId = productId.trim();
        } else {
          // Si es otro tipo, convertirlo a string
          productId = String(productId).trim();
        }
        
        // Validar formato UUID
        const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
        if (!uuidRegex.test(productId)) {
          console.error('ProductId inválido:', productId);
          toast.error(`ID de producto inválido: ${productId}. Por favor, seleccione un producto válido.`);
          setLoading(false);
          throw new Error(`ID de producto inválido: ${productId}`);
        }
        
        // Verificar que el producto existe en la lista cargada
        const productExists = products.some(p => p.id === productId);
        if (!productExists) {
          console.error('Producto no existe en la lista:', productId);
          toast.error(`El producto seleccionado no está disponible. Por favor, recargue la página.`);
          setLoading(false);
          throw new Error(`Producto no disponible: ${productId}`);
        }
        
        return {
          productId: productId,
          quantity: parseInt(item.quantity, 10),
        };
      });

    if (validItems.length === 0) {
      toast.error('Debe agregar al menos un producto válido al pedido');
      setLoading(false);
      return;
    }

    const orderData = {
      customerName: formData.customerName.trim(),
      items: validItems,
    };

    // Validar que todos los productos existan en la lista cargada antes de enviar
    const missingProducts = [];
    validItems.forEach(item => {
      const product = products.find(p => p.id === item.productId);
      if (!product) {
        missingProducts.push(item.productId);
        console.error('Producto no encontrado en la lista cargada:', item.productId);
      } else {
        console.log('Producto encontrado:', product.name, 'ID:', product.id, 'Stock:', product.stock);
        
        // Validar stock disponible
        if (product.stock < item.quantity) {
          toast.error(`El producto "${product.name}" no tiene suficiente stock. Stock disponible: ${product.stock}, solicitado: ${item.quantity}`);
          setLoading(false);
          return;
        }
      }
    });

    if (missingProducts.length > 0) {
      toast.error(`Los siguientes productos no están disponibles: ${missingProducts.join(', ')}. Por favor, recargue la página o verifique que los productos existan.`);
      setLoading(false);
      return;
    }

    try {
      const { data, error } = await orderService.create(orderData);

      if (error) {
        // Manejar errores de campo
        if (error.fieldErrors && Object.keys(error.fieldErrors).length > 0) {
          setFormErrors(error.fieldErrors);
          // Mostrar mensajes de error por campo
          Object.keys(error.fieldErrors).forEach(field => {
            const fieldError = error.fieldErrors[field];
            if (fieldError) {
              console.error(`Error en campo ${field}:`, fieldError);
              // Mostrar error específico del campo en el toast
              if (field.includes('productId')) {
                toast.error(`Error en producto: ${fieldError}`);
              } else if (field.includes('quantity')) {
                toast.error(`Error en cantidad: ${fieldError}`);
              }
            }
          });
        }
        
        // Mostrar el mensaje de error general
        const errorMessage = error.message || 'Error al crear pedido';
        console.error('Error completo:', error);
        
        // Mensajes más específicos según el error
        if (errorMessage.includes('no está disponible') || errorMessage.includes('no se encuentra')) {
          toast.error('El producto seleccionado no está disponible. Por favor, recargue la página y verifique que el producto exista.');
        } else if (errorMessage.includes('stock') || errorMessage.includes('insuficiente')) {
          toast.error('Stock insuficiente para completar el pedido.');
        } else if (errorMessage.includes('servidor') || errorMessage.includes('500')) {
          toast.error('Error en el servidor. Verifique que los productos existan y estén disponibles en el sistema.');
        } else {
          toast.error(errorMessage);
        }
      } else {
        toast.success('Pedido creado exitosamente');
        setIsModalOpen(false);
        resetForm();
        loadOrders();
      }
    } catch (err) {
      console.error('Error inesperado al crear pedido:', err);
      toast.error(err.message || 'Error inesperado al crear pedido. Por favor, intente nuevamente.');
    } finally {
      setLoading(false);
    }
  };

  const handleComplete = (orderId) => {
    setConfirmTitle('Completar Pedido');
    setConfirmMessage('¿Está seguro de completar este pedido? Esta acción marcará el pedido como completado.');
    setConfirmVariant('success');
    setConfirmAction(() => async () => {
      setLoading(true);
      const { error } = await orderService.complete(orderId);
      
      if (error) {
        toast.error(error.message || 'Error al completar pedido');
      } else {
        toast.success('Pedido completado exitosamente');
        loadOrders();
      }
      setLoading(false);
    });
    setIsConfirmModalOpen(true);
  };

  const handleCancel = async () => {
    if (!cancelReason.trim()) {
      toast.error('Debe indicar el motivo de la cancelación');
      return;
    }

    if (!selectedOrder) return;

    setLoading(true);
    const { error } = await orderService.cancel(selectedOrder.id, cancelReason);
    
    if (error) {
      if (error.fieldErrors && error.fieldErrors.reason) {
        toast.error(error.fieldErrors.reason);
      } else {
        toast.error(error.message || 'Error al cancelar pedido');
      }
    } else {
      toast.success('Pedido cancelado exitosamente');
      setIsCancelModalOpen(false);
      setCancelReason('');
      setSelectedOrder(null);
      loadOrders();
    }
    setLoading(false);
  };

  const handleOpenCancelModal = (order) => {
    setSelectedOrder(order);
    setCancelReason('');
    setIsCancelModalOpen(true);
  };

  const resetForm = () => {
    setFormData({
      customerName: '',
      items: [{ productId: '', quantity: '' }],
    });
    setFormErrors({});
  };

  const handleOpenModal = () => {
    resetForm();
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    resetForm();
  };

  const addItem = () => {
    setFormData({
      ...formData,
      items: [...formData.items, { productId: '', quantity: '' }],
    });
  };

  const removeItem = (index) => {
    const newItems = formData.items.filter((_, i) => i !== index);
    setFormData({ ...formData, items: newItems });
  };

  const updateItem = (index, field, value) => {
    const newItems = [...formData.items];
    newItems[index] = { ...newItems[index], [field]: value };
    setFormData({ ...formData, items: newItems });
    
    // Limpiar error del campo
    const errorKey = `items.${index}.${field}`;
    if (formErrors[errorKey]) {
      const newErrors = { ...formErrors };
      delete newErrors[errorKey];
      setFormErrors(newErrors);
    }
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

  const getStatusColor = (status) => {
    switch (status) {
      case 'CREATED':
        return '#646cff';
      case 'COMPLETED':
        return '#28a745';
      case 'CANCELLED':
        return '#dc3545';
      default:
        return '#6c757d';
    }
  };

  const getStatusLabel = (status) => {
    switch (status) {
      case 'CREATED':
        return 'Creado';
      case 'COMPLETED':
        return 'Completado';
      case 'CANCELLED':
        return 'Cancelado';
      default:
        return status;
    }
  };

  const getProductName = (productId) => {
    const product = products.find(p => p.id === productId);
    return product ? product.name : 'Producto no encontrado';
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
            <FiShoppingCart /> Gestión de Pedidos
          </h1>
          <p style={{ margin: '0.5rem 0 0 0', color: '#64748b', fontSize: '0.875rem' }}>
            Crea y gestiona los pedidos de tus clientes
          </p>
        </div>
        <Button onClick={handleOpenModal} size="large">+ Nuevo Pedido</Button>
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
            label="Cliente"
            id="filter-customer"
            value={filters.customerName}
            onChange={(e) => handleFilterChange('customerName', e.target.value)}
            placeholder="Buscar por cliente..."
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
              value={filters.status}
              onChange={(e) => handleFilterChange('status', e.target.value)}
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
              <option value="CREATED">Creado</option>
              <option value="COMPLETED">Completado</option>
              <option value="CANCELLED">Cancelado</option>
            </select>
          </div>
        <FormField
          label="Desde"
          id="filter-from"
          type="datetime-local"
          value={filters.createdFrom}
          onChange={(e) => handleFilterChange('createdFrom', e.target.value)}
        />
        <FormField
          label="Hasta"
          id="filter-to"
          type="datetime-local"
          value={filters.createdTo}
          onChange={(e) => handleFilterChange('createdTo', e.target.value)}
        />
        </div>
      </div>

      {/* Tabla de pedidos */}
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
              <th style={{ padding: '1.25rem 1rem', textAlign: 'left', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>ID</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'left', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Cliente</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'center', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Estado</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'right', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Total</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'left', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Productos</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'center', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Creado</th>
              <th style={{ padding: '1.25rem 1rem', textAlign: 'center', fontWeight: '600', fontSize: '0.875rem', textTransform: 'uppercase', letterSpacing: '0.05em' }}>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {loading && orders.length === 0 ? (
              <tr>
                <td colSpan="7" style={{ padding: '3rem', textAlign: 'center' }}>
                  <LoadingSpinner />
                </td>
              </tr>
            ) : orders.length === 0 ? (
              <tr>
                <td colSpan="7" style={{ 
                  padding: '3rem', 
                  textAlign: 'center', 
                  color: '#64748b',
                  fontSize: '1rem',
                }}>
                  <FiShoppingCart style={{ fontSize: '3rem', marginBottom: '1rem', color: '#64748b' }} />
                  <div>No hay pedidos disponibles</div>
                </td>
              </tr>
            ) : (
                orders.map((order, index) => (
                  <tr 
                    key={order.id} 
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
                    <td style={{ padding: '1rem', fontSize: '0.875rem', color: '#64748b', fontFamily: 'monospace' }}>
                      {order.id.substring(0, 8)}...
                    </td>
                    <td style={{ padding: '1rem', fontWeight: '500', color: '#0f172a' }}>{order.customerName}</td>
                    <td style={{ padding: '1rem', textAlign: 'center' }}>
                      <span style={{
                        padding: '0.375rem 0.75rem',
                        borderRadius: '6px',
                        backgroundColor: getStatusColor(order.status),
                        color: 'white',
                        fontSize: '0.75rem',
                        fontWeight: '600',
                        textTransform: 'uppercase',
                        letterSpacing: '0.05em',
                        display: 'inline-flex',
                        alignItems: 'center',
                        gap: '0.25rem',
                      }}>
                        {order.status === 'COMPLETED' && <FiCheck />}
                        {order.status === 'CANCELLED' && <FiX />}
                        {getStatusLabel(order.status)}
                      </span>
                    </td>
                    <td style={{ padding: '1rem', textAlign: 'right', fontWeight: '700', color: '#0f172a', fontSize: '1.125rem' }}>
                      {formatPrice(order.totalAmount)}
                    </td>
                    <td style={{ padding: '1rem' }}>
                      <div style={{ fontSize: '0.875rem', color: '#64748b' }}>
                        {order.items?.map((item, idx) => (
                          <div key={idx} style={{ marginBottom: '0.25rem' }}>
                            • {item.productName} x{item.quantity} <span style={{ color: '#10b981', fontWeight: '600' }}>({formatPrice(item.price)})</span>
                          </div>
                        ))}
                      </div>
                    </td>
                    <td style={{ padding: '1rem', textAlign: 'center', fontSize: '0.875rem', color: '#64748b' }}>
                      {formatDate(order.createdAt)}
                    </td>
                    <td style={{ padding: '1rem', textAlign: 'center' }}>
                      {order.status === 'CREATED' ? (
                        <div style={{ display: 'flex', gap: '0.5rem', justifyContent: 'center', flexWrap: 'wrap' }}>
                          <Button variant="success" size="small" onClick={() => handleComplete(order.id)}>
                            <FiCheck style={{ marginRight: '0.25rem' }} /> Completar
                          </Button>
                          <Button variant="danger" size="small" onClick={() => handleOpenCancelModal(order)}>
                            <FiX style={{ marginRight: '0.25rem' }} /> Cancelar
                          </Button>
                        </div>
                      ) : order.status === 'CANCELLED' && order.cancellationReason ? (
                        <div style={{ 
                          fontSize: '0.75rem', 
                          color: '#ef4444',
                          padding: '0.75rem',
                          backgroundColor: '#fef2f2',
                          borderRadius: '8px',
                          border: '1px solid #fecaca',
                          maxWidth: '250px',
                          textAlign: 'left',
                        }}>
                          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem', fontWeight: '600' }}>
                            <FiAlertCircle /> Motivo de Cancelación
                          </div>
                          <div style={{ color: '#991b1b', lineHeight: '1.4' }}>
                            {order.cancellationReason}
                          </div>
                        </div>
                      ) : null}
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

      {/* Modal de crear pedido */}
      <Modal
        isOpen={isModalOpen}
        onClose={handleCloseModal}
        title="Nuevo Pedido"
      >
        <form onSubmit={handleSubmit}>
          <FormField
            label="Nombre del Cliente"
            id="customerName"
            value={formData.customerName}
            onChange={(e) => {
              setFormData({ ...formData, customerName: e.target.value });
              if (formErrors.customerName) setFormErrors({ ...formErrors, customerName: '' });
            }}
            error={formErrors.customerName}
            required
          />

          <div style={{ marginBottom: '1rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
              <label style={{ fontWeight: '500' }}>
                Productos
                {formErrors.items && (
                  <span style={{ color: '#dc3545', marginLeft: '0.5rem' }}>
                    {formErrors.items}
                  </span>
                )}
              </label>
              <Button type="button" variant="secondary" onClick={addItem}>
                + Agregar Producto
              </Button>
            </div>

            {formData.items.map((item, index) => (
              <div key={index} style={{ 
                display: 'grid', 
                gridTemplateColumns: '2fr 1fr auto', 
                gap: '0.5rem', 
                marginBottom: '0.5rem',
                alignItems: 'start',
              }}>
                <div>
                  <select
                    value={item.productId || ''}
                    onChange={(e) => {
                      const selectedValue = e.target.value;
                      updateItem(index, 'productId', selectedValue);
                    }}
                    style={{
                      width: '100%',
                      padding: '0.75rem 1rem',
                      border: formErrors[`items.${index}.productId`] ? '2px solid #dc3545' : '2px solid #e2e8f0',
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
                      e.target.style.borderColor = formErrors[`items.${index}.productId`] ? '#dc3545' : '#e2e8f0';
                      e.target.style.boxShadow = 'none';
                    }}
                  >
                    <option value="">Seleccionar producto</option>
                    {products
                      .filter(p => p.active)
                      .map((product) => (
                        <option key={product.id} value={product.id || ''}>
                          {product.name} - Stock: {product.stock} - {formatPrice(product.price)}
                        </option>
                      ))}
                  </select>
                  {formErrors[`items.${index}.productId`] && (
                    <div style={{ color: '#dc3545', fontSize: '0.875rem', marginTop: '0.25rem' }}>
                      {formErrors[`items.${index}.productId`]}
                    </div>
                  )}
                </div>
                <div>
                  <input
                    type="number"
                    min="1"
                    value={item.quantity}
                    onChange={(e) => updateItem(index, 'quantity', e.target.value)}
                    placeholder="Cantidad"
                    style={{
                      width: '100%',
                      padding: '0.5rem',
                      border: formErrors[`items.${index}.quantity`] ? '2px solid #dc3545' : '1px solid #ccc',
                      borderRadius: '4px',
                      fontSize: '1rem',
                    }}
                  />
                  {formErrors[`items.${index}.quantity`] && (
                    <div style={{ color: '#dc3545', fontSize: '0.875rem', marginTop: '0.25rem' }}>
                      {formErrors[`items.${index}.quantity`]}
                    </div>
                  )}
                </div>
                {formData.items.length > 1 && (
                  <Button
                    type="button"
                    variant="danger"
                    onClick={() => removeItem(index)}
                    style={{ padding: '0.5rem 1rem' }}
                  >
                    ×
                  </Button>
                )}
              </div>
            ))}
          </div>

          <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
            <Button type="button" variant="secondary" onClick={handleCloseModal}>
              Cancelar
            </Button>
            <Button type="submit" disabled={loading}>
              {loading ? 'Creando...' : 'Crear Pedido'}
            </Button>
          </div>
        </form>
      </Modal>

      {/* Modal de cancelar pedido */}
      <Modal
        isOpen={isCancelModalOpen}
        onClose={() => {
          setIsCancelModalOpen(false);
          setCancelReason('');
          setSelectedOrder(null);
        }}
        title="Cancelar Pedido"
      >
        <div>
          <p style={{ marginBottom: '1rem', color: '#666' }}>
            ¿Está seguro de cancelar este pedido? Debe indicar el motivo de la cancelación.
          </p>
          <FormField
            label="Motivo de Cancelación"
            id="cancelReason"
            value={cancelReason}
            onChange={(e) => setCancelReason(e.target.value)}
            required
          />
          <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
            <Button
              type="button"
              variant="secondary"
              onClick={() => {
                setIsCancelModalOpen(false);
                setCancelReason('');
                setSelectedOrder(null);
              }}
            >
              Cancelar
            </Button>
            <Button variant="danger" onClick={handleCancel} disabled={loading || !cancelReason.trim()}>
              {loading ? 'Cancelando...' : 'Confirmar Cancelación'}
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
};

export default OrdersPage;

