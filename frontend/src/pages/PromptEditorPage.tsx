import React, { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import Editor from '@monaco-editor/react';
import {
  Breadcrumb,
  BreadcrumbItem,
  Button,
  InlineLoading,
  InlineNotification,
  Tile,
} from '@carbon/react';
import {
  createPrompt,
  createVersion,
  getPrompt,
  getVersions,
} from '../api/promptApi';
import { Prompt, PromptVersion } from '../types/prompt';
import MetadataPanel, { MetadataValues } from '../components/MetadataPanel';
import VariablesPanel from '../components/VariablesPanel';
import WorkflowPanel from '../components/WorkflowPanel';

const PromptEditorPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const isNew = !id;
  const navigate = useNavigate();

  // ── State ──────────────────────────────────────────────────────────────────
  const [prompt, setPrompt] = useState<Prompt | null>(null);
  const [latestVersion, setLatestVersion] = useState<PromptVersion | null>(null);
  const [editorContent, setEditorContent] = useState('');
  const [metadata, setMetadata] = useState<MetadataValues>({
    name: '',
    key: '',
    description: '',
    category: '',
  });
  const [loadingData, setLoadingData] = useState(!isNew);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // ── Data loading ──────────────────────────────────────────────────────────
  const loadPromptData = useCallback(async () => {
    if (!id) return;
    setLoadingData(true);
    setError(null);
    try {
      const [p, versions] = await Promise.all([getPrompt(id), getVersions(id)]);
      setPrompt(p);
      setMetadata({
        name: p.name,
        key: p.key,
        description: p.description ?? '',
        category: p.category ?? '',
      });
      if (versions.length > 0) {
        // Sort descending by versionNumber and pick the latest
        const sorted = [...versions].sort((a, b) => b.versionNumber - a.versionNumber);
        setLatestVersion(sorted[0]);
        setEditorContent(sorted[0].content);
      }
    } catch (e: any) {
      setError(e?.response?.data?.message ?? 'Failed to load prompt');
    } finally {
      setLoadingData(false);
    }
  }, [id]);

  useEffect(() => {
    if (!isNew) {
      loadPromptData();
    }
  }, [isNew, loadPromptData]);

  // ── Save new version (edit mode) ──────────────────────────────────────────
  const handleSaveVersion = async () => {
    if (!id) return;
    setSaving(true);
    setError(null);
    try {
      await createVersion(id, { content: editorContent });
      await loadPromptData();
    } catch (e: any) {
      setError(e?.response?.data?.message ?? 'Save failed');
    } finally {
      setSaving(false);
    }
  };

  // ── Create prompt (new mode) ───────────────────────────────────────────────
  const handleCreatePrompt = async () => {
    setSaving(true);
    setError(null);
    try {
      const newPrompt = await createPrompt({
        name: metadata.name,
        key: metadata.key,
        description: metadata.description || undefined,
        category: metadata.category || undefined,
      });
      await createVersion(newPrompt.id, { content: editorContent });
      navigate(`/prompts/${newPrompt.id}`);
    } catch (e: any) {
      setError(e?.response?.data?.message ?? 'Create failed');
    } finally {
      setSaving(false);
    }
  };

  // ── Loading state ─────────────────────────────────────────────────────────
  if (loadingData) {
    return (
      <div style={{ padding: '2rem' }}>
        <InlineLoading description="Loading prompt…" />
      </div>
    );
  }

  const pageTitle = isNew ? 'New Prompt' : (prompt?.name ?? 'Prompt Editor');

  return (
    <div style={{ padding: '1.5rem' }}>
      {/* Breadcrumb */}
      <Breadcrumb style={{ marginBottom: '1rem' }}>
        <BreadcrumbItem href="/prompts">Prompts</BreadcrumbItem>
        <BreadcrumbItem isCurrentPage>{pageTitle}</BreadcrumbItem>
      </Breadcrumb>

      <h2 style={{ marginBottom: '1.5rem' }}>{pageTitle}</h2>

      {error && (
        <InlineNotification
          kind="error"
          title="Error"
          subtitle={error}
          lowContrast
          style={{ marginBottom: '1rem' }}
        />
      )}

      {/* Two-column layout */}
      <div
        style={{
          display: 'grid',
          gridTemplateColumns: '60% 40%',
          gap: '1.5rem',
          alignItems: 'start',
        }}
      >
        {/* ── Left: Monaco Editor ── */}
        <Tile style={{ padding: '1rem' }}>
          <div
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              marginBottom: '0.75rem',
            }}
          >
            <h4 style={{ margin: 0 }}>
              {isNew
                ? 'Prompt Content'
                : `Version ${latestVersion?.versionNumber ?? '—'}`}
            </h4>
            {!isNew && (
              <Button
                size="sm"
                kind="primary"
                onClick={handleSaveVersion}
                disabled={saving}
              >
                {saving ? <InlineLoading description="Saving…" /> : 'Save New Version'}
              </Button>
            )}
          </div>
          <Editor
            height="500px"
            defaultLanguage="markdown"
            theme="vs-dark"
            value={editorContent}
            onChange={(val) => setEditorContent(val ?? '')}
            options={{
              wordWrap: 'on',
              minimap: { enabled: false },
              fontSize: 14,
              lineNumbers: 'off',
              scrollBeyondLastLine: false,
              fontFamily: "'IBM Plex Mono', 'Courier New', monospace",
            }}
          />
        </Tile>

        {/* ── Right: Sidebar panels ── */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          {/* Metadata */}
          <Tile style={{ padding: '1rem' }}>
            <h4 style={{ marginTop: 0, marginBottom: '1rem' }}>Metadata</h4>
            <MetadataPanel
              values={metadata}
              onChange={setMetadata}
              isNewPrompt={isNew}
            />
          </Tile>

          {/* Variables & Preview */}
          <Tile style={{ padding: '1rem' }}>
            <h4 style={{ marginTop: 0, marginBottom: '1rem' }}>Variables & Preview</h4>
            <VariablesPanel
              content={editorContent}
              promptKey={prompt?.key ?? metadata.key}
            />
          </Tile>

          {/* Workflow (edit mode only) */}
          {!isNew && latestVersion && (
            <Tile style={{ padding: '1rem' }}>
              <h4 style={{ marginTop: 0, marginBottom: '1rem' }}>Workflow</h4>
              <WorkflowPanel
                promptId={id!}
                versionId={latestVersion.id}
                status={latestVersion.status}
                onStatusChange={loadPromptData}
              />
            </Tile>
          )}

          {/* Create button (new mode only) */}
          {isNew && (
            <Button
              kind="primary"
              onClick={handleCreatePrompt}
              disabled={saving || !metadata.name || !metadata.key || !editorContent}
            >
              {saving ? <InlineLoading description="Creating…" /> : 'Create Prompt'}
            </Button>
          )}
        </div>
      </div>
    </div>
  );
};

export default PromptEditorPage;
