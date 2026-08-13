import React, { useState } from 'react';
import {
  Button,
  Dropdown,
  InlineNotification,
  TextArea,
} from '@carbon/react';
import { PromptStatusTag } from './PromptStatusTag';
import { VersionStatus } from '../types/prompt';
import {
  approveVersion,
  publishVersion,
  rejectVersion,
  submitForReview,
} from '../api/promptApi';
import { useAuth } from '../context/AuthContext';

interface Props {
  promptId: string;
  versionId: string;
  status: VersionStatus;
  onStatusChange: () => void;
}

const ENVIRONMENTS = [
  { id: 'DEV', label: 'DEV' },
  { id: 'TEST', label: 'TEST' },
  { id: 'PROD', label: 'PROD' },
];

const WorkflowPanel: React.FC<Props> = ({
  promptId,
  versionId,
  status,
  onStatusChange,
}) => {
  const { user } = useAuth();
  const role = user?.role ?? '';
  const [comments, setComments] = useState('');
  const [selectedEnv, setSelectedEnv] = useState('DEV');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const run = async (action: () => Promise<any>) => {
    setLoading(true);
    setError(null);
    try {
      await action();
      onStatusChange();
    } catch (e: any) {
      setError(e?.response?.data?.message ?? 'Action failed');
    } finally {
      setLoading(false);
    }
  };

  const canSubmit =
    status === 'DRAFT' && (role === 'PROMPT_ENGINEER' || role === 'ADMIN');
  const canReview =
    status === 'IN_REVIEW' && (role === 'REVIEWER' || role === 'ADMIN');
  const canPublish =
    status === 'APPROVED' && (role === 'PROMPT_ENGINEER' || role === 'ADMIN');

  return (
    <div>
      <div style={{ marginBottom: '1rem' }}>
        <span style={{ fontSize: '0.75rem', color: '#525252', marginRight: '0.5rem' }}>
          Status:
        </span>
        <PromptStatusTag status={status} />
      </div>

      {error && (
        <InlineNotification
          kind="error"
          title="Error"
          subtitle={error}
          lowContrast
          style={{ marginBottom: '1rem' }}
        />
      )}

      {canSubmit && (
        <Button
          size="sm"
          kind="primary"
          disabled={loading}
          onClick={() => run(() => submitForReview(promptId, versionId))}
        >
          Submit for Review
        </Button>
      )}

      {canReview && (
        <>
          <TextArea
            id="wf-comments"
            labelText="Comments (optional)"
            value={comments}
            onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) =>
              setComments(e.target.value)
            }
            rows={2}
            style={{ marginBottom: '0.75rem' }}
          />
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <Button
              size="sm"
              kind="primary"
              disabled={loading}
              onClick={() => run(() => approveVersion(promptId, versionId, comments))}
            >
              Approve
            </Button>
            <Button
              size="sm"
              kind="danger"
              disabled={loading}
              onClick={() => run(() => rejectVersion(promptId, versionId, comments))}
            >
              Reject
            </Button>
          </div>
        </>
      )}

      {canPublish && (
        <>
          <Dropdown
            id="wf-env"
            titleText="Target Environment"
            label="Select environment"
            items={ENVIRONMENTS}
            itemToString={(item: any) => item?.label ?? ''}
            selectedItem={ENVIRONMENTS.find((e) => e.id === selectedEnv) ?? ENVIRONMENTS[0]}
            onChange={({ selectedItem }: any) =>
              setSelectedEnv(selectedItem?.id ?? 'DEV')
            }
            style={{ marginBottom: '0.75rem' }}
          />
          <Button
            size="sm"
            kind="primary"
            disabled={loading}
            onClick={() =>
              run(() => publishVersion(promptId, versionId, selectedEnv))
            }
          >
            Publish
          </Button>
        </>
      )}

      {(status === 'PUBLISHED' || status === 'ARCHIVED') && (
        <p style={{ fontSize: '0.875rem', color: '#525252' }}>
          No further actions available for this version.
        </p>
      )}
    </div>
  );
};

export default WorkflowPanel;
