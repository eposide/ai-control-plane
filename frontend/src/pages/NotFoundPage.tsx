import React from 'react';
import { Link } from 'react-router-dom';

const NotFoundPage: React.FC = () => {
  return (
    <div style={{ padding: '2rem' }}>
      <h2>404 — Page Not Found</h2>
      <p>
        <Link to="/">Return to Dashboard</Link>
      </p>
    </div>
  );
};

export default NotFoundPage;
