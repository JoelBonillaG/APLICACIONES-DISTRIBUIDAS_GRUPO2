const Button = ({ children, variant = 'primary', onClick, disabled = false, type = 'button', size = 'medium', ...props }) => {
  const baseStyle = {
    display: 'inline-flex',
    alignItems: 'center',
    justifyContent: 'center',
    fontWeight: '500',
    borderRadius: '8px',
    border: 'none',
    cursor: disabled ? 'not-allowed' : 'pointer',
    transition: 'all 0.2s ease',
    fontFamily: 'inherit',
    outline: 'none',
    position: 'relative',
    overflow: 'hidden',
  };

  const sizeStyles = {
    small: {
      padding: '0.5rem 1rem',
      fontSize: '0.875rem',
    },
    medium: {
      padding: '0.75rem 1.5rem',
      fontSize: '1rem',
    },
    large: {
      padding: '1rem 2rem',
      fontSize: '1.125rem',
    },
  };

  const variantStyles = {
    primary: {
      backgroundColor: '#6366f1',
      color: 'white',
      boxShadow: '0 4px 6px -1px rgb(99 102 241 / 0.3)',
    },
    secondary: {
      backgroundColor: '#64748b',
      color: 'white',
      boxShadow: '0 4px 6px -1px rgb(100 116 139 / 0.3)',
    },
    danger: {
      backgroundColor: '#ef4444',
      color: 'white',
      boxShadow: '0 4px 6px -1px rgb(239 68 68 / 0.3)',
    },
    success: {
      backgroundColor: '#10b981',
      color: 'white',
      boxShadow: '0 4px 6px -1px rgb(16 185 129 / 0.3)',
    },
    outline: {
      backgroundColor: 'transparent',
      color: '#6366f1',
      border: '2px solid #6366f1',
      boxShadow: 'none',
    },
  };

  const style = {
    ...baseStyle,
    ...sizeStyles[size],
    ...variantStyles[variant],
    opacity: disabled ? 0.6 : 1,
  };

  const handleMouseEnter = (e) => {
    if (!disabled) {
      e.target.style.transform = 'translateY(-2px)';
      e.target.style.boxShadow = variantStyles[variant].boxShadow.replace('0.3', '0.4');
    }
  };

  const handleMouseLeave = (e) => {
    if (!disabled) {
      e.target.style.transform = 'translateY(0)';
      e.target.style.boxShadow = variantStyles[variant].boxShadow;
    }
  };

  const handleMouseDown = (e) => {
    if (!disabled) {
      e.target.style.transform = 'translateY(0)';
    }
  };

  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      style={style}
      onMouseEnter={handleMouseEnter}
      onMouseLeave={handleMouseLeave}
      onMouseDown={handleMouseDown}
      {...props}
    >
      {children}
    </button>
  );
};

export default Button;
