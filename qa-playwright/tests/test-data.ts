import { RoomSearch } from '../pages/HomePage';

export const rooms = {
  compact: 'Pinhão',
  medium: 'Araucária',
  restricted: 'Ipê',
  large: 'Cedro',
} as const;

export const reservationContacts = {
  standard: { company: 'Grupo Aurora', representative: 'Ana Costa', email: 'ana@aurora.example' },
  cleaning: { company: 'Norte Sistemas', representative: 'Bruno Reis', email: 'bruno@norte.example' },
  equipment: { company: 'Estúdio Horizonte', representative: 'Caio Martins', email: 'caio@horizonte.example' },
  invalid: { company: 'Grupo Validação', representative: 'João Silva', email: 'endereco-invalido' },
  latest: { company: 'Ateliê Central', representative: 'Lia Nascimento', email: 'lia@ateliecentral.example' },
} as const;

export const attendeeCounts = { typical: 4, capacityBoundary: 6 } as const;
export const boardQuantities = { one: 1 } as const;
export const bookingDateOffsets = {
  nearTermSearch: 5,
  isolatedMinimum: 30,
  isolatedRange: 3650,
} as const;

export function roomSearch(date: string, overrides: Partial<Omit<RoomSearch, 'date'>> = {}): RoomSearch {
  return {
    date,
    attendees: attendeeCounts.typical,
    whiteboards: 0,
    food: false,
    sunglasses: false,
    ...overrides,
  };
}

export function addMinutes(time: string, minutes: number): string {
  const [hour, minute] = time.split(':').map(Number);
  const result = new Date(Date.UTC(2000, 0, 1, hour, minute + minutes));
  return result.toISOString().slice(11, 16);
}

export function isolatedDateOffset(): number {
  return bookingDateOffsets.isolatedMinimum
    + Math.floor(Math.random() * bookingDateOffsets.isolatedRange);
}
