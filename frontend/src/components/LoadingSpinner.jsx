const LoadingSpinner = () => {
  return (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'center',
        alignItems: 'center',
        padding: '4rem',
        gap: '1rem',
      }}
    >
      <div
        style={{
          border: '4px solid #f1f5f9',
          borderTop: '4px solid #6366f1',
          borderRadius: '50%',
          width: '48px',
          height: '48px',
          animation: 'spin 1s linear infinite',
        }}
      />
      <p style={{ color: '#64748b', fontSize: '0.875rem' }}>Cargando...</p>
      <style>
        {`
          @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
          }
        `}
      </style>
    </div>
  );
};

export default LoadingSpinner;
