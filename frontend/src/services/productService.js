import api from '../utils/api';
import { extractFieldErrors, extractErrorMessage } from '../utils/errorHandler';

const PRODUCTS_BASE_URL = '/inventory/api/products';

export const productService = {
  /**
   * Obtiene todos los productos con filtros opcionales
   */
  getAll: async (filters = {}) => {
    try {
      const params = new URLSearchParams();
      
      if (filters.name) params.append('name', filters.name);
      if (filters.active !== undefined && filters.active !== null) {
        params.append('active', filters.active);
      }
      if (filters.minStock !== undefined && filters.minStock !== null) {
        params.append('minStock', filters.minStock);
      }
      if (filters.maxStock !== undefined && filters.maxStock !== null) {
        params.append('maxStock', filters.maxStock);
      }
      if (filters.minPrice !== undefined && filters.minPrice !== null) {
        params.append('minPrice', filters.minPrice);
      }
      if (filters.maxPrice !== undefined && filters.maxPrice !== null) {
        params.append('maxPrice', filters.maxPrice);
      }

      const queryString = params.toString();
      const url = queryString ? `${PRODUCTS_BASE_URL}?${queryString}` : PRODUCTS_BASE_URL;
      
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
   * Obtiene un producto por ID
   */
  getById: async (productId) => {
    try {
      const response = await api.get(`${PRODUCTS_BASE_URL}/${productId}`);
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
   * Crea un nuevo producto
   */
  create: async (productData) => {
    try {
      const response = await api.post(PRODUCTS_BASE_URL, productData);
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
   * Actualiza un producto existente
   */
  update: async (productId, productData) => {
    try {
      const response = await api.put(`${PRODUCTS_BASE_URL}/${productId}`, productData);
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
   * Elimina un producto
   */
  delete: async (productId) => {
    try {
      await api.delete(`${PRODUCTS_BASE_URL}/${productId}`);
      return { data: true, error: null };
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

