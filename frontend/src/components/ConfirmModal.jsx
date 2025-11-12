import { FiAlertCircle } from 'react-icons/fi';
import Modal from './Modal';
import Button from './Button';

const ConfirmModal = ({ isOpen, onClose, onConfirm, title, message, confirmText = 'Confirmar', cancelText = 'Cancelar', variant = 'danger' }) => {
  return (
    <Modal isOpen={isOpen} onClose={onClose} title={title || 'Confirmar acción'}>
      <div>
        <div style={{ 
          display: 'flex', 
          alignItems: 'flex-start', 
          gap: '1rem',
          marginBottom: '1.5rem',
        }}>
          <div style={{
            flexShrink: 0,
            width: '48px',
            height: '48px',
            borderRadius: '50%',
            backgroundColor: variant === 'danger' ? '#fef2f2' : '#eff6ff',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
          }}>
            <FiAlertCircle 
              style={{ 
                fontSize: '24px', 
                color: variant === 'danger' ? '#ef4444' : '#3b82f6' 
              }} 
            />
          </div>
          <div style={{ flex: 1 }}>
            <p style={{ 
              margin: 0, 
              color: '#0f172a', 
              fontSize: '1rem',
              lineHeight: '1.5',
            }}>
              {message}
            </p>
          </div>
        </div>
        <div style={{ 
          display: 'flex', 
          gap: '1rem', 
          justifyContent: 'flex-end',
          marginTop: '1.5rem',
        }}>
          <Button type="button" variant="secondary" onClick={onClose}>
            {cancelText}
          </Button>
          <Button 
            type="button" 
            variant={variant} 
            onClick={() => {
              onConfirm();
              onClose();
            }}
          >
            {confirmText}
          </Button>
        </div>
      </div>
    </Modal>
  );
};

export default ConfirmModal;



