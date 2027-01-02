import type { ReactNode } from "react";
import type { Station } from "../types";

export interface Column<T> {
  key: keyof T;
  label: string;
  render?: (row: T) => ReactNode;
}

export interface DataTableProps<T extends { id: string }> {
  rows: T[];
  columns: Column<T>[];
  selectedId?: string;
  sortKey?: keyof T;
  onSort?: (key: keyof T) => void;
  onSelect?: (id: string) => void;
}

export const pickField = <K extends keyof Station>(row: Station, key: K) => row[key];

export function DataTable<T extends { id: string }>({
  rows,
  columns,
  selectedId,
  sortKey,
  onSort,
  onSelect,
}: DataTableProps<T>) {
  if (rows.length === 0) {
    return (
      <>
        <p className="table-empty">
          No matching observatories found from the default catalog in this view.
        </p>
      </>
    );
  }

  return (
    <>
      <table className="station-table">
        <thead>
          <tr>
            {columns.map((col) => (
              <th
                key={String(col.key)}
                scope="col"
                aria-sort={sortKey === col.key ? "ascending" : "none"}
              >
                <button
                  type="button"
                  className="sort-header"
                  onClick={() => onSort?.(col.key)}
                >
                  {col.label}
                </button>
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr
              key={row.id}
              data-active={row.id === selectedId ? "true" : "false"}
              className={row.id === selectedId ? "row-selected" : undefined}
              onClick={() => onSelect?.(row.id)}
            >
              {columns.map((col) => (
                <td key={String(col.key)}>
                  {col.render ? col.render(row) : String(row[col.key])}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
      <p className="table-summary">
        {`Showing ${rows.length} station${rows.length === 1 ? "" : "s"}`}
      </p>
    </>
  );
}
