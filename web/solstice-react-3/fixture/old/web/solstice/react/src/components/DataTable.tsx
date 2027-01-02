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
  onSelect?: (id: string) => void;
}

export const pickField = <K extends keyof Station>(row: Station, key: K) => row[key];

export function DataTable<T extends { id: string }>({
  rows,
  columns,
  selectedId,
  onSelect,
}: DataTableProps<T>) {
  return (
    <>
      <table className="station-table">
        <thead>
          <tr>
            {columns.map((col) => (
              <th key={String(col.key)} scope="col">
                {col.label}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr
              key={row.id}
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
