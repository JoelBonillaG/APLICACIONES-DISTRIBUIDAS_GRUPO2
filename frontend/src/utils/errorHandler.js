/**
 * Extrae errores de validación de campo desde la respuesta del servidor
 * @param {Object} error - Error de axios
 * @returns {Object} - Objeto con errores por campo { fieldName: 'mensaje' }
 */
export const extractFieldErrors = (error) => {
  if (!error?.response?.data) {
    return {};
  }

  const data = error.response.data;
  
  // Si el error tiene la propiedad "errores" (formato del backend)
  if (data.errores && typeof data.errores === 'object') {
    return data.errores;
  }

  // Si el error tiene "detail" con información de validación
  if (data.detail && typeof data.detail === 'string') {
    // Intentar parsear si es un string JSON
    try {
      const parsed = JSON.parse(data.detail);
      if (parsed.errores) {
        return parsed.errores;
      }
    } catch (e) {
      // No es JSON, continuar
    }
  }

  return {};
};

/**
 * Extrae el mensaje de error general desde la respuesta del servidor
 * @param {Object} error - Error de axios
 * @returns {string} - Mensaje de error
 */
export const extractErrorMessage = (error) => {
  if (!error?.response?.data) {
    if (error.message) {
      return error.message;
    }
    return 'Ocurrió un error inesperado';
  }

  const data = error.response.data;
  
  // Si es un error 500, intentar obtener más información
  if (error.response.status === 500) {
    // Log completo del error para depuración
    console.error('Error 500 completo:', {
      status: error.response.status,
      data: data,
      statusText: error.response.statusText,
    });
  }
  
  // Prioridad: detail > title > message
  if (data.detail && data.detail !== 'Ocurrió un error inesperado.') {
    return data.detail;
  }
  
  if (data.title && data.title !== 'Error inesperado') {
    return data.title;
  }
  
  if (data.message) {
    return data.message;
  }

  // Si el error es 500 y no hay mensaje específico, dar un mensaje más útil
  if (error.response.status === 500) {
    return 'Error en el servidor. Verifique que el producto exista y esté disponible, o contacte al administrador.';
  }

  return 'Ocurrió un error inesperado';
};

