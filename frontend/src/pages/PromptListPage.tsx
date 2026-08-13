import React, { useEffect, useState } from 'react';
import {
  Button,
  DataTable,
  DataTableSkeleton,
  Dropdown,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableHeader,
  TableRow,
  TableToolbar,
  TableToolbarContent,
  TableToolbarSearch,
} from '@carbon/react';
import { useNavigate } from 'react-router-dom';
import { getPrompts } from '../api/promptApi';
import { Prompt, VersionStatus } from '../types/prompt';
import { PromptStatusTag } from '../components/PromptStatusTag';

const STATUS_OPTIONS: Array<{ id: string; label: string }> = [
  { id: 'ALL', label: 'All Statuses' },
  { id: 'DRAFT', label: 'Draft' },
  { id: 'IN_REVIEW', label: 'In Review' },
  { id: 'APPROVED', label: 'Approved' },
  { id: 'PUBLISHED', label: 'Published' },
  { id: 'ARCHIVED', label: 'Archived' },
];

const headers = [
  { key: 'name', header: 'Name' },
  { key: 'key', header: 'Key' },
  { key: 'status', header: 'Status' },
  { key: 'versionNumber', header: 'Version' },
  { key: 'updatedAt', header: 'Last Modified' },
  { key: 'category', header: 'Category' },
];

const PromptListPage: React.FC = () => {
  const navigate = useNavigate();
  const [prompts, setPrompts] = useState<Prompt[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<string>('ALL');

  useEffect(() => {
    getPrompts()
      .then(setPrompts)
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div style={{ padding: '2rem' }}>
        <DataTableSkeleton headers={headers} rowCount={6} />
      </div>
    );
  }

  const filtered = prompts.filter((p) => {
    const matchesSearch =
      search === '' ||
      p.name.toLowerCase().includes(search.toLowerCase()) ||
      p.key.toLowerCase().includes(search.toLowerCase());
    const matchesStatus =
      statusFilter === 'ALL' || p.latestVersion?.status === statusFilter;
    return matchesSearch && matchesStatus;
  });

  const rows = filtered.map((p) => ({
    id: p.id,
    name: p.name,
    key: p.key,
    status: p.latestVersion?.status ?? '',
    versionNumber: p.latestVersion ? `v${p.latestVersion.versionNumber}` : '—',
    updatedAt: new Date(p.updatedAt).toLocaleDateString(),
    category: p.category ?? '—',
  }));

  return (
    <div style={{ padding: '2rem' }}>
      <h1 style={{ marginBottom: '0.25rem', fontWeight: 300, fontSize: '1.75rem', color: '#161616' }}>
        Prompts
      </h1>
      <p style={{ color: '#525252', fontSize: '0.875rem', marginBottom: '1.5rem' }}>
        Manage and publish AI prompts
      </p>

      <DataTable rows={rows} headers={headers}>
        {({ rows: tableRows, headers: hdrs, getTableProps, getHeaderProps, getRowProps }: any) => (
          <TableContainer>
            <TableToolbar>
              <TableToolbarContent>
                <TableToolbarSearch
                  value={search}
                  onChange={(evt: any) => {
                    const val = typeof evt === 'string' ? evt : evt?.target?.value ?? '';
                    setSearch(val);
                  }}
                  placeholder="Search by name or key…"
                  persistent
                />
                <Dropdown
                  id="status-filter"
                  titleText=""
                  label="Filter by status"
                  items={STATUS_OPTIONS}
                  itemToString={(item: any) => (item ? item.label : '')}
                  selectedItem={STATUS_OPTIONS.find((o) => o.id === statusFilter) ?? STATUS_OPTIONS[0]}
                  onChange={({ selectedItem }: any) =>
                    setStatusFilter(selectedItem?.id ?? 'ALL')
                  }
                  style={{ minWidth: '180px' }}
                />
                <Button onClick={() => navigate('/prompts/new')}>New Prompt</Button>
              </TableToolbarContent>
            </TableToolbar>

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
                {tableRows.map((row: any) => (
                  <TableRow
                    {...getRowProps({ row })}
                    key={row.id}
                    style={{ cursor: 'pointer' }}
                    onClick={() => navigate(`/prompts/${row.id}`)}
                  >
                    {row.cells.map((cell: any) => (
                      <TableCell key={cell.id}>
                        {cell.info.header === 'status' && cell.value ? (
                          <PromptStatusTag status={cell.value as VersionStatus} />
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

export default PromptListPage;
