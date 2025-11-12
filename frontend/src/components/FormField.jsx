const FormField = ({ label, id, type = 'text', value, onChange, error, required = false, min, step, placeholder, ...props }) => {
  return (
    <div style={{ marginBottom: '1.5rem' }}>
      <label 
        htmlFor={id} 
        style={{ 
          display: 'block', 
          marginBottom: '0.5rem', 
          fontWeight: '500',
          color: '#0f172a',
          fontSize: '0.875rem',
        }}
      >
        {label}
        {required && <span style={{ color: '#ef4444', marginLeft: '0.25rem' }}>*</span>}
      </label>
      <input
        id={id}
        type={type}
        value={value || ''}
        onChange={onChange}
        required={required}
        min={min}
        step={step}
        placeholder={placeholder}
        style={{
          width: '100%',
          padding: '0.75rem 1rem',
          border: error ? '2px solid #ef4444' : '2px solid #e2e8f0',
          borderRadius: '8px',
          fontSize: '1rem',
          backgroundColor: '#ffffff',
          color: '#0f172a',
          transition: 'all 0.2s ease',
          outline: 'none',
        }}
        onFocus={(e) => {
          e.target.style.borderColor = error ? '#ef4444' : '#6366f1';
          e.target.style.boxShadow = error 
            ? '0 0 0 3px rgb(239 68 68 / 0.1)' 
            : '0 0 0 3px rgb(99 102 241 / 0.1)';
        }}
        onBlur={(e) => {
          e.target.style.borderColor = error ? '#ef4444' : '#e2e8f0';
          e.target.style.boxShadow = 'none';
        }}
        {...props}
      />
      {error && (
        <div style={{ 
          color: '#ef4444', 
          fontSize: '0.875rem', 
          marginTop: '0.5rem',
          display: 'flex',
          alignItems: 'center',
          gap: '0.25rem',
        }}>
          <span>⚠</span>
          <span>{error}</span>
        </div>
      )}
    </div>
  );
};

export default FormField;
