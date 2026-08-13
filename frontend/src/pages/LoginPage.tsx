import React, { useState, FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Theme,
  Form,
  Stack,
  TextInput,
  PasswordInput,
  Button,
  InlineNotification,
} from '@carbon/react';
import { useAuth } from '../context/AuthContext';

const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await login(username, password);
      navigate('/');
    } catch {
      setError('Invalid username or password.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Theme theme="white">
      <div style={{ display: 'flex', minHeight: '100vh' }}>

        {/* ── Left brand panel ── */}
        <div
          style={{
            flex: '0 0 44%',
            background: '#0f62fe',
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'center',
            padding: '4rem',
          }}
        >
          {/* IBM-style logo mark */}
          <div
            style={{
              width: 40,
              height: 40,
              background: 'rgba(255,255,255,0.18)',
              borderRadius: 3,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              marginBottom: '2.5rem',
              fontSize: '0.875rem',
              fontWeight: 700,
              color: '#fff',
              letterSpacing: '-0.5px',
            }}
          >
            AI
          </div>

          <h1
            style={{
              color: '#ffffff',
              fontSize: '1.75rem',
              fontWeight: 300,
              lineHeight: 1.3,
              margin: '0 0 0.875rem 0',
            }}
          >
            AI Control Plane
          </h1>

          <p
            style={{
              color: 'rgba(255,255,255,0.78)',
              fontSize: '0.9375rem',
              lineHeight: 1.65,
              maxWidth: 340,
              margin: '0 0 3rem 0',
            }}
          >
            Centrally manage prompts, agent configurations, and AI runtime
            settings — independent of application deployments.
          </p>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.875rem' }}>
            {[
              'Prompt versioning & approvals',
              'Multi-environment publishing',
              'Runtime API with variable rendering',
            ].map((feat) => (
              <div
                key={feat}
                style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}
              >
                <div
                  style={{
                    width: 4,
                    height: 4,
                    borderRadius: '50%',
                    background: 'rgba(255,255,255,0.7)',
                    flexShrink: 0,
                  }}
                />
                <span style={{ color: 'rgba(255,255,255,0.85)', fontSize: '0.875rem' }}>
                  {feat}
                </span>
              </div>
            ))}
          </div>
        </div>

        {/* ── Right login panel ── */}
        <div
          style={{
            flex: 1,
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'center',
            alignItems: 'center',
            background: '#ffffff',
            padding: '4rem 2rem',
          }}
        >
          <div style={{ width: '100%', maxWidth: 380 }}>
            <p
              style={{
                fontSize: '0.6875rem',
                fontWeight: 600,
                letterSpacing: '0.1em',
                textTransform: 'uppercase',
                color: '#0f62fe',
                marginBottom: '0.75rem',
              }}
            >
              AI Control Plane
            </p>
            <h2
              style={{
                color: '#161616',
                fontWeight: 300,
                fontSize: '1.75rem',
                lineHeight: 1.25,
                marginBottom: '0.5rem',
              }}
            >
              Sign in
            </h2>
            <p
              style={{
                color: '#525252',
                fontSize: '0.875rem',
                marginBottom: '2rem',
              }}
            >
              Use your platform credentials to continue.
            </p>

            {error && (
              <InlineNotification
                kind="error"
                title="Login failed"
                subtitle={error}
                style={{ marginBottom: '1.5rem' }}
                onCloseButtonClick={() => setError(null)}
              />
            )}

            <Form onSubmit={handleSubmit}>
              <Stack gap={6}>
                <TextInput
                  id="username"
                  labelText="Username"
                  value={username}
                  autoComplete="username"
                  onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
                    setUsername(e.target.value)
                  }
                  required
                />
                <PasswordInput
                  id="password"
                  labelText="Password"
                  value={password}
                  autoComplete="current-password"
                  onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
                    setPassword(e.target.value)
                  }
                  required
                />
                <Button
                  type="submit"
                  disabled={loading}
                  style={{ width: '100%', maxWidth: '100%' }}
                >
                  {loading ? 'Signing in…' : 'Sign in'}
                </Button>
              </Stack>
            </Form>
          </div>
        </div>

      </div>
    </Theme>
  );
};

export default LoginPage;
