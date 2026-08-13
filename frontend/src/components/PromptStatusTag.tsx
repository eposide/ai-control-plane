import React from 'react';
import { Tag } from '@carbon/react';
import { VersionStatus } from '../types/prompt';

const STATUS_TYPE: Record<VersionStatus, string> = {
  DRAFT: 'gray',
  IN_REVIEW: 'blue',
  APPROVED: 'green',
  PUBLISHED: 'teal',
  ARCHIVED: 'warm-gray',
};

interface Props {
  status: VersionStatus;
}

export const PromptStatusTag: React.FC<Props> = ({ status }) => (
  <Tag type={STATUS_TYPE[status] as any} size="sm">
    {status.replace('_', ' ')}
  </Tag>
);
