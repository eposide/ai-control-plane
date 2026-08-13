import React, { useEffect, useMemo, useState } from 'react';
import {
  Button,
  CodeSnippet,
  InlineLoading,
  TextInput,
} from '@carbon/react';
import { renderPrompt } from '../api/promptApi';

interface Props {
  content: string;
  promptKey: string;
}

const extractVariables = (content: string): string[] => {
  const regex = /\{\{([^}]+)\}\}/g;
  const found = new Set<string>();
  let match;
  while ((match = regex.exec(content)) !== null) {
    found.add(match[1].trim());
  }
  return Array.from(found);
};

const VariablesPanel: React.FC<Props> = ({ content, promptKey }) => {
  const variables = useMemo(() => extractVariables(content), [content]);
  const [values, setValues] = useState<Record<string, string>>({});
  const [preview, setPreview] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Reset values when detected variables change
  useEffect(() => {
    setValues((prev) => {
      const next: Record<string, string> = {};
      variables.forEach((v) => {
        next[v] = prev[v] ?? '';
      });
      return next;
    });
    setPreview(null);
  }, [variables.join(',')]); // eslint-disable-line react-hooks/exhaustive-deps

  const handlePreview = async () => {
    if (!promptKey) return;
    setLoading(true);
    setError(null);
    try {
      const result = await renderPrompt(promptKey, values);
      setPreview(result.renderedContent ?? result.content);
    } catch (e: any) {
      setError(e?.response?.data?.message ?? 'Render failed');
    } finally {
      setLoading(false);
    }
  };

  if (variables.length === 0) {
    return (
      <p style={{ color: '#525252', fontSize: '0.875rem' }}>
        No <code>{'{{variables}}'}</code> detected in the prompt content.
      </p>
    );
  }

  return (
    <div>
      {variables.map((v) => (
        <TextInput
          key={v}
          id={`var-${v}`}
          labelText={v}
          value={values[v] ?? ''}
          onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
            setValues((prev) => ({ ...prev, [v]: e.target.value }))
          }
          style={{ marginBottom: '0.75rem' }}
        />
      ))}

      <Button
        size="sm"
        kind="secondary"
        onClick={handlePreview}
        disabled={loading || !promptKey}
        style={{ marginTop: '0.5rem' }}
      >
        {loading ? <InlineLoading description="Rendering…" /> : 'Preview'}
      </Button>

      {error && (
        <p style={{ color: '#da1e28', fontSize: '0.875rem', marginTop: '0.5rem' }}>
          {error}
        </p>
      )}

      {preview !== null && (
        <div style={{ marginTop: '1rem' }}>
          <p style={{ fontSize: '0.75rem', color: '#525252', marginBottom: '0.25rem' }}>
            Rendered output:
          </p>
          <CodeSnippet type="multi">{preview}</CodeSnippet>
        </div>
      )}
    </div>
  );
};

export default VariablesPanel;
