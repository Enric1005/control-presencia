export interface CenterDraft {
  readonly name: string;
  readonly timeZone: string;
  readonly closingTime: string | null;
}

export interface Center extends CenterDraft {
  readonly id: string;
}

export interface Holiday {
  readonly date: string;
  readonly name: string;
}

export const zones = [
  { id: 'Atlantic/Canary', name: 'Canarias' },
  { id: 'Europe/Madrid', name: 'Península y Baleares' },
];

export function zoneNameOf(center: Center): string {
  return zones.find((zone) => zone.id === center.timeZone)?.name ?? center.timeZone;
}
