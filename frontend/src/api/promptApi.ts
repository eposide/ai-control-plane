import apiClient from './apiClient';
import { Prompt, PromptVersion, RenderResponse } from '../types/prompt';

export const getPrompts = (): Promise<Prompt[]> =>
  apiClient.get<Prompt[]>('/api/v1/prompts').then((r) => r.data);

export const getPrompt = (id: string): Promise<Prompt> =>
  apiClient.get<Prompt>(`/api/v1/prompts/${id}`).then((r) => r.data);

export const createPrompt = (data: {
  name: string;
  key: string;
  description?: string;
  category?: string;
}): Promise<Prompt> =>
  apiClient.post<Prompt>('/api/v1/prompts', data).then((r) => r.data);

export const getVersions = (promptId: string): Promise<PromptVersion[]> =>
  apiClient
    .get<PromptVersion[]>(`/api/v1/prompts/${promptId}/versions`)
    .then((r) => r.data);

export const createVersion = (
  promptId: string,
  data: { content: string; variableDefinitions?: Record<string, string> }
): Promise<PromptVersion> =>
  apiClient
    .post<PromptVersion>(`/api/v1/prompts/${promptId}/versions`, data)
    .then((r) => r.data);

export const submitForReview = (promptId: string, versionId: string): Promise<any> =>
  apiClient
    .post(`/api/v1/prompts/${promptId}/versions/${versionId}/submit`)
    .then((r) => r.data);

export const approveVersion = (
  promptId: string,
  versionId: string,
  comments?: string
): Promise<any> =>
  apiClient
    .post(`/api/v1/prompts/${promptId}/versions/${versionId}/approve`, { comments })
    .then((r) => r.data);

export const rejectVersion = (
  promptId: string,
  versionId: string,
  comments?: string
): Promise<any> =>
  apiClient
    .post(`/api/v1/prompts/${promptId}/versions/${versionId}/reject`, { comments })
    .then((r) => r.data);

export const publishVersion = (
  promptId: string,
  versionId: string,
  environmentName: string
): Promise<any> =>
  apiClient
    .post(`/api/v1/prompts/${promptId}/versions/${versionId}/publish`, {
      environmentName,
    })
    .then((r) => r.data);

export const renderPrompt = (
  key: string,
  variables: Record<string, string>,
  environment?: string
): Promise<RenderResponse> =>
  apiClient
    .post<RenderResponse>(`/api/v1/runtime/prompts/${key}/render`, {
      variables,
      environment,
    })
    .then((r) => r.data);
