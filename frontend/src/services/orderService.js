import api from '../utils/api';
import { extractFieldErrors, extractErrorMessage } from '../utils/errorHandler';

const ORDERS_BASE_URL = '/orders/api/orders';
const PRODUCTS_LOCAL_BASE_URL = '/orders/api/products-local';

export const orderService = {
  /**
   * Obtiene todos los pedidos con filtros opcionales
   */
  getAll: async (filters = {}) => {
    try {
      const params = new URLSearchParams();
      
      if (filters.customerName) params.append('customerName', filters.customerName);
      if (filters.status) params.append('status', filters.status);
      if (filters.createdFrom) {
        params.append('createdFrom', filters.createdFrom);
      }
      if (filters.createdTo) {
        params.append('createdTo', filters.createdTo);
      }

      const queryString = params.toString();
      const url = queryString ? `${ORDERS_BASE_URL}?${queryString}` : ORDERS_BASE_URL;
      
      const response = await api.get(url);
      return { data: response.data, error: null };
    } catch (error) {
      return {
        data: null,
        error: {
          message: extractErrorMessage(error),
          fieldErrors: extractFieldErrors(error),
        },
      };
    }
  },

  /**
   * Obtiene un pedido por ID
   */
  getById: async (orderId) => {
    try {
      const response = await api.get(`${ORDERS_BASE_URL}/${orderId}`);
      return { data: response.data, error: null };
    } catch (error) {
      return {
        data: null,
        error: {
          message: extractErrorMessage(error),
          fieldErrors: extractFieldErrors(error),
        },
      };
    }
  },

  /**
   * Crea un nuevo pedido
   */
  create: async (orderData) => {
    try {
      // Asegurar que los productIds sean strings (UUIDs)
      const sanitizedData = {
        customerName: orderData.customerName,
        items: orderData.items.map(item => ({
          productId: String(item.productId), // Asegurar que sea string
          quantity: item.quantity,
        })),
      };
      
      console.log('Enviando pedido a:', ORDERS_BASE_URL);
      console.log('Datos del pedido (sanitizados):', JSON.stringify(sanitizedData, null, 2));
      
      const response = await api.post(ORDERS_BASE_URL, sanitizedData, {
        headers: {
          'Content-Type': 'application/json',
        },
      });
      return { data: response.data, error: null };
    } catch (error) {
      console.error('Error al crear pedido:', error);
      console.error('Respuesta del error:', error.response?.data);
      console.error('Estado del error:', error.response?.status);
      console.error('Headers del error:', error.response?.headers);
      
      // Log detallado del request que falló
      if (error.config) {
        console.error('Request que falló:', {
          url: error.config.url,
          method: error.config.method,
          data: error.config.data,
        });
      }
      
      return {
        data: null,
        error: {
          message: extractErrorMessage(error),
          fieldErrors: extractFieldErrors(error),
        },
      };
    }
  },

  /**
   * Completa un pedido
   */
  complete: async (orderId) => {
    try {
      const response = await api.put(`${ORDERS_BASE_URL}/${orderId}/complete`);
      return { data: response.data, error: null };
    } catch (error) {
      return {
        data: null,
        error: {
          message: extractErrorMessage(error),
          fieldErrors: extractFieldErrors(error),
        },
      };
    }
  },

  /**
   * Cancela un pedido
   */
  cancel: async (orderId, reason) => {
    try {
      const response = await api.put(`${ORDERS_BASE_URL}/${orderId}/cancel`, { reason });
      return { data: response.data, error: null };
    } catch (error) {
      return {
        data: null,
        error: {
          message: extractErrorMessage(error),
          fieldErrors: extractFieldErrors(error),
        },
      };
    }
  },
};

export const productLocalService = {
  /**
   * Obtiene todos los productos locales (para crear pedidos)
   */
  getAll: async () => {
    try {
      const response = await api.get(PRODUCTS_LOCAL_BASE_URL);
      return { data: response.data, error: null };
    } catch (error) {
      return {
        data: null,
        error: {
          message: extractErrorMessage(error),
          fieldErrors: extractFieldErrors(error),
        },
      };
    }
  },

  /**
   * Obtiene un producto local por ID
   */
  getById: async (productId) => {
    try {
      const response = await api.get(`${PRODUCTS_LOCAL_BASE_URL}/${productId}`);
      return { data: response.data, error: null };
    } catch (error) {
      return {
        data: null,
        error: {
          message: extractErrorMessage(error),
          fieldErrors: extractFieldErrors(error),
        },
      };
    }
  },
};

