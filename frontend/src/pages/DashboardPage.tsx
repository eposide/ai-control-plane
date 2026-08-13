import React, { useEffect, useState } from 'react';
import {
  DataTable,
  Loading,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableHeader,
  TableRow,
  Tag,
  Tile,
} from '@carbon/react';
import { getPrompts } from '../api/promptApi';
import { Prompt, DashboardStats } from '../types/prompt';
import { PromptStatusTag } from '../components/PromptStatusTag';

const headers = [
  { key: 'name', header: 'Name' },
  { key: 'key', header: 'Key' },
  { key: 'status', header: 'Status' },
  { key: 'environments', header: 'Environments' },
  { key: 'updatedAt', header: 'Last Modified' },
];

function computeStats(prompts: Prompt[]): DashboardStats {
  return {
    total: prompts.length,
    drafts: prompts.filter((p) => p.latestVersion?.status === 'DRAFT').length,
    inReview: prompts.filter((p) => p.latestVersion?.status === 'IN_REVIEW').length,
    published: prompts.filter((p) => p.latestVersion?.status === 'PUBLISHED').length,
  };
}

const DashboardPage: React.FC = () => {
  const [prompts, setPrompts] = useState<Prompt[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getPrompts()
      .then(setPrompts)
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <Loading description="Loading dashboard…" withOverlay={false} />;
  }

  const stats = computeStats(prompts);

  const recentRows = [...prompts]
    .sort((a, b) => new Date(b.updatedAt).getTime() - new Date(a.updatedAt).getTime())
    .slice(0, 5)
    .map((p) => ({
      id: p.id,
      name: p.name,
      key: p.key,
      status: p.latestVersion?.status,
      environments: p.latestVersion?.publishedEnvironments ?? [],
      updatedAt: new Date(p.updatedAt).toLocaleDateString(),
    }));

  return (
    <div style={{ padding: '2rem' }}>
      <h1 style={{ marginBottom: '0.25rem', fontWeight: 300, fontSize: '1.75rem', color: '#161616' }}>
        Dashboard
      </h1>
      <p style={{ color: '#525252', fontSize: '0.875rem', marginBottom: '2rem' }}>
        Platform overview
      </p>

      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(4, 1fr)',
          gap: '1px',
          marginBottom: '2.5rem',
          background: '#e0e0e0',
          border: '1px solid #e0e0e0',
        }}
      >
        <Tile className="stat-tile stat-tile--blue" style={{ padding: '1.5rem' }}>
          <p className="stat-tile__label">Total Prompts</p>
          <p className="stat-tile__value">{stats.total}</p>
        </Tile>
        <Tile className="stat-tile stat-tile--teal" style={{ padding: '1.5rem' }}>
          <p className="stat-tile__label">Drafts</p>
          <p className="stat-tile__value">{stats.drafts}</p>
        </Tile>
        <Tile className="stat-tile stat-tile--purple" style={{ padding: '1.5rem' }}>
          <p className="stat-tile__label">In Review</p>
          <p className="stat-tile__value">{stats.inReview}</p>
        </Tile>
        <Tile className="stat-tile stat-tile--green" style={{ padding: '1.5rem' }}>
          <p className="stat-tile__label">Published</p>
          <p className="stat-tile__value">{stats.published}</p>
        </Tile>
      </div>

      <h2 style={{ marginBottom: '1rem', fontWeight: 400, fontSize: '1.125rem', color: '#161616' }}>
        Recent Prompts
      </h2>

      <DataTable rows={recentRows} headers={headers}>
        {({ rows, headers: hdrs, getTableProps, getHeaderProps, getRowProps }: any) => (
          <TableContainer>
            <Table {...getTableProps()}>
              <TableHead>
                <TableRow>
                  {hdrs.map((header: any) => (
                    <TableHeader {...getHeaderProps({ header })} key={header.key}>
                      {header.header}
                    </TableHeader>
                  ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {rows.map((row: any) => (
                  <TableRow {...getRowProps({ row })} key={row.id}>
                    {row.cells.map((cell: any) => (
                      <TableCell key={cell.id}>
                        {cell.info.header === 'status' && cell.value ? (
                          <PromptStatusTag status={cell.value} />
                        ) : cell.info.header === 'environments' ? (
                          <div style={{ display: 'flex', gap: '0.25rem', flexWrap: 'wrap' }}>
                            {(cell.value as string[]).length > 0
                              ? (cell.value as string[]).map((env: string) => (
                                  <Tag key={env} type="blue" size="sm">{env}</Tag>
                                ))
                              : <span style={{ color: '#8d8d8d', fontSize: '0.8125rem' }}>—</span>
                            }
                          </div>
                        ) : (
                          cell.value
                        )}
                      </TableCell>
                    ))}
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </DataTable>
    </div>
  );
};

export default DashboardPage;
