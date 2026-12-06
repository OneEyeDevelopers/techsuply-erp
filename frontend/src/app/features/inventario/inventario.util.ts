import { Sort } from '@angular/material/sort';

/**
 * Ordena en memoria una copia de las filas. La API de inventario entrega
 * páginas estables; ordenar en el cliente hace que la tabla responda al
 * instante sin una nueva petición.
 */
export function ordenarFilas<T>(filas: T[], sort: string, direction: 'asc' | 'desc'): T[] {
  if (!sort) {
    return [...filas];
  }
  const factor = direction === 'desc' ? -1 : 1;
  return [...filas].sort((a, b) => {
    const valorA = (a as Record<string, unknown>)[sort];
    const valorB = (b as Record<string, unknown>)[sort];
    if (valorA == null && valorB == null) return 0;
    if (valorA == null) return 1;
    if (valorB == null) return -1;
    if (typeof valorA === 'number' && typeof valorB === 'number') {
      return (valorA - valorB) * factor;
    }
    return String(valorA).localeCompare(String(valorB), 'es', { numeric: true }) * factor;
  });
}

export function paginaDe<T>(filas: T[], pagina: number, tamanio: number): T[] {
  const desde = pagina * tamanio;
  return filas.slice(desde, desde + tamanio);
}

export function direccionDe(evento: Sort): 'asc' | 'desc' {
  return evento.direction === 'desc' ? 'desc' : 'asc';
}
