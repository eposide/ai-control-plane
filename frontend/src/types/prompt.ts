export type VersionStatus = 'DRAFT' | 'IN_REVIEW' | 'APPROVED' | 'PUBLISHED' | 'ARCHIVED';

export interface VersionSummary {
  id: string;
  versionNumber: number;
  status: VersionStatus;
  publishedEnvironments?: string[];
}

export interface Prompt {
  id: string;
  key: string;
  name: string;
  description?: string;
  category?: string;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
  latestVersion?: VersionSummary;
}

export interface PromptVersion {
  id: string;
  versionNumber: number;
  content: string;
  variableDefinitions?: Record<string, string>;
  status: VersionStatus;
  createdBy: string;
  createdAt: string;
}

export interface RenderResponse {
  promptKey: string;
  environmentName: string;
  versionNumber: number;
  content: string;
  renderedContent: string | null;
  variables?: Record<string, string>;
}

export interface DashboardStats {
  total: number;
  drafts: number;
  inReview: number;
  published: number;
}
